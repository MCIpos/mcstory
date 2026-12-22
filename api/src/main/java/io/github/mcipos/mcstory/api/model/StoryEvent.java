package io.github.mcipos.mcstory.api.model;

import io.github.mcengine.mclibs.api.account.Account;

import java.time.Instant;
import java.util.Objects;

/**
 * One piece of raw data a story can be written from: something that happened
 * on the server, reported by MCStory's own listeners or by another plugin.
 *
 * @param source     Who reported it, such as {@code minecraft} or a plugin name.
 * @param type       What kind of thing happened, such as {@code advancement} or {@code death}.
 * @param account    The account involved, such as a player or a clan, or null when
 *                   none is.
 * @param name       That account's display name, such as the player's name, or null.
 * @param details    What happened, in plain words, at most {@value #DETAILS_MAX} characters.
 * @param occurredAt When it happened.
 */
public record StoryEvent(String source, String type, Account account, String name, String details,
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
        name = (name == null || name.isBlank()) ? null : name.trim();
    }

    /**
     * Reports something that happened now.
     *
     * @param source     Who reports it.
     * @param type       What kind of thing happened.
     * @param account    The account involved, or null.
     * @param name       That account's display name, or null.
     * @param details    What happened.
     * @return The event.
     */
    public static StoryEvent now(String source, String type, Account account, String name, String details) {
        return new StoryEvent(source, type, account, name, details, Instant.now());
    }
}
