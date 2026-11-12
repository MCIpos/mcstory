package io.github.mcipos.mcstory.common.storage;

import io.github.mcipos.mcstory.api.model.Account;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.api.model.Story;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteStoryStoreTest {

    private static final UUID PLAYER_UUID = UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final Account PLAYER = Account.player(PLAYER_UUID);
    private static final Account CLAN = new Account("clan", PLAYER_UUID);

    @TempDir
    Path dir;

    private SqliteStoryStore store;

    @BeforeEach
    void open() {
        store = new SqliteStoryStore(dir.resolve("mcstory.db").toString());
        store.initialize().join();
    }

    @AfterEach
    void close() {
        store.shutdown();
    }

    @Test
    void storesAStoryOnceAndReadsNewestFirst() {
        Story first = new Story(UUID.randomUUID(), "Dawn", "The sun rose.", null, "minecraft", Instant.ofEpochMilli(1_000));
        Story second = new Story(UUID.randomUUID(), "Gate", "Steve went in.", PLAYER, "minecraft", Instant.ofEpochMilli(2_000));

        assertTrue(store.saveStory(first).join());
        assertTrue(store.saveStory(second).join());
        assertFalse(store.saveStory(first).join());

        assertEquals(List.of(second, first), store.recentStories(10).join());
        assertEquals(List.of(second), store.recentStories(1).join());
        assertEquals(List.of(second), store.accountStories(PLAYER, 10).join());
        assertTrue(store.accountStories(Account.player(UUID.randomUUID()), 10).join().isEmpty());
        // The same UUID under another type is another account.
        assertTrue(store.accountStories(CLAN, 10).join().isEmpty());
    }

    @Test
    void readsOneStoryAndUpdatesItInPlace() {
        Story original = new Story(UUID.randomUUID(), "Gate", "Steve went in.", PLAYER, "minecraft",
            Instant.ofEpochMilli(2_000));
        assertTrue(store.saveStory(original).join());
        assertEquals(Optional.of(original), store.story(original.id()).join());

        Story edited = new Story(original.id(), "The Return", "Steve came back.", CLAN, "mcstory", Instant.now());
        assertTrue(store.updateStory(edited).join());
        Story held = store.story(original.id()).join().orElseThrow();
        assertEquals("The Return", held.title());
        assertEquals(CLAN, held.account());
        assertEquals(original.createdAt(), held.createdAt());

        Story world = new Story(original.id(), "The Return", "Steve came back.", null, "mcstory", Instant.now());
        assertTrue(store.updateStory(world).join());
        assertNull(store.story(original.id()).join().orElseThrow().account());

        Story missing = Story.create("Ghost", "Never was.", null, "mcstory");
        assertFalse(store.updateStory(missing).join());
        assertTrue(store.story(missing.id()).join().isEmpty());
        assertEquals(1, store.recentStories(10).join().size());
    }

    @Test
    void awardsAnAchievementOnce() {
        Achievement first = new Achievement(PLAYER, "gatebreaker", "Gatebreaker", "Came back.", "minecraft",
            Instant.ofEpochMilli(1_000));
        Achievement repeat = new Achievement(PLAYER, "gatebreaker", "Renamed", "Again.", "minecraft",
            Instant.ofEpochMilli(9_000));

        assertEquals(new AwardResult(true, first), store.award(first).join());
        assertEquals(new AwardResult(false, first), store.award(repeat).join());
        assertEquals(List.of(first), store.achievements(PLAYER).join());
        assertFalse(store.isRemote());

        Achievement clan = new Achievement(CLAN, "gatebreaker", "Gatebreaker", "Held the gate.", "clans",
            Instant.ofEpochMilli(3_000));
        assertTrue(store.award(clan).join().awarded());
        assertEquals(List.of(clan), store.achievements(CLAN).join());
    }

    @Test
    void movesA010FileToAccountKeys() throws Exception {
        store.shutdown();
        Path file = dir.resolve("old.db");
        try (java.sql.Connection c = java.sql.DriverManager.getConnection("jdbc:sqlite:" + file);
             java.sql.Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE mcstory_stories (id TEXT PRIMARY KEY, title TEXT NOT NULL, "
                + "content TEXT NOT NULL, player_uuid TEXT, source TEXT NOT NULL, created_at INTEGER NOT NULL)");
            s.executeUpdate("CREATE INDEX ix_mcstory_stories_player ON mcstory_stories (player_uuid, created_at)");
            s.executeUpdate("CREATE TABLE mcstory_achievements (player_uuid TEXT NOT NULL, achievement_key TEXT NOT NULL, "
                + "title TEXT NOT NULL, description TEXT NOT NULL, source TEXT NOT NULL, awarded_at INTEGER NOT NULL, "
                + "PRIMARY KEY (player_uuid, achievement_key))");
            s.executeUpdate("INSERT INTO mcstory_stories VALUES ('" + UUID.randomUUID() + "', 'Gate', 'In.', '"
                + PLAYER_UUID + "', 'minecraft', 2000)");
            s.executeUpdate("INSERT INTO mcstory_stories VALUES ('" + UUID.randomUUID() + "', 'Dawn', 'Sun.', NULL, "
                + "'minecraft', 1000)");
            s.executeUpdate("INSERT INTO mcstory_achievements VALUES ('" + PLAYER_UUID + "', 'gatebreaker', 'G', 'g', "
                + "'minecraft', 1000)");
        }

        store = new SqliteStoryStore(file.toString());
        store.initialize().join();

        List<Story> recent = store.recentStories(10).join();
        assertEquals(PLAYER, recent.get(0).account());
        assertEquals(null, recent.get(1).account());
        assertEquals(1, store.accountStories(PLAYER, 10).join().size());
        assertEquals(List.of("gatebreaker"), store.achievements(PLAYER).join().stream().map(Achievement::key).toList());

        // A second start finds the new layout and changes nothing.
        store.shutdown();
        store = new SqliteStoryStore(file.toString());
        store.initialize().join();
        assertEquals(2, store.recentStories(10).join().size());
    }

    @Test
    void factoryBuildsSqliteAndRefusesUnknownTypes() {
        IllegalArgumentException unknown = org.junit.jupiter.api.Assertions.assertThrows(
            IllegalArgumentException.class, () -> StoryStores.create("oracle", java.util.Map.of()));
        assertTrue(unknown.getMessage().contains("oracle"));
        org.junit.jupiter.api.Assertions.assertThrows(
            IllegalArgumentException.class, () -> StoryStores.create("sqlite", java.util.Map.of()));
        assertEquals("sqlite", StoryStores.normalize("  "));
        assertEquals("central", StoryStores.normalize(" Central "));
    }
}
