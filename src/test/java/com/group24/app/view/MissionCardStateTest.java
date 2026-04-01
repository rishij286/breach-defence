package com.group24.app.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class MissionCardStateTest {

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
