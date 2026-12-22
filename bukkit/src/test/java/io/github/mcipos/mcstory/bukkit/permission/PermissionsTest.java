package io.github.mcipos.mcstory.bukkit.permission;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Proves every node {@link Permissions} names is declared, and only those,
 * in {@code plugin.yml}, and that the wildcard grants them all.
 */
class PermissionsTest {

    /**
     * The shipped descriptor, from this module's directory.
     */
    private static final Path DESCRIPTOR =
        Path.of("..", "platforms", "engine", "src", "main", "resources", "plugin.yml");

    /**
     * The wildcard node.
     */
    private static final String WILDCARD = "mcipos.mcstory.*";

    /**
     * The prefix of the AI tool nodes, which MCAgents reads and every player holds by default.
     */
    private static final String TOOL_PREFIX = "mcipos.mcstory.tool.";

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
        for (String node : declared) {
            if (node.startsWith(TOOL_PREFIX)) {
                assertEquals("true", permissions.getString(node + "/default"), node);
            }
        }
        declared.removeIf(node -> node.startsWith(TOOL_PREFIX));
        assertEquals(Set.copyOf(Permissions.ALL), declared);

        ConfigurationSection children = permissions.getConfigurationSection(WILDCARD + "/children");
        assertNotNull(children);
        Set<String> childNodes = new HashSet<>(children.getKeys(false));
        assertTrue(childNodes.remove(TOOL_PREFIX + "*"));
        assertEquals(Set.copyOf(Permissions.ALL), childNodes);
    }
}
