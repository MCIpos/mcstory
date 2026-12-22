package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcipos.mcstory.api.model.Story;

import java.util.List;
import java.util.Map;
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
            + "storytelling. Name who it is about when there is one: a player (exact name or UUID), or another "
            + "owner such as a clan by account_type and account_uuid. Leave both out for a story about the "
            + "server or the world.";
    }

    @Override
    public String getParametersJsonSchema() {
        return "{\"type\":\"object\",\"properties\":{"
            + "\"title\":{\"type\":\"string\",\"description\":\"A short title, at most " + Story.TITLE_MAX
            + " characters.\"},"
            + "\"content\":{\"type\":\"string\",\"description\":\"The story itself, at most " + Story.CONTENT_MAX
            + " characters.\"},"
            + AccountArguments.SCHEMA_PROPERTIES
            + "\"source\":{\"type\":\"string\",\"description\":\"Where the events came from, such as minecraft "
            + "or a plugin name. Optional.\"}"
            + "},\"required\":[\"title\",\"content\"],\"additionalProperties\":false}";
    }

    @Override
    public List<String> getCategories() {
        return StoryTools.CATEGORIES;
    }

    /**
     * Gates the tool on the node its own action already requires, so a player
     * without it is never offered the tool.
     *
     * @return the node.
     */
    @Override
    public String getPermission() {
        return StoryTools.WRITE_PERMISSION;
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        return StoryTools.requireWrite(port, caller).thenCompose(denied -> {
            if (denied.isPresent()) {
                return CompletableFuture.completedFuture(denied.get());
            }
            return AccountArguments.resolve(port, arguments).thenCompose(target -> target.failed()
                ? CompletableFuture.completedFuture(target.error())
                : record(arguments, target.account()));
        });
    }

    /**
     * Builds and stores the story.
     *
     * @param arguments The arguments.
     * @param account   The account it is about, or null.
     * @return A future holding the answer.
     */
    private CompletableFuture<String> record(Map<String, Object> arguments, Account account) {
        String source = Arguments.text(arguments, "source");
        Story story;
        try {
            story = Story.create(Arguments.text(arguments, "title"), Arguments.text(arguments, "content"), account,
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
