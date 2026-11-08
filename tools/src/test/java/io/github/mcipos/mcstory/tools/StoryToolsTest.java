package io.github.mcipos.mcstory.tools;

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
        for (PluginTool tool : StoryTools.all(port)) {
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
        assertEquals(FakePort.STEVE, port.stories.get(0).playerUuid());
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

        assertEquals("Awarded \"Gate Breaker!\" (gate_breaker).", tool.execute(args, SERVER).join());
        assertTrue(tool.execute(args, SERVER).join().startsWith("The player already holds"));
        assertEquals(1, port.achievements.size());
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
