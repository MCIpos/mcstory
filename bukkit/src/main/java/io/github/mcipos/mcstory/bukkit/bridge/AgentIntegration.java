package io.github.mcipos.mcstory.bukkit.bridge;

import io.github.mcipos.mcstory.bukkit.AbstractMCStoryPlugin;
import io.github.mcipos.mcstory.bukkit.chronicle.Chronicler;
import io.github.mcipos.mcstory.bukkit.chronicle.StoryWriter;
import io.github.mcipos.mcstory.bukkit.config.StoryConfig;
import io.github.mcipos.mcstory.common.ArchiveService;
import io.github.mcipos.mcstory.common.account.PlayerAccounts;
import io.github.mcipos.mcstory.tools.StoryTools;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything MCStory does with MCAgents, started and stopped as one: binding,
 * registering the tools for every agent, and the chronicler.
 *
 * <p>Safe degradation: without MCAgents one warning is logged, nothing is
 * registered, and the archive, the listeners and {@code /story} keep working;
 * events wait in the queue and {@code /story create} answers that MCAgents is
 * not available.</p>
 */
public final class AgentIntegration {

    /**
     * The binding to MCAgents.
     */
    private final MCAgentsBridge bridge;

    /**
     * The tool names MCAgents accepted.
     */
    private final List<String> registered;

    /**
     * The chronicler; null when {@code chronicle.enabled} is false.
     */
    private final Chronicler chronicler;

    /**
     * Writes stories on request.
     */
    private final StoryWriter writer;

    /**
     * Creates the integration.
     *
     * @param bridge     The binding.
     * @param registered The tool names MCAgents accepted.
     * @param chronicler The chronicler, or null.
     * @param writer     The story writer.
     */
    private AgentIntegration(MCAgentsBridge bridge, List<String> registered, Chronicler chronicler,
                             StoryWriter writer) {
        this.bridge = bridge;
        this.registered = registered;
        this.chronicler = chronicler;
        this.writer = writer;
    }

    /**
     * Binds to MCAgents, registers the tools and starts the chronicler.
     *
     * @param plugin  The plugin.
     * @param archive  The archive service.
     * @param accounts Which account a player's achievements belong to.
     * @return The running integration.
     */
    public static AgentIntegration start(AbstractMCStoryPlugin plugin, ArchiveService archive,
                                         PlayerAccounts accounts) {
        MCAgentsBridge bridge = new MCAgentsBridge(plugin.getLogger());
        BukkitStoryToolPort port = new BukkitStoryToolPort(plugin, archive.store(), accounts);
        StoryWriter writer = new StoryWriter(plugin.getLogger(), bridge, StoryTools.writer(port),
            () -> new Chronicler.AgentTarget(plugin.getAgentsModel(), plugin.getAgentsToken()),
            plugin::isStorageReady);
        List<String> registered = bridge.bind() ? bridge.register(StoryTools.all(port, writer)) : List.of();

        StoryConfig.Chronicle settings = plugin.getStoryConfig().chronicle();
        Chronicler chronicler = null;
        if (settings.enabled()) {
            chronicler = new Chronicler(plugin.getLogger(), archive.queue(), bridge, StoryTools.chronicler(port),
                () -> new Chronicler.AgentTarget(plugin.getAgentsModel(), plugin.getAgentsToken()),
                plugin::isStorageReady, settings.batchSize());
            chronicler.start(settings.intervalSeconds());
        }
        return new AgentIntegration(bridge, registered, chronicler, writer);
    }

    /**
     * Gets the story writer behind {@code /story create} and
     * {@code mcstory_create_story}.
     *
     * @return The writer.
     */
    public StoryWriter writer() {
        return writer;
    }

    /**
     * Stops the chronicler.
     */
    public void stop() {
        if (chronicler != null) {
            chronicler.stop();
        }
    }

    /**
     * Describes the integration for {@code /story status}.
     *
     * @return The lines.
     */
    public List<String> statusLines() {
        List<String> lines = new ArrayList<>();
        lines.add(MCAgentsBridge.PLUGIN_NAME + ": " + (bridge.isAvailable() ? "bound" : "not available")
            + ", tools registered: " + registered.size());
        lines.add("Chronicler: " + (chronicler == null ? "off"
            : chronicler.isRunning() ? "writing a batch" : "waiting"));
        lines.add("Story requests: " + (writer.isRunning() ? "writing one" : "idle"));
        return lines;
    }
}
