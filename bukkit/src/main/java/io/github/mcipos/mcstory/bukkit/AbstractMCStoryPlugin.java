package io.github.mcipos.mcstory.bukkit;

import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcipos.mcstory.api.StoryArchive;
import io.github.mcipos.mcstory.api.storage.IStoryStore;
import io.github.mcipos.mcstory.bukkit.bridge.AgentIntegration;
import io.github.mcipos.mcstory.bukkit.config.StoryConfig;
import io.github.mcipos.mcstory.bukkit.scheduler.PlatformScheduler;
import io.github.mcipos.mcstory.bukkit.scheduler.Schedulers;
import io.github.mcipos.mcstory.common.ArchiveService;
import io.github.mcipos.mcstory.common.chronicle.EventQueue;
import io.github.mcipos.mcstory.common.storage.StoryStores;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;


/**
 * Shared bootstrap for every platform plugin entry point.
 * <p>
 * This class holds the enable and disable order, which is identical across
 * SpigotMC, PaperMC, and Folia. Each platform module supplies only its
 * scheduler via {@link #createScheduler()} and extends this class with a
 * concrete entry point.
 * </p>
 * <p>
 * The listener and command wiring lives in {@link ListenerRegistrar}, the
 * {@code /story status} lines in {@link StatusReport}, storage start-up in
 * {@link StoryStorage}, and the MCAgents side (tools and the chronicler) in
 * {@link AgentIntegration}.
 * </p>
 */
public abstract class AbstractMCStoryPlugin extends JavaPlugin {

    /**
     * Brings storage up and tracks whether it has finished.
     */
    private final StoryStorage storage = new StoryStorage(this);

    /**
     * The archive service; null until enabled.
     */
    private ArchiveService archive;

    /**
     * The MCAgents tools and the chronicler; null until enabled.
     */
    private AgentIntegration agentIntegration;

    /**
     * Supplies the platform specific scheduler installed during {@link #onEnable()}.
     *
     * @return the scheduler implementation for this platform.
     */
    protected abstract PlatformScheduler createScheduler();

    /**
     * Boots the plugin: reads the configuration, opens storage, and registers
     * the archive service, the listeners, the AI tools and the command.
     */
    @Override
    public void onEnable() {
        Schedulers.set(createScheduler());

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

        IStoryStore store;
        try {
            store = storage.open(config.databaseType());
        } catch (IllegalArgumentException e) {
            getLogger().severe(e.getMessage() + " (supported: " + StoryStores.SUPPORTED + "). Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        archive = new ArchiveService(store, new EventQueue(config.chronicle().queueCapacity()));
        getServer().getServicesManager().register(StoryArchive.class, archive, this, ServicePriority.Normal);
        ListenerRegistrar.registerListeners(this, archive, config.capture());
        storage.start(store, StoryStores.normalize(config.databaseType()));

        AgentIntegration integration = AgentIntegration.start(this, archive, config, storage::isReady);
        agentIntegration = integration;
        EventQueue queue = archive.queue();
        ListenerRegistrar.registerCommand(this, archive,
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
        if (archive != null) {
            archive.store().shutdown();
            archive = null;
        }
        getLogger().info("MCStory has been disabled!");
    }
}
