package io.github.mcipos.mcstory.bukkit.bridge;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.bukkit.agent.AgentServices;
import io.github.mcengine.mclibs.bukkit.agent.PlayerLookupTool;
import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcengine.mclibs.bukkit.message.PlayerAlerts;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcipos.mcstory.bukkit.chronicle.Chronicler;
import io.github.mcipos.mcstory.bukkit.chronicle.StoryAgent;
import io.github.mcipos.mcstory.bukkit.chronicle.StoryWriter;
import io.github.mcipos.mcstory.bukkit.config.StoryConfig;
import io.github.mcipos.mcstory.bukkit.permission.Permissions;
import io.github.mcipos.mcstory.common.MCStoryProvider;
import io.github.mcipos.mcstory.common.chronicle.EventQueue;
import io.github.mcipos.mcstory.tools.StoryTools;
import java.util.ArrayList;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.function.BooleanSupplier;
import org.bukkit.ChatColor;

/**
 * Everything MCStory does with MCAgents, started and stopped as one: the tools
 * offered to every agent, the chronicler and the story writer.
 *
 * <p>Safe degradation: without MCAgents nothing is registered, and the archive,
 * the listeners and {@code /story} keep working; events wait in the queue and
 * {@code /story create} answers that MCAgents is not available.</p>
 */
public final class AgentIntegration {

    /**
     * MCStory's own agent.
     */
    private final StoryAgent agent;

    /**
     * How many tools MCAgents took.
     */
    private final int registered;

    /**
     * The chronicler; null when {@code chronicle.enabled} is false.
     */
    private final Chronicler chronicler;

    /**
     * Writes stories on request.
     */
    private final StoryWriter writer;

    private AgentIntegration(StoryAgent agent, int registered, Chronicler chronicler, StoryWriter writer) {
        this.agent = agent;
        this.registered = registered;
        this.chronicler = chronicler;
        this.writer = writer;
    }

    /**
     * Registers the tools with MCAgents and starts the chronicler.
     *
     * @param plugin       The plugin.
     * @param scheduler    The server's scheduling.
     * @param archive      The API the tools read and write through.
     * @param queue        Where raw events wait for the chronicler.
     * @param config       The configuration.
     * @param storageReady Whether storage is ready.
     * @return The running integration.
     */
    public static AgentIntegration start(Plugin plugin, PlatformScheduler scheduler, MCStoryProvider archive,
                                         EventQueue queue, StoryConfig config, BooleanSupplier storageReady) {
        StoryAgent agent = new StoryAgent(() -> AgentServices.find(plugin), config.agents());
        BukkitStoryToolPort port = new BukkitStoryToolPort(plugin, archive,
            new PlayerAlerts(plugin, Messages.of(ChatColor.GOLD, "Story")));
        StoryWriter writer = new StoryWriter(plugin.getLogger(), agent, StoryTools.writer(port), storageReady);

        List<AgentTool> tools = new ArrayList<>(StoryTools.all(port, writer));
        tools.add(PlayerLookupTool.of(plugin.getServer(), "mcstory_get_player_stories",
            "List the stories about one player, the newest first, with the id of each.", StoryTools.CATEGORY_ID,
            Permissions.PLAYER_STORIES, port::describe));
        AgentServices.find(plugin).ifPresent(service ->
            service.registerCategory(StoryTools.CATEGORY_ID, StoryTools.CATEGORY_DESCRIPTION));
        int registered = AgentServices.register(plugin, tools) ? tools.size() : 0;

        StoryConfig.Chronicle settings = config.chronicle();
        Chronicler chronicler = null;
        if (settings.enabled()) {
            chronicler = new Chronicler(plugin.getLogger(), queue, agent, port,
                storageReady, settings.batchSize());
            chronicler.start(scheduler, settings.intervalSeconds());
        }
        return new AgentIntegration(agent, registered, chronicler, writer);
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
        String model = agent.model();
        return List.of(
            "Agent model: " + (model.isBlank() ? "none" : model),
            StoryAgent.PROVIDER + ": " + (agent.isAvailable() ? "bound" : "not available")
                + ", tools registered: " + registered,
            "Chronicler: " + (chronicler == null ? "off" : chronicler.isRunning() ? "writing a batch" : "waiting"),
            "Story requests: " + (writer.isRunning() ? "writing one" : "idle"));
    }
}
