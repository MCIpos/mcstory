package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcengine.mclibs.common.agent.ToolArguments;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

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
     * The start of the node of a tool that only reads; the tool's name follows.
     */
    public static final String READ_PERMISSION_PREFIX = "mcipos.mcstory.tool.";

    /**
     * The node a player needs before an agent acting for them may write the
     * archive; the write tools name it so MCAgents only offers them to holders.
     */
    public static final String WRITE_PERMISSION = "mcipos.mcstory.agent.write";

    /**
     * The answer a caller gets when it may not write.
     */
    public static final String DELETE_STORY_PERMISSION = "mcipos.mcstory.agent.delete_story";

    public static final String DELETE_ACHIEVEMENT_PERMISSION = "mcipos.mcstory.agent.delete_achievement";

    public static final String RETITLE_ACHIEVEMENT_PERMISSION = "mcipos.mcstory.agent.retitle_achievement";

    static final String ACHIEVEMENT_NOT_FOUND = "Error: No achievement has that key.";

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
    public static List<AgentTool> all(StoryToolPort port, StoryWriterPort writer) {
        return List.of(new RecordStoryTool(port), new UpdateStoryTool(port), new CreateStoryTool(port, writer),
            new AwardAchievementTool(port), new RecentStoriesTool(port), new GetStoryTool(port),
            new MyAchievementsTool(port), new DeleteStoryTool(port), new DeleteAchievementTool(port),
            new RetitleAchievementTool(port));
    }

    /**
     * Builds the tools MCStory's own agent writes a requested story with. It
     * never gets {@code mcstory_create_story}, so it cannot ask itself.
     *
     * @param port The server port.
     * @return The story writers and readers.
     */
    public static List<AgentTool> writer(StoryToolPort port) {
        return List.of(new RecordStoryTool(port, false), new UpdateStoryTool(port, false), new RecentStoriesTool(port),
            new GetStoryTool(port));
    }

    /**
     * Builds the tools MCStory's own chronicler writes one batch with. No person
     * is there to confirm a call; the batch limits what they can do.
     *
     * @param batch The batch.
     * @return The writing tools, plus the recent-stories reader for context.
     */
    public static List<AgentTool> chronicler(ChronicleBatch batch) {
        return List.of(new RecordStoryTool(batch, false), new AwardAchievementTool(batch, false),
            new RecentStoriesTool(batch));
    }

    /**
     * Reads the {@code story_id} argument.
     *
     * @param arguments The arguments.
     * @return The id, or empty when it is missing or not a UUID.
     */
    static Optional<UUID> storyId(Map<String, Object> arguments) {
        try {
            return Optional.of(UUID.fromString(ToolArguments.text(arguments, "story_id")));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /**
     * Runs a write when the caller may write, and answers with the refusal when not.
     *
     * @param port   The server port.
     * @param caller The caller.
     * @param write  The write.
     * @return A future holding the write's answer, or the refusal.
     */
    /** Runs a change of stored data for a caller who holds its node. */
    static CompletableFuture<String> ifMay(StoryToolPort port, ToolCaller caller, String permission,
                                           Supplier<CompletableFuture<String>> change) {
        if (caller == null) {
            return CompletableFuture.completedFuture("Error: You may not use this tool.");
        }
        return port.may(caller, permission)
            .thenCompose(allowed -> Boolean.TRUE.equals(allowed) ? change.get()
                : CompletableFuture.completedFuture("Error: You may not use this tool; it needs " + permission + "."))
            .exceptionally(ex -> WRITE_FAILED);
    }

    static CompletableFuture<String> ifMayWrite(StoryToolPort port, ToolCaller caller,
                                                Supplier<CompletableFuture<String>> write) {
        if (caller == null || (!caller.isServer() && caller.playerUuid().isEmpty())) {
            return CompletableFuture.completedFuture(WRITE_DENIED);
        }
        return port.mayWrite(caller)
            .exceptionally(ex -> false)
            .thenCompose(allowed -> Boolean.TRUE.equals(allowed) ? write.get()
                : CompletableFuture.completedFuture(WRITE_DENIED));
    }
}
