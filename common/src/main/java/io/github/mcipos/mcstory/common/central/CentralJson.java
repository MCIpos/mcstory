package io.github.mcipos.mcstory.common.central;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.mcengine.mclibs.api.account.Account;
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
        JsonObject body = storyEditBody(story);
        body.addProperty("id", story.id().toString());
        return body;
    }

    /**
     * Writes a story's body for {@code PUT /stories/:id}: everything but the
     * id, which is in the path, and the archive time, which the server keeps.
     *
     * @param story The story.
     * @return The body.
     */
    static JsonObject storyEditBody(Story story) {
        JsonObject body = new JsonObject();
        body.addProperty("title", story.title());
        body.addProperty("content", story.content());
        Account account = story.account();
        body.addProperty("account_type", account == null ? null : account.type());
        body.addProperty("account_uuid", account == null ? null : account.uuid().toString());
        body.addProperty("source", story.source());
        return body;
    }

    /**
     * Writes an achievement's body for {@code PUT /accounts/:type/:uuid/achievements/:key}.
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
        JsonElement type = o.get("account_type");
        JsonElement uuid = o.get("account_uuid");
        Account account = type == null || type.isJsonNull() || uuid == null || uuid.isJsonNull() ? null
            : new Account(type.getAsString(), UUID.fromString(uuid.getAsString()));
        return new Story(UUID.fromString(o.get("id").getAsString()), o.get("title").getAsString(),
            o.get("content").getAsString(), account,
            o.get("source").getAsString(), Instant.parse(o.get("created_at").getAsString()));
    }

    /**
     * Reads an achievement.
     *
     * @param o The achievement object.
     * @return The achievement.
     */
    static Achievement achievement(JsonObject o) {
        return new Achievement(new Account(o.get("account_type").getAsString(),
                UUID.fromString(o.get("account_uuid").getAsString())),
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
