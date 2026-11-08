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
     * Trims a required value and checks its length.
     *
     * @param value The value.
     * @param field The field name, for the error message.
     * @param max   The longest value allowed, in characters.
     * @return The trimmed value.
     * @throws IllegalArgumentException When the value is blank or too long.
     */
    static String required(String value, String field, int max) {
        Objects.requireNonNull(value, field);
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        if (trimmed.length() > max) {
            throw new IllegalArgumentException(field + " must be at most " + max + " characters");
        }
        return trimmed;
    }
}
