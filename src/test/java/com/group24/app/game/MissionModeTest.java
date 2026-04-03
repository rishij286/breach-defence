/**
 * Contains unit tests for the MissionMode enum.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Vinesh Ranganathan
 *
 * Notes:
 * Test cases were designed with some assistance from AI tools to identify edge cases,
 * but all test implementations were written by the team.
 */
package com.group24.app.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;

class MissionModeTest {

    /**
     * Tests that mission mode metadata is present and stays non-blank.
     */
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
