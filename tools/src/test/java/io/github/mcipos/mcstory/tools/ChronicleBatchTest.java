package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.agent.ToolCaller;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChronicleBatchTest {

    private final FakePort port = new FakePort();
    private final ChronicleBatch batch = new ChronicleBatch(port);

    @Test
    void writesNothingAfterItsEnd() {
        assertFalse(batch.end());
        assertFalse(batch.isOpen());
        assertEquals(StoryTools.WRITE_FAILED, StoryTools.chronicler(batch).get(0)
            .execute(Map.of("title", "Late", "content", "Too late."), ToolCaller.SERVER).join());
        assertTrue(port.stories.isEmpty());
    }
}
