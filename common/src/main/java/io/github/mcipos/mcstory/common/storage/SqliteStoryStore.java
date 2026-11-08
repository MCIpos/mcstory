package io.github.mcipos.mcstory.common.storage;

import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.api.storage.IStoryStore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The archive in a local SQLite file, the default backend.
 *
 * <p>This class holds only the queries, each a prepared statement. The thread
 * and connection are {@link SqliteWorker}'s, the tables {@link SqliteSchema}'s,
 * and the row mapping {@link StoryRows}'.</p>
 */
public final class SqliteStoryStore implements IStoryStore {

    /**
     * Logger for failed reads.
     */
    private static final Logger LOGGER = Logger.getLogger(SqliteStoryStore.class.getName());

    /**
     * The thread and connection every query runs on.
     */
    private final SqliteWorker worker;

    /**
     * Creates the store.
     *
     * @param file The absolute path of the database file.
     */
    public SqliteStoryStore(String file) {
        this.worker = new SqliteWorker(file);
    }

    @Override
    public CompletableFuture<Void> initialize() {
        return worker.run(c -> {
            SqliteSchema.create(c);
            return null;
        });
    }

    @Override
    public CompletableFuture<Boolean> saveStory(Story story) {
        return worker.run(c -> {
            try (PreparedStatement insert = c.prepareStatement("INSERT OR IGNORE INTO mcstory_stories ("
                + StoryRows.STORY_COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?)")) {
                insert.setString(1, story.id().toString());
                insert.setString(2, story.title());
                insert.setString(3, story.content());
                insert.setString(4, story.playerUuid() == null ? null : story.playerUuid().toString());
                insert.setString(5, story.source());
                insert.setLong(6, story.createdAt().toEpochMilli());
                return insert.executeUpdate() == 1;
            }
        });
    }

    @Override
    public CompletableFuture<List<Story>> recentStories(int limit) {
        return readStories("SELECT " + StoryRows.STORY_COLUMNS + " FROM mcstory_stories "
            + "ORDER BY created_at DESC, id DESC LIMIT ?", null, limit);
    }

    @Override
    public CompletableFuture<List<Story>> playerStories(UUID playerUuid, int limit) {
        return readStories("SELECT " + StoryRows.STORY_COLUMNS + " FROM mcstory_stories WHERE player_uuid = ? "
            + "ORDER BY created_at DESC, id DESC LIMIT ?", playerUuid, limit);
    }

    @Override
    public CompletableFuture<AwardResult> award(Achievement achievement) {
        return worker.run(c -> {
            try (PreparedStatement insert = c.prepareStatement("INSERT OR IGNORE INTO mcstory_achievements ("
                + StoryRows.ACHIEVEMENT_COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?)")) {
                insert.setString(1, achievement.playerUuid().toString());
                insert.setString(2, achievement.key());
                insert.setString(3, achievement.title());
                insert.setString(4, achievement.description());
                insert.setString(5, achievement.source());
                insert.setLong(6, achievement.awardedAt().toEpochMilli());
                if (insert.executeUpdate() == 1) {
                    return new AwardResult(true, achievement);
                }
            }
            return new AwardResult(false, held(c, achievement.playerUuid(), achievement.key()).orElse(achievement));
        });
    }

    @Override
    public CompletableFuture<List<Achievement>> achievements(UUID playerUuid) {
        return worker.run(c -> {
            try (PreparedStatement select = c.prepareStatement("SELECT " + StoryRows.ACHIEVEMENT_COLUMNS
                + " FROM mcstory_achievements WHERE player_uuid = ? ORDER BY awarded_at, achievement_key")) {
                select.setString(1, playerUuid.toString());
                List<Achievement> out = new ArrayList<>();
                try (ResultSet rows = select.executeQuery()) {
                    while (rows.next()) {
                        out.add(StoryRows.achievement(rows));
                    }
                }
                return out;
            }
        }).exceptionally(ex -> {
            LOGGER.log(Level.WARNING, "Could not read achievements", ex);
            return List.of();
        });
    }

    @Override
    public boolean isRemote() {
        return false;
    }

    @Override
    public void shutdown() {
        worker.close();
    }

    /**
     * Reads one held achievement.
     *
     * @param c          The connection.
     * @param playerUuid The player.
     * @param key        The key.
     * @return The achievement, if held.
     * @throws SQLException When the query fails.
     */
    private static Optional<Achievement> held(Connection c, UUID playerUuid, String key) throws SQLException {
        try (PreparedStatement select = c.prepareStatement("SELECT " + StoryRows.ACHIEVEMENT_COLUMNS
            + " FROM mcstory_achievements WHERE player_uuid = ? AND achievement_key = ?")) {
            select.setString(1, playerUuid.toString());
            select.setString(2, key);
            try (ResultSet rows = select.executeQuery()) {
                return rows.next() ? Optional.of(StoryRows.achievement(rows)) : Optional.empty();
            }
        }
    }

    /**
     * Runs a story query with an optional player and a limit.
     *
     * @param sql        The query; its parameters are the player (when given) then the limit.
     * @param playerUuid The player, or null.
     * @param limit      The limit.
     * @return A future holding the stories, or an empty list on failure.
     */
    private CompletableFuture<List<Story>> readStories(String sql, UUID playerUuid, int limit) {
        return worker.run(c -> {
            try (PreparedStatement select = c.prepareStatement(sql)) {
                int index = 1;
                if (playerUuid != null) {
                    select.setString(index++, playerUuid.toString());
                }
                select.setInt(index, Math.max(1, limit));
                List<Story> out = new ArrayList<>();
                try (ResultSet rows = select.executeQuery()) {
                    while (rows.next()) {
                        out.add(StoryRows.story(rows));
                    }
                }
                return out;
            }
        }).exceptionally(ex -> {
            LOGGER.log(Level.WARNING, "Could not read stories", ex);
            return List.of();
        });
    }
}
