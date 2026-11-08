package io.github.mcipos.mcstory.common.storage;

import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.api.storage.IStoryStore;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The archive in a local SQLite file, the default backend.
 *
 * <p>One connection, used by one worker thread, so SQLite never sees two
 * writers and no call blocks the caller. Every query is a prepared statement.
 * The table names match the central server's, {@code mcstory_stories} and
 * {@code mcstory_achievements}.</p>
 */
public final class SqliteStoryStore implements IStoryStore {

    /**
     * Logger for failed reads.
     */
    private static final Logger LOGGER = Logger.getLogger(SqliteStoryStore.class.getName());

    /**
     * The columns every story query reads, in order.
     */
    private static final String STORY_COLUMNS = "id, title, content, player_uuid, source, created_at";

    /**
     * The columns every achievement query reads, in order.
     */
    private static final String ACHIEVEMENT_COLUMNS =
        "player_uuid, achievement_key, title, description, source, awarded_at";

    /**
     * The JDBC URL of the database file.
     */
    private final String url;

    /**
     * The worker every query runs on.
     */
    private final ExecutorService worker = DaemonExecutors.single("MCStory-SQLite");

    /**
     * The open connection; touched only on {@link #worker}.
     */
    private Connection connection;

    /**
     * Creates the store.
     *
     * @param file The absolute path of the database file.
     */
    public SqliteStoryStore(String file) {
        this.url = "jdbc:sqlite:" + file;
    }

    @Override
    public CompletableFuture<Void> initialize() {
        return run(c -> {
            try (Statement statement = c.createStatement()) {
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS mcstory_stories ("
                    + "id TEXT PRIMARY KEY, title TEXT NOT NULL, content TEXT NOT NULL, player_uuid TEXT, "
                    + "source TEXT NOT NULL, created_at INTEGER NOT NULL)");
                statement.executeUpdate("CREATE INDEX IF NOT EXISTS ix_mcstory_stories_created "
                    + "ON mcstory_stories (created_at)");
                statement.executeUpdate("CREATE INDEX IF NOT EXISTS ix_mcstory_stories_player "
                    + "ON mcstory_stories (player_uuid, created_at)");
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS mcstory_achievements ("
                    + "player_uuid TEXT NOT NULL, achievement_key TEXT NOT NULL, title TEXT NOT NULL, "
                    + "description TEXT NOT NULL, source TEXT NOT NULL, awarded_at INTEGER NOT NULL, "
                    + "PRIMARY KEY (player_uuid, achievement_key))");
            }
            return null;
        });
    }

    @Override
    public CompletableFuture<Boolean> saveStory(Story story) {
        return run(c -> {
            try (PreparedStatement insert = c.prepareStatement("INSERT OR IGNORE INTO mcstory_stories ("
                + STORY_COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?)")) {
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
        return readStories("SELECT " + STORY_COLUMNS + " FROM mcstory_stories "
            + "ORDER BY created_at DESC, id DESC LIMIT ?", null, limit);
    }

    @Override
    public CompletableFuture<List<Story>> playerStories(UUID playerUuid, int limit) {
        return readStories("SELECT " + STORY_COLUMNS + " FROM mcstory_stories WHERE player_uuid = ? "
            + "ORDER BY created_at DESC, id DESC LIMIT ?", playerUuid, limit);
    }

    @Override
    public CompletableFuture<AwardResult> award(Achievement achievement) {
        return run(c -> {
            try (PreparedStatement insert = c.prepareStatement("INSERT OR IGNORE INTO mcstory_achievements ("
                + ACHIEVEMENT_COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?)")) {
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
        return run(c -> {
            try (PreparedStatement select = c.prepareStatement("SELECT " + ACHIEVEMENT_COLUMNS
                + " FROM mcstory_achievements WHERE player_uuid = ? ORDER BY awarded_at, achievement_key")) {
                select.setString(1, playerUuid.toString());
                List<Achievement> out = new ArrayList<>();
                try (ResultSet rows = select.executeQuery()) {
                    while (rows.next()) {
                        out.add(achievement(rows));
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
        if (worker.isShutdown()) {
            return;
        }
        worker.execute(() -> {
            try {
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.FINE, "Closing the SQLite connection failed", e);
            }
            connection = null;
        });
        DaemonExecutors.stop(worker);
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
        try (PreparedStatement select = c.prepareStatement("SELECT " + ACHIEVEMENT_COLUMNS
            + " FROM mcstory_achievements WHERE player_uuid = ? AND achievement_key = ?")) {
            select.setString(1, playerUuid.toString());
            select.setString(2, key);
            try (ResultSet rows = select.executeQuery()) {
                return rows.next() ? Optional.of(achievement(rows)) : Optional.empty();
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
        return run(c -> {
            try (PreparedStatement select = c.prepareStatement(sql)) {
                int index = 1;
                if (playerUuid != null) {
                    select.setString(index++, playerUuid.toString());
                }
                select.setInt(index, Math.max(1, limit));
                List<Story> out = new ArrayList<>();
                try (ResultSet rows = select.executeQuery()) {
                    while (rows.next()) {
                        out.add(story(rows));
                    }
                }
                return out;
            }
        }).exceptionally(ex -> {
            LOGGER.log(Level.WARNING, "Could not read stories", ex);
            return List.of();
        });
    }

    /**
     * Maps the current row to a story.
     *
     * @param rows The result set, on a row of {@link #STORY_COLUMNS}.
     * @return The story.
     * @throws SQLException When a column cannot be read.
     */
    private static Story story(ResultSet rows) throws SQLException {
        String player = rows.getString(4);
        return new Story(UUID.fromString(rows.getString(1)), rows.getString(2), rows.getString(3),
            player == null ? null : UUID.fromString(player), rows.getString(5),
            Instant.ofEpochMilli(rows.getLong(6)));
    }

    /**
     * Maps the current row to an achievement.
     *
     * @param rows The result set, on a row of {@link #ACHIEVEMENT_COLUMNS}.
     * @return The achievement.
     * @throws SQLException When a column cannot be read.
     */
    private static Achievement achievement(ResultSet rows) throws SQLException {
        return new Achievement(UUID.fromString(rows.getString(1)), rows.getString(2), rows.getString(3),
            rows.getString(4), rows.getString(5), Instant.ofEpochMilli(rows.getLong(6)));
    }

    /**
     * Runs work on the worker with the connection, opening it on first use.
     *
     * @param work The work.
     * @param <T>  The result type.
     * @return A future holding the result, failed when the work threw.
     */
    private <T> CompletableFuture<T> run(SqlWork<T> work) {
        try {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    if (connection == null || connection.isClosed()) {
                        connection = DriverManager.getConnection(url);
                    }
                    return work.apply(connection);
                } catch (SQLException e) {
                    throw new CompletionException(e);
                }
            }, worker);
        } catch (java.util.concurrent.RejectedExecutionException e) {
            return CompletableFuture.failedFuture(new IllegalStateException("The SQLite store is shut down", e));
        }
    }

    /**
     * Work that needs the connection.
     *
     * @param <T> The result type.
     */
    @FunctionalInterface
    private interface SqlWork<T> {

        /**
         * Runs the work.
         *
         * @param connection The open connection.
         * @return The result.
         * @throws SQLException When a query fails.
         */
        T apply(Connection connection) throws SQLException;
    }
}
