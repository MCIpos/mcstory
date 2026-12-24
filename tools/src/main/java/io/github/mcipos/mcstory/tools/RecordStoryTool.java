package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcengine.mclibs.common.agent.ToolArguments;
import io.github.mcipos.mcstory.api.model.Story;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Records a story the AI wrote in the archive. Writing: for the server,
 * operators, and holders of {@code mcipos.mcstory.agent.write}.
 */
public final class RecordStoryTool extends StoryTool {

    /**
     * The name the AI calls this tool by.
     */
    public static final String NAME = "mcstory_record_story";

    private static final String DESCRIPTION =
        "Record a new piece of lore in the server's story archive. Write it as immersive, in-world "
        + "storytelling. Name who it is about when there is one: a player (exact name or UUID), or another "
        + "owner such as a clan by account_type and account_uuid. Leave both out for a story about the "
        + "server or the world.";

    private static final String SCHEMA =
        "{\"type\":\"object\",\"properties\":{"
        + "\"title\":{\"type\":\"string\",\"description\":\"A short title, at most " + Story.TITLE_MAX
        + " characters.\"},"
        + "\"content\":{\"type\":\"string\",\"description\":\"The story itself, at most " + Story.CONTENT_MAX
        + " characters.\"},"
        + AccountArguments.SCHEMA_PROPERTIES
        + "\"source\":{\"type\":\"string\",\"description\":\"Where the events came from, such as minecraft "
        + "or a plugin name. Optional.\"}"
        + "},\"required\":[\"title\",\"content\"],\"additionalProperties\":false}";

    /**
     * Creates the tool for every agent: a person confirms each call.
     *
     * @param port The server port.
     */
    public RecordStoryTool(StoryToolPort port) {
        this(port, true);
    }

    /**
     * Creates the tool.
     *
     * @param port         The server port.
     * @param confirmation Whether a person has to confirm each call; false only for MCStory's own agent.
     */
    RecordStoryTool(StoryToolPort port, boolean confirmation) {
        super(port, NAME, StoryTools.WRITE_PERMISSION, DESCRIPTION, SCHEMA, confirmation);
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        return StoryTools.ifMayWrite(port, caller, () -> {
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
        String source = ToolArguments.text(arguments, "source");
        Story story;
        try {
            story = Story.create(ToolArguments.text(arguments, "title"), ToolArguments.text(arguments, "content"), account,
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
