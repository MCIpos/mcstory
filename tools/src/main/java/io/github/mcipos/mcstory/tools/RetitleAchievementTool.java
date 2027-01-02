package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcengine.mclibs.common.agent.ToolArguments;

import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.Story;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Renames an achievement for everyone who holds it.
 */
public final class RetitleAchievementTool extends StoryTool {

    public static final String NAME = "mcstory_retitle_achievement";

    private static final String DESCRIPTION =
        "Change the title, and optionally the description, of an achievement for everyone who holds it. Its key stays.";

    private static final String SCHEMA =
        "{\"type\":\"object\",\"properties\":{"
        + "\"key\":{\"type\":\"string\",\"description\":\"The achievement's key.\"}},"
        + "\"title\":{\"type\":\"string\",\"description\":\"The new title.\"},"
        + "\"description\":{\"type\":\"string\",\"description\":\"The new description. Optional.\"}"
        + "},\"required\":[\"key\",\"title\"],\"additionalProperties\":false}";

    public RetitleAchievementTool(StoryToolPort port) {
        super(port, NAME, StoryTools.RETITLE_ACHIEVEMENT_PERMISSION, DESCRIPTION, SCHEMA, true);
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        return StoryTools.ifMay(port, caller, StoryTools.RETITLE_ACHIEVEMENT_PERMISSION, () -> {
            String key = ToolArguments.text(arguments, "key");
            String title = ToolArguments.text(arguments, "title");
            String description = ToolArguments.text(arguments, "description");
            if (title.isEmpty() || title.length() > Story.TITLE_MAX
                    || description.length() > Achievement.DESCRIPTION_MAX) {
                return CompletableFuture.completedFuture("Error: Give a 'title' of at most " + Story.TITLE_MAX
                    + " characters and a 'description' of at most " + Achievement.DESCRIPTION_MAX + ".");
            }
            if (!Achievement.isValidKey(key)) {
                return CompletableFuture.completedFuture(StoryTools.ACHIEVEMENT_NOT_FOUND);
            }
            return port.retitleAchievement(key, title, description.isEmpty() ? null : description)
                .thenApply(changed -> changed ? "Renamed the achievement " + key + " to \"" + title + "\"."
                    : StoryTools.ACHIEVEMENT_NOT_FOUND);
        });
    }
}
