package io.github.mcipos.mcstory.common.storage;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.Story;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.UUID;

/**
 * Maps SQLite rows to the archive's records and back. Each query selects the
 * column list named here, so the positions below always line up.
 */
final class StoryRows {

    /**
     * The columns every story query reads, in order.
     */
    static final String STORY_COLUMNS = "id, title, content, account_type, account_uuid, source, created_at";

    /**
     * The columns every achievement query reads, in order.
     */
    static final String ACHIEVEMENT_COLUMNS =
        "account_type, account_uuid, achievement_key, title, description, source, awarded_at";

    /**
     * Where {@link #ACHIEVEMENT_COLUMNS} are read from: each award joined to its definition.
     */
    static final String ACHIEVEMENTS_FROM =
        "mcstory_achievements JOIN mcstory_achievement_types USING (achievement_key)";

    private StoryRows() {
    }

    /**
     * Maps the current row to a story.
     *
     * @param rows The result set, on a row of {@link #STORY_COLUMNS}.
     * @return The story.
     * @throws SQLException When a column cannot be read.
     */
    static Story story(ResultSet rows) throws SQLException {
        String type = rows.getString(4);
        String uuid = rows.getString(5);
        Account account = type == null || uuid == null ? null : new Account(type, UUID.fromString(uuid));
        return new Story(UUID.fromString(rows.getString(1)), rows.getString(2), rows.getString(3), account,
            rows.getString(6), Instant.ofEpochMilli(rows.getLong(7)));
    }

    /**
     * Maps the current row to an achievement.
     *
     * @param rows The result set, on a row of {@link #ACHIEVEMENT_COLUMNS}.
     * @return The achievement.
     * @throws SQLException When a column cannot be read.
     */
    static Achievement achievement(ResultSet rows) throws SQLException {
        return new Achievement(new Account(rows.getString(1), UUID.fromString(rows.getString(2))),
            rows.getString(3), rows.getString(4), rows.getString(5), rows.getString(6),
            Instant.ofEpochMilli(rows.getLong(7)));
    }

    /**
     * Binds an account to two consecutive parameters, type then UUID.
     *
     * @param statement The statement.
     * @param index     The type's parameter index.
     * @param account   The account, or null for none.
     * @throws SQLException When a parameter cannot be set.
     */
    static void bindAccount(PreparedStatement statement, int index, Account account) throws SQLException {
        statement.setString(index, account == null ? null : account.type());
        statement.setString(index + 1, account == null ? null : account.uuid().toString());
    }
}
