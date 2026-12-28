package io.github.mcipos.mcstory.bukkit.command;

import io.github.mcipos.mcstory.bukkit.permission.Permissions;
import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * {@code /story help}: lists the subcommands the sender may run.
 */
final class HelpSubcommand implements SubCommand {

    /**
     * Every subcommand, help included, in help order.
     */
    private final List<SubCommand> all;

    /**
     * Creates the subcommand.
     *
     * @param all Every subcommand, in help order.
     */
    HelpSubcommand(List<SubCommand> all) {
        this.all = all;
    }

    @Override
    public String name() {
        return "help";
    }

    @Override
    public String permission() {
        return Permissions.COMMAND_USE;
    }

    @Override
    public String usage() {
        return "/story help";
    }

    @Override
    public void run(CommandSender sender, List<String> args) {
        sender.sendMessage(Replies.PREFIX + "Commands:");
        for (SubCommand command : all) {
            if (sender.hasPermission(command.permission())) {
                sender.sendMessage("  " + command.usage(sender));
            }
        }
        if (sender.hasPermission(Permissions.COMMAND_VERSION)) {
            sender.sendMessage("  /story version check");
        }
    }
}
