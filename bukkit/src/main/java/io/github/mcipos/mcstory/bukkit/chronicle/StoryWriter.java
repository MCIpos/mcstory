package io.github.mcipos.mcstory.bukkit.chronicle;

import io.github.mcipos.mcstory.bukkit.bridge.MCAgentsBridge;
import io.github.mcipos.mcstory.common.chronicle.StoryRequestPrompt;
import io.github.mcipos.mcstory.tools.PluginTool;
import io.github.mcipos.mcstory.tools.StoryWriterPort;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import java.util.logging.Logger;

/**
 * Writes a story on request, for {@code /story create <prompt>} and the
 * {@code mcstory_create_story} tool.
 *
 * <p>It runs MCStory's own agent as the server, on the model and key the
 * {@code agents} block resolves to, with the tools that read, record and update
 * stories. The agent decides whether the request is a new story or a change to
 * one already archived, and saves it through those tools. One request runs at
 * a time; another one meanwhile is refused rather than queued.</p>
 */
public final class StoryWriter implements StoryWriterPort {

    /**
     * The plugin logger.
     */
    private final Logger logger;

    /**
     * The binding to MCAgents.
     */
    private final MCAgentsBridge bridge;

    /**
     * The tools the agent writes with.
     */
    private final List<PluginTool> tools;

    /**
     * Resolves the model and key at the moment a request runs.
     */
    private final Supplier<Chronicler.AgentTarget> target;

    /**
     * Whether storage is ready.
     */
    private final BooleanSupplier storageReady;

    /**
     * Guards against a second request while one is running.
     */
    private final AtomicBoolean running = new AtomicBoolean();

    /**
     * Creates the writer.
     *
     * @param logger       The plugin logger.
     * @param bridge       The binding to MCAgents.
     * @param tools        The tools the agent writes with.
     * @param target       Resolves the model and key.
     * @param storageReady Whether storage is ready.
     */
    public StoryWriter(Logger logger, MCAgentsBridge bridge, List<PluginTool> tools,
                       Supplier<Chronicler.AgentTarget> target, BooleanSupplier storageReady) {
        this.logger = logger;
        this.bridge = bridge;
        this.tools = List.copyOf(tools);
        this.target = target;
        this.storageReady = storageReady;
    }

    @Override
    public CompletableFuture<String> write(String request) {
        String prompt;
        try {
            prompt = StoryRequestPrompt.build(request);
        } catch (IllegalArgumentException e) {
            return refuse(e.getMessage() + ".");
        }
        if (!storageReady.getAsBoolean()) {
            return refuse("Storage is still connecting; try again shortly.");
        }
        if (!bridge.isAvailable()) {
            return refuse(MCAgentsBridge.PLUGIN_NAME + " is not available.");
        }
        Chronicler.AgentTarget resolved = target.get();
        if (!resolved.usable()) {
            return refuse("No AI model or OpenRouter key is configured.");
        }
        if (!running.compareAndSet(false, true)) {
            return refuse("The agent is already writing a story; try again when it is done.");
        }
        CompletableFuture<String> answer;
        try {
            answer = bridge.prompt(resolved.model(), resolved.token(), prompt, tools);
        } catch (RuntimeException e) {
            running.set(false);
            return CompletableFuture.failedFuture(e);
        }
        return answer.handle((text, ex) -> {
            running.set(false);
            if (ex != null) {
                logger.warning("The agent could not write the requested story: " + ex.getMessage());
                throw new IllegalStateException("The agent could not write it: " + rootMessage(ex), ex);
            }
            String line = (text == null || text.isBlank()) ? "The agent finished without a reply." : text.strip();
            logger.info("Story request: " + line);
            return line;
        });
    }

    /**
     * Reports whether a request is being written right now.
     *
     * @return True while the agent runs.
     */
    public boolean isRunning() {
        return running.get();
    }

    /**
     * Fails a request before it reaches the agent.
     *
     * @param reason Why, fit to show.
     * @return The failed future.
     */
    private static CompletableFuture<String> refuse(String reason) {
        return CompletableFuture.failedFuture(new IllegalStateException(reason));
    }

    /**
     * Finds the innermost message of a failure.
     *
     * @param ex The failure.
     * @return Its deepest message.
     */
    private static String rootMessage(Throwable ex) {
        Throwable cause = ex;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage();
    }
}
