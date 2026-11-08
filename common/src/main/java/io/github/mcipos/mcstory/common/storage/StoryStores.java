package io.github.mcipos.mcstory.common.storage;

import io.github.mcipos.mcstory.api.storage.IStoryStore;
import io.github.mcipos.mcstory.common.central.CentralStoryStore;

import java.util.Locale;
import java.util.Map;

/**
 * Picks the storage backend {@code database.type} names.
 */
public final class StoryStores {

    /**
     * The backends {@link #create(String, Map)} accepts, for messages.
     */
    public static final String SUPPORTED = "sqlite, central";

    /**
     * The central request timeout when none is configured.
     */
    public static final int DEFAULT_TIMEOUT_SECONDS = 10;

    /**
     * Prevents instantiation: this class holds a static factory only.
     */
    private StoryStores() {
    }

    /**
     * Normalizes a configured type: trimmed, lower-cased, blank as {@code sqlite}.
     *
     * @param type The configured type.
     * @return The normalized type.
     */
    public static String normalize(String type) {
        return (type == null || type.isBlank()) ? "sqlite" : type.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Creates the backend.
     *
     * @param type    The configured {@code database.type}.
     * @param options The backend's settings: for {@code sqlite}, {@code file} as an absolute path; for
     *                {@code central}, the {@code central_server} block ({@code url}, {@code token},
     *                {@code timeout_seconds}).
     * @return The store, not yet initialized.
     * @throws IllegalArgumentException When the type is unknown or a setting is missing.
     */
    public static IStoryStore create(String type, Map<String, Object> options) {
        String normalized = normalize(type);
        return switch (normalized) {
            case "sqlite" -> new SqliteStoryStore(required(options, "file"));
            case "central", "central_server" -> new CentralStoryStore(required(options, "url"),
                options.getOrDefault("token", "").toString(), timeout(options));
            default -> throw new IllegalArgumentException("Unknown database.type '" + type + "'");
        };
    }

    /**
     * Reads {@code timeout_seconds}, defaulting to {@value #DEFAULT_TIMEOUT_SECONDS}.
     *
     * @param options The settings.
     * @return The timeout, at least 1.
     */
    static int timeout(Map<String, Object> options) {
        Object value = options.get("timeout_seconds");
        try {
            return value == null ? DEFAULT_TIMEOUT_SECONDS : Math.max(1, Integer.parseInt(value.toString().trim()));
        } catch (NumberFormatException e) {
            return DEFAULT_TIMEOUT_SECONDS;
        }
    }

    /**
     * Reads a required setting.
     *
     * @param options The settings.
     * @param key     The key.
     * @return The value as text.
     * @throws IllegalArgumentException When it is missing or blank.
     */
    static String required(Map<String, Object> options, String key) {
        Object value = options.get(key);
        if (value == null || value.toString().isBlank()) {
            throw new IllegalArgumentException("Missing database setting '" + key + "'");
        }
        return value.toString().trim();
    }
}
