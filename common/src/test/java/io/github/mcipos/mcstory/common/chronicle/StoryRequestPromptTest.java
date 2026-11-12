package io.github.mcipos.mcstory.common.chronicle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StoryRequestPromptTest {

    @Test
    void carriesTheInstructionsAndTheTrimmedRequest() {
        String prompt = StoryRequestPrompt.build("  Tell how Steve founded the village.  ");
        assertTrue(prompt.startsWith(StoryRequestPrompt.INSTRUCTIONS));
        assertTrue(prompt.endsWith("The operator's request:\nTell how Steve founded the village.\n"), prompt);
        assertTrue(prompt.contains("mcstory_update_story"));
        assertTrue(prompt.contains("mcstory_record_story"));
    }

    @Test
    void refusesABlankOrOverlongRequest() {
        assertThrows(IllegalArgumentException.class, () -> StoryRequestPrompt.build(" "));
        assertThrows(IllegalArgumentException.class, () -> StoryRequestPrompt.build(null));
        String longest = "x".repeat(StoryRequestPrompt.REQUEST_MAX);
        assertTrue(StoryRequestPrompt.build(longest).contains(longest));
        assertThrows(IllegalArgumentException.class, () -> StoryRequestPrompt.build(longest + "x"));
    }
}
