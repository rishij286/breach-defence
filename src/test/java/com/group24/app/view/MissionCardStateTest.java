/**
 * Contains unit tests for the MissionCardState enum.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Vinesh Ranganathan
 *
 * Notes:
 * Test cases were designed with some assistance from AI tools to identify edge cases,
 * but all test implementations were written by the team.
 */
package com.group24.app.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class MissionCardStateTest {

    /**
     * Tests that each mission card state exposes the expected display name and color.
     */
    @Test
    void eachStateExposesDisplayNameAndColor() {
        assertEquals("LOCKED", MissionCardState.LOCKED.getDisplayName());
        assertEquals("#4A7A8A", MissionCardState.LOCKED.getColor());

        assertEquals("UNLOCKED", MissionCardState.UNLOCKED.getDisplayName());
        assertEquals("#00FFD1", MissionCardState.UNLOCKED.getColor());

        assertEquals("COMPLETE", MissionCardState.COMPLETED.getDisplayName());
        assertEquals("#00D994", MissionCardState.COMPLETED.getColor());

        assertEquals("FEATURED", MissionCardState.FEATURED.getDisplayName());
        assertEquals("#00FFD1", MissionCardState.FEATURED.getColor());
    }
}
