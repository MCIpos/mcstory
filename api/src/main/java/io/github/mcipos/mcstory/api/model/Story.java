package io.github.mcipos.mcstory.api.model;

import io.github.mcengine.mclibs.api.account.Account;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * One piece of archived lore.
 *
 * @param id         The story's id, generated when it is written; the same id is kept
 *                   whether it is stored locally or on the central server.
 * @param title      A short title, at most {@value #TITLE_MAX} characters.
 * @param content    The lore itself, at most {@value #CONTENT_MAX} characters.
 * @param account    The account the story is about, such as a player or a clan, or
 *                   null for a story about the server or the world.
 * @param source     Where the raw data came from, such as {@code minecraft} or a
 *                   plugin name, at most {@value #SOURCE_MAX} characters.
 * @param createdAt  When the story was archived.
 */
public record Story(UUID id, String title, String content, Account account, String source, Instant createdAt) {

    /**
     * The longest title allowed.
     */
    public static final int TITLE_MAX = 200;

    /**
     * The longest content allowed.
     */
    public static final int CONTENT_MAX = 20_000;

    /**
     * The longest source allowed.
     */
    public static final int SOURCE_MAX = 100;

    /**
     * Checks and trims the values.
     *
     * @throws IllegalArgumentException When a text field is blank or too long.
     */
    public Story {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(createdAt, "createdAt");
        title = Text.required(title, "title", TITLE_MAX);
        content = Text.required(content, "content", CONTENT_MAX);
        source = Text.required(source, "source", SOURCE_MAX);
    }

    /**
     * Writes a new story now, with a fresh id.
     *
     * @param title      The title.
     * @param content    The lore.
     * @param account    The account it is about, or null.
     * @param source     Where the raw data came from.
     * @return The story.
     */
    public static Story create(String title, String content, Account account, String source) {
        return new Story(UUID.randomUUID(), title, content, account, source, Instant.now());
    }
}
