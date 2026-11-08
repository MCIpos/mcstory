package io.github.mcipos.mcstory.bukkit;

import io.github.mcipos.mcstory.bukkit.bridge.AgentIntegration;
import io.github.mcipos.mcstory.common.ArchiveService;
import io.github.mcipos.mcstory.common.account.PlayerAccounts;
import io.github.mcipos.mcstory.common.storage.StoryStores;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the {@code /story status} lines from the plugin's current parts.
 *
 * <p><strong>Internal.</strong> Package-private, used by
 * {@link AbstractMCStoryPlugin}.</p>
 */
final class StatusReport {

    private StatusReport() {
    }

    /**
     * Builds the lines.
     *
     * @param databaseType The configured backend.
     * @param storageReady Whether storage has answered.
     * @param archive      The archive service, or null while disabled.
     * @param accounts     Which account players resolve to, or null while disabled.
     * @param model        The resolved agent model, blank when none.
     * @param integration  The MCAgents integration, or null when not started.
     * @return The lines, in display order.
     */
    static List<String> lines(String databaseType, boolean storageReady, ArchiveService archive,
                              PlayerAccounts accounts, String model, AgentIntegration integration) {
        List<String> lines = new ArrayList<>();
        lines.add("Storage: " + StoryStores.normalize(databaseType) + (storageReady ? " (ready)" : " (connecting)"));
        if (archive != null) {
            lines.add("Events waiting: " + archive.queue().size() + ", dropped: " + archive.queue().dropped());
        }
        if (accounts != null) {
            lines.add("Player accounts: " + accounts.type());
        }
        lines.add("Agent model: " + (model.isBlank() ? "none" : model));
        if (integration != null) {
            lines.addAll(integration.statusLines());
        }
        return lines;
    }
}
