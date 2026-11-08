package io.github.mcipos.mcstory.tools;

import io.github.mcipos.mcstory.api.model.Achievement;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Awards a player an achievement the AI judged earned. A player holds each
 * achievement once. Writing: for the server, operators, and holders of
 * {@code mcipos.mcstory.agent.write}.
 */
public final class AwardAchievementTool implements PluginTool {

    /**
     * The name the AI calls this tool by.
     */
    public static final String NAME = "mcstory_award_achievement";

    /**
     * The server port.
     */
    private final StoryToolPort port;

    /**
     * Creates the tool.
     *
     * @param port The server port.
     */
    public AwardAchievementTool(StoryToolPort port) {
        this.port = port;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return "Award a player an achievement for a remarkable deed. A player holds each achievement once, "
            + "so awarding one they already hold changes nothing. The key defaults to the title in snake_case.";
    }

    @Override
    public String getParametersJsonSchema() {
        return "{\"type\":\"object\",\"properties\":{"
            + "\"player\":{\"type\":\"string\",\"description\":\"The player: exact name or UUID.\"},"
            + "\"title\":{\"type\":\"string\",\"description\":\"The achievement's title.\"},"
            + "\"description\":{\"type\":\"string\",\"description\":\"What it was earned for.\"},"
            + "\"key\":{\"type\":\"string\",\"description\":\"A stable lower-case snake_case id, such as "
            + "first_nether_trip. Optional.\"},"
            + "\"source\":{\"type\":\"string\",\"description\":\"Where the events came from. Optional.\"}"
            + "},\"required\":[\"player\",\"title\",\"description\"],\"additionalProperties\":false}";
    }

    @Override
    public List<String> getCategories() {
        return StoryTools.CATEGORIES;
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        return StoryTools.requireWrite(port, caller).thenCompose(denied -> {
            if (denied.isPresent()) {
                return CompletableFuture.completedFuture(denied.get());
            }
            String player = Arguments.text(arguments, "player");
            if (player.isEmpty()) {
                return CompletableFuture.completedFuture("Error: Missing 'player'.");
            }
            return port.resolvePlayer(player).thenCompose(uuid -> uuid.isPresent()
                ? award(arguments, uuid.get())
                : CompletableFuture.completedFuture("Error: No player matches '" + player + "'."));
        });
    }

    /**
     * Builds and awards the achievement.
     *
     * @param arguments  The arguments.
     * @param playerUuid The player.
     * @return A future holding the answer.
     */
    private CompletableFuture<String> award(Map<String, Object> arguments, UUID playerUuid) {
        String title = Arguments.text(arguments, "title");
        String key = Arguments.text(arguments, "key");
        String source = Arguments.text(arguments, "source");
        Achievement achievement;
        try {
            achievement = new Achievement(playerUuid, Achievement.toKey(key.isEmpty() ? title : key), title,
                Arguments.text(arguments, "description"), source.isEmpty() ? StoryTools.DEFAULT_SOURCE : source,
                Instant.now());
        } catch (IllegalArgumentException | NullPointerException e) {
            return CompletableFuture.completedFuture("Error: " + e.getMessage() + ".");
        }
        return port.award(achievement)
            .thenApply(result -> result.awarded()
                ? "Awarded \"" + achievement.title() + "\" (" + achievement.key() + ")."
                : "The player already holds \"" + result.achievement().title() + "\" (" + achievement.key()
                    + "); nothing changed.")
            .exceptionally(ex -> StoryTools.WRITE_FAILED);
    }
}
