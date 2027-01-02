package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcipos.mcstory.api.model.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StoryEditToolsTest {

    private static final ToolCaller SERVER = new ToolCaller("server", "x");
    private static final ToolCaller STEVE = new ToolCaller("player", FakePort.STEVE.toString());
    private static final Instant WRITTEN = Instant.parse("2026-01-01T00:00:00Z");

    private FakePort port;
    private Story held;

    @BeforeEach
    void setUp() {
        port = new FakePort();
        held = new Story(UUID.randomUUID(), "The Gate", "Steve went in.", null, "minecraft", WRITTEN);
        port.stories.add(held);
    }

    @Test
    void getStoryShowsTheWholeStoryWithItsId() {
        String answer = new GetStoryTool(port).execute(Map.of("story_id", held.id().toString()), STEVE).join();
        assertTrue(answer.contains("- Id: " + held.id()), answer);
        assertTrue(answer.endsWith("Steve went in."), answer);
        assertEquals(StoryTools.STORY_NOT_FOUND,
            new GetStoryTool(port).execute(Map.of("story_id", UUID.randomUUID().toString()), STEVE).join());
        assertTrue(new GetStoryTool(port).execute(Map.of("story_id", "nope"), STEVE).join().startsWith("Error"));
    }

    @Test
    void recentStoriesShowTheIdToUpdateBy() {
        String answer = new RecentStoriesTool(port).execute(Map.of(), STEVE).join();
        assertTrue(answer.contains("- Id: " + held.id()), answer);
    }

    @Test
    void updateKeepsWhatIsLeftOutAndTheArchiveTime() {
        String answer = new UpdateStoryTool(port).execute(
            Map.of("story_id", held.id().toString(), "content", "Steve came back.", "player", "Steve"), SERVER).join();

        assertEquals("Updated the story \"The Gate\" (" + held.id() + ").", answer);
        Story updated = port.stories.get(0);
        assertEquals(held.id(), updated.id());
        assertEquals("The Gate", updated.title());
        assertEquals("Steve came back.", updated.content());
        assertEquals(Account.player(FakePort.STEVE), updated.account());
        assertEquals("minecraft", updated.source());
        assertEquals(WRITTEN, updated.createdAt());
        assertEquals(1, port.stories.size());

        new UpdateStoryTool(port).execute(Map.of("story_id", held.id().toString(), "title", "Renamed"), SERVER).join();
        assertEquals(Account.player(FakePort.STEVE), port.stories.get(0).account());

        new UpdateStoryTool(port).execute(Map.of("story_id", held.id().toString(), "about_world", true), SERVER).join();
        assertNull(port.stories.get(0).account());
    }

    @Test
    void updateRefusesBadCallsAndNeverCreates() {
        Map<String, Object> args = Map.of("story_id", held.id().toString(), "title", "x");
        assertEquals(StoryTools.WRITE_DENIED, new UpdateStoryTool(port).execute(args, STEVE).join());
        assertEquals(StoryTools.STORY_NOT_FOUND, new UpdateStoryTool(port).execute(
            Map.of("story_id", UUID.randomUUID().toString(), "title", "x"), SERVER).join());
        assertTrue(new UpdateStoryTool(port).execute(Map.of("story_id", held.id().toString(), "about_world", "true",
            "player", "Steve"), SERVER).join().startsWith("Error: Give 'about_world'"));
        assertEquals("Error: No player matches 'Alex'.", new UpdateStoryTool(port).execute(
            Map.of("story_id", held.id().toString(), "player", "Alex"), SERVER).join());
        assertEquals(1, port.stories.size());
        assertEquals("The Gate", port.stories.get(0).title());

        port.steveMayWrite = true;
        assertTrue(new UpdateStoryTool(port).execute(args, STEVE).join().startsWith("Updated"));
    }

    @Test
    void anUnreadableArchiveIsNotAMissingStory() {
        port.unreadable = true;
        Map<String, Object> args = Map.of("story_id", held.id().toString(), "title", "x");
        assertEquals("Error: The story archive could not be read right now.",
            new GetStoryTool(port).execute(args, SERVER).join());
        assertEquals(StoryTools.WRITE_FAILED, new UpdateStoryTool(port).execute(args, SERVER).join());
    }

    @Test
    void createStoryHandsThePromptToTheWriterForWritersOnly() {
        java.util.List<String> asked = new java.util.ArrayList<>();
        CreateStoryTool tool = new CreateStoryTool(port, (request, asker) -> {
            asked.add(request);
            return java.util.concurrent.CompletableFuture.completedFuture("Added \"Dawn\".");
        });

        assertEquals(StoryTools.WRITE_DENIED, tool.execute(Map.of("prompt", "dawn"), STEVE).join());
        assertTrue(tool.execute(Map.of("prompt", " "), SERVER).join().startsWith("Error: 'prompt'"));
        assertEquals("Added \"Dawn\".", tool.execute(Map.of("prompt", "Tell of the first dawn"), SERVER).join());
        assertEquals(java.util.List.of("Tell of the first dawn"), asked);

        CreateStoryTool failing = new CreateStoryTool(port, (request, asker) -> java.util.concurrent.CompletableFuture
            .failedFuture(new IllegalStateException("MCAgents is not available.")));
        assertEquals("Error: The story could not be written: MCAgents is not available.",
            failing.execute(Map.of("prompt", "x"), SERVER).join());
    }

    @Test
    void theWriterAgentCannotAskItself() {
        assertTrue(StoryTools.writer(port).stream().noneMatch(t -> t.getName().equals(CreateStoryTool.NAME)));
        assertTrue(StoryTools.writer(port).stream().anyMatch(t -> t.getName().equals(UpdateStoryTool.NAME)));
    }
}
