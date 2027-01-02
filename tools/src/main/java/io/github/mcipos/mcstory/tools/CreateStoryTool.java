package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcengine.mclibs.common.agent.ToolArguments;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * Hands a request for a story to MCStory's own agent, the same one
 * {@code /story create <prompt>} runs, which adds a new story or updates an
 * existing one. Writing: for the server, operators, and holders of
 * {@code mcipos.mcstory.agent.write}.
 */
public final class CreateStoryTool extends StoryTool {

    /**
     * The name the AI calls this tool by.
     */
    public static final String NAME = "mcstory_create_story";

    private static final String DESCRIPTION =
        "Ask MCStory's chronicler to write a story from a request, such as 'tell how Steve founded the "
        + "village' or 'add the siege to the story of the old fort'. It reads the archive, then adds a new "
        + "story or updates the one the request is about, and answers with what it saved.";

    private static final String SCHEMA =
        "{\"type\":\"object\",\"properties\":{"
        + "\"prompt\":{\"type\":\"string\",\"description\":\"What the story should be, in the operator's "
        + "words.\"}"
        + "},\"required\":[\"prompt\"],\"additionalProperties\":false}";

    /**
     * The story writer.
     */
    private final StoryWriterPort writer;

    /**
     * Creates the tool.
     *
     * @param port   The server port.
     * @param writer The story writer.
     */
    public CreateStoryTool(StoryToolPort port, StoryWriterPort writer) {
        super(port, NAME, StoryTools.WRITE_PERMISSION, DESCRIPTION, SCHEMA, true);
        this.writer = writer;
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        return StoryTools.ifMayWrite(port, caller, () -> {
            String prompt = ToolArguments.text(arguments, "prompt");
            if (prompt.isEmpty()) {
                return CompletableFuture.completedFuture("Error: 'prompt' must say what the story should be.");
            }
            return writer.write(prompt, caller).exceptionally(CreateStoryTool::failure);
        });
    }

    /**
     * Turns a failed request into the answer the AI gets.
     *
     * @param ex Why it failed.
     * @return The answer.
     */
    private static String failure(Throwable ex) {
        Throwable cause = (ex instanceof CompletionException && ex.getCause() != null) ? ex.getCause() : ex;
        return "Error: The story could not be written: " + cause.getMessage();
    }
}
