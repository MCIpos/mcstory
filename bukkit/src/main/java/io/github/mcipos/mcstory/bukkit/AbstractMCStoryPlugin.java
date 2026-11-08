package io.github.mcipos.mcstory.bukkit;

import io.github.mcipos.mcstory.api.StoryArchive;
import io.github.mcipos.mcstory.api.storage.IStoryStore;
import io.github.mcipos.mcstory.bukkit.bridge.AgentIntegration;
import io.github.mcipos.mcstory.bukkit.command.StoryCommand;
import io.github.mcipos.mcstory.bukkit.config.AgentsSettings;
import io.github.mcipos.mcstory.bukkit.config.MCAgentsGlobal;
import io.github.mcipos.mcstory.bukkit.config.StoryConfig;
import io.github.mcipos.mcstory.bukkit.listeners.AdvancementListener;
import io.github.mcipos.mcstory.bukkit.listeners.DeathListener;
import io.github.mcipos.mcstory.bukkit.listeners.FirstJoinListener;
import io.github.mcipos.mcstory.bukkit.scheduler.PlatformScheduler;
import io.github.mcipos.mcstory.bukkit.scheduler.Schedulers;
import io.github.mcipos.mcstory.common.ArchiveService;
import io.github.mcipos.mcstory.common.chronicle.EventQueue;
import io.github.mcipos.mcstory.common.storage.StoryStores;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared bootstrap for every platform plugin entry point.
 * <p>
 * The enable/disable lifecycle, config loading, storage, listeners, the
 * command and the public {@link StoryArchive} service are identical across
 * SpigotMC, PaperMC, and Folia. Each platform module supplies only its
 * scheduler via {@link #createScheduler()} and extends this class with a
 * concrete entry point.
 * </p>
 * <p>
 * The MCAgents side (tools and the chronicler) lives in {@link AgentIntegration}.
 * </p>
 */
public abstract class AbstractMCStoryPlugin extends JavaPlugin {

    /**
     * Brings storage up and tracks whether it has finished.
     */
    private final StoryStorage storage = new StoryStorage(this);

    /**
     * {@code config.yml}, read on enable.
     */
    private volatile StoryConfig config;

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
     * the archive service, the listeners and the command.
     */
    @Override
    public void onEnable() {
        Schedulers.set(createScheduler());

        // Only config.yml is written up front: the enable flag lives in it,
        // and a disabled plugin never creates its database.
        saveDefaultConfig();
        config = StoryConfig.read(getConfig());
        if (!config.enabled()) {
            getLogger().warning("Plugin is disabled in config.yml. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        AgentsSettings agents = config.agents();
        getLogger().info("AI agent model: " + (agents.globalModel(AgentsSettings.Modality.TEXT)
            ? "global (MCAgents)" : agents.model(AgentsSettings.Modality.TEXT)));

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
        registerListeners();
        registerCommand();
        storage.start(store, StoryStores.normalize(config.databaseType()));

        // Optional: expose the story tools to MCAgents and run the chronicler
        // when it is installed. Reflective, so MCStory runs unchanged without it.
        agentIntegration = AgentIntegration.start(this, archive);
        getLogger().info("MCStory has been enabled!");
    }

    /**
     * Shuts the plugin down: stops the retries, withdraws the service, and
     * closes storage.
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

    /**
     * Gets the configuration read on enable.
     *
     * @return The configuration, or null before enable.
     */
    public StoryConfig getStoryConfig() {
        return config;
    }

    /**
     * Gets the archive service.
     *
     * @return The service, or null while disabled.
     */
    public ArchiveService getArchive() {
        return archive;
    }

    /**
     * Reports whether storage has been initialized.
     *
     * @return True once the store answered.
     */
    public boolean isStorageReady() {
        return storage.isReady();
    }

    /**
     * Gets the {@code agents} block as configured, with {@code global} values
     * left unresolved.
     *
     * @return The agents settings read on enable.
     */
    public AgentsSettings getAgentsSettings() {
        return config == null ? new AgentsSettings(null, null) : config.agents();
    }

    /**
     * Gets the AI model this plugin's agent work runs on: {@code agents.text},
     * or MCAgents' own when it is {@code global}.
     *
     * @return The model id, blank when it is global and MCAgents has none.
     */
    public String getAgentsModel() {
        return getAgentsSettings().resolveModel(AgentsSettings.Modality.TEXT, new MCAgentsGlobal());
    }

    /**
     * Gets the OpenRouter API key this plugin's agent work runs on:
     * {@code agents.token}, or MCAgents' own when it is {@code global}.
     *
     * @return The key, blank when it is global and MCAgents has none.
     */
    public String getAgentsToken() {
        return getAgentsSettings().resolveToken(new MCAgentsGlobal());
    }

    /**
     * Builds the {@code /story status} lines.
     *
     * @return The lines.
     */
    protected List<String> statusLines() {
        List<String> lines = new ArrayList<>();
        ArchiveService current = archive;
        lines.add("Storage: " + StoryStores.normalize(config.databaseType())
            + (storage.isReady() ? " (ready)" : " (connecting)"));
        if (current != null) {
            lines.add("Events waiting: " + current.queue().size() + ", dropped: " + current.queue().dropped());
        }
        String model = getAgentsModel();
        lines.add("Agent model: " + (model.isBlank() ? "none" : model));
        AgentIntegration integration = agentIntegration;
        if (integration != null) {
            lines.addAll(integration.statusLines());
        }
        return lines;
    }

    /**
     * Registers the listeners the {@code capture} block turns on.
     */
    private void registerListeners() {
        PluginManager manager = getServer().getPluginManager();
        StoryConfig.Capture capture = config.capture();
        if (capture.advancements()) {
            manager.registerEvents(new AdvancementListener(archive), this);
        }
        if (capture.deaths()) {
            manager.registerEvents(new DeathListener(archive), this);
        }
        if (capture.firstJoins()) {
            manager.registerEvents(new FirstJoinListener(archive), this);
        }
    }

    /**
     * Registers {@code /story}.
     */
    private void registerCommand() {
        PluginCommand command = getCommand("story");
        if (command == null) {
            getLogger().warning("The story command is missing from plugin.yml.");
            return;
        }
        StoryCommand executor = new StoryCommand(archive, this::statusLines);
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }
}
