package io.github.mcipos.mcstory.bukkit;

import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformSchedulers;
import io.github.mcipos.mcstory.api.storage.IStoryStore;
import io.github.mcipos.mcstory.bukkit.bridge.AgentIntegration;
import io.github.mcipos.mcstory.bukkit.config.StoryConfig;
import io.github.mcipos.mcstory.common.MCStoryProvider;
import io.github.mcipos.mcstory.common.chronicle.EventQueue;
import io.github.mcipos.mcstory.common.storage.StoryStores;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * MCStory's entry point on SpigotMC, PaperMC and Folia: the enable and disable
 * order of its parts.
 */
public final class MCStoryPlugin extends JavaPlugin {

    /**
     * Brings storage up and tracks whether it has finished.
     */
    private final StoryStorage storage = new StoryStorage(this);

    /**
     * The open archive store; null until enabled.
     */
    private IStoryStore store;

    /**
     * The MCAgents tools and the chronicler; null until enabled.
     */
    private AgentIntegration agentIntegration;

    /**
     * Boots the plugin: reads the configuration, opens storage, and registers
     * the API, the listeners, the AI tools and the command.
     */
    @Override
    public void onEnable() {
        // Only config.yml is written up front: the enable flag lives in it,
        // and a disabled plugin never creates its database.
        saveDefaultConfig();
        StoryConfig config = StoryConfig.read(getConfig());
        if (!config.enabled()) {
            getLogger().warning("Plugin is disabled in config.yml. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        AgentsSettings agents = config.agents();
        getLogger().info("AI agent model: " + (agents.globalModel(Modality.TEXT)
            ? "global (MCAgents)" : agents.model(Modality.TEXT)));

        try {
            store = storage.open(config.databaseType());
        } catch (IllegalArgumentException e) {
            getLogger().severe(e.getMessage() + " (supported: " + StoryStores.SUPPORTED + "). Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        EventQueue queue = new EventQueue(config.chronicle().queueCapacity());
        MCStoryProvider provider = new MCStoryProvider(store, queue);
        getServer().getServicesManager().register(MCStoryProvider.class, provider, this, ServicePriority.Normal);
        ListenerRegistrar.registerListeners(this, provider, config.capture());
        PlatformScheduler scheduler = PlatformSchedulers.create(this);
        storage.start(scheduler, store, StoryStores.normalize(config.databaseType()));

        AgentIntegration integration = AgentIntegration.start(this, scheduler, provider, queue,
            config, storage::isReady);
        agentIntegration = integration;
        ListenerRegistrar.registerCommand(this, provider,
            () -> StatusReport.lines(config.databaseType(), storage.isReady(), queue, integration),
            integration.writer());
        getLogger().info("MCStory has been enabled!");
    }

    /**
     * Shuts the plugin down: stops the chronicler and the retries, withdraws
     * the service, and closes storage.
     */
    @Override
    public void onDisable() {
        if (agentIntegration != null) {
            agentIntegration.stop();
            agentIntegration = null;
        }
        storage.cancelRetries();
        getServer().getServicesManager().unregisterAll(this);
        if (store != null) {
            store.shutdown();
            store = null;
        }
        getLogger().info("MCStory has been disabled!");
    }
}
