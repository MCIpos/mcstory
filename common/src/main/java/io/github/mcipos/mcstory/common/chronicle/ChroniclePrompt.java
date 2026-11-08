package io.github.mcipos.mcstory.common.chronicle;

import io.github.mcipos.mcstory.api.model.StoryEvent;

import java.util.List;

/**
 * Writes the prompt MCStory's chronicler hands its agent: who the agent is,
 * what to do with the batch, and the batch itself.
 */
public final class ChroniclePrompt {

    /**
     * The standing instructions, ahead of every batch.
     */
    static final String INSTRUCTIONS = """
        You are the chronicler of this Minecraft server: its historian and storyteller.
        Below are raw events that happened since you last wrote. Turn the ones worth
        remembering into lore for the server's story archive.

        - Write in an immersive, in-world voice, as a bard or archivist would. Keep
          every fact true to the events; never invent deaths, kills or places.
        - Call mcstory_record_story once for each story you write. One story may
          weave several related events together. Name the account it is about by the
          account_type and account_uuid given below; leave both out for a story about
          the server itself.
        - Call mcstory_award_achievement only for a deed that is genuinely
          remarkable, to the account given below, with a stable snake_case key, a
          title and what it was for.
        - You may call mcstory_get_recent_stories to stay consistent with earlier lore.
        - Routine events need no story. Writing nothing is a valid answer.

        When you are done, answer with one line saying what you recorded.
        """;

    /**
     * Prevents instantiation: this class holds a static builder only.
     */
    private ChroniclePrompt() {
    }

    /**
     * Builds the prompt for one batch.
     *
     * @param events The batch, oldest first.
     * @return The prompt.
     */
    public static String build(List<StoryEvent> events) {
        StringBuilder out = new StringBuilder(INSTRUCTIONS).append("\nEvents (").append(events.size())
            .append("), oldest first:\n");
        for (StoryEvent event : events) {
            out.append("- ").append(event.occurredAt()).append(" [").append(event.source()).append('/')
                .append(event.type()).append(']');
            if (event.account() != null) {
                out.append(' ').append(event.name() == null ? "unknown" : event.name())
                    .append(" (account_type ").append(event.account().type())
                    .append(", account_uuid ").append(event.account().uuid()).append(')');
            }
            out.append(": ").append(event.details().replace('\n', ' ')).append('\n');
        }
        return out.toString();
    }
}
