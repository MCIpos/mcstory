package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.agent.ToolCaller;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Reads one story in full by its id. Read-only and open to every caller: the
 * archive is the server's public history.
 */
public final class GetStoryTool extends StoryTool {

    /**
     * The name the AI calls this tool by.
     */
    public static final String NAME = "mcstory_get_story";

    private static final String DESCRIPTION =
        "Read one story from the server's story archive in full, by the id "
        + RecentStoriesTool.NAME + " shows, for example before updating it.";

    private static final String SCHEMA =
        "{\"type\":\"object\",\"properties\":{"
        + "\"story_id\":{\"type\":\"string\",\"description\":\"The story's id, a UUID.\"}"
        + "},\"required\":[\"story_id\"],\"additionalProperties\":false}";

    /**
     * Creates the tool.
     *
     * @param port The server port.
     */
    public GetStoryTool(StoryToolPort port) {
        super(port, NAME, StoryTools.READ_PERMISSION_PREFIX + NAME, DESCRIPTION, SCHEMA);
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        return StoryTools.storyId(arguments)
            .map(id -> port.story(id)
                .thenApply(found -> found.map(RecentStoriesTool::describe).orElse(StoryTools.STORY_NOT_FOUND))
                .exceptionally(ex -> "Error: The story archive could not be read right now."))
            .orElseGet(() -> CompletableFuture.completedFuture("Error: 'story_id' must be a story's id."));
    }
}
