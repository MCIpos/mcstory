package io.github.mcipos.mcstory.api;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.api.model.StoryEvent;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * The MCStory service other plugins use.
 *
 * <p>On a Bukkit-family server it is registered with the services manager, so
 * a plugin that soft-depends on MCStory and compiles against
 * {@code mcstory-api} reaches it with
 * {@code Bukkit.getServicesManager().load(StoryArchive.class)}.</p>
 *
 * <p>{@link #submit(StoryEvent)} is the raw-data inlet: MCStory's agent reads
 * submitted events in batches and writes the lore and achievements they
 * deserve. It is safe to call from any thread.</p>
 */
public interface StoryArchive {

    /**
     * Hands MCStory a raw event to write stories from.
     *
     * @param event The event.
     * @return True when it was queued; false when MCStory is not chronicling or
     *         its queue is full, in which case the event is dropped.
     */
    boolean submit(StoryEvent event);

    /**
     * Reads the newest stories.
     *
     * @param limit The most to return, at least 1.
     * @return A future holding the stories, newest first.
     */
    CompletableFuture<List<Story>> recentStories(int limit);

    /**
     * Reads the newest stories about one account, such as a player or a clan.
     *
     * @param account The account.
     * @param limit   The most to return, at least 1.
     * @return A future holding the stories, newest first.
     */
    CompletableFuture<List<Story>> accountStories(Account account, int limit);

    /**
     * Reads one account's achievements, such as a player's or a clan's.
     *
     * @param account The account.
     * @return A future holding the achievements, oldest first.
     */
    CompletableFuture<List<Achievement>> achievements(Account account);
}
