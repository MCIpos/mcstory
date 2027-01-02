package io.github.mcipos.mcstory.common.central;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.common.central.CentralHttpClient;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.api.storage.IStoryStore;

import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Central server implementation of {@link IStoryStore}.
 *
 * <p>Instead of opening a database, every operation is a JSON call to
 * {@code /api/mcstory} on the MCEngine central server, which keeps one archive
 * for the whole network. One pooled {@link CentralHttpClient} serves every
 * call, and every call stays asynchronous on the client's executor, so the
 * game thread is never blocked.</p>
 *
 * <p>Failure semantics match the local store: list reads resolve to an
 * empty list, after logging; {@link #initialize()}, {@link #story}, {@link #saveStory},
 * {@link #updateStory} and {@link #award} complete exceptionally so the caller can react. A story
 * whose id the server already holds answers false rather than failing, and so
 * does an update of a story it does not hold ({@code 404}).</p>
 */
public final class CentralStoryStore implements IStoryStore {

    /**
     * Logger for failed reads.
     */
    private static final Logger LOGGER = Logger.getLogger(CentralStoryStore.class.getName());

    /**
     * The longest {@link #shutdown()} waits for writes still on their way.
     */
    private static final int CLOSE_TIMEOUT_SECONDS = 5;

    /**
     * The path prefix every MCStory endpoint shares.
     */
    static final String PREFIX = "/api/mcstory";

    /**
     * The path prefix of every account-scoped endpoint, including its trailing slash.
     */
    private static final String ACCOUNTS = PREFIX + "/accounts/";

    /**
     * The transport.
     */
    private final CentralHttpClient http;

    /**
     * The writes the server has not answered yet.
     */
    private final Set<CompletableFuture<?>> pending = ConcurrentHashMap.newKeySet();

    /**
     * Creates a client for the given central server.
     *
     * @param baseUrl        The base URL of the central server, e.g. {@code https://server.com}.
     * @param token          An issued key of the server, or its master key.
     * @param timeoutSeconds The connect and request timeout in seconds.
     */
    public CentralStoryStore(String baseUrl, String token, int timeoutSeconds) {
        this.http = new CentralHttpClient(baseUrl, token, Duration.ofSeconds(timeoutSeconds));
    }

    @Override
    public CompletableFuture<Void> initialize() {
        return http.checkHealth();
    }

    @Override
    public CompletableFuture<Boolean> saveStory(Story story) {
        return write("POST", PREFIX + "/stories", CentralJson.storyBody(story), response -> {
            if (response.statusCode() == 201) {
                return true;
            }
            if (response.statusCode() == 409) {
                return false;
            }
            throw new IllegalStateException("Failed to archive the story on the central server: status "
                + response.statusCode());
        });
    }

    @Override
    public CompletableFuture<Optional<Story>> story(UUID id) {
        return http.read(PREFIX + "/stories/" + id, Optional.empty(),
            json -> Optional.of(CentralJson.story(json.getAsJsonObject().getAsJsonObject("story"))));
    }

    @Override
    public CompletableFuture<Boolean> updateStory(Story story) {
        return write("PUT", PREFIX + "/stories/" + story.id(), CentralJson.storyEditBody(story), response -> {
            if (response.statusCode() == 200) {
                return true;
            }
            if (response.statusCode() == 404) {
                return false;
            }
            throw new IllegalStateException("Failed to update the story on the central server: status "
                + response.statusCode());
        });
    }

    @Override
    public CompletableFuture<List<Story>> recentStories(int limit) {
        return read(PREFIX + "/stories?limit=" + Math.max(1, limit), List.of(), CentralJson::stories);
    }

    @Override
    public CompletableFuture<List<Story>> accountStories(Account account, int limit) {
        return read(path(account) + "/stories?limit=" + Math.max(1, limit), List.of(),
            CentralJson::stories);
    }

    @Override
    public CompletableFuture<AwardResult> award(Achievement achievement) {
        String path = path(achievement.account()) + "/achievements/" + achievement.key();
        return write("PUT", path, CentralJson.achievementBody(achievement), response -> {
            int status = response.statusCode();
            if (status != 200 && status != 201) {
                throw new IllegalStateException("Failed to award the achievement on the central server: status "
                    + status);
            }
            JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
            return new AwardResult(body.get("awarded").getAsBoolean(),
                CentralJson.achievement(body.getAsJsonObject("achievement")));
        });
    }

    @Override
    public CompletableFuture<List<Achievement>> achievements(Account account) {
        return read(path(account) + "/achievements", List.of(), CentralJson::achievements);
    }

    /**
     * Reads a resource, answering with a neutral value when the server has none
     * or cannot be read.
     *
     * @param path     The API path.
     * @param fallback The neutral value.
     * @param parser   Turns the reply into the value.
     * @param <T>      The value type.
     * @return A future holding the value.
     */
    private <T> CompletableFuture<T> read(String path, T fallback, Function<JsonElement, T> parser) {
        return http.read(path, fallback, parser).exceptionally(ex -> {
            LOGGER.log(Level.WARNING, "Could not read " + path, ex);
            return fallback;
        });
    }

    /**
     * Sends a change, which {@link #shutdown()} waits for.
     *
     * @param method The HTTP method.
     * @param path   The API path.
     * @param body   The JSON body.
     * @param reply  Turns the response into the result, or throws.
     * @param <T>    The result type.
     * @return A future holding the result.
     */
    private <T> CompletableFuture<T> write(String method, String path, JsonObject body,
                                           Function<HttpResponse<String>, T> reply) {
        CompletableFuture<T> write = http.send(method, path, body).thenApply(reply);
        pending.add(write);
        write.whenComplete((result, ex) -> pending.remove(write));
        return write;
    }

    /**
     * Builds an account's path. The type and UUID are both checked on
     * construction to be URL-safe, so neither needs escaping.
     *
     * @param account The account.
     * @return {@code /api/mcstory/accounts/{type}/{uuid}}.
     */
    private static String path(Account account) {
        return ACCOUNTS + account.type() + "/" + account.uuid();
    }

    @Override
    public CompletableFuture<Boolean> deleteStory(UUID id) {
        return change("DELETE", PREFIX + "/stories/" + id, null);
    }

    @Override
    public CompletableFuture<Boolean> deleteAchievement(String key) {
        return change("DELETE", achievementPath(key), null);
    }

    @Override
    public CompletableFuture<Boolean> retitleAchievement(String key, String title, String description) {
        JsonObject body = new JsonObject();
        body.addProperty("title", title);
        if (description != null) {
            body.addProperty("description", description);
        }
        return change("PUT", achievementPath(key), body);
    }

    /**
     * Changes a resource the server may not have.
     *
     * @param method The HTTP method.
     * @param path   The API path.
     * @param body   The JSON body, or null.
     * @return True once changed, false when the server answers 404.
     */
    private CompletableFuture<Boolean> change(String method, String path, JsonObject body) {
        return write(method, path, body, response -> {
            int status = response.statusCode();
            if (status == 404) {
                return false;
            }
            if (status >= 200 && status < 300) {
                return true;
            }
            throw new IllegalStateException(method + " " + path + " on the central server failed: status " + status);
        });
    }

    /**
     * A key that is not an achievement key never reaches a path.
     */
    private static String achievementPath(String key) {
        if (!Achievement.isValidKey(key)) {
            throw new IllegalArgumentException("Not an achievement key.");
        }
        return PREFIX + "/achievements/" + key;
    }

    @Override
    public boolean isRemote() {
        return true;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Closing the client drops every request, so writes on their way get a
     * few seconds to be answered first.</p>
     */
    @Override
    public void shutdown() {
        CompletableFuture.allOf(pending.toArray(CompletableFuture[]::new))
            .completeOnTimeout(null, CLOSE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .exceptionally(ex -> null)
            .join();
        http.close();
    }
}
