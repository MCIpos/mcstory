package io.github.mcipos.mcstory.common.storage;

import io.github.mcipos.mcstory.api.model.Account;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * The SQLite tables and indexes. The names match the central server's,
 * {@code mcstory_stories} and {@code mcstory_achievements}, and so do the
 * columns: every story and achievement belongs to an account, an
 * {@code account_type} plus an {@code account_uuid}.
 *
 * <p>Both tables reference {@code accounts}, the table MCStory shares with
 * MCMultiverse, MCRealm and every other plugin keyed by the same pair. Its
 * statement is {@code schema/accounts/sqlite.sql}, byte-identical to the copy in
 * every plugin that shares it; a unit test pins its SHA-256.</p>
 */
final class SqliteSchema {

    /** The class path resource holding the shared {@code accounts} statement. */
    static final String ACCOUNTS_RESOURCE = "schema/accounts/sqlite.sql";

    private static final String ACCOUNT_FOREIGN_KEY =
        "FOREIGN KEY (account_type, account_uuid) REFERENCES accounts (account_type, account_uuid)";

    private static final String STORIES_TABLE = "CREATE TABLE IF NOT EXISTS mcstory_stories ("
        + "id TEXT PRIMARY KEY, title TEXT NOT NULL, content TEXT NOT NULL, "
        + "account_type TEXT, account_uuid TEXT, source TEXT NOT NULL, created_at INTEGER NOT NULL, "
        + ACCOUNT_FOREIGN_KEY + ")";

    /**
     * The achievements table, keyed so an account holds each key once.
     */
    private static final String ACHIEVEMENTS_TABLE = "CREATE TABLE IF NOT EXISTS mcstory_achievements ("
        + "account_type TEXT NOT NULL, account_uuid TEXT NOT NULL, achievement_key TEXT NOT NULL, "
        + "title TEXT NOT NULL, description TEXT NOT NULL, source TEXT NOT NULL, awarded_at INTEGER NOT NULL, "
        + "PRIMARY KEY (account_type, account_uuid, achievement_key), " + ACCOUNT_FOREIGN_KEY + ")";

    private static final String ENSURE_ACCOUNT =
        "INSERT OR IGNORE INTO accounts (account_type, account_uuid) VALUES (?, ?)";

    private SqliteSchema() {
    }

    /**
     * Reads the shared {@code accounts} statement exactly as stored.
     *
     * @return the raw bytes of {@code schema/accounts/sqlite.sql}
     */
    static byte[] accountsStatement() {
        try (InputStream in = SqliteSchema.class.getClassLoader().getResourceAsStream(ACCOUNTS_RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("Missing resource " + ACCOUNTS_RESOURCE);
            }
            return in.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static void create(Connection c) throws SQLException {
        try (Statement statement = c.createStatement()) {
            statement.executeUpdate(new String(accountsStatement(), StandardCharsets.UTF_8).trim());
            statement.executeUpdate(STORIES_TABLE);
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS ix_mcstory_stories_created "
                + "ON mcstory_stories (created_at)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS ix_mcstory_stories_account "
                + "ON mcstory_stories (account_type, account_uuid, created_at)");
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
        if (account == null) {
            return;
        }
        try (PreparedStatement insert = c.prepareStatement(ENSURE_ACCOUNT)) {
            StoryRows.bindAccount(insert, 1, account);
            insert.executeUpdate();
        }
    }
}
