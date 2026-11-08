package io.github.mcipos.mcstory.bukkit.command;

import io.github.mcipos.mcstory.api.StoryArchive;
import io.github.mcipos.mcstory.bukkit.permission.Permissions;
import io.github.mcipos.mcstory.common.account.PlayerAccounts;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * {@code /story achievements [player]}: shows one's own achievements, or an
 * online player's with {@value Permissions#COMMAND_ACHIEVEMENTS_OTHERS}.
 */
final class AchievementsSubcommand implements SubCommand {

    /**
     * Where the achievements are read from.
     */
    private final StoryArchive archive;

    /**
     * Which account a player's achievements belong to.
     */
    private final PlayerAccounts accounts;

    /**
     * Creates the subcommand.
     *
     * @param archive  Where the achievements are read from.
     * @param accounts Which account a player's achievements belong to.
     */
    AchievementsSubcommand(StoryArchive archive, PlayerAccounts accounts) {
        this.archive = archive;
        this.accounts = accounts;
    }

    @Override
    public String name() {
        return "achievements";
    }

    @Override
    public String permission() {
        return Permissions.COMMAND_ACHIEVEMENTS;
    }

    @Override
    public String usage() {
        return "/story achievements [player]";
    }

    @Override
    public void run(CommandSender sender, List<String> args) {
        Player target;
        if (args.isEmpty()) {
            if (!(sender instanceof Player self)) {
                sender.sendMessage(Replies.error("Name a player: " + usage()));
                return;
            }
            target = self;
        } else {
            if (!sender.hasPermission(Permissions.COMMAND_ACHIEVEMENTS_OTHERS)) {
                sender.sendMessage(Replies.error("You may only view your own achievements."));
                return;
            }
            target = Bukkit.getPlayerExact(args.get(0));
            if (target == null) {
                sender.sendMessage(Replies.error("No online player is named " + args.get(0) + "."));
                return;
            }
        }
        String name = target.getName();
        accounts.of(target.getUniqueId()).thenCompose(archive::achievements).thenAccept(achievements -> {
            if (achievements.isEmpty()) {
                sender.sendMessage(Replies.PREFIX + name + " has no achievements yet.");
                return;
            }
            sender.sendMessage(Replies.PREFIX + name + "'s achievements (" + achievements.size() + "):");
            achievements.forEach(achievement -> sender.sendMessage(Replies.achievement(achievement)));
        });
    }
}
