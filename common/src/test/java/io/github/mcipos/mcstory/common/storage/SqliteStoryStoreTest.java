package io.github.mcipos.mcstory.common.storage;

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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteStoryStoreTest {

    private static final UUID PLAYER = UUID.fromString("11111111-2222-3333-4444-555555555555");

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
        assertEquals(List.of(second), store.playerStories(PLAYER, 10).join());
        assertTrue(store.playerStories(UUID.randomUUID(), 10).join().isEmpty());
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
