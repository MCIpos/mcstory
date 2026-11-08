package io.github.mcipos.mcstory.bukkit.listeners;

import io.github.mcipos.mcstory.api.StoryArchive;
import io.github.mcipos.mcstory.common.account.PlayerAccounts;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;

/**
 * Reports a completed advancement. Recipe unlocks and advancements with no
 * display, which a player never sees, are left out.
 */
public final class AdvancementListener implements Listener {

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
    public AdvancementListener(StoryArchive archive, PlayerAccounts accounts) {
        this.archive = archive;
        this.accounts = accounts;
    }

    /**
     * Reports the advancement.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        Advancement advancement = event.getAdvancement();
        NamespacedKey key = advancement.getKey();
        AdvancementDisplay display = advancement.getDisplay();
        if (key.getKey().startsWith("recipes/") || display == null) {
            return;
        }
        ServerEvents.report(archive, accounts, "advancement", event.getPlayer(), event.getPlayer().getName()
            + " completed the advancement \"" + display.getTitle() + "\" (" + key + "): "
            + display.getDescription());
    }
}
