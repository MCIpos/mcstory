package io.github.mcipos.mcstory.tools;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The MCStory tool set: its MCAgents category, the tools by role, and the
 * write-permission check every writing tool shares.
 */
public final class StoryTools {

    /**
     * The MCAgents category every MCStory tool is filed under.
     */
    public static final String CATEGORY_ID = "mcstory";

    /**
     * What the category holds, as shown to the AI.
     */
    public static final String CATEGORY_DESCRIPTION =
        "The server's story archive: read, record and update lore about players and the world, and award achievements.";

    /**
     * The source a story gets when the AI names none.
     */
    public static final String DEFAULT_SOURCE = "mcstory";

    /**
     * The node a player needs before an agent acting for them may write the
     * archive; the write tools name it so MCAgents only offers them to holders.
     */
    public static final String WRITE_PERMISSION = "mcipos.mcstory.agent.write";

    /**
     * The answer a caller gets when it may not write.
     */
    static final String WRITE_DENIED = "Error: Only the server, operators, or holders of "
        + "mcipos.mcstory.agent.write may write to the story archive.";

    /**
     * The answer a write gets when the store refused it.
     */
    static final String WRITE_FAILED = "Error: The story archive could not be written right now.";

    /**
     * The answer a tool gets when no story has the id it named.
     */
    static final String STORY_NOT_FOUND = "Error: No story in the archive has that id.";

    /**
     * The categories every tool is listed under.
     */
    static final List<String> CATEGORIES = List.of(CATEGORY_ID);

    /**
     * Prevents instantiation: this class holds static members only.
     */
    private StoryTools() {
    }

    /**
     * Builds every tool, for registration with MCAgents.
     *
     * @param port   The server port.
     * @param writer The story writer behind {@code mcstory_create_story}.
     * @return The tools.
     */
    public static List<PluginTool> all(StoryToolPort port, StoryWriterPort writer) {
        return List.of(new RecordStoryTool(port), new UpdateStoryTool(port), new CreateStoryTool(port, writer),
            new AwardAchievementTool(port), new RecentStoriesTool(port), new GetStoryTool(port),
            new MyAchievementsTool(port));
    }

    /**
     * Builds the tools MCStory's own agent writes a requested story with. It
     * never gets {@code mcstory_create_story}, so it cannot ask itself.
     *
     * @param port The server port.
     * @return The story writers and readers.
     */
    public static List<PluginTool> writer(StoryToolPort port) {
        return List.of(new RecordStoryTool(port), new UpdateStoryTool(port), new RecentStoriesTool(port),
            new GetStoryTool(port));
    }

    /**
     * Builds the tools MCStory's own chronicler writes with.
     *
     * @param port The server port.
     * @return The writing tools, plus the recent-stories reader for context.
     */
    public static List<PluginTool> chronicler(StoryToolPort port) {
        return List.of(new RecordStoryTool(port), new AwardAchievementTool(port), new RecentStoriesTool(port));
    }

    /**
     * Reads the {@code story_id} argument.
     *
     * @param arguments The arguments.
     * @return The id, or empty when it is missing or not a UUID.
     */
    static Optional<UUID> storyId(Map<String, Object> arguments) {
        try {
            return Optional.of(UUID.fromString(Arguments.text(arguments, "story_id")));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /**
     * Checks that a caller may write, answering with the refusal when not.
     *
     * @param port   The server port.
     * @param caller The caller.
     * @return A future holding the refusal, or empty when the write may go ahead.
     */
    static CompletableFuture<Optional<String>> requireWrite(StoryToolPort port, ToolCaller caller) {
        if (caller == null || (!caller.isServer() && caller.playerUuid().isEmpty())) {
            return CompletableFuture.completedFuture(Optional.of(WRITE_DENIED));
        }
        return port.mayWrite(caller)
            .thenApply(allowed -> Boolean.TRUE.equals(allowed) ? Optional.<String>empty() : Optional.of(WRITE_DENIED))
            .exceptionally(ex -> Optional.of(WRITE_DENIED));
    }
}
