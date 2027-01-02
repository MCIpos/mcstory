package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Locks the node of every tool: server owners grant and deny them by name.
 */
class ToolPermissionTest {

    @Test
    void aPersonConfirmsEveryWriteButThoseOfMcstorysOwnAgent() {
        assertEquals(Set.of("mcstory_record_story", "mcstory_update_story", "mcstory_create_story",
            "mcstory_award_achievement", "mcstory_delete_story", "mcstory_delete_achievement",
            "mcstory_retitle_achievement"), confirmed(StoryTools.all(new FakePort(), request -> null)));
        assertEquals(Set.of(), confirmed(StoryTools.writer(new FakePort())));
        assertEquals(Set.of(), confirmed(StoryTools.chronicler(new ChronicleBatch(new FakePort(), Set.of()))));
    }

    private static Set<String> confirmed(List<AgentTool> tools) {
        return tools.stream().filter(AgentTool::needsConfirmation).map(AgentTool::getName).collect(Collectors.toSet());
    }

    @Test
    void everyToolKeepsItsNode() {
        Map<String, String> nodes = StoryTools.all(new FakePort(), request -> null).stream()
            .collect(Collectors.toMap(AgentTool::getName, AgentTool::getPermission));

        assertEquals(Map.ofEntries(
            Map.entry("mcstory_get_recent_stories", "mcipos.mcstory.tool.mcstory_get_recent_stories"),
            Map.entry("mcstory_get_story", "mcipos.mcstory.tool.mcstory_get_story"),
            Map.entry("mcstory_get_my_achievements", "mcipos.mcstory.tool.mcstory_get_my_achievements"),
            Map.entry("mcstory_record_story", "mcipos.mcstory.agent.write"),
            Map.entry("mcstory_update_story", "mcipos.mcstory.agent.write"),
            Map.entry("mcstory_create_story", "mcipos.mcstory.agent.write"),
            Map.entry("mcstory_award_achievement", "mcipos.mcstory.agent.write"),
            Map.entry("mcstory_delete_story", "mcipos.mcstory.agent.delete_story"),
            Map.entry("mcstory_delete_achievement", "mcipos.mcstory.agent.delete_achievement"),
            Map.entry("mcstory_retitle_achievement", "mcipos.mcstory.agent.retitle_achievement")), nodes);
    }
}
