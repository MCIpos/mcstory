package io.github.mcipos.mcstory.bukkit.bridge;

import io.github.mcipos.mcstory.api.model.Account;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.api.storage.IStoryStore;
import io.github.mcipos.mcstory.bukkit.permission.Permissions;
import io.github.mcipos.mcstory.common.account.PlayerAccounts;
import io.github.mcipos.mcstory.tools.StoryToolPort;
import io.github.mcipos.mcstory.tools.ToolCaller;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Serves the story tools from the archive store.
 *
 * <p>Every archive call is the store's own asynchronous call, so no tool call
 * blocks. The only server calls look a player up by UUID or exact name and
 * read their operator flag and permissions, never their position or world, so
 * they are safe off the entity's owning thread on Folia as well.</p>
 */
public final class BukkitStoryToolPort implements StoryToolPort {

    /**
     * The owning plugin; the port answers nothing once it is disabled.
     */
    private final Plugin plugin;

    /**
     * Where the archive is kept.
     */
    private final IStoryStore store;

    /**
     * Which account a player's achievements belong to.
     */
    private final PlayerAccounts accounts;

    /**
     * Creates the port.
     *
     * @param plugin   The owning plugin.
     * @param store    Where the archive is kept.
     * @param accounts Which account a player's achievements belong to.
     */
    public BukkitStoryToolPort(Plugin plugin, IStoryStore store, PlayerAccounts accounts) {
        this.plugin = plugin;
        this.store = store;
        this.accounts = accounts;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Check if the player is op; if not, check the permission; if not, deny.</p>
     */
    @Override
    public CompletableFuture<Boolean> mayWrite(ToolCaller caller) {
        if (!plugin.isEnabled() || caller == null) {
            return CompletableFuture.completedFuture(false);
        }
        if (caller.isServer()) {
            return CompletableFuture.completedFuture(true);
        }
        Player player = caller.playerUuid().map(Bukkit::getPlayer).orElse(null);
        return CompletableFuture.completedFuture(player != null
            && (player.isOp() || player.hasPermission(Permissions.AGENT_WRITE)));
    }

    @Override
    public CompletableFuture<Boolean> isOnlinePlayer(UUID playerUuid) {
        return CompletableFuture.completedFuture(playerUuid != null && plugin.isEnabled()
            && Bukkit.getPlayer(playerUuid) != null);
    }

    @Override
    public CompletableFuture<Optional<UUID>> resolvePlayer(String nameOrUuid) {
        if (nameOrUuid == null || nameOrUuid.isBlank()) {
            return CompletableFuture.completedFuture(Optional.empty());
        }
        String value = nameOrUuid.trim();
        try {
            return CompletableFuture.completedFuture(Optional.of(UUID.fromString(value)));
        } catch (IllegalArgumentException notAUuid) {
            Player player = Bukkit.getPlayerExact(value);
            return CompletableFuture.completedFuture(Optional.ofNullable(player).map(Player::getUniqueId));
        }
    }

    @Override
    public CompletableFuture<Optional<Account>> playerAccount(UUID playerUuid) {
        if (playerUuid == null) {
            return CompletableFuture.completedFuture(Optional.empty());
        }
        return accounts.of(playerUuid).thenApply(Optional::of);
    }

    @Override
    public CompletableFuture<Boolean> saveStory(Story story) {
        return store.saveStory(story);
    }

    @Override
    public CompletableFuture<Optional<Story>> story(UUID id) {
        return store.story(id);
    }

    @Override
    public CompletableFuture<Boolean> updateStory(Story story) {
        return store.updateStory(story);
    }

    @Override
    public CompletableFuture<AwardResult> award(Achievement achievement) {
        return store.award(achievement);
    }

    @Override
    public CompletableFuture<List<Story>> recentStories(int limit) {
        return store.recentStories(limit);
    }

    @Override
    public CompletableFuture<List<Achievement>> achievements(Account account) {
        return store.achievements(account);
    }
}
