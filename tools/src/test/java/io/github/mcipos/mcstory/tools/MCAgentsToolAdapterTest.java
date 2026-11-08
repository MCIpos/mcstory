package io.github.mcipos.mcstory.tools;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MCAgentsToolAdapterTest {

    /** Stands in for MCAgents' AITool interface. */
    public interface FakeAITool {
        String getName();

        String getDescription();

        String getParametersJsonSchema();

        List<String> getCategories();

        CompletableFuture<String> execute(Map<String, Object> arguments, Object account);
    }

    /** Stands in for MCAgents' AIAccount record. */
    public record FakeAccount(String accountType, String accountUuid) {
    }

    @Test
    void forwardsEveryCallAndReadsTheAccount() {
        FakePort port = new FakePort();
        FakeAITool proxy = (FakeAITool) MCAgentsToolAdapter.create(FakeAITool.class, new RecordStoryTool(port));

        assertEquals(RecordStoryTool.NAME, proxy.getName());
        assertEquals(StoryTools.CATEGORIES, proxy.getCategories());
        String answer = proxy.execute(Map.of("title", "T", "content", "C"), new FakeAccount("server", "s")).join();
        assertEquals(1, port.stories.size(), answer);
        assertEquals(StoryTools.WRITE_DENIED, proxy.execute(Map.of("title", "T", "content", "C"), "junk").join());
    }

    @Test
    void refusesALoaderWithoutMCAgents() {
        assertThrows(ClassNotFoundException.class,
            () -> MCAgentsToolAdapter.loadToolInterface(new ClassLoader(getClass().getClassLoader()) { }));
    }
}
