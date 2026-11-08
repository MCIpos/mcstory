package io.github.mcipos.mcstory.api.model;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * An achievement an account holds, such as a player or a clan. An account holds
 * each {@link #key()} once.
 *
 * @param account     The account that earned it.
 * @param key         The achievement's key: lower-case snake_case, see {@link #isValidKey(String)}.
 * @param title       Its title, at most {@value Story#TITLE_MAX} characters.
 * @param description What it was awarded for, at most {@value #DESCRIPTION_MAX} characters.
 * @param source      Where the raw data came from, at most {@value Story#SOURCE_MAX} characters.
 * @param awardedAt   When it was awarded.
 */
public record Achievement(Account account, String key, String title, String description, String source,
                          Instant awardedAt) {

    /**
     * The longest description allowed.
     */
    public static final int DESCRIPTION_MAX = 2_000;

    /**
     * What a key looks like: a lower-case letter or digit, then up to 63 more
     * letters, digits or underscores.
     */
    private static final Pattern KEY = Pattern.compile("^[a-z0-9][a-z0-9_]{0,63}$");

    /**
     * Checks and trims the values.
     *
     * @throws IllegalArgumentException When the key is malformed or a text field is blank or too long.
     */
    public Achievement {
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(awardedAt, "awardedAt");
        if (!isValidKey(key)) {
            throw new IllegalArgumentException("key must be lower-case snake_case, at most 64 characters");
        }
        title = Text.required(title, "title", Story.TITLE_MAX);
        description = Text.required(description, "description", DESCRIPTION_MAX);
        source = Text.required(source, "source", Story.SOURCE_MAX);
    }

    /**
     * Reports whether a key is well formed.
     *
     * @param key The key.
     * @return True for lower-case snake_case of 1 to 64 characters.
     */
    public static boolean isValidKey(String key) {
        return key != null && KEY.matcher(key).matches();
    }

    /**
     * Turns free text into a key: lower-cased, every run of other characters
     * replaced by one underscore, trimmed of underscores, cut to 64 characters.
     *
     * @param text The text, such as a title.
     * @return The key, or an empty string when nothing usable is left.
     */
    public static String toKey(String text) {
        if (text == null) {
            return "";
        }
        String key = text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
        if (key.length() > 64) {
            key = key.substring(0, 64).replaceAll("_+$", "");
        }
        return key;
    }
}
