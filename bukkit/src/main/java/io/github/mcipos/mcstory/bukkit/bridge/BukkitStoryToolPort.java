package io.github.mcipos.mcstory.bukkit.bridge;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.account.AccountTypes;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcengine.mclibs.bukkit.message.PlayerAlerts;
import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.common.MCStoryProvider;
import io.github.mcipos.mcstory.bukkit.permission.Permissions;
import io.github.mcipos.mcstory.tools.StoryToolPort;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Serves the story tools from {@link MCStoryProvider}.
 *
 * <p>Every archive call is asynchronous, so no tool call
 * blocks. The only server calls look a player up by UUID or exact name and
 * read their operator flag and permissions, never their position or world, so
 * they are safe off the entity's owning thread on Folia as well.</p>
 */
public final class BukkitStoryToolPort implements StoryToolPort {

    /** The most stories one answer lists. */
    private static final int MAX_LISTED = 20;

    private static final DateTimeFormatter WRITTEN =
        DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm z", Locale.ENGLISH);

    /** Tells players about their stories. */
    private final PlayerAlerts alerts;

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
     * @param alerts   Tells players about their stories.
     */
    public BukkitStoryToolPort(Plugin plugin, MCStoryProvider archive, PlayerAlerts alerts) {
        this.alerts = alerts;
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
        return archive.saveStory(story).thenApply(saved -> {
            if (saved && story.account() != null && AccountTypes.PLAYER.equals(story.account().type())) {
                alerts.good(story.account().uuid(), "story_written", "A story tells about you now: " + story.title());
            }
            return saved;
        });
    }

    /**
     * Lists the stories about any player for an operator, also about an offline one.
     *
     * @param player The player.
     * @return A future with one line each, the newest first.
     */
    public CompletableFuture<String> describe(UUID player) {
        return archive.accountStories(Account.player(player), MAX_LISTED).thenApply(stories -> stories.isEmpty()
            ? "No story tells about them." : "Stories, read one with mcstory_get_story:\n" + stories.stream()
                .map(story -> "- " + story.title() + ", " + WRITTEN.format(story.createdAt().atZone(ZoneId.systemDefault()))
                    + " (" + story.id() + ")").collect(Collectors.joining("\n")));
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
    public CompletableFuture<List<Story>> recentStories(int limit) {
        return archive.recentStories(limit);
    }

    @Override
    public CompletableFuture<Boolean> deleteStory(UUID id) {
        return archive.deleteStory(id);
    }
}
