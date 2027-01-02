package io.github.mcipos.mcstory.bukkit.chronicle;

import io.github.mcengine.mclibs.api.agent.AgentReply;
import io.github.mcengine.mclibs.api.agent.AgentRequest;
import io.github.mcengine.mclibs.api.agent.AgentService;
import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcengine.mclibs.api.agent.ToolCaller;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * MCStory's own agent: prompted as the server, on the text model and key the
 * {@code agents} block resolves to.
 */
public final class StoryAgent {

    /**
     * The plugin that runs agents, as messages name it.
     */
    public static final String PROVIDER = "MCAgents";

    /**
     * The longest one answer may take, so an agent that never answers does not stop the next one.
     */
    private static final int ANSWER_MINUTES = 15;

    /**
     * Finds the running agent service; looked up on every use, because MCAgents
     * can stop or reload.
     */
    private final Supplier<Optional<AgentService>> service;

    /**
     * The {@code agents} block.
     */
    private final AgentsSettings settings;

    /**
     * Creates the agent.
     *
     * @param service  Finds the running agent service.
     * @param settings The {@code agents} block.
     */
    public StoryAgent(Supplier<Optional<AgentService>> service, AgentsSettings settings) {
        this.service = service;
        this.settings = settings;
    }

    /**
     * Reports whether an agent service is running.
     *
     * @return True while one is.
     */
    public boolean isAvailable() {
        return service.get().isPresent();
    }

    /**
     * Finds a tool another plugin gave the agent service.
     *
     * @param name The tool name.
     * @return The tool, empty without the service or the plugin.
     */
    public Optional<AgentTool> tool(String name) {
        return service.get().flatMap(running -> running.tool(name));
    }

    /**
     * Gets the model the agent runs on.
     *
     * @return The model, blank when none is configured.
     */
    public String model() {
        return settings.resolveModel(Modality.TEXT, service.get());
    }

    /**
     * Reports whether a model and a key are configured.
     *
     * @return True when both are.
     */
    public boolean isConfigured() {
        return !model().isBlank() && !settings.resolveToken(service.get()).isBlank();
    }

    /**
     * Prompts the agent on exactly the tools given.
     *
     * @param prompt The prompt.
     * @param tools  The tools the agent may call.
     * @return A future holding the agent's final answer.
     */
    public CompletableFuture<String> prompt(String prompt, List<AgentTool> tools) {
        Optional<AgentService> running = service.get();
        if (running.isEmpty()) {
            return CompletableFuture.failedFuture(new IllegalStateException(PROVIDER + " is not available."));
        }
        AgentRequest request = AgentRequest.of(ToolCaller.SERVER, settings.resolveModel(Modality.TEXT, running), prompt)
            .withToken(settings.resolveToken(running))
            .withTools(tools);
        try {
            return running.get().send(request).thenApply(AgentReply::content)
                .orTimeout(ANSWER_MINUTES, TimeUnit.MINUTES);
        } catch (RuntimeException e) {
            return CompletableFuture.failedFuture(e);
        }
    }
}
