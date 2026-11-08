package io.github.mcipos.mcstory.bukkit.chronicle;

import io.github.mcipos.mcstory.api.model.StoryEvent;
import io.github.mcipos.mcstory.bukkit.bridge.MCAgentsBridge;
import io.github.mcipos.mcstory.bukkit.scheduler.PlatformTask;
import io.github.mcipos.mcstory.bukkit.scheduler.Schedulers;
import io.github.mcipos.mcstory.common.chronicle.ChroniclePrompt;
import io.github.mcipos.mcstory.common.chronicle.EventQueue;
import io.github.mcipos.mcstory.tools.PluginTool;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import java.util.logging.Logger;

/**
 * Turns queued raw events into stories on a timer.
 *
 * <p>Every interval it takes one batch off the queue and runs MCStory's own
 * agent, as the server, on the chronicler tools, so the agent records what it
 * writes through the same tools any agent uses. A batch is only taken when it
 * can be written: while MCAgents is missing, no model or key resolves, or
 * storage is still connecting, events stay queued (and the queue drops new
 * ones once full). One batch runs at a time.</p>
 */
public final class Chronicler {

    /**
     * The placeholder MCAgents ships for "no key".
     */
    static final String TOKEN_PLACEHOLDER = "openrouter_api_key";

    /**
     * The plugin logger.
     */
    private final Logger logger;

    /**
     * Where raw events wait.
     */
    private final EventQueue queue;

    /**
     * The binding to MCAgents.
     */
    private final MCAgentsBridge bridge;

    /**
     * The tools the agent writes with.
     */
    private final List<PluginTool> tools;

    /**
     * Resolves the model and key at the moment a batch runs.
     */
    private final Supplier<AgentTarget> target;

    /**
     * Whether storage is ready.
     */
    private final BooleanSupplier storageReady;

    /**
     * The most events per batch.
     */
    private final int batchSize;

    /**
     * Guards against a second batch while one is running.
     */
    private final AtomicBoolean running = new AtomicBoolean();

    /**
     * The last reason no batch ran, so it is logged once rather than every tick.
     */
    private volatile String lastIdleReason = "";

    /**
     * The timer; null when stopped.
     */
    private volatile PlatformTask task;

    /**
     * Creates the chronicler.
     *
     * @param logger       The plugin logger.
     * @param queue        Where raw events wait.
     * @param bridge       The binding to MCAgents.
     * @param tools        The tools the agent writes with.
     * @param target       Resolves the model and key.
     * @param storageReady Whether storage is ready.
     * @param batchSize    The most events per batch.
     */
    public Chronicler(Logger logger, EventQueue queue, MCAgentsBridge bridge, List<PluginTool> tools,
                      Supplier<AgentTarget> target, BooleanSupplier storageReady, int batchSize) {
        this.logger = logger;
        this.queue = queue;
        this.bridge = bridge;
        this.tools = List.copyOf(tools);
        this.target = target;
        this.storageReady = storageReady;
        this.batchSize = batchSize;
    }

    /**
     * Starts the timer.
     *
     * @param intervalSeconds Seconds between batches.
     */
    public void start(int intervalSeconds) {
        long period = intervalSeconds * 1_000L;
        task = Schedulers.runAsyncAtFixedRate(this::tick, period, period);
    }

    /**
     * Stops the timer. A batch already running finishes on its own.
     */
    public void stop() {
        PlatformTask current = task;
        if (current != null) {
            current.cancel();
            task = null;
        }
    }

    /**
     * Reports whether a batch is being written right now.
     *
     * @return True while the agent runs.
     */
    public boolean isRunning() {
        return running.get();
    }

    /**
     * Runs one batch if one can be written.
     */
    void tick() {
        if (queue.size() == 0 || running.get()) {
            return;
        }
        AgentTarget resolved = target.get();
        String idle = idleReason(resolved);
        if (idle != null) {
            if (!idle.equals(lastIdleReason)) {
                logger.info("Not writing stories yet: " + idle + ". Events stay queued.");
                lastIdleReason = idle;
            }
            return;
        }
        lastIdleReason = "";
        if (!running.compareAndSet(false, true)) {
            return;
        }
        List<StoryEvent> batch = queue.drain(batchSize);
        if (batch.isEmpty()) {
            running.set(false);
            return;
        }
        bridge.prompt(resolved.model(), resolved.token(), ChroniclePrompt.build(batch), tools)
            .whenComplete((answer, ex) -> {
                running.set(false);
                if (ex != null) {
                    logger.warning("The chronicler could not write " + batch.size() + " event(s): " + ex.getMessage());
                } else if (answer != null && !answer.isBlank()) {
                    logger.info("Chronicler: " + answer.strip());
                }
            });
    }

    /**
     * Says why no batch can be written now.
     *
     * @param resolved The model and key.
     * @return The reason, or null when a batch can be written.
     */
    private String idleReason(AgentTarget resolved) {
        if (!storageReady.getAsBoolean()) {
            return "storage is still connecting";
        }
        if (!bridge.isAvailable()) {
            return MCAgentsBridge.PLUGIN_NAME + " is not available";
        }
        if (!resolved.usable()) {
            return "no AI model or OpenRouter key is configured";
        }
        return null;
    }

    /**
     * The model and key the chronicler's agent runs on.
     *
     * @param model The OpenRouter model; blank when none is configured.
     * @param token The OpenRouter API key; blank when none is configured.
     */
    public record AgentTarget(String model, String token) {

        /**
         * Treats a missing value or MCAgents' key placeholder as blank.
         */
        public AgentTarget {
            model = model == null ? "" : model.trim();
            token = (token == null || TOKEN_PLACEHOLDER.equalsIgnoreCase(token.trim())) ? "" : token.trim();
        }

        /**
         * Reports whether the agent can be prompted with these.
         *
         * @return True when both are set.
         */
        public boolean usable() {
            return !model.isEmpty() && !token.isEmpty();
        }
    }
}
