package io.github.mcipos.mcstory.bukkit.command;

import io.github.mcipos.mcstory.bukkit.permission.Permissions;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Checks that a player hears only about what they may use. */
class HelpVisibilityTest {

    private final Player player = mock(Player.class);

    @Test
    void helpNamesOnlyWhatThePlayerMayUse() {
        when(player.hasPermission(Permissions.COMMAND_USE)).thenReturn(true);
        when(player.hasPermission(Permissions.COMMAND_ACHIEVEMENTS)).thenReturn(true);

        String help = answerTo("help");

        assertTrue(help.contains("/story achievements"), help);
        for (String hidden : List.of("[player]", "recent", "create", "status", "version")) {
            assertFalse(help.contains(hidden), help);
        }
    }

    private String answerTo(String... args) {
        new StoryCommand(null, null, null).onCommand(player, mock(Command.class), "story", args);
        ArgumentCaptor<String> sent = ArgumentCaptor.forClass(String.class);
        verify(player, atLeastOnce()).sendMessage(sent.capture());
        return String.join("\n", sent.getAllValues());
    }
}
