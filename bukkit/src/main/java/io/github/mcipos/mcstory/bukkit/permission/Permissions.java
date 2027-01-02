package io.github.mcipos.mcstory.bukkit.permission;

import io.github.mcipos.mcstory.tools.StoryTools;

import java.util.List;

/**
 * Every permission node MCStory checks. Each is declared in
 * {@code plugin.yml}, which {@code PermissionsTest} verifies.
 */
public final class Permissions {

    /**
     * {@code /story} itself and {@code /story help}.
     */
    public static final String COMMAND_USE = "mcipos.mcstory.command.use";

    /**
     * {@code /story recent}: read the newest stories.
     */
    public static final String COMMAND_RECENT = "mcipos.mcstory.command.recent";

    /**
     * {@code /story create <prompt>}: have MCStory's agent add or update a story.
     */
    public static final String COMMAND_CREATE = "mcipos.mcstory.command.create";

    /**
     * {@code /story status}: storage, queue and agent state.
     */
    public static final String COMMAND_STATUS = "mcipos.mcstory.command.status";

    /**
     * {@code /story version check}: checks for a newer version.
     */
    public static final String COMMAND_VERSION = "mcipos.mcstory.command.version";

    /**
     * The AI tools that write to the archive.
     */
    public static final String AGENT_WRITE = "mcipos.mcstory.agent.write";

    /**
     * {@code /story delete <id>}: delete a story.
     */
    public static final String COMMAND_DELETE = "mcipos.mcstory.command.delete";

    /** Lets the AI list the stories about any player. */
    public static final String PLAYER_STORIES = StoryTools.READ_PERMISSION_PREFIX + "mcstory_get_player_stories";

    /**
     * Every node above, for the descriptor test.
     */
    public static final List<String> ALL = List.of(COMMAND_USE, COMMAND_RECENT, COMMAND_CREATE, COMMAND_STATUS, COMMAND_VERSION, AGENT_WRITE, COMMAND_DELETE, PLAYER_STORIES,
        StoryTools.DELETE_STORY_PERMISSION);

    /**
     * Prevents instantiation: this class holds constants only.
     */
    private Permissions() {
    }
}
