package io.github.mcipos.mcstory.common.central;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.common.storage.StoryStores;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the central store against a small stand-in of {@code /api/mcstory}
 * that answers the way MCEngine/server-axum does.
 */
class CentralStoryStoreTest {

    private static final String TOKEN = "secret";
    private static final UUID PLAYER_UUID = UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final Account PLAYER = Account.player(PLAYER_UUID);
    private static final String AT = "2026-01-01T00:00:00.000Z";

    private final List<JsonObject> stories = new CopyOnWriteArrayList<>();
    private final Map<String, JsonObject> achievements = new ConcurrentHashMap<>();
    private final List<String> requests = new CopyOnWriteArrayList<>();
    private volatile long replyDelayMillis;
    private HttpServer server;
    private CentralStoryStore store;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/health", exchange -> reply(exchange, 200, "{\"status\":\"ok\"}"));
        server.createContext("/api/mcstory", this::route);
        server.start();
        store = new CentralStoryStore("http://127.0.0.1:" + server.getAddress().getPort() + "/", TOKEN, 5);
    }

    @AfterEach
    void stop() {
        store.shutdown();
        server.stop(0);
    }

    @Test
    void archivesStoriesOnceAndReadsThemBack() {
        store.initialize().join();
        Story story = Story.create("The Gate", "Steve went in.", PLAYER, "minecraft");

        assertTrue(store.saveStory(story).join());
        assertFalse(store.saveStory(story).join());

        List<Story> recent = store.recentStories(5).join();
        assertEquals(1, recent.size());
        assertEquals(story.id(), recent.get(0).id());
        assertEquals(PLAYER, recent.get(0).account());
        assertEquals(Instant.parse(AT), recent.get(0).createdAt());
        assertEquals(1, store.accountStories(PLAYER, 5).join().size());
        assertTrue(store.accountStories(new Account("clan", PLAYER_UUID), 5).join().isEmpty());
        assertTrue(store.isRemote());
        assertTrue(requests.contains("GET /api/mcstory/stories?limit=5"), requests.toString());
        assertTrue(requests.contains("GET /api/mcstory/accounts/player/" + PLAYER_UUID + "/stories?limit=5"),
            requests.toString());
    }

    @Test
    void readsOneStoryAndUpdatesItInPlace() {
        Story original = Story.create("The Gate", "Steve went in.", PLAYER, "minecraft");
        assertTrue(store.saveStory(original).join());
        Story held = store.story(original.id()).join().orElseThrow();
        assertEquals(original.title(), held.title());

        Story edited = new Story(original.id(), "The Return", "Steve came back.", null, "mcstory", Instant.now());
        assertTrue(store.updateStory(edited).join());
        Story updated = store.story(original.id()).join().orElseThrow();
        assertEquals("The Return", updated.title());
        assertEquals(null, updated.account());
        assertEquals(Instant.parse(AT), updated.createdAt());
        assertTrue(requests.contains("PUT /api/mcstory/stories/" + original.id()), requests.toString());

        Story missing = Story.create("Ghost", "Never was.", null, "mcstory");
        assertFalse(store.updateStory(missing).join());
        assertTrue(store.story(missing.id()).join().isEmpty());
    }

    @Test
    void awardsOnceAndListsAchievements() {
        Achievement first = new Achievement(PLAYER, "gatebreaker", "Gatebreaker", "Came back.", "minecraft",
            Instant.now());

        AwardResult awarded = store.award(first).join();
        assertTrue(awarded.awarded());
        assertEquals(Instant.parse(AT), awarded.achievement().awardedAt());
        assertFalse(store.award(first).join().awarded());
        assertEquals(List.of(awarded.achievement()), store.achievements(PLAYER).join());
    }

    @Test
    void deletesAndRenamesOnTheServer() {
        Story missing = new Story(java.util.UUID.randomUUID(), "x", "y", PLAYER, "z", Instant.now());

        assertFalse(store.deleteStory(missing.id()).join());
        assertFalse(store.deleteAchievement("gatebreaker").join());
        assertFalse(store.retitleAchievement("gatebreaker", "Gate Breaker", null).join());

        assertEquals(List.of("DELETE /api/mcstory/stories/" + missing.id(),
            "DELETE /api/mcstory/achievements/gatebreaker", "PUT /api/mcstory/achievements/gatebreaker"), requests);
    }

    @Test
    void refusesAWrongTokenAndFallsBackOnReads() {
        CentralStoryStore wrong = new CentralStoryStore(
            "http://127.0.0.1:" + server.getAddress().getPort(), "nope", 5);
        try {
            CompletionException failed = assertThrows(CompletionException.class,
                () -> wrong.saveStory(Story.create("t", "c", null, "s")).join());
            assertInstanceOf(IllegalStateException.class, failed.getCause());
            assertTrue(wrong.recentStories(5).join().isEmpty());
            // An unreadable story is not a missing one.
            assertThrows(CompletionException.class, () -> wrong.story(UUID.randomUUID()).join());
        } finally {
            wrong.shutdown();
        }
    }

    @Test
    void shutdownWaitsForAWriteOnItsWay() {
        replyDelayMillis = 300;
        var saved = store.saveStory(Story.create("The Gate", "Steve went in.", PLAYER, "minecraft"));
        store.shutdown();
        assertTrue(saved.isDone());
        assertTrue(saved.join());
    }

    @Test
    void theFactoryBuildsItFromTheCentralServerBlock() {
        var built = StoryStores.create("central", Map.of("url", "http://127.0.0.1:1", "timeout_seconds", "x"));
        try {
            assertInstanceOf(CentralStoryStore.class, built);
        } finally {
            built.shutdown();
        }
        assertThrows(IllegalArgumentException.class, () -> StoryStores.create("central", Map.of()));
    }

    private void route(HttpExchange exchange) throws IOException {
        LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(replyDelayMillis));
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String query = exchange.getRequestURI().getRawQuery();
        requests.add(method + " " + path + (query == null ? "" : "?" + query));
        if (!("Bearer " + TOKEN).equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
            reply(exchange, 401, "{\"error\":{\"code\":\"invalid_server_token\"}}");
            return;
        }
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String[] parts = path.split("/");
        if (method.equals("POST") && path.equals("/api/mcstory/stories")) {
            JsonObject story = JsonParser.parseString(body).getAsJsonObject();
            String id = story.get("id").getAsString();
            if (stories.stream().anyMatch(s -> s.get("id").getAsString().equals(id))) {
                reply(exchange, 409, "{\"error\":{\"code\":\"story_exists\"}}");
                return;
            }
            story.addProperty("created_at", AT);
            stories.add(0, story);
            reply(exchange, 201, "{\"story\":" + story + "}");
        } else if (parts.length == 5 && parts[3].equals("stories")) {
            JsonObject held = stories.stream().filter(x -> x.get("id").getAsString().equals(parts[4]))
                .findFirst().orElse(null);
            if (held == null) {
                reply(exchange, 404, "{\"error\":{\"code\":\"story_not_found\"}}");
                return;
            }
            if (method.equals("PUT")) {
                JsonObject edit = JsonParser.parseString(body).getAsJsonObject();
                edit.keySet().forEach(key -> held.add(key, edit.get(key)));
            }
            reply(exchange, 200, "{\"story\":" + held + "}");
        } else if (method.equals("GET") && path.equals("/api/mcstory/stories")) {
            reply(exchange, 200, "{\"stories\":" + stories + "}");
        } else if (method.equals("GET") && path.endsWith("/stories")) {
            reply(exchange, 200, "{\"stories\":" + stories.stream()
                .filter(s -> !s.get("account_type").isJsonNull() && parts[4].equals(s.get("account_type").getAsString())
                    && parts[5].equals(s.get("account_uuid").getAsString())).toList() + "}");
        } else if (method.equals("PUT") && parts.length == 8) {
            String id = parts[4] + "/" + parts[5] + "/" + parts[7];
            JsonObject held = achievements.get(id);
            if (held != null) {
                reply(exchange, 200, "{\"awarded\":false,\"achievement\":" + held + "}");
                return;
            }
            JsonObject achievement = JsonParser.parseString(body).getAsJsonObject();
            achievement.addProperty("account_type", parts[4]);
            achievement.addProperty("account_uuid", parts[5]);
            achievement.addProperty("achievement_key", parts[7]);
            achievement.addProperty("awarded_at", AT);
            achievements.put(id, achievement);
            reply(exchange, 201, "{\"awarded\":true,\"achievement\":" + achievement + "}");
        } else if (method.equals("GET") && path.endsWith("/achievements")) {
            reply(exchange, 200, "{\"achievements\":" + achievements.values().stream()
                .filter(a -> parts[4].equals(a.get("account_type").getAsString())
                    && parts[5].equals(a.get("account_uuid").getAsString())).toList() + "}");
        } else {
            reply(exchange, 404, "{}");
        }
    }

    private static void reply(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
