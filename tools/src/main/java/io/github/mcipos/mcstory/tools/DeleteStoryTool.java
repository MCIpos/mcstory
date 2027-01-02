package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.agent.ToolCaller;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Deletes one story, for a wrong or unwanted one.
 */
public final class DeleteStoryTool extends StoryTool {

    public static final String NAME = "mcstory_delete_story";

    private static final String DESCRIPTION =
        "Delete a story from the server's story archive for good, by its id. Use it only for a wrong or unwanted story.";

    private static final String SCHEMA =
        "{\"type\":\"object\",\"properties\":{"
        + "\"story_id\":{\"type\":\"string\",\"description\":\"The story's id, a UUID.\"}"
        + "},\"required\":[\"story_id\"],\"additionalProperties\":false}";

    public DeleteStoryTool(StoryToolPort port) {
        super(port, NAME, StoryTools.DELETE_STORY_PERMISSION, DESCRIPTION, SCHEMA, true);
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        return StoryTools.ifMay(port, caller, StoryTools.DELETE_STORY_PERMISSION, () -> {
            var id = StoryTools.storyId(arguments).orElse(null);
            if (id == null) {
                return CompletableFuture.completedFuture("Error: 'story_id' must be a story's id.");
            }
            return port.deleteStory(id)
                .thenApply(deleted -> deleted ? "Deleted the story " + id + "." : StoryTools.STORY_NOT_FOUND);
        });
    }
}
