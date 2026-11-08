package io.github.mcipos.mcstory.common.chronicle;

import io.github.mcipos.mcstory.api.model.StoryEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventQueueTest {

    private static StoryEvent event(String details) {
        return StoryEvent.now("minecraft", "death", null, null, details);
    }

    @Test
    void dropsWhenFullAndDrainsOldestFirst() {
        EventQueue queue = new EventQueue(2);
        StoryEvent a = event("a");
        StoryEvent b = event("b");

        assertTrue(queue.offer(a));
        assertTrue(queue.offer(b));
        assertFalse(queue.offer(event("c")));
        assertFalse(queue.offer(null));
        assertEquals(2, queue.dropped());

        assertEquals(List.of(a), queue.drain(1));
        assertEquals(List.of(b), queue.drain(10));
        assertTrue(queue.drain(10).isEmpty());
        assertEquals(0, queue.size());
    }

    @Test
    void requeuePutsABatchBackAtTheHeadInOrder() {
        EventQueue queue = new EventQueue(3);
        StoryEvent a = event("a");
        StoryEvent b = event("b");
        StoryEvent c = event("c");
        queue.offer(a);
        queue.offer(b);
        List<StoryEvent> batch = queue.drain(2);
        queue.offer(c);

        assertEquals(2, queue.requeue(batch));
        assertEquals(List.of(a, b, c), queue.drain(10));
        assertEquals(0, queue.dropped());
    }

    @Test
    void requeueDropsWhatNoLongerFits() {
        EventQueue queue = new EventQueue(2);
        StoryEvent a = event("a");
        StoryEvent b = event("b");
        queue.offer(a);
        queue.offer(b);
        List<StoryEvent> batch = queue.drain(2);
        StoryEvent c = event("c");
        queue.offer(c);

        assertEquals(1, queue.requeue(batch));
        assertEquals(List.of(b, c), queue.drain(10));
        assertEquals(1, queue.dropped());

        queue.countDropped(3);
        assertEquals(4, queue.dropped());
    }
}
