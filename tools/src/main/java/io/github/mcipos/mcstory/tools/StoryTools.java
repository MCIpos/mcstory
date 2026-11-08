package io.github.mcipos.mcstory.tools;

import java.util.List;
import java.util.Optional;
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
        "The server's story archive: read and record lore about players and the world, and award achievements.";

    /**
     * The source a story gets when the AI names none.
     */
    public static final String DEFAULT_SOURCE = "mcstory";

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
     * @param port The server port.
     * @return The tools.
     */
    public static List<PluginTool> all(StoryToolPort port) {
        return List.of(new RecordStoryTool(port), new AwardAchievementTool(port), new RecentStoriesTool(port),
            new MyAchievementsTool(port));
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
