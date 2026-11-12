package io.github.mcipos.mcstory.bukkit;

import io.github.mcipos.mcstory.bukkit.command.StoryCommand;
import io.github.mcipos.mcstory.bukkit.config.StoryConfig;
import io.github.mcipos.mcstory.bukkit.listeners.AdvancementListener;
import io.github.mcipos.mcstory.bukkit.listeners.DeathListener;
import io.github.mcipos.mcstory.bukkit.listeners.FirstJoinListener;
import io.github.mcipos.mcstory.common.ArchiveService;
import io.github.mcipos.mcstory.common.account.PlayerAccounts;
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
 * {@link AbstractMCStoryPlugin}.</p>
 */
final class ListenerRegistrar {

    private ListenerRegistrar() {
    }

    /**
     * Registers the listeners the {@code capture} block turns on.
     *
     * @param plugin  The plugin the listeners belong to.
     * @param archive  The archive the listeners report to.
     * @param accounts Which account a player's events belong to.
     * @param capture  Which events to capture.
     */
    static void registerListeners(JavaPlugin plugin, ArchiveService archive, PlayerAccounts accounts,
                                  StoryConfig.Capture capture) {
        PluginManager manager = plugin.getServer().getPluginManager();
        if (capture.advancements()) {
            manager.registerEvents(new AdvancementListener(archive, accounts), plugin);
        }
        if (capture.deaths()) {
            manager.registerEvents(new DeathListener(archive, accounts), plugin);
        }
        if (capture.firstJoins()) {
            manager.registerEvents(new FirstJoinListener(archive, accounts), plugin);
        }
    }

    /**
     * Sets the {@code /story} executor and tab completer.
     *
     * @param plugin  The plugin declaring the command.
     * @param archive  The archive the command reads.
     * @param accounts Which account a player's achievements belong to.
     * @param status   The {@code /story status} lines.
     */
    static void registerCommand(JavaPlugin plugin, ArchiveService archive, PlayerAccounts accounts,
                                Supplier<List<String>> status, StoryWriterPort writer) {
        PluginCommand command = plugin.getCommand("story");
        if (command == null) {
            plugin.getLogger().warning("The story command is missing from plugin.yml.");
            return;
        }
        StoryCommand executor = new StoryCommand(archive, accounts, status, writer);
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }
}
