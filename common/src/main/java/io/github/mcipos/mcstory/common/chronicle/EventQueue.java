package io.github.mcipos.mcstory.common.chronicle;

import io.github.mcipos.mcstory.api.model.StoryEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicLong;

/**
 * The raw events waiting to be written up: bounded, safe from any thread, and
 * never blocking a caller. When it is full a new event is dropped and counted,
 * so a burst can never grow memory without limit.
 */
public final class EventQueue {

    /**
     * The waiting events.
     */
    private final BlockingQueue<StoryEvent> events;

    /**
     * How many events were dropped because the queue was full.
     */
    private final AtomicLong dropped = new AtomicLong();

    /**
     * Creates the queue.
     *
     * @param capacity The most events held at once, at least 1.
     */
    public EventQueue(int capacity) {
        this.events = new ArrayBlockingQueue<>(Math.max(1, capacity));
    }

    /**
     * Adds an event without waiting.
     *
     * @param event The event.
     * @return True when it was queued, false when the queue was full.
     */
    public boolean offer(StoryEvent event) {
        if (event != null && events.offer(event)) {
            return true;
        }
        dropped.incrementAndGet();
        return false;
    }

    /**
     * Takes up to a number of the oldest events.
     *
     * @param max The most to take.
     * @return The events, oldest first; empty when none wait.
     */
    public List<StoryEvent> drain(int max) {
        List<StoryEvent> out = new ArrayList<>(Math.min(Math.max(0, max), events.size()));
        events.drainTo(out, Math.max(0, max));
        return out;
    }

    /**
     * Counts the waiting events.
     *
     * @return The count.
     */
    public int size() {
        return events.size();
    }

    /**
     * Counts the events dropped since start.
     *
     * @return The count.
     */
    public long dropped() {
        return dropped.get();
    }
}
