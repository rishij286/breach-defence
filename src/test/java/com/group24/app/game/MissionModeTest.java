package com.group24.app.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;

class MissionModeTest {

    @Test
    void modeMetadataIsPresentAndNonBlank() {
        assertEquals("MISSION", MissionMode.STORY_OPS.getDisplayName());
        assertEquals("ENDLESS SURVIVAL", MissionMode.ENDLESS.getDisplayName());

        assertFalse(MissionMode.STORY_OPS.getOperationName().isBlank());
        assertFalse(MissionMode.STORY_OPS.getBriefing().isBlank());
        assertFalse(MissionMode.ENDLESS.getOperationName().isBlank());
        assertFalse(MissionMode.ENDLESS.getBriefing().isBlank());
    }
}
