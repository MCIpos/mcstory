package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.api.model.Story;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The server port while the chronicler writes one batch of events.
 *
 * <p>Players choose the names the events carry, so a text in them could ask for
 * an award. Whatever the agent is talked into, it awards only accounts of the
 * batch, at most {@value #MAX_AWARDS} times, and writes nothing once the batch
 * has ended.</p>
 */
public final class ChronicleBatch implements StoryToolPort {

    /**
     * The most achievements one batch may award.
     */
    static final int MAX_AWARDS = 3;

    private final StoryToolPort port;
    private final Set<Account> accounts;
    private final AtomicInteger awardsLeft = new AtomicInteger(MAX_AWARDS);
    private volatile boolean wrote;
    private volatile boolean ended;

    /**
     * Opens a batch.
     *
     * @param port     The server port.
     * @param accounts The accounts of the events.
     */
    public ChronicleBatch(StoryToolPort port, Set<Account> accounts) {
        this.port = port;
        this.accounts = Set.copyOf(accounts);
    }

    /**
     * Ends the batch: an agent still running can write nothing more.
     *
     * @return Whether a story or an achievement of the batch was stored.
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
    public CompletableFuture<AwardResult> award(Achievement achievement) {
        if (!accounts.contains(achievement.account())) {
            return refuse("Only an account named in the events can be awarded.");
        }
        if (ended || awardsLeft.getAndDecrement() <= 0) {
            return refuse("These events have no award left.");
        }
        return port.award(achievement).thenApply(result -> {
            if (result.awarded()) {
                wrote = true;
            }
            return result;
        });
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
    public CompletableFuture<List<Achievement>> achievements(Account account) {
        return port.achievements(account);
    }

    private static CompletableFuture<AwardResult> refuse(String reason) {
        return CompletableFuture.failedFuture(new AwardRefusedException(reason));
    }

    @Override
    public CompletableFuture<Boolean> may(ToolCaller caller, String permission) {
        return CompletableFuture.completedFuture(false);
    }

    @Override
    public CompletableFuture<Boolean> deleteStory(UUID id) {
        return CompletableFuture.completedFuture(false);
    }

    @Override
    public CompletableFuture<Boolean> deleteAchievement(String key) {
        return CompletableFuture.completedFuture(false);
    }

    @Override
    public CompletableFuture<Boolean> retitleAchievement(String key, String title, String description) {
        return CompletableFuture.completedFuture(false);
    }
}
