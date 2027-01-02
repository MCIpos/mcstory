package io.github.mcipos.mcstory.bukkit.command;

import io.github.mcipos.mcstory.common.MCStoryProvider;
import io.github.mcipos.mcstory.bukkit.permission.Permissions;
import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * {@code /story recent [count]}: shows the newest stories.
 */
final class RecentSubcommand implements SubCommand {

    /**
     * How many stories are shown when no count is given.
     */
    static final int DEFAULT_COUNT = 5;

    /**
     * The most stories one call shows in chat.
     */
    static final int MAX_COUNT = 20;

    /**
     * Where the stories are read from.
     */
    private final MCStoryProvider archive;

    /**
     * Creates the subcommand.
     *
     * @param archive Where the stories are read from.
     */
    RecentSubcommand(MCStoryProvider archive) {
        this.archive = archive;
    }

    @Override
    public String name() {
        return "recent";
    }

    @Override
    public String permission() {
        return Permissions.COMMAND_RECENT;
    }

    @Override
    public String usage() {
        return "/story recent [count]";
    }

    @Override
    public void run(CommandSender sender, List<String> args) {
        int count = DEFAULT_COUNT;
        if (!args.isEmpty()) {
            try {
                count = Math.clamp(Integer.parseInt(args.get(0)), 1, MAX_COUNT);
            } catch (NumberFormatException e) {
                sender.sendMessage(Replies.error("The count must be a number."));
                return;
            }
        }
        archive.recentStories(count).thenAccept(stories -> {
            if (stories.isEmpty()) {
                sender.sendMessage(Replies.PREFIX + "No stories have been written yet.");
                return;
            }
            sender.sendMessage(Replies.PREFIX + "The latest " + stories.size() + " stories:");
            // Only who may delete a story needs its id.
            boolean ids = sender.hasPermission(Permissions.COMMAND_DELETE);
            stories.forEach(story -> sender.sendMessage(
                (ids ? "Id " + story.id() + "\n" : "") + Replies.story(story)));
        });
    }
}
