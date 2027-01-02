package io.github.mcipos.mcstory.bukkit.chronicle;

import io.github.mcengine.mclibs.api.agent.AgentReply;
import io.github.mcengine.mclibs.api.agent.AgentService;
import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcengine.mclibs.api.agent.Modality;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StoryWriterTest {

    private static final Logger LOGGER = Logger.getLogger(StoryWriterTest.class.getName());

    private static String refusal(StoryWriter writer, String request) {
        CompletionException failed = assertThrows(CompletionException.class, () -> writer.write(request, ToolCaller.SERVER).join());
        return failed.getCause().getMessage();
    }

    @Test
    void refusesBeforeReachingTheAgentWhenItCannotRun() {
        StoryAgent absent = new StoryAgent(Optional::empty, new AgentsSettings(null, null));

        StoryWriter waiting = new StoryWriter(LOGGER, absent, List.of(), () -> false);
        assertEquals("Storage is still connecting; try again shortly.", refusal(waiting, "Tell of the dawn"));

        StoryWriter noAgents = new StoryWriter(LOGGER, absent, List.of(), () -> true);
        assertEquals("MCAgents is not available.", refusal(noAgents, "Tell of the dawn"));
        assertEquals("The request is empty.", refusal(noAgents, "  "));
        assertFalse(noAgents.isRunning());
    }

    @Test
    void writesOneRequestAtATimeAndReportsAFailure() {
        AgentService service = mock(AgentService.class);
        when(service.token()).thenReturn("global-key");
        CompletableFuture<AgentReply> answer = new CompletableFuture<>();
        when(service.send(any())).thenReturn(answer);
        StoryAgent agent = new StoryAgent(() -> Optional.of(service), new AgentsSettings(null,
            Map.of(Modality.TEXT, "own/model")));
        StoryWriter writer = new StoryWriter(LOGGER, agent, List.of(), () -> true);

        CompletableFuture<String> first = writer.write("Tell of the dawn", ToolCaller.SERVER);
        assertEquals("The agent is already writing a story; try again when it is done.", refusal(writer, "And dusk"));
        answer.complete(new AgentReply(" Added \"Dawn\". ", 0, 0, 0));
        assertEquals("Added \"Dawn\".", first.join());

        when(service.send(any())).thenReturn(CompletableFuture.failedFuture(new IllegalStateException("503")));
        assertEquals("The agent could not write it: 503", refusal(writer, "And dusk"));
        assertFalse(writer.isRunning());
    }
}
