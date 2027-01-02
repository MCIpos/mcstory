package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.agent.ToolCaller;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class StoryRemovalToolsTest {

    private final FakePort port = new FakePort();

    @Test
    void onlyWhoHoldsTheNodeDeletes() {
        var tool = new DeleteAchievementTool(port);
        Map<String, Object> arguments = Map.of("key", "first_day");

        assertTrue(tool.execute(arguments, ToolCaller.player(FakePort.STEVE)).join().startsWith("Error: You may not"));
        assertTrue(tool.execute(arguments, ToolCaller.server()).join().startsWith("Error: No achievement"));
    }
}
