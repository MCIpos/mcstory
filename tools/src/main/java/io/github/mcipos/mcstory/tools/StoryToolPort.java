package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.api.model.Story;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * What the story tools need from the running server.
 *
 * <p>Implemented by the bukkit module, so this module stays free of every
 * Bukkit, Paper, and Folia type. Implementations must not block the calling
 * thread and must not touch a player entity off its owning thread.</p>
 */
public interface StoryToolPort {

    /**
     * Decides whether a caller may write to the archive: the server always
     * may; a player must be online and an operator, or hold the write node.
     *
     * @param caller The caller.
     * @return A future holding true when the write is allowed.
     */
    CompletableFuture<Boolean> mayWrite(ToolCaller caller);

    /**
     * Checks whether a player is online on this server.
     *
     * @param playerUuid The player's UUID.
     * @return A future holding true when the player is online.
     */
    CompletableFuture<Boolean> isOnlinePlayer(UUID playerUuid);

    /**
     * Resolves what the AI named a player by: a UUID, or the exact name of an
     * online player.
     *
     * @param nameOrUuid The name or UUID.
     * @return A future holding the UUID, or empty when nobody matches.
     */
    CompletableFuture<Optional<UUID>> resolvePlayer(String nameOrUuid);

    /**
     * Archives a story.
     *
     * @param story The story.
     * @return A future holding true when it was stored.
     */
    CompletableFuture<Boolean> saveStory(Story story);

    /**
     * Reads one story.
     *
     * @param id The story's id.
     * @return A future holding the story, or empty when none has the id.
     */
    CompletableFuture<Optional<Story>> story(UUID id);

    /**
     * Replaces a story's title, content, account and source, keeping its id
     * and the time it was first archived.
     *
     * @param story The story with its new values.
     * @return A future holding true when it was replaced, false when no story has its id.
     */
    CompletableFuture<Boolean> updateStory(Story story);

    /**
     * Awards an achievement once.
     *
     * @param achievement The achievement.
     * @return A future holding the outcome.
     */
    CompletableFuture<AwardResult> award(Achievement achievement);

    /**
     * Reads the newest stories.
     *
     * @param limit The most to return.
     * @return A future holding the stories, newest first.
     */
    CompletableFuture<List<Story>> recentStories(int limit);

    /**
     * Reads one account's achievements.
     *
     * @param account The account.
     * @return A future holding the achievements, oldest first.
     */
    CompletableFuture<List<Achievement>> achievements(Account account);

    /**
     * @param caller     Who calls the tool.
     * @param permission A node that operators hold by default.
     * @return Whether the caller holds the node, or is the server or an operator.
     */
    CompletableFuture<Boolean> may(ToolCaller caller, String permission);

    CompletableFuture<Boolean> deleteStory(UUID id);

    CompletableFuture<Boolean> deleteAchievement(String key);

    CompletableFuture<Boolean> retitleAchievement(String key, String title, String description);
}
