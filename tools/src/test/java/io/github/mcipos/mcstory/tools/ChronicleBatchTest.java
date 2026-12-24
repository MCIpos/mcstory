package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChronicleBatchTest {

    private final FakePort port = new FakePort();
    private final ChronicleBatch batch = new ChronicleBatch(port, Set.of(Account.player(FakePort.STEVE)));

    private String call(String tool, Map<String, Object> arguments) {
        AgentTool found = StoryTools.chronicler(batch).stream()
            .filter(candidate -> candidate.getName().equals(tool)).findFirst().orElseThrow();
        return found.execute(arguments, ToolCaller.SERVER).join();
    }

    private String award(UUID player, String key) {
        return call(AwardAchievementTool.NAME, Map.of("account_type", "player", "account_uuid", player.toString(),
            "title", "Deed", "description", "Done.", "key", key));
    }

    @Test
    void awardsOnlyAccountsOfTheBatch() {
        assertEquals("Error: Only an account named in the events can be awarded.", award(UUID.randomUUID(), "one"));
        assertFalse(batch.end(), "a refused award wrote nothing");
    }

    @Test
    void awardsAtMostThree() {
        for (String key : new String[] {"one", "two", "three"}) {
            assertTrue(award(FakePort.STEVE, key).startsWith("Awarded"));
        }
        assertEquals("Error: These events have no award left.", award(FakePort.STEVE, "four"));
        assertEquals(3, port.achievements.size());
        assertTrue(batch.end());
    }

    @Test
    void writesNothingAfterItsEnd() {
        assertFalse(batch.end());
        assertEquals(StoryTools.WRITE_FAILED, call(RecordStoryTool.NAME, Map.of("title", "Late", "content", "Too late.")));
        assertTrue(award(FakePort.STEVE, "late").startsWith("Error:"));
        assertTrue(port.stories.isEmpty());
    }
}
