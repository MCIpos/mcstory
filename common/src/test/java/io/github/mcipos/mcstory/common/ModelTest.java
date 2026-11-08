package io.github.mcipos.mcstory.common;

import io.github.mcipos.mcstory.api.model.Account;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.api.model.StoryEvent;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelTest {

    @Test
    void turnsTitlesIntoKeys() {
        assertEquals("the_fall_of_the_gate", Achievement.toKey("  The Fall of the Gate! "));
        assertEquals("", Achievement.toKey("!!!"));
        assertEquals(64, Achievement.toKey("a".repeat(100)).length());
        assertTrue(Achievement.isValidKey("first_night"));
        assertFalse(Achievement.isValidKey("First-Night"));
        assertFalse(Achievement.isValidKey("_x"));
    }

    @Test
    void trimsKeysWithoutLeavingUnderscores() {
        assertEquals("a_b", Achievement.toKey("--A -- B--"));
        assertEquals("caf", Achievement.toKey("Café"));
        assertEquals("a".repeat(63), Achievement.toKey("a".repeat(63) + " b"));
        assertEquals("a".repeat(62) + "_b", Achievement.toKey("a".repeat(62) + "  b c"));
        assertEquals("x_x", Achievement.toKey("x" + "_".repeat(100_000) + "x"));
        assertEquals("", Achievement.toKey(null));
        assertTrue(Achievement.isValidKey(Achievement.toKey(" " + "ab ".repeat(40))));
    }

    @Test
    void refusesBlankOrOversizedText() {
        UUID id = UUID.randomUUID();
        Instant at = Instant.EPOCH;
        assertThrows(IllegalArgumentException.class, () -> new Story(id, " ", "x", null, "s", at));
        assertThrows(IllegalArgumentException.class,
            () -> new Story(id, "t", "x".repeat(Story.CONTENT_MAX + 1), null, "s", at));
        assertThrows(IllegalArgumentException.class,
            () -> new Achievement(Account.player(id), "Bad Key", "t", "d", "s", at));
        assertEquals("t", new Story(id, " t ", "x", null, "s", at).title());
    }

    @Test
    void blankNameIsNoName() {
        assertNull(StoryEvent.now("minecraft", "join", null, "  ", "joined").name());
    }

    @Test
    void acceptsOnlyLowerCaseAccountTypes() {
        UUID id = UUID.randomUUID();
        assertEquals("player:" + id, Account.player(id).toString());
        assertEquals("my_guild", new Account("my_guild", id).type());
        assertThrows(IllegalArgumentException.class, () -> new Account("Clan", id));
        assertThrows(IllegalArgumentException.class, () -> new Account("1clan", id));
        assertThrows(IllegalArgumentException.class, () -> new Account("c".repeat(51), id));
        assertThrows(NullPointerException.class, () -> new Account("clan", null));
    }
}
