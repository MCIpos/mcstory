package io.github.mcipos.mcstory.common.storage;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.common.sql.SharedAccounts;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * The SQLite table and indexes. The names match the central server's,
 * {@code mcstory_stories}, and so do the columns: a story about someone
 * belongs to an account, an {@code account_type} plus an {@code account_uuid}.
 *
 * <p>The table references {@code accounts}, the table every plugin keyed by
 * the same pair shares. {@link SharedAccounts} creates it.</p>
 */
final class SqliteSchema {

    private static final String STORIES_TABLE = "CREATE TABLE IF NOT EXISTS mcstory_stories ("
        + "id TEXT PRIMARY KEY, title TEXT NOT NULL, content TEXT NOT NULL, "
        + "account_type TEXT, account_uuid TEXT, source TEXT NOT NULL, created_at INTEGER NOT NULL, "
        + SharedAccounts.FOREIGN_KEY + ")";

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
