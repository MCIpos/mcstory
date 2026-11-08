package io.github.mcipos.mcstory.common.storage;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * The SQLite tables and indexes. The names match the central server's,
 * {@code mcstory_stories} and {@code mcstory_achievements}.
 */
final class SqliteSchema {

    private SqliteSchema() {
    }

    /**
     * Creates every table and index that does not exist yet.
     *
     * @param c The connection.
     * @throws SQLException When a statement fails.
     */
    static void create(Connection c) throws SQLException {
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
    }
}
