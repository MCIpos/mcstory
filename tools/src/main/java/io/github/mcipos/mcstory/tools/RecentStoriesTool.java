package io.github.mcipos.mcstory.tools;

import io.github.mcipos.mcstory.api.model.Story;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Reads the newest stories in the archive. Read-only and open to every caller:
 * the archive is the server's public history.
 */
public final class RecentStoriesTool implements PluginTool {

    /**
     * The name the AI calls this tool by.
     */
    public static final String NAME = "mcstory_get_recent_stories";

    /**
     * How many stories are read when no limit is given.
     */
    static final int DEFAULT_LIMIT = 5;

    /**
     * The most stories one call reads.
     */
    static final int MAX_LIMIT = 20;

    /**
     * The server port.
     */
    private final StoryToolPort port;

    /**
     * Creates the tool.
     *
     * @param port The server port.
     */
    public RecentStoriesTool(StoryToolPort port) {
        this.port = port;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return "Read the newest stories in the server's story archive, newest first, to retell the server's "
            + "history, to keep new lore consistent with it, or to find the id of a story to update.";
    }

    @Override
    public String getParametersJsonSchema() {
        return "{\"type\":\"object\",\"properties\":{"
            + "\"limit\":{\"type\":\"integer\",\"minimum\":1,\"maximum\":" + MAX_LIMIT
            + ",\"description\":\"How many stories to read; " + DEFAULT_LIMIT + " when left out.\"}"
            + "},\"additionalProperties\":false}";
    }

    @Override
    public List<String> getCategories() {
        return StoryTools.CATEGORIES;
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        int limit = Arguments.integer(arguments, "limit", DEFAULT_LIMIT, 1, MAX_LIMIT);
        return port.recentStories(limit)
            .thenApply(RecentStoriesTool::format)
            .exceptionally(ex -> "Error: The story archive could not be read right now.");
    }

    /**
     * Formats stories for the AI.
     *
     * @param stories The stories.
     * @return The answer text.
     */
    static String format(List<Story> stories) {
        if (stories.isEmpty()) {
            return "The archive holds no stories yet.";
        }
        StringBuilder out = new StringBuilder("The newest stories:");
        for (Story story : stories) {
            out.append("\n\n").append(describe(story));
        }
        return out.toString();
    }

    /**
     * Formats one story for the AI, with the id it is updated by.
     *
     * @param story The story.
     * @return The story as markdown.
     */
    static String describe(Story story) {
        return "## " + story.title()
            + "\n- Id: " + story.id()
            + "\n- Written: " + story.createdAt()
            + "\n- About: " + (story.account() == null ? "the server" : story.account().toString())
            + "\n- Source: " + story.source()
            + '\n' + story.content();
    }
}
