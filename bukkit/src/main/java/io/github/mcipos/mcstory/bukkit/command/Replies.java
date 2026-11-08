package io.github.mcipos.mcstory.bukkit.command;

import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.Story;
import org.bukkit.ChatColor;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * How stories and achievements read in chat.
 */
final class Replies {

    /**
     * The prefix of every reply.
     */
    static final String PREFIX = ChatColor.GOLD + "[MCStory] " + ChatColor.RESET;

    /**
     * The longest piece of a story shown in chat.
     */
    static final int PREVIEW_MAX = 300;

    /**
     * Dates as {@code 2026-11-08}, in UTC so every server shows the same day.
     */
    private static final DateTimeFormatter DATE = DateTimeFormatter.ISO_LOCAL_DATE.withZone(ZoneOffset.UTC);

    /**
     * Prevents instantiation: this class holds static formatters only.
     */
    private Replies() {
    }

    /**
     * Formats a story for chat.
     *
     * @param story The story.
     * @return The line.
     */
    static String story(Story story) {
        String content = story.content();
        if (content.length() > PREVIEW_MAX) {
            content = content.substring(0, PREVIEW_MAX - 1) + "…";
        }
        return ChatColor.YELLOW + story.title() + ChatColor.GRAY + " (" + DATE.format(story.createdAt()) + ")"
            + ChatColor.RESET + "\n" + content;
    }

    /**
     * Formats an achievement for chat.
     *
     * @param achievement The achievement.
     * @return The line.
     */
    static String achievement(Achievement achievement) {
        return ChatColor.AQUA + achievement.title() + ChatColor.GRAY + " (" + DATE.format(achievement.awardedAt())
            + ")" + ChatColor.RESET + " — " + achievement.description();
    }

    /**
     * Formats an error.
     *
     * @param message The message.
     * @return The line.
     */
    static String error(String message) {
        return PREFIX + ChatColor.RED + message;
    }
}
