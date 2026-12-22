package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Locks the node of every tool: server owners grant and deny them by name.
 */
class ToolPermissionTest {

    @Test
    void everyToolKeepsItsNode() {
        Map<String, String> nodes = StoryTools.all(new FakePort(), request -> null).stream()
            .collect(Collectors.toMap(AgentTool::getName, AgentTool::getPermission));

        assertEquals(Map.of(
            "mcstory_get_recent_stories", "mcipos.mcstory.tool.mcstory_get_recent_stories",
            "mcstory_get_story", "mcipos.mcstory.tool.mcstory_get_story",
            "mcstory_get_my_achievements", "mcipos.mcstory.tool.mcstory_get_my_achievements",
            "mcstory_record_story", "mcipos.mcstory.agent.write",
            "mcstory_update_story", "mcipos.mcstory.agent.write",
            "mcstory_create_story", "mcipos.mcstory.agent.write",
            "mcstory_award_achievement", "mcipos.mcstory.agent.write"), nodes);
    }
}
