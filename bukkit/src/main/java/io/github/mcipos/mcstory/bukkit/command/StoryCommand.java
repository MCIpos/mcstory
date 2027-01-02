package io.github.mcipos.mcstory.bukkit.command;

import io.github.mcipos.mcstory.common.MCStoryProvider;
import io.github.mcipos.mcstory.tools.StoryWriterPort;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

/**
 * {@code /story}: routes to a subcommand after checking its permission, and
 * completes subcommand names the sender may run.
 */
public final class StoryCommand implements TabExecutor {

    /**
     * The subcommands by name, in help order.
     */
    private final Map<String, SubCommand> commands = new LinkedHashMap<>();

    /**
     * Creates the command.
     *
     * @param archive  Where stories and achievements are read from.
     * @param status   Builds the {@code /story status} lines.
     * @param writer   Writes a story on request, for {@code /story create}.
     */
    public StoryCommand(MCStoryProvider archive, Supplier<List<String>> status,
                        StoryWriterPort writer) {
        List<SubCommand> all = new ArrayList<>();
        all.add(new HelpSubcommand(all));
        all.add(new RecentSubcommand(archive));
        all.add(new AchievementsSubcommand(archive));
        all.add(new CreateSubcommand(writer));
        all.add(new StatusSubcommand(status));
        all.add(new DeleteSubcommand(archive));
        all.add(new DeleteAchievementSubcommand(archive));
        all.add(new RetitleSubcommand(archive));
        all.forEach(command -> commands.put(command.name(), command));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label,
                             String[] args) {
        String name = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        SubCommand sub = commands.get(name);
        if (sub == null) {
            sender.sendMessage(Replies.error("Unknown subcommand. Try /story help."));
            return true;
        }
        if (!sender.hasPermission(sub.permission())) {
            sender.sendMessage(Replies.error("You do not have permission to do that."));
            return true;
        }
        sub.run(sender, args.length == 0 ? List.of() : Arrays.asList(args).subList(1, args.length));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command,
                                      String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return commands.values().stream()
            .filter(sub -> sub.name().startsWith(prefix) && sender.hasPermission(sub.permission()))
            .map(SubCommand::name)
            .toList();
    }
}
