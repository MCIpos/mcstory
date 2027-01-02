package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcengine.mclibs.common.agent.ToolArguments;

import io.github.mcipos.mcstory.api.model.Achievement;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Deletes an achievement and every award of it.
 */
public final class DeleteAchievementTool extends StoryTool {

    public static final String NAME = "mcstory_delete_achievement";

    private static final String DESCRIPTION =
        "Delete an achievement for good, by its key. Everyone who holds it loses it.";

    private static final String SCHEMA =
        "{\"type\":\"object\",\"properties\":{"
        + "\"key\":{\"type\":\"string\",\"description\":\"The achievement's key.\"}"
        + "},\"required\":[\"key\"],\"additionalProperties\":false}";

    public DeleteAchievementTool(StoryToolPort port) {
        super(port, NAME, StoryTools.DELETE_ACHIEVEMENT_PERMISSION, DESCRIPTION, SCHEMA, true);
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        return StoryTools.ifMay(port, caller, StoryTools.DELETE_ACHIEVEMENT_PERMISSION, () -> {
            String key = ToolArguments.text(arguments, "key");
            if (!Achievement.isValidKey(key)) {
                return CompletableFuture.completedFuture(StoryTools.ACHIEVEMENT_NOT_FOUND);
            }
            return port.deleteAchievement(key).thenApply(deleted -> deleted
                ? "Deleted the achievement " + key + "." : StoryTools.ACHIEVEMENT_NOT_FOUND);
        });
    }
}
