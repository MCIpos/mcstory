package io.github.mcipos.mcstory.bukkit;

import io.github.mcengine.mclibs.api.account.AccountTypes;
import io.github.mcipos.mcstory.bukkit.bridge.AgentIntegration;
import io.github.mcipos.mcstory.common.chronicle.EventQueue;
import io.github.mcipos.mcstory.common.storage.StoryStores;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the {@code /story status} lines from the plugin's current parts.
 */
final class StatusReport {

    private StatusReport() {
    }

    /**
     * Builds the lines.
     *
     * @param databaseType The configured backend.
     * @param storageReady Whether storage has answered.
     * @param queue        The events waiting for the chronicler.
     * @param integration  The MCAgents integration.
     * @return The lines, in display order.
     */
    static List<String> lines(String databaseType, boolean storageReady, EventQueue queue,
                              AgentIntegration integration) {
        List<String> lines = new ArrayList<>();
        lines.add("Storage: " + StoryStores.normalize(databaseType) + (storageReady ? " (ready)" : " (connecting)"));
        lines.add("Events waiting: " + queue.size() + ", dropped: " + queue.dropped());
        lines.add("Player accounts: " + AccountTypes.PLAYER);
        lines.addAll(integration.statusLines());
        return lines;
    }
}
