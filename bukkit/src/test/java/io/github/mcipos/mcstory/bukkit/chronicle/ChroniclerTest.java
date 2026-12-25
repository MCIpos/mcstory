package io.github.mcipos.mcstory.bukkit.chronicle;

import io.github.mcengine.mclibs.api.agent.AgentReply;
import io.github.mcengine.mclibs.api.agent.AgentRequest;
import io.github.mcengine.mclibs.api.agent.AgentService;
import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcipos.mcstory.api.model.StoryEvent;
import io.github.mcipos.mcstory.common.chronicle.ChroniclePrompt;
import io.github.mcipos.mcstory.common.chronicle.EventQueue;
import io.github.mcipos.mcstory.tools.StoryToolPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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
    private final AgentService service = mock(AgentService.class);
    private final StoryToolPort port = mock(StoryToolPort.class);
    private Optional<AgentService> running = Optional.of(service);
    private boolean storageReady = true;
    private Chronicler chronicler;

    @BeforeEach
    void setUp() {
        when(service.model(any())).thenReturn("some/model");
        when(service.token()).thenReturn("key");
        StoryAgent agent = new StoryAgent(() -> running, new AgentsSettings(null, null));
        chronicler = new Chronicler(Logger.getLogger("ChroniclerTest"), queue, agent, port, () -> storageReady, 2);
        queue.offer(FIRST);
        queue.offer(SECOND);
    }

    private void answerWith(CompletableFuture<AgentReply> answer) {
        when(service.send(any())).thenReturn(answer);
    }

    private static AgentReply reply(String text) {
        return new AgentReply(text, 0, 0, 0);
    }

    @Test
    void writesOneBatchAtATime() {
        CompletableFuture<AgentReply> answer = new CompletableFuture<>();
        answerWith(answer);
        queue.offer(THIRD);

        chronicler.tick();
        assertTrue(chronicler.isRunning());
        chronicler.tick();
        assertEquals(1, queue.size());
        ArgumentCaptor<AgentRequest> sent = ArgumentCaptor.forClass(AgentRequest.class);
        verify(service).send(sent.capture());
        assertEquals(ToolCaller.SERVER, sent.getValue().caller());
        assertEquals("some/model", sent.getValue().model());
        assertEquals("key", sent.getValue().token());
        assertEquals(ChroniclePrompt.build(List.of(FIRST, SECOND)), sent.getValue().prompt());
        assertEquals(3, sent.getValue().tools().size());

        answer.complete(reply("Recorded one story."));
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

        running = Optional.empty();
        chronicler.tick();
        running = Optional.of(service);

        when(service.token()).thenReturn("");
        chronicler.tick();

        assertEquals(2, queue.size());
        assertFalse(chronicler.isRunning());
        verify(service, never()).send(any());
    }

    @Test
    void anAgentThatThrowsDoesNotBlockTheNextBatch() {
        when(service.send(any())).thenThrow(new IllegalStateException("closed"));

        chronicler.tick();
        assertFalse(chronicler.isRunning());
        assertEquals(2, queue.size());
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
    void aBatchThatFailedAfterASavedStoryIsNotRepeated() {
        when(port.mayWrite(any())).thenReturn(CompletableFuture.completedFuture(true));
        when(port.saveStory(any())).thenReturn(CompletableFuture.completedFuture(true));
        when(service.send(any())).thenAnswer(call -> {
            call.<AgentRequest>getArgument(0).tools().getFirst()
                .execute(Map.of("title", "Dawn", "content", "The sun rose."), ToolCaller.SERVER).join();
            return CompletableFuture.failedFuture(new IllegalStateException("503"));
        });

        chronicler.tick();

        assertFalse(chronicler.isRunning());
        assertEquals(0, queue.size());
        assertEquals(0, queue.dropped());
    }

    @Test
    void aBatchWrittenOnTheSecondTryIsNotDropped() {
        answerWith(CompletableFuture.failedFuture(new IllegalStateException("503")));
        chronicler.tick();
        answerWith(CompletableFuture.completedFuture(reply("Recorded.")));
        chronicler.tick();

        assertEquals(0, queue.size());
        assertEquals(0, queue.dropped());
    }
}
