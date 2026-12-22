package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcipos.mcstory.api.model.Achievement;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Lists the calling player's own achievements. Read-only, for players, and
 * limited to the caller's own data: no argument names another player.
 */
public final class MyAchievementsTool extends StoryTool {

    /**
     * The name the AI calls this tool by.
     */
    public static final String NAME = "mcstory_get_my_achievements";

    private static final String DESCRIPTION =
        "List the calling player's own MCStory achievements, oldest first. Takes no arguments and only "
        + "ever reads the caller's own data.";

    private static final String SCHEMA =
        "{\"type\":\"object\",\"properties\":{},\"additionalProperties\":false}";

    /**
     * The answer given to any caller that is not an online player.
     */
    static final String NOT_A_PLAYER = "Error: This tool is only available to an in-game player.";

    /**
     * Creates the tool.
     *
     * @param port The server port.
     */
    public MyAchievementsTool(StoryToolPort port) {
        super(port, NAME, StoryTools.READ_PERMISSION_PREFIX + NAME, DESCRIPTION, SCHEMA);
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        if (caller == null || caller.playerUuid().isEmpty()) {
            return CompletableFuture.completedFuture(NOT_A_PLAYER);
        }
        UUID uuid = caller.playerUuid().get();
        return port.isOnlinePlayer(uuid)
            .thenCompose(online -> Boolean.TRUE.equals(online)
                ? port.achievements(Account.player(uuid)).thenApply(MyAchievementsTool::format)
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
