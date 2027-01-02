package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.api.model.Story;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * An in-memory port: one online player, Steve, who may write only when
 * {@link #steveMayWrite} is set.
 */
final class FakePort implements StoryToolPort {

    static final UUID STEVE = UUID.fromString("11111111-2222-3333-4444-555555555555");

    final List<Story> stories = new ArrayList<>();
    final Map<String, Achievement> achievements = new LinkedHashMap<>();
    boolean steveMayWrite;
    boolean unreadable;

    @Override
    public CompletableFuture<Boolean> mayWrite(ToolCaller caller) {
        return CompletableFuture.completedFuture(caller.isServer()
            || (steveMayWrite && caller.playerUuid().filter(STEVE::equals).isPresent()));
    }

    @Override
    public CompletableFuture<Boolean> isOnlinePlayer(UUID playerUuid) {
        return CompletableFuture.completedFuture(STEVE.equals(playerUuid));
    }

    @Override
    public CompletableFuture<Optional<UUID>> resolvePlayer(String nameOrUuid) {
        boolean steve = Set.of("Steve", STEVE.toString()).contains(nameOrUuid);
        return CompletableFuture.completedFuture(steve ? Optional.of(STEVE) : Optional.empty());
    }

    @Override
    public CompletableFuture<Boolean> saveStory(Story story) {
        stories.add(0, story);
        return CompletableFuture.completedFuture(true);
    }

    @Override
    public CompletableFuture<Optional<Story>> story(UUID id) {
        if (unreadable) {
            return CompletableFuture.failedFuture(new IllegalStateException("offline"));
        }
        return CompletableFuture.completedFuture(stories.stream().filter(s -> s.id().equals(id)).findFirst());
    }

    @Override
    public CompletableFuture<Boolean> updateStory(Story story) {
        for (int i = 0; i < stories.size(); i++) {
            if (stories.get(i).id().equals(story.id())) {
                stories.set(i, story);
                return CompletableFuture.completedFuture(true);
            }
        }
        return CompletableFuture.completedFuture(false);
    }

    @Override
    public CompletableFuture<AwardResult> award(Achievement achievement) {
        String id = achievement.account() + "/" + achievement.key();
        Achievement held = achievements.putIfAbsent(id, achievement);
        return CompletableFuture.completedFuture(new AwardResult(held == null, held == null ? achievement : held));
    }

    @Override
    public CompletableFuture<List<Story>> recentStories(int limit) {
        return CompletableFuture.completedFuture(stories.subList(0, Math.min(limit, stories.size())));
    }

    @Override
    public CompletableFuture<List<Achievement>> achievements(Account account) {
        return CompletableFuture.completedFuture(achievements.values().stream()
            .filter(a -> a.account().equals(account)).toList());
    }

    @Override
    public CompletableFuture<Boolean> may(ToolCaller caller, String permission) {
        return CompletableFuture.completedFuture(caller.isServer());
    }

    @Override
    public CompletableFuture<Boolean> deleteStory(UUID id) {
        return CompletableFuture.completedFuture(stories.removeIf(s -> s.id().equals(id)));
    }

    @Override
    public CompletableFuture<Boolean> deleteAchievement(String key) {
        return CompletableFuture.completedFuture(achievements.values().removeIf(a -> a.key().equals(key)));
    }

    @Override
    public CompletableFuture<Boolean> retitleAchievement(String key, String title, String description) {
        boolean held = achievements.values().stream().anyMatch(a -> a.key().equals(key));
        achievements.replaceAll((id, a) -> a.key().equals(key) ? new Achievement(a.account(), key, title,
            description == null ? a.description() : description, a.source(), a.awardedAt()) : a);
        return CompletableFuture.completedFuture(held);
    }
}
