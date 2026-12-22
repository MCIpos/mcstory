package io.github.mcipos.mcstory.bukkit.config;

import io.github.mcipos.mcstory.bukkit.config.AgentsSettings.Modality;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Proves the shipped {@code config.yml} is off, on SQLite, and defers every
 * agent value to {@code global}.
 */
class DefaultConfigTest {

    /**
     * The shipped file, from this module's directory.
     */
    private static final Path CONFIG = Path.of("..", "platforms", "engine", "src", "main", "resources", "config.yml");

    @Test
    void shipsDisabledOnSqliteWithEveryAgentValueGlobal() {
        StoryConfig config = StoryConfig.read(YamlConfiguration.loadConfiguration(CONFIG.toFile()));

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
