package io.github.mcipos.mcstory.common.storage;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * The SQLite tables and indexes. The names match the central server's,
 * {@code mcstory_stories} and {@code mcstory_achievements}, and so do the
 * columns: every story and achievement belongs to an account, an
 * {@code account_type} plus an {@code account_uuid}.
 *
 * <p>A file written by MCStory 0.1.0 keyed both tables by {@code player_uuid}.
 * {@link #create(Connection)} moves such a file to the account layout in one
 * transaction, keeping every row as a {@code player} account.</p>
 */
final class SqliteSchema {

    private SqliteSchema() {
    }

    /**
     * Moves a 0.1.0 file to the account layout, then creates every table and
     * index that does not exist yet.
     *
     * @param c The connection.
     * @throws SQLException When a statement fails.
     */
    static void create(Connection c) throws SQLException {
        migratePlayerKeys(c);
        try (Statement statement = c.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS mcstory_stories ("
                + "id TEXT PRIMARY KEY, title TEXT NOT NULL, content TEXT NOT NULL, "
                + "account_type TEXT, account_uuid TEXT, source TEXT NOT NULL, created_at INTEGER NOT NULL)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS ix_mcstory_stories_created "
                + "ON mcstory_stories (created_at)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS ix_mcstory_stories_account "
                + "ON mcstory_stories (account_type, account_uuid, created_at)");
            statement.executeUpdate(achievementsTable("mcstory_achievements"));
        }
    }

    /**
     * Moves both tables from {@code player_uuid} to {@code account_type} plus
     * {@code account_uuid} when they still have the 0.1.0 layout. Does nothing
     * on a new file or one already moved.
     *
     * @param c The connection.
     * @throws SQLException When a statement fails; the transaction is rolled back.
     */
    private static void migratePlayerKeys(Connection c) throws SQLException {
        boolean stories = hasColumn(c, "mcstory_stories", "player_uuid");
        boolean achievements = hasColumn(c, "mcstory_achievements", "player_uuid");
        if (!stories && !achievements) {
            return;
        }
        boolean autoCommit = c.getAutoCommit();
        c.setAutoCommit(false);
        try (Statement statement = c.createStatement()) {
            if (stories) {
                statement.executeUpdate("DROP INDEX IF EXISTS ix_mcstory_stories_player");
                statement.executeUpdate("ALTER TABLE mcstory_stories RENAME COLUMN player_uuid TO account_uuid");
                statement.executeUpdate("ALTER TABLE mcstory_stories ADD COLUMN account_type TEXT");
                statement.executeUpdate("UPDATE mcstory_stories SET account_type = 'player' "
                    + "WHERE account_uuid IS NOT NULL");
            }
            if (achievements) {
                statement.executeUpdate("ALTER TABLE mcstory_achievements RENAME TO mcstory_achievements_v1");
                statement.executeUpdate(achievementsTable("mcstory_achievements"));
                statement.executeUpdate("INSERT INTO mcstory_achievements (account_type, account_uuid, "
                    + "achievement_key, title, description, source, awarded_at) "
                    + "SELECT 'player', player_uuid, achievement_key, title, description, source, awarded_at "
                    + "FROM mcstory_achievements_v1");
                statement.executeUpdate("DROP TABLE mcstory_achievements_v1");
            }
            c.commit();
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(autoCommit);
        }
    }

    /**
     * The achievements table, keyed so an account holds each key once.
     *
     * @param name The table name.
     * @return The {@code CREATE TABLE IF NOT EXISTS} statement.
     */
    private static String achievementsTable(String name) {
        return "CREATE TABLE IF NOT EXISTS " + name + " ("
            + "account_type TEXT NOT NULL, account_uuid TEXT NOT NULL, achievement_key TEXT NOT NULL, "
            + "title TEXT NOT NULL, description TEXT NOT NULL, source TEXT NOT NULL, awarded_at INTEGER NOT NULL, "
            + "PRIMARY KEY (account_type, account_uuid, achievement_key))";
    }

    /**
     * Reports whether a table exists and has a column.
     *
     * @param c      The connection.
     * @param table  The table, a constant of this class.
     * @param column The column.
     * @return True when the table has the column.
     * @throws SQLException When the lookup fails.
     */
    private static boolean hasColumn(Connection c, String table, String column) throws SQLException {
        try (Statement statement = c.createStatement();
             ResultSet rows = statement.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (rows.next()) {
                if (column.equalsIgnoreCase(rows.getString("name"))) {
                    return true;
                }
            }
            return false;
        }
    }
}
