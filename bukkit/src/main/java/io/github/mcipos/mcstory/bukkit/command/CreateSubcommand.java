package io.github.mcipos.mcstory.bukkit.command;

import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcipos.mcstory.bukkit.permission.Permissions;
import io.github.mcipos.mcstory.tools.StoryWriterPort;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.concurrent.CompletionException;

/**
 * {@code /story create <prompt>}: hands the prompt to MCStory's agent, which
 * adds a new story or updates an existing one and saves it.
 */
final class CreateSubcommand implements SubCommand {

    /**
     * The story writer.
     */
    private final StoryWriterPort writer;

    /**
     * Creates the subcommand.
     *
     * @param writer The story writer.
     */
    CreateSubcommand(StoryWriterPort writer) {
        this.writer = writer;
    }

    @Override
    public String name() {
        return "create";
    }

    @Override
    public String permission() {
        return Permissions.COMMAND_CREATE;
    }

    @Override
    public String usage() {
        return "/story create <prompt>";
    }

    @Override
    public void run(CommandSender sender, List<String> args) {
        String prompt = String.join(" ", args).strip();
        if (prompt.isEmpty()) {
            sender.sendMessage(Replies.error("Usage: " + usage()));
            return;
        }
        sender.sendMessage(Replies.PREFIX + "The agent is writing your story…");
        ToolCaller caller = sender instanceof Player player ? ToolCaller.player(player.getUniqueId()) : ToolCaller.SERVER;
        writer.write(prompt, caller).whenComplete((answer, ex) -> {
            if (ex == null) {
                sender.sendMessage(Replies.PREFIX + answer);
                return;
            }
            Throwable cause = (ex instanceof CompletionException && ex.getCause() != null) ? ex.getCause() : ex;
            sender.sendMessage(Replies.error(cause.getMessage()));
        });
    }
}
