package io.github.mcipos.mcstory.bukkit.command;

import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.bukkit.permission.Permissions;
import io.github.mcipos.mcstory.common.MCStoryProvider;
import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * {@code /story retitle <key> <title>}
 */
final class RetitleSubcommand implements SubCommand {

    private final MCStoryProvider archive;

    RetitleSubcommand(MCStoryProvider archive) {
        this.archive = archive;
    }

    @Override
    public String name() {
        return "retitle";
    }

    @Override
    public String permission() {
        return Permissions.COMMAND_RETITLE;
    }

    @Override
    public String usage() {
        return "/story retitle <key> <title>";
    }

    @Override
    public void run(CommandSender sender, List<String> args) {
        String title = String.join(" ", args.subList(Math.min(1, args.size()), args.size())).strip();
        if (title.isEmpty() || title.length() > Story.TITLE_MAX) {
            sender.sendMessage(Replies.error("Usage: " + usage() + ", at most " + Story.TITLE_MAX + " characters."));
            return;
        }
        archive.retitleAchievement(args.get(0), title, null).whenComplete((changed, ex) ->
            Replies.changed(sender, changed, ex, "Renamed the achievement to " + title + ".",
                "No achievement has that key."));
    }
}
