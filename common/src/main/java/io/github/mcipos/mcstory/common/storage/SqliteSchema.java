package io.github.mcipos.mcstory.common.storage;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.common.sql.SharedAccounts;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * The SQLite tables and indexes. The names match the central server's,
 * {@code mcstory_stories} and {@code mcstory_achievements}, and so do the
 * columns: every story and achievement belongs to an account, an
 * {@code account_type} plus an {@code account_uuid}.
 *
 * <p>Both tables reference {@code accounts}, the table every plugin keyed by
 * the same pair shares. {@link SharedAccounts} creates it.</p>
 */
final class SqliteSchema {

    private static final String STORIES_TABLE = "CREATE TABLE IF NOT EXISTS mcstory_stories ("
        + "id TEXT PRIMARY KEY, title TEXT NOT NULL, content TEXT NOT NULL, "
        + "account_type TEXT, account_uuid TEXT, source TEXT NOT NULL, created_at INTEGER NOT NULL, "
        + SharedAccounts.FOREIGN_KEY + ")";

    /**
     * The achievements table, keyed so an account holds each key once.
     */
    /**
     * What an achievement is called, once per key, so a rename reaches every award.
     */
    private static final String ACHIEVEMENT_TYPES_TABLE = "CREATE TABLE IF NOT EXISTS mcstory_achievement_types ("
        + "achievement_key TEXT PRIMARY KEY, title TEXT NOT NULL, description TEXT NOT NULL)";

    private static final String ACHIEVEMENTS_TABLE = "CREATE TABLE IF NOT EXISTS mcstory_achievements ("
        + "account_type TEXT NOT NULL, account_uuid TEXT NOT NULL, achievement_key TEXT NOT NULL, "
        + "source TEXT NOT NULL, awarded_at INTEGER NOT NULL, "
        + "PRIMARY KEY (account_type, account_uuid, achievement_key), " + SharedAccounts.FOREIGN_KEY + ")";

    private SqliteSchema() {
    }

    static void create(Connection c) throws SQLException {
        SharedAccounts.SQLITE.createTable(c);
        try (Statement statement = c.createStatement()) {
            statement.executeUpdate(STORIES_TABLE);
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS ix_mcstory_stories_created "
                + "ON mcstory_stories (created_at)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS ix_mcstory_stories_account "
                + "ON mcstory_stories (account_type, account_uuid, created_at)");
            statement.executeUpdate(ACHIEVEMENT_TYPES_TABLE);
            statement.executeUpdate(ACHIEVEMENTS_TABLE);
        }
    }

    /**
     * Inserts an account into {@code accounts} when it is missing, so the
     * foreign keys find it. A null account, a story about the world, needs none.
     *
     * @param c       an open connection
     * @param account the account, or {@code null}
     * @throws SQLException when the insert fails
     */
    static void ensureAccount(Connection c, Account account) throws SQLException {
        if (account != null) {
            SharedAccounts.SQLITE.ensure(c, account);
        }
    }
}
