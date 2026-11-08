package io.github.mcipos.mcstory.common.central;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.Story;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The JSON shapes of {@code /api/mcstory}, in both directions. The server
 * names fields in snake_case and writes timestamps as ISO-8601.
 */
final class CentralJson {

    /**
     * Prevents instantiation: this class holds static mappers only.
     */
    private CentralJson() {
    }

    /**
     * Writes a story's body for {@code POST /stories}. The server stamps
     * {@code created_at} itself.
     *
     * @param story The story.
     * @return The body.
     */
    static JsonObject storyBody(Story story) {
        JsonObject body = new JsonObject();
        body.addProperty("id", story.id().toString());
        body.addProperty("title", story.title());
        body.addProperty("content", story.content());
        body.addProperty("player_uuid", story.playerUuid() == null ? null : story.playerUuid().toString());
        body.addProperty("source", story.source());
        return body;
    }

    /**
     * Writes an achievement's body for {@code PUT /players/:uuid/achievements/:key}.
     *
     * @param achievement The achievement.
     * @return The body.
     */
    static JsonObject achievementBody(Achievement achievement) {
        JsonObject body = new JsonObject();
        body.addProperty("title", achievement.title());
        body.addProperty("description", achievement.description());
        body.addProperty("source", achievement.source());
        return body;
    }

    /**
     * Reads a story.
     *
     * @param o The story object.
     * @return The story.
     */
    static Story story(JsonObject o) {
        JsonElement player = o.get("player_uuid");
        return new Story(UUID.fromString(o.get("id").getAsString()), o.get("title").getAsString(),
            o.get("content").getAsString(),
            player == null || player.isJsonNull() ? null : UUID.fromString(player.getAsString()),
            o.get("source").getAsString(), Instant.parse(o.get("created_at").getAsString()));
    }

    /**
     * Reads an achievement.
     *
     * @param o The achievement object.
     * @return The achievement.
     */
    static Achievement achievement(JsonObject o) {
        return new Achievement(UUID.fromString(o.get("player_uuid").getAsString()),
            o.get("achievement_key").getAsString(), o.get("title").getAsString(), o.get("description").getAsString(),
            o.get("source").getAsString(), Instant.parse(o.get("awarded_at").getAsString()));
    }

    /**
     * Reads {@code {"stories": [...]}}.
     *
     * @param json The response.
     * @return The stories.
     */
    static List<Story> stories(JsonElement json) {
        List<Story> out = new ArrayList<>();
        for (JsonElement element : json.getAsJsonObject().getAsJsonArray("stories")) {
            out.add(story(element.getAsJsonObject()));
        }
        return out;
    }

    /**
     * Reads {@code {"achievements": [...]}}.
     *
     * @param json The response.
     * @return The achievements.
     */
    static List<Achievement> achievements(JsonElement json) {
        List<Achievement> out = new ArrayList<>();
        for (JsonElement element : json.getAsJsonObject().getAsJsonArray("achievements")) {
            out.add(achievement(element.getAsJsonObject()));
        }
        return out;
    }
}
