package io.github.mcipos.mcstory.bukkit.chronicle;

import io.github.mcipos.mcstory.bukkit.bridge.MCAgentsBridge;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletionException;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StoryWriterTest {

    private static final Logger LOGGER = Logger.getLogger(StoryWriterTest.class.getName());

    private static String refusal(StoryWriter writer, String request) {
        CompletionException failed = assertThrows(CompletionException.class, () -> writer.write(request).join());
        return failed.getCause().getMessage();
    }

    @Test
    void refusesBeforeReachingTheAgentWhenItCannotRun() {
        MCAgentsBridge unbound = new MCAgentsBridge(LOGGER);
        Chronicler.AgentTarget usable = new Chronicler.AgentTarget("openrouter/free", "key");

        StoryWriter waiting = new StoryWriter(LOGGER, unbound, List.of(), () -> usable, () -> false);
        assertEquals("Storage is still connecting; try again shortly.", refusal(waiting, "Tell of the dawn"));

        StoryWriter noAgents = new StoryWriter(LOGGER, unbound, List.of(), () -> usable, () -> true);
        assertEquals("MCAgents is not available.", refusal(noAgents, "Tell of the dawn"));
        assertEquals("The request is empty.", refusal(noAgents, "  "));
        assertFalse(noAgents.isRunning());
    }
}
