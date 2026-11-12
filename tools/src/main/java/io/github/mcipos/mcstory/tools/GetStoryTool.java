package io.github.mcipos.mcstory.tools;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Reads one story in full by its id. Read-only and open to every caller: the
 * archive is the server's public history.
 */
public final class GetStoryTool implements PluginTool {

    /**
     * The name the AI calls this tool by.
     */
    public static final String NAME = "mcstory_get_story";

    /**
     * The server port.
     */
    private final StoryToolPort port;

    /**
     * Creates the tool.
     *
     * @param port The server port.
     */
    public GetStoryTool(StoryToolPort port) {
        this.port = port;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return "Read one story from the server's story archive in full, by the id "
            + RecentStoriesTool.NAME + " shows, for example before updating it.";
    }

    @Override
    public String getParametersJsonSchema() {
        return "{\"type\":\"object\",\"properties\":{"
            + "\"story_id\":{\"type\":\"string\",\"description\":\"The story's id, a UUID.\"}"
            + "},\"required\":[\"story_id\"],\"additionalProperties\":false}";
    }

    @Override
    public List<String> getCategories() {
        return StoryTools.CATEGORIES;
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
