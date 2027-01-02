package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StoryToolsTest {

    private static final ToolCaller SERVER = new ToolCaller("server", "x");
    private static final ToolCaller STEVE = new ToolCaller("player", FakePort.STEVE.toString());
    private static final ToolCaller STRANGER = new ToolCaller("player", "99999999-2222-3333-4444-555555555555");

    /** A caller MCAgents could not name. */
    private static final ToolCaller UNKNOWN = new ToolCaller(null, null);

    private FakePort port;

    @BeforeEach
    void setUp() {
        port = new FakePort();
    }

    @Test
    void namesAreUniqueSnakeCaseAndFiledUnderMcstory() {
        Set<String> names = new HashSet<>();
        for (AgentTool tool : StoryTools.all(port, (request, caller) -> null)) {
            assertTrue(tool.getName().matches("^mcstory_[a-z_]+$"), tool.getName());
            assertTrue(names.add(tool.getName()), tool.getName());
            assertEquals(StoryTools.CATEGORIES, tool.getCategories());
            assertTrue(tool.getParametersJsonSchema().startsWith("{\"type\":\"object\""));
        }
    }

    @Test
    void theServerRecordsAStoryAboutAPlayer() {
        String answer = new RecordStoryTool(port).execute(
            Map.of("title", "The Gate", "content", "Steve went in.", "player", "Steve"), SERVER).join();

        assertTrue(answer.startsWith("Recorded the story \"The Gate\""), answer);
        assertEquals(Account.player(FakePort.STEVE), port.stories.get(0).account());
        assertEquals(StoryTools.DEFAULT_SOURCE, port.stories.get(0).source());
    }

    @Test
    void writingFailsClosedForPlayersWithoutTheNode() {
        Map<String, Object> args = Map.of("title", "x", "content", "y");
        assertEquals(StoryTools.WRITE_DENIED, new RecordStoryTool(port).execute(args, STEVE).join());
        assertEquals(StoryTools.WRITE_DENIED, new RecordStoryTool(port).execute(args, UNKNOWN).join());
        assertTrue(port.stories.isEmpty());

        port.steveMayWrite = true;
        assertTrue(new RecordStoryTool(port).execute(args, STEVE).join().startsWith("Recorded"));
    }

    @Test
    void refusesUnknownPlayersAndBadText() {
        assertEquals("Error: No player matches 'Alex'.", new RecordStoryTool(port).execute(
            Map.of("title", "x", "content", "y", "player", "Alex"), SERVER).join());
        assertTrue(new RecordStoryTool(port).execute(Map.of("title", " ", "content", "y"), SERVER).join()
            .startsWith("Error: title"));
    }

    @Test
    void writesForAnyAccountTypeNamedByTypeAndUuid() {
        String clan = "aaaaaaaa-2222-3333-4444-555555555555";
        String recorded = new RecordStoryTool(port).execute(Map.of("title", "The Siege", "content", "They held.",
            "account_type", "clan", "account_uuid", clan), SERVER).join();
        assertTrue(recorded.startsWith("Recorded"), recorded);
        assertEquals(new Account("clan", java.util.UUID.fromString(clan)), port.stories.get(0).account());
    }

    @Test
    void refusesAHalfOrDoubleNamedAccount() {
        RecordStoryTool tool = new RecordStoryTool(port);
        assertEquals("Error: 'account_type' and 'account_uuid' go together.", tool.execute(
            Map.of("title", "t", "content", "d", "account_type", "clan"), SERVER).join());
        assertTrue(tool.execute(Map.of("title", "t", "content", "d", "player", "Steve",
            "account_type", "clan", "account_uuid", FakePort.STEVE.toString()), SERVER).join().contains("not both"));
        assertTrue(tool.execute(Map.of("title", "t", "content", "d", "account_type", "Clan",
            "account_uuid", FakePort.STEVE.toString()), SERVER).join().startsWith("Error: Not an account"));
    }

    @Test
    void readsRecentStoriesForAnyone() {
        new RecordStoryTool(port).execute(Map.of("title", "Dawn", "content", "The sun rose."), SERVER).join();
        String recent = new RecentStoriesTool(port).execute(Map.of("limit", "50"), UNKNOWN).join();
        assertTrue(recent.contains("## Dawn") && recent.contains("About: the server"), recent);
    }
}
