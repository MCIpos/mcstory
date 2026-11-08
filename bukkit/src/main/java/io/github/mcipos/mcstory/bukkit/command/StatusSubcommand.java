package io.github.mcipos.mcstory.bukkit.command;

import io.github.mcipos.mcstory.bukkit.permission.Permissions;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.function.Supplier;

/**
 * {@code /story status}: the storage, queue and agent state, for operators.
 */
final class StatusSubcommand implements SubCommand {

    /**
     * Builds the status lines when asked.
     */
    private final Supplier<List<String>> status;

    /**
     * Creates the subcommand.
     *
     * @param status Builds the status lines.
     */
    StatusSubcommand(Supplier<List<String>> status) {
        this.status = status;
    }

    @Override
    public String name() {
        return "status";
    }

    @Override
    public String permission() {
        return Permissions.COMMAND_STATUS;
    }

    @Override
    public String usage() {
        return "/story status";
    }

    @Override
    public void run(CommandSender sender, List<String> args) {
        sender.sendMessage(Replies.PREFIX + "Status:");
        status.get().forEach(line -> sender.sendMessage("  " + line));
    }
}
