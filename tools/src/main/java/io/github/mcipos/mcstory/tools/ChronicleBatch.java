package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcipos.mcstory.api.model.Story;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The server port while the chronicler writes one batch of events.
 *
 * <p>Whatever the agent is talked into, it writes nothing once the batch has
 * ended. Achievements are limited by {@link AchievementTools}.</p>
 */
public final class ChronicleBatch implements StoryToolPort {

    private final StoryToolPort port;
    private volatile boolean wrote;
    private volatile boolean ended;

    /**
     * Opens a batch.
     *
     * @param port The server port.
     */
    public ChronicleBatch(StoryToolPort port) {
        this.port = port;
    }

    /** {@return whether the batch is still being written} */
    public boolean isOpen() {
        return !ended;
    }

    /**
     * Ends the batch: an agent still running can write nothing more.
     *
     * @return Whether a story of the batch was stored.
     */
    public boolean end() {
        ended = true;
        return wrote;
    }

    @Override
    public CompletableFuture<Boolean> saveStory(Story story) {
        if (ended) {
            return CompletableFuture.completedFuture(false);
        }
        return port.saveStory(story).thenApply(stored -> {
            if (Boolean.TRUE.equals(stored)) {
                wrote = true;
            }
            return stored;
        });
    }

    @Override
    public CompletableFuture<Boolean> updateStory(Story story) {
        return CompletableFuture.completedFuture(false);
    }

    @Override
    public CompletableFuture<Boolean> mayWrite(ToolCaller caller) {
        return port.mayWrite(caller);
    }

    @Override
    public CompletableFuture<Boolean> isOnlinePlayer(UUID playerUuid) {
        return port.isOnlinePlayer(playerUuid);
    }

    @Override
    public CompletableFuture<Optional<UUID>> resolvePlayer(String nameOrUuid) {
        return port.resolvePlayer(nameOrUuid);
    }

    @Override
    public CompletableFuture<Optional<Story>> story(UUID id) {
        return port.story(id);
    }

    @Override
    public CompletableFuture<List<Story>> recentStories(int limit) {
        return port.recentStories(limit);
    }

    @Override
    public CompletableFuture<Boolean> may(ToolCaller caller, String permission) {
        return CompletableFuture.completedFuture(false);
    }

    @Override
    public CompletableFuture<Boolean> deleteStory(UUID id) {
        return CompletableFuture.completedFuture(false);
    }
}
