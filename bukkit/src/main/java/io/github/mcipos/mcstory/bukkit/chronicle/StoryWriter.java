package io.github.mcipos.mcstory.bukkit.chronicle;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcengine.mclibs.common.text.ErrorText;
import io.github.mcipos.mcstory.common.chronicle.StoryRequestPrompt;
import io.github.mcipos.mcstory.tools.AchievementTools;
import io.github.mcipos.mcstory.tools.StoryWriterPort;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.logging.Logger;

/**
 * Writes a story on request, for {@code /story create <prompt>} and the
 * {@code mcstory_create_story} tool.
 *
 * <p>It runs MCStory's own agent as the server, on the model and key the
 * {@code agents} block resolves to, with the tools that read, record and update
 * stories, and MCAchievement's tools, run as the caller, when it is installed. The agent decides whether the request is a new story or a change to
 * one already archived, and saves it through those tools. One request runs at
 * a time; another one meanwhile is refused rather than queued.</p>
 */
public final class StoryWriter implements StoryWriterPort {

    /**
     * The plugin logger.
     */
    private final Logger logger;

    /**
     * MCStory's agent.
     */
    private final StoryAgent agent;

    /**
     * The tools the agent writes with.
     */
    private final List<AgentTool> tools;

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
     * @param agent        MCStory's agent.
     * @param tools        The tools the agent writes with.
     * @param storageReady Whether storage is ready.
     */
    public StoryWriter(Logger logger, StoryAgent agent, List<AgentTool> tools,
                       BooleanSupplier storageReady) {
        this.logger = logger;
        this.agent = agent;
        this.tools = List.copyOf(tools);
        this.storageReady = storageReady;
    }

    @Override
    public CompletableFuture<String> write(String request, ToolCaller caller) {
        String prompt;
        try {
            prompt = StoryRequestPrompt.build(request);
        } catch (IllegalArgumentException e) {
            return refuse(e.getMessage() + ".");
        }
        if (!storageReady.getAsBoolean()) {
            return refuse("Storage is still connecting; try again shortly.");
        }
        if (!agent.isAvailable()) {
            return refuse(StoryAgent.PROVIDER + " is not available.");
        }
        if (!agent.isConfigured()) {
            return refuse("No AI model or API key is configured.");
        }
        if (!running.compareAndSet(false, true)) {
            return refuse("The agent is already writing a story; try again when it is done.");
        }
        List<AgentTool> offered = new ArrayList<>(tools);
        offered.addAll(AchievementTools.borrow(agent::tool, caller, null, () -> true));
        return agent.prompt(prompt, offered).handle((text, ex) -> {
            running.set(false);
            if (ex != null) {
                logger.warning("The agent could not write the requested story: " + ex.getMessage());
                throw new IllegalStateException("The agent could not write it: " + ErrorText.of(ex), ex);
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
}
