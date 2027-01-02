package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.agent.ToolCaller;

import java.util.concurrent.CompletableFuture;

/**
 * Hands a request for a story to MCStory's own agent, which adds a new story
 * or updates one already archived. Implemented by the bukkit module.
 */
@FunctionalInterface
public interface StoryWriterPort {

    /**
     * Asks the agent for a story.
     *
     * @param request What the story should be.
     * @param caller  Who asks; the tools of other plugins run as this caller.
     * @return A future holding the agent's one-line answer; it completes
     *         exceptionally, with a message fit to show, when the agent cannot run.
     */
    CompletableFuture<String> write(String request, ToolCaller caller);
}
