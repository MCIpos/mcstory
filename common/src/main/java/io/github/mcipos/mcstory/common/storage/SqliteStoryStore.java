package io.github.mcipos.mcstory.common.storage;

import io.github.mcengine.mclibs.api.account.Account;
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
            SqliteSchema.ensureAccount(c, story.account());
            try (PreparedStatement insert = c.prepareStatement("INSERT OR IGNORE INTO mcstory_stories ("
                + StoryRows.STORY_COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                insert.setString(1, story.id().toString());
                insert.setString(2, story.title());
                insert.setString(3, story.content());
                StoryRows.bindAccount(insert, 4, story.account());
                insert.setString(6, story.source());
                insert.setLong(7, story.createdAt().toEpochMilli());
                return insert.executeUpdate() == 1;
            }
        });
    }

    @Override
    public CompletableFuture<Optional<Story>> story(UUID id) {
        return worker.run(c -> {
            try (PreparedStatement select = c.prepareStatement("SELECT " + StoryRows.STORY_COLUMNS
                + " FROM mcstory_stories WHERE id = ?")) {
                select.setString(1, id.toString());
                try (ResultSet rows = select.executeQuery()) {
                    return rows.next() ? Optional.of(StoryRows.story(rows)) : Optional.<Story>empty();
                }
            }
        });
    }

    @Override
    public CompletableFuture<Boolean> updateStory(Story story) {
        return worker.run(c -> {
            SqliteSchema.ensureAccount(c, story.account());
            try (PreparedStatement update = c.prepareStatement("UPDATE mcstory_stories SET title = ?, content = ?, "
                + "account_type = ?, account_uuid = ?, source = ? WHERE id = ?")) {
                update.setString(1, story.title());
                update.setString(2, story.content());
                StoryRows.bindAccount(update, 3, story.account());
                update.setString(5, story.source());
                update.setString(6, story.id().toString());
                return update.executeUpdate() == 1;
            }
        });
    }

    @Override
    public CompletableFuture<List<Story>> recentStories(int limit) {
        return readStories("SELECT " + StoryRows.STORY_COLUMNS + " FROM mcstory_stories "
            + "ORDER BY created_at DESC, id DESC LIMIT ?", null, limit);
    }

    @Override
    public CompletableFuture<List<Story>> accountStories(Account account, int limit) {
        return readStories("SELECT " + StoryRows.STORY_COLUMNS + " FROM mcstory_stories "
            + "WHERE account_type = ? AND account_uuid = ? ORDER BY created_at DESC, id DESC LIMIT ?", account, limit);
    }

    @Override
    public CompletableFuture<AwardResult> award(Achievement achievement) {
        return worker.run(c -> {
            SqliteSchema.ensureAccount(c, achievement.account());
            try (PreparedStatement define = c.prepareStatement("INSERT OR IGNORE INTO mcstory_achievement_types "
                + "(achievement_key, title, description) VALUES (?, ?, ?)")) {
                define.setString(1, achievement.key());
                define.setString(2, achievement.title());
                define.setString(3, achievement.description());
                define.executeUpdate();
            }
            boolean awarded;
            try (PreparedStatement insert = c.prepareStatement("INSERT OR IGNORE INTO mcstory_achievements "
                + "(account_type, account_uuid, achievement_key, source, awarded_at) VALUES (?, ?, ?, ?, ?)")) {
                StoryRows.bindAccount(insert, 1, achievement.account());
                insert.setString(3, achievement.key());
                insert.setString(4, achievement.source());
                insert.setLong(5, achievement.awardedAt().toEpochMilli());
                awarded = insert.executeUpdate() == 1;
            }
            return new AwardResult(awarded, held(c, achievement.account(), achievement.key()).orElse(achievement));
        });
    }

    @Override
    public CompletableFuture<List<Achievement>> achievements(Account account) {
        return worker.run(c -> {
            try (PreparedStatement select = c.prepareStatement("SELECT " + StoryRows.ACHIEVEMENT_COLUMNS
                + " FROM " + StoryRows.ACHIEVEMENTS_FROM + " WHERE account_type = ? AND account_uuid = ? "
                + "ORDER BY awarded_at, achievement_key")) {
                StoryRows.bindAccount(select, 1, account);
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
    public CompletableFuture<Boolean> deleteStory(UUID id) {
        return worker.run(c -> delete(c, "DELETE FROM mcstory_stories WHERE id = ?", id.toString()) == 1);
    }

    @Override
    public CompletableFuture<Boolean> deleteAchievement(String key) {
        return worker.run(c -> {
            int awards = delete(c, "DELETE FROM mcstory_achievements WHERE achievement_key = ?", key);
            return delete(c, "DELETE FROM mcstory_achievement_types WHERE achievement_key = ?", key) + awards > 0;
        });
    }

    @Override
    public CompletableFuture<Boolean> retitleAchievement(String key, String title, String description) {
        return worker.run(c -> {
            try (PreparedStatement update = c.prepareStatement("UPDATE mcstory_achievement_types "
                + "SET title = ?, description = COALESCE(?, description) WHERE achievement_key = ?")) {
                update.setString(1, title);
                update.setString(2, description);
                update.setString(3, key);
                return update.executeUpdate() == 1;
            }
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
     * @param c       The connection.
     * @param account The account.
     * @param key     The key.
     * @return The achievement, if held.
     * @throws SQLException When the query fails.
     */
    private static int delete(Connection c, String sql, String id) throws SQLException {
        try (PreparedStatement delete = c.prepareStatement(sql)) {
            delete.setString(1, id);
            return delete.executeUpdate();
        }
    }

    private static Optional<Achievement> held(Connection c, Account account, String key) throws SQLException {
        try (PreparedStatement select = c.prepareStatement("SELECT " + StoryRows.ACHIEVEMENT_COLUMNS
            + " FROM " + StoryRows.ACHIEVEMENTS_FROM + " WHERE account_type = ? AND account_uuid = ? AND achievement_key = ?")) {
            StoryRows.bindAccount(select, 1, account);
            select.setString(3, key);
            try (ResultSet rows = select.executeQuery()) {
                return rows.next() ? Optional.of(StoryRows.achievement(rows)) : Optional.empty();
            }
        }
    }

    /**
     * Runs a story query with an optional account and a limit.
     *
     * @param sql     The query; its parameters are the account type and UUID (when
     *                given) then the limit.
     * @param account The account, or null.
     * @param limit   The limit.
     * @return A future holding the stories, or an empty list on failure.
     */
    private CompletableFuture<List<Story>> readStories(String sql, Account account, int limit) {
        return worker.run(c -> {
            try (PreparedStatement select = c.prepareStatement(sql)) {
                int index = 1;
                if (account != null) {
                    StoryRows.bindAccount(select, index, account);
                    index += 2;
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
