package io.github.mcipos.mcstory.bukkit.command;

import io.github.mcipos.mcstory.bukkit.permission.Permissions;
import io.github.mcipos.mcstory.common.MCStoryProvider;
import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * {@code /story deleteachievement <key> confirm}
 */
final class DeleteAchievementSubcommand implements SubCommand {

    private final MCStoryProvider archive;

    DeleteAchievementSubcommand(MCStoryProvider archive) {
        this.archive = archive;
    }

    @Override
    public String name() {
        return "deleteachievement";
    }

    @Override
    public String permission() {
        return Permissions.COMMAND_DELETE_ACHIEVEMENT;
    }

    @Override
    public String usage() {
        return "/story deleteachievement <key> confirm";
    }

    @Override
    public void run(CommandSender sender, List<String> args) {
        if (args.size() != 2 || !args.get(1).equalsIgnoreCase("confirm")) {
            sender.sendMessage(Replies.error("Everyone who holds it loses it. Type " + usage()));
            return;
        }
        archive.deleteAchievement(args.get(0)).whenComplete((deleted, ex) ->
            Replies.changed(sender, deleted, ex, "Deleted the achievement.", "No achievement has that key."));
    }
}
