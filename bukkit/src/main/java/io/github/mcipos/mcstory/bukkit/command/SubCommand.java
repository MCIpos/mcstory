package io.github.mcipos.mcstory.bukkit.command;

import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * One {@code /story} subcommand.
 */
interface SubCommand {

    /**
     * Gets the word that selects the subcommand.
     *
     * @return The lower-case name.
     */
    String name();

    /**
     * Gets the node a sender needs to run it.
     *
     * @return The permission node.
     */
    String permission();

    /**
     * Gets the usage line shown in help.
     *
     * @return The usage, such as {@code /story recent [count]}.
     */
    String usage();

    /**
     * Runs the subcommand.
     *
     * @param sender Who ran it; already checked against {@link #permission()}.
     * @param args   The arguments after the subcommand's name.
     */
    void run(CommandSender sender, List<String> args);
}
