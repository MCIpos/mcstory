package io.github.mcipos.mcstory.bukkit.config;

import io.github.mcipos.mcstory.bukkit.config.AgentsSettings.Modality;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Proves the shipped {@code config.yml} copies are one file, and that it
 * ships every agent value as {@code global}.
 */
class DefaultConfigTest {

    /**
     * The platform modules that ship a {@code config.yml}.
     */
    private static final List<String> PLATFORMS = List.of("spigotmc", "papermc", "foliamc");

    /**
     * Finds a platform's copy from this module's directory.
     *
     * @param platform The platform module.
     * @return The path.
     */
    private static Path copy(String platform) {
        return Path.of("..", "platforms", platform, "src", "main", "resources", "config.yml");
    }

    @Test
    void everyPlatformShipsTheSameFile() throws IOException {
        String first = Files.readString(copy(PLATFORMS.get(0)));
        for (String platform : PLATFORMS) {
            assertEquals(first, Files.readString(copy(platform)), platform);
        }
    }

    @Test
    void shipsDisabledOnSqliteWithEveryAgentValueGlobal() {
        StoryConfig config = StoryConfig.read(YamlConfiguration.loadConfiguration(copy("papermc").toFile()));

        assertFalse(config.enabled());
        assertEquals("sqlite", config.databaseType());
        assertTrue(config.chronicle().enabled());
        assertEquals(300, config.chronicle().intervalSeconds());
        assertTrue(config.agents().globalToken());
        for (Modality modality : Modality.values()) {
            assertTrue(config.agents().globalModel(modality), modality.key());
        }
    }

    @Test
    void keepsChronicleValuesInRange() {
        StoryConfig.Chronicle chronicle = new StoryConfig.Chronicle(true, 1, 1_000, 5);
        assertEquals(10, chronicle.intervalSeconds());
        assertEquals(200, chronicle.batchSize());
        assertEquals(200, chronicle.queueCapacity());
    }
}
