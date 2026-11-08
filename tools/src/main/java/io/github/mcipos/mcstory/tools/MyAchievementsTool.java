package io.github.mcipos.mcstory.tools;

import io.github.mcipos.mcstory.api.model.Achievement;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Lists the calling player's own achievements. Read-only, for players, and
 * limited to the caller's own data: no argument names another player.
 */
public final class MyAchievementsTool implements PluginTool {

    /**
     * The name the AI calls this tool by.
     */
    public static final String NAME = "mcstory_get_my_achievements";

    /**
     * The answer given to any caller that is not an online player.
     */
    static final String NOT_A_PLAYER = "Error: This tool is only available to an in-game player.";

    /**
     * The server port.
     */
    private final StoryToolPort port;

    /**
     * Creates the tool.
     *
     * @param port The server port.
     */
    public MyAchievementsTool(StoryToolPort port) {
        this.port = port;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return "List the calling player's own MCStory achievements, oldest first. Takes no arguments and only "
            + "ever reads the caller's own data.";
    }

    @Override
    public String getParametersJsonSchema() {
        return "{\"type\":\"object\",\"properties\":{},\"additionalProperties\":false}";
    }

    @Override
    public List<String> getCategories() {
        return StoryTools.CATEGORIES;
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        if (caller == null || caller.playerUuid().isEmpty()) {
            return CompletableFuture.completedFuture(NOT_A_PLAYER);
        }
        UUID uuid = caller.playerUuid().get();
        return port.isOnlinePlayer(uuid)
            .thenCompose(online -> Boolean.TRUE.equals(online)
                ? port.playerAccount(uuid).thenCompose(account -> account.isPresent()
                    ? port.achievements(account.get()).thenApply(MyAchievementsTool::format)
                    : CompletableFuture.completedFuture(format(List.of())))
                : CompletableFuture.completedFuture(NOT_A_PLAYER))
            .exceptionally(ex -> "Error: Your achievements could not be read right now.");
    }

    /**
     * Formats achievements for the AI.
     *
     * @param achievements The achievements.
     * @return The answer text.
     */
    static String format(List<Achievement> achievements) {
        if (achievements.isEmpty()) {
            return "You have no achievements yet.";
        }
        StringBuilder out = new StringBuilder("Your achievements (" + achievements.size() + "):");
        for (Achievement achievement : achievements) {
            out.append("\n- ").append(achievement.title()).append(" (").append(achievement.key()).append(", ")
                .append(achievement.awardedAt()).append("): ").append(achievement.description());
        }
        return out.toString();
    }
}
