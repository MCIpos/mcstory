package io.github.mcipos.mcstory.bukkit.host;

import io.github.mcipos.mcstory.common.account.PlayerAccounts;
import org.bukkit.plugin.Plugin;

/**
 * Decides once, on enable, which account a player's stories and achievements
 * belong to.
 *
 * <p>MCIdentity is optional. Installed and bound, they belong to the player's
 * active identity. Not installed, or installed but unbindable, they belong to
 * the player: unlike a wallet, a story archive has nothing at stake that is
 * worth going inert for.</p>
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
        Plugin host = plugin.getServer().getPluginManager().getPlugin(MCIdentityBridge.PLUGIN_NAME);
        if (host == null) {
            plugin.getLogger().info(MCIdentityBridge.PLUGIN_NAME
                + " is not installed; stories and achievements belong to players.");
            return PlayerAccounts.players();
        }
        return MCIdentityBridge.resolve(host, plugin.getLogger())
            .map(bridge -> {
                plugin.getLogger().info("Found " + MCIdentityBridge.PLUGIN_NAME
                    + "; stories and achievements belong to active identities.");
                return PlayerAccounts.identities(bridge);
            })
            .orElseGet(PlayerAccounts::players);
    }
}
