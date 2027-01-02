package io.github.mcipos.mcstory.bukkit.bridge;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.common.MCStoryProvider;
import io.github.mcipos.mcstory.bukkit.permission.Permissions;
import io.github.mcipos.mcstory.tools.StoryToolPort;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Serves the story tools from {@link MCStoryProvider}.
 *
 * <p>Every archive call is asynchronous, so no tool call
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
     * The API of MCStory.
     */
    private final MCStoryProvider archive;

    /**
     * Creates the port.
     *
     * @param plugin   The owning plugin.
     * @param archive  The API of MCStory.
     */
    public BukkitStoryToolPort(Plugin plugin, MCStoryProvider archive) {
        this.plugin = plugin;
        this.archive = archive;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Check if the player is op; if not, check the permission; if not, deny.</p>
     */
    @Override
    public CompletableFuture<Boolean> mayWrite(ToolCaller caller) {
        return may(caller, Permissions.AGENT_WRITE);
    }

    @Override
    public CompletableFuture<Boolean> may(ToolCaller caller, String permission) {
        if (!plugin.isEnabled() || caller == null) {
            return CompletableFuture.completedFuture(false);
        }
        if (caller.isServer()) {
            return CompletableFuture.completedFuture(true);
        }
        Player player = caller.playerUuid().map(Bukkit::getPlayer).orElse(null);
        return CompletableFuture.completedFuture(player != null
            && (player.isOp() || player.hasPermission(permission)));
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
    public CompletableFuture<Boolean> saveStory(Story story) {
        return archive.saveStory(story);
    }

    @Override
    public CompletableFuture<Optional<Story>> story(UUID id) {
        return archive.story(id);
    }

    @Override
    public CompletableFuture<Boolean> updateStory(Story story) {
        return archive.updateStory(story);
    }

    @Override
    public CompletableFuture<AwardResult> award(Achievement achievement) {
        return archive.award(achievement);
    }

    @Override
    public CompletableFuture<List<Story>> recentStories(int limit) {
        return archive.recentStories(limit);
    }

    @Override
    public CompletableFuture<List<Achievement>> achievements(Account account) {
        return archive.achievements(account);
    }

    @Override
    public CompletableFuture<Boolean> deleteStory(UUID id) {
        return archive.deleteStory(id);
    }

    @Override
    public CompletableFuture<Boolean> deleteAchievement(String key) {
        return archive.deleteAchievement(key);
    }

    @Override
    public CompletableFuture<Boolean> retitleAchievement(String key, String title, String description) {
        return archive.retitleAchievement(key, title, description);
    }
}
