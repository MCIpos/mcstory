package io.github.mcipos.mcstory.bukkit.config;

import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.bukkit.agent.AgentsConfig;
import org.bukkit.configuration.ConfigurationSection;

/**
 * {@code config.yml} as typed values, read once on enable.
 *
 * @param enabled        {@code enable}: whether the plugin runs at all.
 * @param databaseType   {@code database.type}, as written.
 * @param chronicle      The {@code chronicle} block.
 * @param capture        The {@code capture} block.
 * @param agents         The {@code agents} block.
 */
public record StoryConfig(boolean enabled, String databaseType, Chronicle chronicle, Capture capture,
                          AgentsSettings agents) {

    /**
     * How raw events are batched for the agent.
     *
     * @param enabled         {@code chronicle.enabled}: whether the agent writes stories.
     * @param intervalSeconds {@code chronicle.interval_seconds}: how often a batch is written, at least 10.
     * @param batchSize       {@code chronicle.batch_size}: the most events per batch, 1 to 200.
     * @param queueCapacity   {@code chronicle.queue_capacity}: the most events waiting, at least the batch size.
     */
    public record Chronicle(boolean enabled, int intervalSeconds, int batchSize, int queueCapacity) {

        /**
         * Keeps the values in range.
         */
        public Chronicle {
            intervalSeconds = Math.max(10, intervalSeconds);
            batchSize = Math.clamp(batchSize, 1, 200);
            queueCapacity = Math.max(batchSize, queueCapacity);
        }
    }

    /**
     * Which server events MCStory reports to itself.
     *
     * @param advancements {@code capture.advancements}: completed advancements, recipes excluded.
     * @param deaths       {@code capture.deaths}: player deaths.
     * @param firstJoins   {@code capture.first_joins}: a player's first visit.
     */
    public record Capture(boolean advancements, boolean deaths, boolean firstJoins) {
    }

    /**
     * Reads the configuration.
     *
     * @param config The root of {@code config.yml}.
     * @return The values, with defaults for anything missing.
     */
    public static StoryConfig read(ConfigurationSection config) {
        return new StoryConfig(
            config.getBoolean("enable", false),
            config.getString("database.type", "sqlite"),
            new Chronicle(
                config.getBoolean("chronicle.enabled", true),
                config.getInt("chronicle.interval_seconds", 300),
                config.getInt("chronicle.batch_size", 25),
                config.getInt("chronicle.queue_capacity", 500)),
            new Capture(
                config.getBoolean("capture.advancements", true),
                config.getBoolean("capture.deaths", true),
                config.getBoolean("capture.first_joins", true)),
            AgentsConfig.read(config));
    }
}
