package io.github.mcipos.mcstory.api.model;

import java.util.Objects;

/**
 * The text checks the value records share.
 */
final class Text {

    /**
     * Prevents instantiation: this class holds static helpers only.
     */
    private Text() {
    }

    /**
     * Removes colour codes from a required value, trims it and checks its length.
     * Without colours, a text a player had a part in cannot look like a server message.
     *
     * @param value The value.
     * @param field The field name, for the error message.
     * @param max   The longest value allowed, in characters.
     * @return The value as it is kept.
     * @throws IllegalArgumentException When the value is blank or too long.
     */
    static String required(String value, String field, int max) {
        Objects.requireNonNull(value, field);
        String trimmed = value.replaceAll("§.?", "").trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        if (trimmed.length() > max) {
            throw new IllegalArgumentException(field + " must be at most " + max + " characters");
        }
        return trimmed;
    }
}
