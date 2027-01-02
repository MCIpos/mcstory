package io.github.mcipos.mcstory.bukkit.permission;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcipos.mcstory.tools.StoryToolPort;
import io.github.mcipos.mcstory.tools.StoryTools;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

/**
 * Proves {@code plugin.yml} declares every node {@link Permissions} and the AI
 * tools name, and only those, and that the wildcards grant them.
 */
class PermissionsTest {

    /**
     * The shipped descriptor, from this module's directory.
     */
    private static final Path DESCRIPTOR =
        Path.of("src", "main", "resources", "plugin.yml");

    /**
     * The wildcard node.
     */
    private static final String WILDCARD = "mcipos.mcstory.*";

    /**
     * What MCLibs checks for the AI subcommands the settings tools and the log.
     */
    private static final Set<String> AI_NODES = Set.of("mcipos.mcstory.command.ask",
        "mcipos.mcstory.command.chat", "mcipos.mcstory.command.settings", "mcipos.mcstory.command.log");

    /**
     * The prefix of the AI tool nodes, which MCAgents reads and every player holds by default.
     */
    private static final String TOOL_PREFIX = StoryTools.READ_PERMISSION_PREFIX;

    @Test
    void theDescriptorDeclaresExactlyTheCheckedNodes() throws Exception {
        // Permission nodes contain dots, so the path separator must be something else.
        YamlConfiguration yml = new YamlConfiguration();
        yml.options().pathSeparator('/');
        yml.loadFromString(Files.readString(DESCRIPTOR));
        ConfigurationSection permissions = yml.getConfigurationSection("permissions");
        assertNotNull(permissions);

        Set<String> declared = new HashSet<>(permissions.getKeys(false));
        declared.remove(WILDCARD);
        Set<String> toolNodes = StoryTools.all(mock(StoryToolPort.class), (request, asker) -> null).stream()
            .map(AgentTool::getPermission)
            .filter(node -> node.startsWith(TOOL_PREFIX))
            .collect(Collectors.toSet());
        assertEquals(toolNodes, permissions.getConfigurationSection(TOOL_PREFIX + "*/children").getKeys(false));
        for (String node : toolNodes) {
            assertEquals("true", permissions.getString(node + "/default"), node);
        }
        assertTrue(declared.removeAll(toolNodes) && declared.remove(TOOL_PREFIX + "*"));
        assertTrue(declared.removeAll(AI_NODES));
        assertEquals(Set.copyOf(Permissions.ALL), declared);

        ConfigurationSection children = permissions.getConfigurationSection(WILDCARD + "/children");
        assertNotNull(children);
        Set<String> childNodes = new HashSet<>(children.getKeys(false));
        assertTrue(childNodes.remove(TOOL_PREFIX + "*"));
        assertTrue(childNodes.removeAll(AI_NODES));
        assertEquals(Set.copyOf(Permissions.ALL), childNodes);
    }
}
