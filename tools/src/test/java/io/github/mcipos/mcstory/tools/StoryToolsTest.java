package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.account.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StoryToolsTest {

    private static final ToolCaller SERVER = new ToolCaller("server", "x");
    private static final ToolCaller STEVE = new ToolCaller("player", FakePort.STEVE.toString());
    private static final ToolCaller STRANGER = new ToolCaller("player", "99999999-2222-3333-4444-555555555555");

    private FakePort port;

    @BeforeEach
    void setUp() {
        port = new FakePort();
    }

    @Test
    void namesAreUniqueSnakeCaseAndFiledUnderMcstory() {
        Set<String> names = new HashSet<>();
        for (PluginTool tool : StoryTools.all(port, request -> null)) {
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
        assertEquals(StoryTools.WRITE_DENIED, new RecordStoryTool(port).execute(args, ToolCaller.UNKNOWN).join());
        assertEquals(StoryTools.WRITE_DENIED, new AwardAchievementTool(port).execute(
            Map.of("player", "Steve", "title", "t", "description", "d"), STRANGER).join());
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
    void awardsOnceWithAKeyFromTheTitle() {
        AwardAchievementTool tool = new AwardAchievementTool(port);
        Map<String, Object> args = Map.of("player", "Steve", "title", "Gate Breaker!", "description", "Came back.");

        assertEquals("Awarded \"Gate Breaker!\" (gate_breaker) to player:" + FakePort.STEVE + ".",
            tool.execute(args, SERVER).join());
        assertTrue(tool.execute(args, SERVER).join().startsWith("player:" + FakePort.STEVE + " already holds"));
        assertEquals(1, port.achievements.size());
    }

    @Test
    void writesForAnyAccountTypeNamedByTypeAndUuid() {
        String clan = "aaaaaaaa-2222-3333-4444-555555555555";
        String recorded = new RecordStoryTool(port).execute(Map.of("title", "The Siege", "content", "They held.",
            "account_type", "clan", "account_uuid", clan), SERVER).join();
        assertTrue(recorded.startsWith("Recorded"), recorded);
        assertEquals(new Account("clan", java.util.UUID.fromString(clan)), port.stories.get(0).account());

        String awarded = new AwardAchievementTool(port).execute(Map.of("title", "Wall", "description", "Held.",
            "account_type", "clan", "account_uuid", clan), SERVER).join();
        assertTrue(awarded.startsWith("Awarded") && awarded.contains("clan:" + clan), awarded);
    }

    @Test
    void refusesAHalfOrDoubleNamedAccount() {
        AwardAchievementTool tool = new AwardAchievementTool(port);
        assertEquals("Error: 'account_type' and 'account_uuid' go together.", tool.execute(
            Map.of("title", "t", "description", "d", "account_type", "clan"), SERVER).join());
        assertTrue(tool.execute(Map.of("title", "t", "description", "d", "player", "Steve",
            "account_type", "clan", "account_uuid", FakePort.STEVE.toString()), SERVER).join().contains("not both"));
        assertTrue(tool.execute(Map.of("title", "t", "description", "d", "account_type", "Clan",
            "account_uuid", FakePort.STEVE.toString()), SERVER).join().startsWith("Error: Not an account"));
        assertTrue(tool.execute(Map.of("title", "t", "description", "d"), SERVER).join().startsWith("Error: Name"));
    }

    @Test
    void readsRecentStoriesForAnyoneAndOwnAchievementsForPlayersOnly() {
        new RecordStoryTool(port).execute(Map.of("title", "Dawn", "content", "The sun rose."), SERVER).join();
        String recent = new RecentStoriesTool(port).execute(Map.of("limit", "50"), ToolCaller.UNKNOWN).join();
        assertTrue(recent.contains("## Dawn") && recent.contains("About: the server"), recent);

        MyAchievementsTool mine = new MyAchievementsTool(port);
        assertEquals(MyAchievementsTool.NOT_A_PLAYER, mine.execute(Map.of(), SERVER).join());
        assertEquals(MyAchievementsTool.NOT_A_PLAYER, mine.execute(Map.of(), STRANGER).join());
        assertEquals("You have no achievements yet.", mine.execute(Map.of(), STEVE).join());
    }

    @Test
    void argumentsAreReadLeniently() {
        assertEquals(20, Arguments.integer(Map.of("n", 99.7), "n", 5, 1, 20));
        assertEquals(5, Arguments.integer(Map.of("n", "many"), "n", 5, 1, 20));
        assertEquals("", Arguments.text(Map.of(), "missing"));
        assertNull(ToolCaller.UNKNOWN.accountType());
    }
}
