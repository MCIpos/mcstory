package io.github.mcipos.mcstory.api.storage;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.api.model.Story;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Where MCStory keeps its archive. Every call is asynchronous and never blocks
 * the calling thread.
 *
 * <p>Failure semantics: {@link #initialize()}, {@link #story(UUID)} and the
 * writes complete exceptionally so the caller can react; the list reads resolve
 * to an empty list on failure, after logging.</p>
 */
public interface IStoryStore {

    /**
     * Creates the schema, or checks that the remote store answers.
     *
     * @return A future completing when the store is ready.
     */
    CompletableFuture<Void> initialize();

    /**
     * Archives a story.
     *
     * @param story The story.
     * @return A future holding true when it was stored, false when its id was already taken.
     */
    CompletableFuture<Boolean> saveStory(Story story);

    /**
     * Reads one story.
     *
     * @param id The story's id.
     * @return A future holding the story, or empty when none has the id; it fails when the read did.
     */
    CompletableFuture<Optional<Story>> story(UUID id);

    /**
     * Replaces a story's title, content, account and source. Its id and the
     * time it was first archived are kept; a story that is not archived is
     * never created.
     *
     * @param story The story with its new values and the id of the one to replace.
     * @return A future holding true when it was replaced, false when no story has its id.
     */
    CompletableFuture<Boolean> updateStory(Story story);

    /**
     * Reads the newest stories.
     *
     * @param limit The most to return, at least 1.
     * @return A future holding the stories, newest first.
     */
    CompletableFuture<List<Story>> recentStories(int limit);

    /**
     * Reads the newest stories about one account.
     *
     * @param account The account.
     * @param limit   The most to return, at least 1.
     * @return A future holding the stories, newest first.
     */
    CompletableFuture<List<Story>> accountStories(Account account, int limit);

    /**
     * Awards an achievement once; a repeat keeps the first award.
     *
     * @param achievement The achievement.
     * @return A future holding whether it was new and the award now held.
     */
    CompletableFuture<AwardResult> award(Achievement achievement);

    /**
     * Reads one account's achievements.
     *
     * @param account The account.
     * @return A future holding the achievements, oldest first.
     */
    CompletableFuture<List<Achievement>> achievements(Account account);

    /**
     * Reports whether the archive lives off this server.
     *
     * @return True for the central server.
     */
    boolean isRemote();

    /**
     * Releases connections and threads. Safe to call more than once.
     */
    void shutdown();

    /**
     * Deletes a story.
     *
     * @param id The story.
     * @return Whether there was one.
     */
    CompletableFuture<Boolean> deleteStory(UUID id);

    /**
     * Deletes an achievement: its definition and every award of it.
     *
     * @param key The achievement key.
     * @return Whether there was one.
     */
    CompletableFuture<Boolean> deleteAchievement(String key);

    /**
     * Renames an achievement for everyone who holds it. The key stays.
     *
     * @param key         The achievement key.
     * @param title       The new title.
     * @param description The new description, or {@code null} to keep it.
     * @return Whether there was one.
     */
    CompletableFuture<Boolean> retitleAchievement(String key, String title, String description);
}
