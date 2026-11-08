package io.github.mcipos.mcstory.bukkit.listeners;

import io.github.mcipos.mcstory.api.StoryArchive;
import io.github.mcipos.mcstory.common.account.PlayerAccounts;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Reports a player's first visit to the server.
 */
public final class FirstJoinListener implements Listener {

    /**
     * Where the event goes.
     */
    private final StoryArchive archive;

    /**
     * Which account a player's events belong to.
     */
    private final PlayerAccounts accounts;

    /**
     * Creates the listener.
     *
     * @param archive Where the event goes.
     * @param accounts Which account a player's events belong to.
     */
    public FirstJoinListener(StoryArchive archive, PlayerAccounts accounts) {
        this.archive = archive;
        this.accounts = accounts;
    }

    /**
     * Reports the first join.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (player.hasPlayedBefore()) {
            return;
        }
        ServerEvents.report(archive, accounts, "first_join", player,
            player.getName() + " arrived on the server for the first time, in " + player.getWorld().getName() + ".");
    }
}
