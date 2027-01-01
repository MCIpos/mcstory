package io.github.mcipos.mcstory.bukkit;

import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcengine.mclibs.bukkit.log.PluginLogs;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformSchedulers;
import io.github.mcengine.mclibs.bukkit.settings.PluginSettings;
import io.github.mcipos.mcstory.api.storage.IStoryStore;
import io.github.mcipos.mcstory.bukkit.bridge.AgentIntegration;
import io.github.mcipos.mcstory.bukkit.config.StoryConfig;
import io.github.mcipos.mcstory.common.MCStoryProvider;
import io.github.mcipos.mcstory.common.StoryLogEntries;
import io.github.mcipos.mcstory.common.chronicle.EventQueue;
import io.github.mcipos.mcstory.common.storage.StoryStores;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * MCStory's start and stop on SpigotMC, PaperMC and Folia: the enable and disable
 * order of its parts.
 */
final class MCStoryLifecycle {

    private final JavaPlugin plugin;

    /**
     * Brings storage up and tracks whether it has finished.
     */
    private final StoryStorage storage;

    /**
     * The open archive store; null until enabled.
     */
    private IStoryStore store;

    /**
     * The MCAgents tools and the chronicler; null until enabled.
     */
    private AgentIntegration agentIntegration;

    /**
     * @param plugin The plugin this starts and stops.
     */
    MCStoryLifecycle(JavaPlugin plugin) {
        this.plugin = plugin;
        this.storage = new StoryStorage(plugin);
    }

    /**
     * Boots the plugin: reads the configuration, opens storage, and registers
     * the API, the listeners, the AI tools and the command.
     */
    void start() {
        PluginSettings.load(plugin, DefaultSettings.YAML);
        StoryConfig config = StoryConfig.read(plugin.getConfig());

        AgentsSettings agents = config.agents();
        plugin.getLogger().info("AI agent model: " + (agents.globalModel(Modality.TEXT)
            ? "global (MCAgents)" : agents.model(Modality.TEXT)));

        try {
            store = PluginLogs.of(plugin).observe(IStoryStore.class, storage.open(config.databaseType()),
                StoryLogEntries::describe);
        } catch (IllegalArgumentException e) {
            plugin.getLogger().severe(e.getMessage() + " (supported: " + StoryStores.SUPPORTED + "). Disabling...");
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }

        EventQueue queue = new EventQueue(config.chronicle().queueCapacity());
        MCStoryProvider provider = new MCStoryProvider(store, queue);
        plugin.getServer().getServicesManager().register(MCStoryProvider.class, provider, plugin, ServicePriority.Normal);
        ListenerRegistrar.registerListeners(plugin, provider, config.capture());
        PlatformScheduler scheduler = PlatformSchedulers.create(plugin);
        storage.start(scheduler, store, StoryStores.normalize(config.databaseType()));

        AgentIntegration integration = AgentIntegration.start(plugin, scheduler, provider, queue,
            config, storage::isReady);
        agentIntegration = integration;
        ListenerRegistrar.registerCommand(plugin, provider,
            () -> StatusReport.lines(config.databaseType(), storage.isReady(), queue, integration),
            integration.writer());
        plugin.getLogger().info("MCStory has been enabled!");
    }

    /**
     * Shuts the plugin down: stops the chronicler and the retries, withdraws
     * the service, and closes storage.
     */
    void stop() {
        if (agentIntegration != null) {
            agentIntegration.stop();
            agentIntegration = null;
        }
        storage.cancelRetries();
        plugin.getServer().getServicesManager().unregisterAll(plugin);
        if (store != null) {
            store.shutdown();
            store = null;
        }
        plugin.getLogger().info("MCStory has been disabled!");
    }
}
