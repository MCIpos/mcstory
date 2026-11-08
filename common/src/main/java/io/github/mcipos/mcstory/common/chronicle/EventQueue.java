package io.github.mcipos.mcstory.common.chronicle;

import io.github.mcipos.mcstory.api.model.StoryEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.atomic.AtomicLong;

/**
 * The raw events waiting to be written up: bounded, safe from any thread, and
 * never blocking a caller. When it is full a new event is dropped and counted,
 * so a burst can never grow memory without limit. A batch that could not be
 * written can be put back at the head, so it is the next one taken.
 */
public final class EventQueue {

    /**
     * The waiting events.
     */
    private final BlockingDeque<StoryEvent> events;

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
        this.events = new LinkedBlockingDeque<>(Math.max(1, capacity));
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
     * Puts a batch back at the head of the queue, in its original order, so it
     * is taken again before anything that arrived since. Events that no longer
     * fit, because new ones filled the queue meanwhile, are dropped and counted.
     *
     * @param batch The batch, oldest first, as {@link #drain(int)} returned it.
     * @return How many events were put back.
     */
    public int requeue(List<StoryEvent> batch) {
        int putBack = 0;
        for (int i = batch.size() - 1; i >= 0; i--) {
            if (events.offerFirst(batch.get(i))) {
                putBack++;
            } else {
                dropped.incrementAndGet();
            }
        }
        return putBack;
    }

    /**
     * Counts events given up on elsewhere, such as a batch that failed twice.
     *
     * @param count How many were given up.
     */
    public void countDropped(int count) {
        if (count > 0) {
            dropped.addAndGet(count);
        }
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
