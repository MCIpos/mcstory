package io.github.mcipos.mcstory.common;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.api.model.StoryEvent;
import io.github.mcipos.mcstory.api.storage.IStoryStore;
import io.github.mcipos.mcstory.common.chronicle.EventQueue;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The whole API of MCStory.
 *
 * <p>MCStory registers it with Bukkit's services manager while the plugin is enabled, so a plugin
 * that soft-depends on MCStory reaches it with
 * {@code Bukkit.getServicesManager().load(MCStoryProvider.class)}.</p>
 *
 * <p>Every function may be called on any thread, including a game thread, and none blocks. A future
 * completes on a thread of the storage, never a game thread: go back to a game thread before touching
 * the server, and never call {@code join()} or {@code get()} on a game thread. While storage is still
 * connecting, or after MCStory shut down, a call can fail.</p>
 */
public final class MCStoryProvider {

    private final IStoryStore store;
    private final EventQueue queue;

    /**
     * @param store Where the archive is kept.
     * @param queue Where raw events wait for the chronicler.
     */
    public MCStoryProvider(IStoryStore store, EventQueue queue) {
        this.store = Objects.requireNonNull(store, "store");
        this.queue = Objects.requireNonNull(queue, "queue");
    }

    /**
     * Hands MCStory a raw event to write stories and achievements from. Its agent reads queued events
     * in batches, later. The queue is in memory, so events still waiting are lost on a restart.
     *
     * @param event What happened.
     * @return True when it was queued; false when the queue is full or the event is null, in which
     *         case it is dropped.
     */
    public boolean submit(StoryEvent event) {
        return queue.offer(event);
    }

    /**
     * Reads the newest stories.
     *
     * @param limit The most to return; kept between 1 and 100.
     * @return A future holding the stories, newest first. It is empty when there are none, and also
     *         when the read failed, which MCStory logs.
     */
    public CompletableFuture<List<Story>> recentStories(int limit) {
        return store.recentStories(ReadLimit.clamp(limit));
    }

    /**
     * Reads the newest stories about one account, such as a player or a clan.
     *
     * @param account The account, or null.
     * @param limit   The most to return; kept between 1 and 100.
     * @return A future holding the stories, newest first. It is empty for a null account, when there
     *         are none, and also when the read failed, which MCStory logs.
     */
    public CompletableFuture<List<Story>> accountStories(Account account, int limit) {
        if (account == null) {
            return CompletableFuture.completedFuture(List.of());
        }
        return store.accountStories(account, ReadLimit.clamp(limit));
    }

    /**
     * Reads one account's achievements.
     *
     * @param account The account, or null.
     * @return A future holding the achievements, oldest first. It is empty for a null account, when
     *         there are none, and also when the read failed, which MCStory logs.
     */
    public CompletableFuture<List<Achievement>> achievements(Account account) {
        if (account == null) {
            return CompletableFuture.completedFuture(List.of());
        }
        return store.achievements(account);
    }

    /**
     * Reads one story by its id.
     *
     * @param id The story's id.
     * @return A future holding the story, or empty when none has the id. It fails when the read did.
     * @throws NullPointerException When the id is null.
     */
    public CompletableFuture<Optional<Story>> story(UUID id) {
        return store.story(Objects.requireNonNull(id, "id"));
    }

    /**
     * Archives a story you wrote yourself, as it is, without the agent.
     *
     * @param story The story, such as from {@code Story.create}.
     * @return A future holding true when it was stored, false when its id was already taken. It fails
     *         when the write did.
     * @throws NullPointerException When the story is null.
     */
    public CompletableFuture<Boolean> saveStory(Story story) {
        return store.saveStory(Objects.requireNonNull(story, "story"));
    }

    /**
     * Replaces the title, content, account and source of an archived story. Its id and the time it was
     * first archived are kept.
     *
     * @param story The new values, with the id of the story to replace.
     * @return A future holding true when it was replaced, false when no story has the id. It fails
     *         when the write did.
     * @throws NullPointerException When the story is null.
     */
    public CompletableFuture<Boolean> updateStory(Story story) {
        return store.updateStory(Objects.requireNonNull(story, "story"));
    }

    /**
     * Awards an achievement. An account holds each key once: a repeat changes nothing.
     *
     * @param achievement The achievement.
     * @return A future holding whether it was new, and the achievement the account now holds. It fails
     *         when the write did.
     * @throws NullPointerException When the achievement is null.
     */
    public CompletableFuture<AwardResult> award(Achievement achievement) {
        return store.award(Objects.requireNonNull(achievement, "achievement"));
    }

    /**
     * Deletes a story.
     *
     * @param id The story.
     * @return Whether there was one.
     */
    public CompletableFuture<Boolean> deleteStory(UUID id) {
        return store.deleteStory(Objects.requireNonNull(id, "id"));
    }

    /**
     * Deletes an achievement: its definition and every award of it.
     *
     * @param key The achievement key.
     * @return Whether there was one.
     */
    public CompletableFuture<Boolean> deleteAchievement(String key) {
        return store.deleteAchievement(Objects.requireNonNull(key, "key"));
    }

    /**
     * Renames an achievement for everyone who holds it. The key stays.
     *
     * @param key         The achievement key.
     * @param title       The new title.
     * @param description The new description, or {@code null} to keep it.
     * @return Whether there was one.
     */
    public CompletableFuture<Boolean> retitleAchievement(String key, String title, String description) {
        return store.retitleAchievement(Objects.requireNonNull(key, "key"), Objects.requireNonNull(title, "title"),
            description);
    }
}
