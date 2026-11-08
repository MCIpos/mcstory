package io.github.mcipos.mcstory.bukkit.listeners;

import io.github.mcipos.mcstory.api.StoryArchive;
import io.github.mcipos.mcstory.api.model.StoryEvent;
import io.github.mcipos.mcstory.common.account.PlayerAccounts;
import org.bukkit.entity.Player;

/**
 * Turns what a listener saw into a {@link StoryEvent} and hands it to the
 * archive. Shared by MCStory's own listeners, which report as
 * {@value #SOURCE}.
 */
final class ServerEvents {

    /**
     * The source MCStory's own listeners report as.
     */
    static final String SOURCE = "minecraft";

    /**
     * Prevents instantiation: this class holds a static helper only.
     */
    private ServerEvents() {
    }

    /**
     * Reports something a player did.
     *
     * <p>Reads only the player's id and name, which are safe to read on the
     * thread the event fires on, and never blocks: the player's account is
     * resolved off that thread when MCIdentity is bound, then the archive
     * queues the event.</p>
     *
     * @param archive  The archive.
     * @param accounts Which account the player's events belong to.
     * @param type    What kind of thing happened.
     * @param player  The player.
     * @param details What happened.
     */
    static void report(StoryArchive archive, PlayerAccounts accounts, String type, Player player, String details) {
        String clipped = details.length() > StoryEvent.DETAILS_MAX
            ? details.substring(0, StoryEvent.DETAILS_MAX) : details;
        String name = player.getName();
        accounts.of(player.getUniqueId())
            .thenAccept(account -> archive.submit(StoryEvent.now(SOURCE, type, account, name, clipped)));
    }
}
