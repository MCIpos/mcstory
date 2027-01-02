package io.github.mcipos.mcstory.common;

import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.api.model.StoryEvent;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModelTest {

    @Test
    void refusesBlankOrOversizedText() {
        UUID id = UUID.randomUUID();
        Instant at = Instant.EPOCH;
        assertThrows(IllegalArgumentException.class, () -> new Story(id, " ", "x", null, "s", at));
        assertThrows(IllegalArgumentException.class,
            () -> new Story(id, "t", "x".repeat(Story.CONTENT_MAX + 1), null, "s", at));
        assertEquals("t", new Story(id, " t ", "x", null, "s", at).title());
    }

    @Test
    void blankNameIsNoName() {
        assertNull(StoryEvent.now("minecraft", "join", null, "  ", "joined").name());
    }
}
