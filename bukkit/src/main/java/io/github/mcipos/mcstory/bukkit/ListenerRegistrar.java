package io.github.mcipos.mcstory.bukkit;

import io.github.mcengine.mclibs.bukkit.agent.AgentCommands;
import io.github.mcengine.mclibs.bukkit.log.PluginLogs;
import io.github.mcengine.mclibs.bukkit.version.PluginVersions;
import io.github.mcipos.mcstory.bukkit.command.StoryCommand;
import io.github.mcipos.mcstory.bukkit.config.StoryConfig;
import io.github.mcipos.mcstory.bukkit.listeners.AdvancementListener;
import io.github.mcipos.mcstory.bukkit.listeners.DeathListener;
import io.github.mcipos.mcstory.bukkit.listeners.FirstJoinListener;
import io.github.mcipos.mcstory.bukkit.permission.Permissions;
import io.github.mcipos.mcstory.common.MCStoryProvider;
import io.github.mcipos.mcstory.tools.StoryWriterPort;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.function.Supplier;

/**
 * Wires the {@code /story} command and the event listeners on enable.
 *
 * <p><strong>Internal.</strong> Package-private, called once by
 * {@link MCStoryLifecycle}.</p>
 */
final class ListenerRegistrar {

    private ListenerRegistrar() {
    }

    /**
     * Registers the listeners the {@code capture} block turns on.
     *
     * @param plugin  The plugin the listeners belong to.
     * @param archive  The archive the listeners report to.
     * @param capture  Which events to capture.
     */
    static void registerListeners(JavaPlugin plugin, MCStoryProvider archive,
                                  StoryConfig.Capture capture) {
        PluginManager manager = plugin.getServer().getPluginManager();
        if (capture.advancements()) {
            manager.registerEvents(new AdvancementListener(archive), plugin);
        }
        if (capture.deaths()) {
            manager.registerEvents(new DeathListener(archive), plugin);
        }
        if (capture.firstJoins()) {
            manager.registerEvents(new FirstJoinListener(archive), plugin);
        }
    }

    /**
     * Sets the {@code /story} executor and tab completer.
     *
     * @param plugin  The plugin declaring the command.
     * @param archive  The archive the command reads.
     * @param status   The {@code /story status} lines.
     */
    static void registerCommand(JavaPlugin plugin, MCStoryProvider archive,
                                Supplier<List<String>> status, StoryWriterPort writer) {
        PluginCommand command = plugin.getCommand("story");
        if (command == null) {
            plugin.getLogger().warning("The story command is missing from plugin.yml.");
            return;
        }
        StoryCommand executor = new StoryCommand(archive, status, writer);
        command.setExecutor(executor);
        command.setTabCompleter(executor);
        PluginVersions.enable(plugin, "story", Permissions.COMMAND_VERSION);
        AgentCommands.enable(plugin, "story", "mcipos.mcstory.command");
        PluginLogs.enable(plugin, "story", "mcipos.mcstory.command");
    }
}
