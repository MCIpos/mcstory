package io.github.mcipos.mcstory.common.storage;

import io.github.mcengine.mclibs.api.account.Account;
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
        // The key was defined by the first award, so its title and description stand.
        assertEquals(List.of(new Achievement(CLAN, "gatebreaker", "Gatebreaker", "Came back.", "clans",
            Instant.ofEpochMilli(3_000))), store.achievements(CLAN).join());
    }

    @Test
    void registersEveryAccountOnceInTheSharedTable() throws Exception {
        store.saveStory(new Story(UUID.randomUUID(), "Gate", "In.", PLAYER, "minecraft", Instant.ofEpochMilli(1_000)))
            .join();
        store.saveStory(new Story(UUID.randomUUID(), "Dawn", "Sun.", null, "minecraft", Instant.ofEpochMilli(2_000)))
            .join();
        store.award(new Achievement(PLAYER, "gatebreaker", "G", "g", "minecraft", Instant.ofEpochMilli(3_000))).join();
        store.award(new Achievement(CLAN, "gatebreaker", "G", "g", "clans", Instant.ofEpochMilli(3_000))).join();
        store.shutdown();

        try (java.sql.Connection c = java.sql.DriverManager.getConnection("jdbc:sqlite:" + dir.resolve("mcstory.db"));
             java.sql.Statement s = c.createStatement();
             java.sql.ResultSet rows = s.executeQuery("SELECT account_type, COUNT(*) FROM accounts "
                 + "GROUP BY account_type ORDER BY account_type")) {
            assertTrue(rows.next());
            assertEquals("clan", rows.getString(1));
            assertEquals(1, rows.getInt(2));
            assertTrue(rows.next());
            assertEquals("player", rows.getString(1));
            assertEquals(1, rows.getInt(2));
            assertFalse(rows.next());
        }
        store = new SqliteStoryStore(dir.resolve("mcstory.db").toString());
    }

    @Test
    void storiesCannotReferenceAnUnregisteredAccount() throws Exception {
        String insert = "INSERT INTO mcstory_stories (id, title, content, account_type, account_uuid, source, "
            + "created_at) VALUES ('" + UUID.randomUUID() + "', 'T', 'C', 'player', '" + UUID.randomUUID()
            + "', 'minecraft', 1)";
        try (java.sql.Connection c = java.sql.DriverManager.getConnection("jdbc:sqlite:" + dir.resolve("mcstory.db"));
             java.sql.Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
            org.junit.jupiter.api.Assertions.assertThrows(java.sql.SQLException.class, () -> s.executeUpdate(insert));
        }
    }

    @Test
    void shutdownFinishesTheSchemaAndQueuedWritesFirst() {
        String file = dir.resolve("closing.db").toString();
        SqliteStoryStore closing = new SqliteStoryStore(file);
        Story story = new Story(UUID.randomUUID(), "Gate", "In.", PLAYER, "minecraft", Instant.ofEpochMilli(1_000));
        var created = closing.initialize();
        var saved = closing.saveStory(story);
        closing.shutdown();
        assertTrue(created.isDone() && saved.isDone());
        assertTrue(saved.join());

        SqliteStoryStore reopened = new SqliteStoryStore(file);
        assertEquals(Optional.of(story), reopened.story(story.id()).join());
        reopened.shutdown();
    }

    @Test
    void aStoryThatCannotBeReadIsAFailureNotAMissingStory() {
        // Never initialized, so the table the query names does not exist.
        SqliteStoryStore broken = new SqliteStoryStore(dir.resolve("broken.db").toString());
        try {
            org.junit.jupiter.api.Assertions.assertThrows(java.util.concurrent.CompletionException.class,
                () -> broken.story(UUID.randomUUID()).join());
        } finally {
            broken.shutdown();
        }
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

    @Test
    void renamesAndDeletesAnAchievementForEveryHolderAndDeletesAStory() {
        store.award(new Achievement(PLAYER, "gatebreaker", "G", "g", "minecraft", Instant.ofEpochMilli(3_000))).join();
        store.award(new Achievement(CLAN, "gatebreaker", "Other", "o", "clans", Instant.ofEpochMilli(3_000))).join();

        assertTrue(store.retitleAchievement("gatebreaker", "Gate Breaker", null).join());
        for (var account : List.of(PLAYER, CLAN)) {
            var held = store.achievements(account).join().get(0);
            assertEquals("Gate Breaker", held.title());
            assertEquals("g", held.description());
        }
        assertTrue(store.deleteAchievement("gatebreaker").join());
        assertEquals(List.of(), store.achievements(CLAN).join());
        assertFalse(store.deleteAchievement("gatebreaker").join());
        assertFalse(store.retitleAchievement("gatebreaker", "x", "y").join());
        assertFalse(store.deleteStory(java.util.UUID.randomUUID()).join());
    }
}
