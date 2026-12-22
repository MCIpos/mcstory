package io.github.mcipos.mcstory.bukkit.chronicle;

import io.github.mcipos.mcstory.api.model.StoryEvent;
import io.github.mcipos.mcstory.bukkit.bridge.MCAgentsBridge;
import io.github.mcipos.mcstory.common.chronicle.ChroniclePrompt;
import io.github.mcipos.mcstory.common.chronicle.EventQueue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Proves when a batch is taken off the queue and what happens to one the agent
 * could not write.
 */
class ChroniclerTest {

    private static final StoryEvent FIRST = StoryEvent.now("minecraft", "death", null, null, "first");
    private static final StoryEvent SECOND = StoryEvent.now("minecraft", "death", null, null, "second");
    private static final StoryEvent THIRD = StoryEvent.now("minecraft", "death", null, null, "third");

    private final EventQueue queue = new EventQueue(10);
    private final MCAgentsBridge bridge = mock(MCAgentsBridge.class);
    private boolean storageReady = true;
    private String key = "key";
    private Chronicler chronicler;

    @BeforeEach
    void setUp() {
        when(bridge.isAvailable()).thenReturn(true);
        chronicler = new Chronicler(Logger.getLogger("ChroniclerTest"), queue, bridge, List.of(),
            () -> new Chronicler.AgentTarget("some/model", key), () -> storageReady, 2);
        queue.offer(FIRST);
        queue.offer(SECOND);
    }

    private void answerWith(CompletableFuture<String> answer) {
        when(bridge.prompt(any(), any(), any(), any())).thenReturn(answer);
    }

    @Test
    void writesOneBatchAtATime() {
        CompletableFuture<String> answer = new CompletableFuture<>();
        answerWith(answer);
        queue.offer(THIRD);

        chronicler.tick();
        assertTrue(chronicler.isRunning());
        chronicler.tick();
        assertEquals(1, queue.size());
        verify(bridge).prompt(eq("some/model"), eq("key"), eq(ChroniclePrompt.build(List.of(FIRST, SECOND))),
            eq(List.of()));

        answer.complete("Recorded one story.");
        assertFalse(chronicler.isRunning());
        chronicler.tick();
        assertEquals(0, queue.size());
        assertEquals(0, queue.dropped());
    }

    @Test
    void leavesEventsQueuedWhileNoBatchCanBeWritten() {
        storageReady = false;
        chronicler.tick();
        storageReady = true;

        when(bridge.isAvailable()).thenReturn(false);
        chronicler.tick();
        when(bridge.isAvailable()).thenReturn(true);

        key = "openrouter_api_key";
        chronicler.tick();

        assertEquals(2, queue.size());
        assertFalse(chronicler.isRunning());
        verify(bridge, never()).prompt(any(), any(), any(), any());
    }

    @Test
    void putsAFailedBatchBackOnceThenDropsIt() {
        answerWith(CompletableFuture.failedFuture(new IllegalStateException("503")));

        chronicler.tick();
        assertFalse(chronicler.isRunning());
        assertEquals(2, queue.size());
        assertEquals(0, queue.dropped());

        chronicler.tick();
        assertEquals(0, queue.size());
        assertEquals(2, queue.dropped());
    }

    @Test
    void aBatchWrittenOnTheSecondTryIsNotDropped() {
        answerWith(CompletableFuture.failedFuture(new IllegalStateException("503")));
        chronicler.tick();
        answerWith(CompletableFuture.completedFuture("Recorded."));
        chronicler.tick();

        assertEquals(0, queue.size());
        assertEquals(0, queue.dropped());
    }
}
