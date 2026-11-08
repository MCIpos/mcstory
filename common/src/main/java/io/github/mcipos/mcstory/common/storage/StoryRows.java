package io.github.mcipos.mcstory.common.storage;

import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.Story;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.UUID;

/**
 * Maps SQLite rows to the archive's records. Each query selects the column
 * list named here, so the positions below always line up.
 */
final class StoryRows {

    /**
     * The columns every story query reads, in order.
     */
    static final String STORY_COLUMNS = "id, title, content, player_uuid, source, created_at";

    /**
     * The columns every achievement query reads, in order.
     */
    static final String ACHIEVEMENT_COLUMNS =
        "player_uuid, achievement_key, title, description, source, awarded_at";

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
    static Achievement achievement(ResultSet rows) throws SQLException {
        return new Achievement(UUID.fromString(rows.getString(1)), rows.getString(2), rows.getString(3),
            rows.getString(4), rows.getString(5), Instant.ofEpochMilli(rows.getLong(6)));
    }
}
