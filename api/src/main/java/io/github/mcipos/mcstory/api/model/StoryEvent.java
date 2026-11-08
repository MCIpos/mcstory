package io.github.mcipos.mcstory.api.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * One piece of raw data a story can be written from: something that happened
 * on the server, reported by MCStory's own listeners or by another plugin.
 *
 * @param source     Who reported it, such as {@code minecraft} or a plugin name.
 * @param type       What kind of thing happened, such as {@code advancement} or {@code death}.
 * @param playerUuid The player involved, or null when none is.
 * @param playerName That player's name, or null when none is.
 * @param details    What happened, in plain words, at most {@value #DETAILS_MAX} characters.
 * @param occurredAt When it happened.
 */
public record StoryEvent(String source, String type, UUID playerUuid, String playerName, String details,
                         Instant occurredAt) {

    /**
     * The longest details allowed.
     */
    public static final int DETAILS_MAX = 2_000;

    /**
     * The longest type allowed.
     */
    public static final int TYPE_MAX = 64;

    /**
     * Checks and trims the values.
     *
     * @throws IllegalArgumentException When a required text field is blank or too long.
     */
    public StoryEvent {
        Objects.requireNonNull(occurredAt, "occurredAt");
        source = Text.required(source, "source", Story.SOURCE_MAX);
        type = Text.required(type, "type", TYPE_MAX);
        details = Text.required(details, "details", DETAILS_MAX);
        playerName = (playerName == null || playerName.isBlank()) ? null : playerName.trim();
    }

    /**
     * Reports something that happened now.
     *
     * @param source     Who reports it.
     * @param type       What kind of thing happened.
     * @param playerUuid The player involved, or null.
     * @param playerName That player's name, or null.
     * @param details    What happened.
     * @return The event.
     */
    public static StoryEvent now(String source, String type, UUID playerUuid, String playerName, String details) {
        return new StoryEvent(source, type, playerUuid, playerName, details, Instant.now());
    }
}
