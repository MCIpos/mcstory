package io.github.mcipos.mcstory.bukkit.command;

import io.github.mcipos.mcstory.bukkit.permission.Permissions;
import io.github.mcipos.mcstory.common.MCStoryProvider;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.UUID;

/**
 * {@code /story delete <id> confirm}
 */
final class DeleteSubcommand implements SubCommand {

    private final MCStoryProvider archive;

    DeleteSubcommand(MCStoryProvider archive) {
        this.archive = archive;
    }

    @Override
    public String name() {
        return "delete";
    }

    @Override
    public String permission() {
        return Permissions.COMMAND_DELETE;
    }

    @Override
    public String usage() {
        return "/story delete <id> confirm";
    }

    @Override
    public void run(CommandSender sender, List<String> args) {
        if (args.size() != 2 || !args.get(1).equalsIgnoreCase("confirm")) {
            sender.sendMessage(Replies.error("This cannot be undone. Type " + usage()));
            return;
        }
        UUID id;
        try {
            id = UUID.fromString(args.get(0));
        } catch (IllegalArgumentException e) {
            sender.sendMessage(Replies.error("Give the id that /story recent shows."));
            return;
        }
        archive.deleteStory(id).whenComplete((deleted, ex) ->
            Replies.changed(sender, deleted, ex, "Deleted the story.", "No story has that id."));
    }
}
