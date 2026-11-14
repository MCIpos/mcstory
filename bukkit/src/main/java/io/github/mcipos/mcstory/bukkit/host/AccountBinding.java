package io.github.mcipos.mcstory.bukkit.host;

import io.github.mcipos.mcstory.common.account.PlayerAccounts;
import org.bukkit.plugin.Plugin;

/**
 * Decides once, on enable, which account a player's stories and achievements
 * belong to.
 *
 * <p>They belong to the player. MCIdentity keeps one character per player
 * UUID, wearing one profession at a time, so the profession worn never moves
 * a player's history.</p>
 */
public final class AccountBinding {

    private AccountBinding() {
    }

    /**
     * Resolves the account source.
     *
     * @param plugin The MCStory plugin.
     * @return The resolver every listener, command and tool uses.
     */
    public static PlayerAccounts bind(Plugin plugin) {
        plugin.getLogger().info("Stories and achievements belong to players.");
        return PlayerAccounts.players();
    }
}
