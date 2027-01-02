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
     * {@code /story achievements}: read one's own achievements.
     */
    public static final String COMMAND_ACHIEVEMENTS = "mcipos.mcstory.command.achievements";

    /**
     * {@code /story achievements <player>}: read another player's achievements.
     */
    public static final String COMMAND_ACHIEVEMENTS_OTHERS = "mcipos.mcstory.command.achievements.others";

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

    /**
     * {@code /story deleteachievement <key>}: delete an achievement and its awards.
     */
    public static final String COMMAND_DELETE_ACHIEVEMENT = "mcipos.mcstory.command.deleteachievement";

    /**
     * {@code /story retitle <key> <title>}: rename an achievement.
     */
    public static final String COMMAND_RETITLE = "mcipos.mcstory.command.retitle";

    /**
     * Every node above, for the descriptor test.
     */
    public static final List<String> ALL = List.of(COMMAND_USE, COMMAND_RECENT, COMMAND_ACHIEVEMENTS,
        COMMAND_ACHIEVEMENTS_OTHERS, COMMAND_CREATE, COMMAND_STATUS, COMMAND_VERSION, AGENT_WRITE, COMMAND_DELETE,
        COMMAND_DELETE_ACHIEVEMENT, COMMAND_RETITLE, StoryTools.DELETE_STORY_PERMISSION,
        StoryTools.DELETE_ACHIEVEMENT_PERMISSION, StoryTools.RETITLE_ACHIEVEMENT_PERMISSION);

    /**
     * Prevents instantiation: this class holds constants only.
     */
    private Permissions() {
    }
}
