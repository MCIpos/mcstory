package io.github.mcipos.mcstory.tools;

import io.github.mcipos.mcstory.api.model.Story;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Records a story the AI wrote in the archive. Writing: for the server,
 * operators, and holders of {@code mcipos.mcstory.agent.write}.
 */
public final class RecordStoryTool implements PluginTool {

    /**
     * The name the AI calls this tool by.
     */
    public static final String NAME = "mcstory_record_story";

    /**
     * The server port.
     */
    private final StoryToolPort port;

    /**
     * Creates the tool.
     *
     * @param port The server port.
     */
    public RecordStoryTool(StoryToolPort port) {
        this.port = port;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return "Record a new piece of lore in the server's story archive. Write it as immersive, in-world "
            + "storytelling. Name the player it is about when there is one (exact name or UUID); leave it out "
            + "for a story about the server or the world.";
    }

    @Override
    public String getParametersJsonSchema() {
        return "{\"type\":\"object\",\"properties\":{"
            + "\"title\":{\"type\":\"string\",\"description\":\"A short title, at most " + Story.TITLE_MAX
            + " characters.\"},"
            + "\"content\":{\"type\":\"string\",\"description\":\"The story itself, at most " + Story.CONTENT_MAX
            + " characters.\"},"
            + "\"player\":{\"type\":\"string\",\"description\":\"The player it is about: exact name or UUID. "
            + "Optional.\"},"
            + "\"source\":{\"type\":\"string\",\"description\":\"Where the events came from, such as minecraft "
            + "or a plugin name. Optional.\"}"
            + "},\"required\":[\"title\",\"content\"],\"additionalProperties\":false}";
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
                return record(arguments, null);
            }
            return port.resolvePlayer(player).thenCompose(uuid -> uuid.isPresent()
                ? record(arguments, uuid.get())
                : CompletableFuture.completedFuture("Error: No player matches '" + player + "'."));
        });
    }

    /**
     * Builds and stores the story.
     *
     * @param arguments  The arguments.
     * @param playerUuid The player it is about, or null.
     * @return A future holding the answer.
     */
    private CompletableFuture<String> record(Map<String, Object> arguments, UUID playerUuid) {
        String source = Arguments.text(arguments, "source");
        Story story;
        try {
            story = Story.create(Arguments.text(arguments, "title"), Arguments.text(arguments, "content"), playerUuid,
                source.isEmpty() ? StoryTools.DEFAULT_SOURCE : source);
        } catch (IllegalArgumentException e) {
            return CompletableFuture.completedFuture("Error: " + e.getMessage() + ".");
        }
        return port.saveStory(story)
            .thenApply(stored -> Boolean.TRUE.equals(stored)
                ? "Recorded the story \"" + story.title() + "\" (" + story.id() + ")."
                : StoryTools.WRITE_FAILED)
            .exceptionally(ex -> StoryTools.WRITE_FAILED);
    }
}
