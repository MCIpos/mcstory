package io.github.mcipos.mcstory.common;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.log.LogEntry;
import io.github.mcengine.mclibs.common.log.PluginLog;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.api.storage.IStoryStore;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Checks which changes reach the log, and that nothing secret does. */
class StoryLogEntriesTest {

    private static final UUID PLAYER = new UUID(0, 1);
    private static final UUID OTHER = new UUID(0, 2);
    private static final Story STORY = new Story(OTHER, "The first day", "SECRET", Account.player(PLAYER), "MCStory", Instant.EPOCH);
    private static final Achievement FIRST = new Achievement(Account.player(PLAYER), "first_day", "First day", "Was there", "MCStory", Instant.EPOCH);

    private final List<String> written = new ArrayList<>();
    private final IStoryStore storage = PluginLog.to(this::write).observe(IStoryStore.class, fake(), StoryLogEntries::describe);
    private Object answer;

    @Test
    void changesAreWrittenAndReadsAreNot() {
        answer = true;
        storage.saveStory(STORY);
        answer = false;
        storage.updateStory(STORY);
        answer = new AwardResult(true, FIRST);
        storage.award(FIRST);
        answer = new AwardResult(false, FIRST);
        storage.award(FIRST);
        answer = true;
        storage.deleteStory(OTHER);
        storage.retitleAchievement("first_day", "Day one", null);
        answer = false;
        storage.deleteAchievement("first_day");
        answer = List.of();
        storage.recentStories(5);

        assertEquals(String.join("\n",
            "story.written player {story=00000000-0000-0000-0000-000000000002, title=The first day, writer=MCStory, length=6, result=done}",
            "story.changed player {story=00000000-0000-0000-0000-000000000002, title=The first day, writer=MCStory, length=6, result=refused}",
            "achievement.awarded player {achievement=first_day, title=First day, awarded_by=MCStory, result=done}",
            "achievement.awarded player {achievement=first_day, title=First day, awarded_by=MCStory, result=already_awarded}",
            "story.deleted {story=00000000-0000-0000-0000-000000000002, result=done}",
            "achievement.changed {achievement=first_day, title=Day one, result=done}",
            "achievement.deleted {achievement=first_day, result=refused}"), String.join("\n", written));
    }

    /** A storage that answers every call with {@link #answer}. */
    private IStoryStore fake() {
        return (IStoryStore) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{IStoryStore.class},
            (proxy, method, arguments) -> method.getReturnType() == CompletableFuture.class
                ? CompletableFuture.completedFuture(answer) : answer);
    }

    private void write(LogEntry entry) {
        String player = PLAYER.equals(entry.playerId()) ? " player" : OTHER.equals(entry.playerId()) ? " other" : "";
        written.add(entry.type() + player + " " + entry.attributes());
    }
}
