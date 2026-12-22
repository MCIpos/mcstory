package io.github.mcipos.mcstory.common;

import io.github.mcipos.mcstory.api.StoryArchive;
import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.api.model.StoryEvent;
import io.github.mcipos.mcstory.api.storage.IStoryStore;
import io.github.mcipos.mcstory.common.chronicle.EventQueue;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * The {@link StoryArchive} other plugins see: raw events go into the
 * chronicler's queue, reads come from the store.
 */
public final class ArchiveService implements StoryArchive {

    /**
     * The most stories one read returns.
     */
    public static final int MAX_LIMIT = 100;

    /**
     * Where the archive is kept.
     */
    private final IStoryStore store;

    /**
     * Where raw events wait for the chronicler.
     */
    private final EventQueue queue;

    /**
     * Creates the service.
     *
     * @param store Where the archive is kept.
     * @param queue Where raw events wait.
     */
    public ArchiveService(IStoryStore store, EventQueue queue) {
        this.store = Objects.requireNonNull(store, "store");
        this.queue = Objects.requireNonNull(queue, "queue");
    }

    @Override
    public boolean submit(StoryEvent event) {
        return queue.offer(event);
    }

    @Override
    public CompletableFuture<List<Story>> recentStories(int limit) {
        return store.recentStories(clamp(limit));
    }

    @Override
    public CompletableFuture<List<Story>> accountStories(Account account, int limit) {
        if (account == null) {
            return CompletableFuture.completedFuture(List.of());
        }
        return store.accountStories(account, clamp(limit));
    }

    @Override
    public CompletableFuture<List<Achievement>> achievements(Account account) {
        if (account == null) {
            return CompletableFuture.completedFuture(List.of());
        }
        return store.achievements(account);
    }

    /**
     * Gets the store behind the service.
     *
     * @return The store.
     */
    public IStoryStore store() {
        return store;
    }

    /**
     * Gets the queue behind the service.
     *
     * @return The queue.
     */
    public EventQueue queue() {
        return queue;
    }

    /**
     * Keeps a read limit between 1 and {@value #MAX_LIMIT}.
     *
     * @param limit The requested limit.
     * @return The limit used.
     */
    public static int clamp(int limit) {
        return Math.clamp(limit, 1, MAX_LIMIT);
    }
}
