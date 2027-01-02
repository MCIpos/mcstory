package io.github.mcipos.mcstory.bukkit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.bukkit.message.PlayerAlerts;
import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.bukkit.bridge.BukkitStoryToolPort;
import io.github.mcipos.mcstory.common.MCStoryProvider;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

class StoryAlertTest {

    private static final UUID STEVE = UUID.randomUUID();

    private final MCStoryProvider archive = mock(MCStoryProvider.class);
    private final PlayerAlerts alerts = mock(PlayerAlerts.class);
    private final BukkitStoryToolPort port = new BukkitStoryToolPort(mock(Plugin.class), this.archive, this.alerts);

    @Test
    void onlyThePlayerOfAStoredStoryIsTold() {
        when(this.archive.saveStory(any())).thenReturn(CompletableFuture.completedFuture(true));
        this.port.saveStory(Story.create("The Gate", "Steve went in.", Account.player(STEVE), "minecraft")).join();
        this.port.saveStory(Story.create("Dawn", "The sun rose.", null, "minecraft")).join();
        when(this.archive.saveStory(any())).thenReturn(CompletableFuture.completedFuture(false));
        this.port.saveStory(Story.create("The Gate", "Again.", Account.player(STEVE), "minecraft")).join();

        verify(this.alerts).good(STEVE, "story_written", "A story tells about you now: The Gate");
        verifyNoMoreInteractions(this.alerts);
    }

    @Test
    void theStoriesOfAPlayerAreListedWithTheirIds() {
        Story story = Story.create("The Gate", "Steve went in.", Account.player(STEVE), "minecraft");
        when(this.archive.accountStories(any(), anyInt())).thenReturn(CompletableFuture.completedFuture(List.of(story)));
        String answer = this.port.describe(STEVE).join();
        assertTrue(answer.contains("The Gate, ") && answer.contains(story.id().toString()), answer);

        when(this.archive.accountStories(any(), anyInt())).thenReturn(CompletableFuture.completedFuture(List.of()));
        assertEquals("No story tells about them.", this.port.describe(STEVE).join());
    }
}
