package io.github.mcipos.mcstory.bukkit.listeners;

import io.github.mcipos.mcstory.common.MCStoryProvider;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

/**
 * Reports a player's death, in the words of the death message.
 */
public final class DeathListener implements Listener {

    /**
     * Where the event goes.
     */
    private final MCStoryProvider archive;

    /**
     * Creates the listener.
     *
     * @param archive Where the event goes.
     */
    public DeathListener(MCStoryProvider archive) {
        this.archive = archive;
    }

    /**
     * Reports the death.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    @SuppressWarnings("deprecation")
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        String message = event.getDeathMessage();
        String details = (message == null || message.isBlank()) ? player.getName() + " died" : message;
        ServerEvents.report(archive, "death", player, details + " in " + player.getWorld().getName() + ".");
    }
}
