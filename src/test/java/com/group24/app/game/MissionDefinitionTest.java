package com.group24.app.game;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class MissionDefinitionTest {

    @Test
    void constructorValidatesAndCopiesLaneDifficulties() {
        List<MissionDifficulty> lanes = new ArrayList<>(List.of(MissionDifficulty.EASY, MissionDifficulty.HARD));
        MissionDefinition definition = new MissionDefinition(3, "  Op  ", "  Brief  ", 45, lanes);

        lanes.clear();

        assertEquals("Op", definition.operationName());
        assertEquals("Brief", definition.briefing());
        assertEquals(2, definition.laneCount());
        assertEquals(List.of(MissionDifficulty.EASY, MissionDifficulty.HARD), definition.getLaneDifficulties());
    }

    @Test
    void invalidFieldsAreRejected() {
        assertThrows(IllegalArgumentException.class,
            () -> new MissionDefinition(0, "Op", "Brief", 10, List.of(MissionDifficulty.EASY)));
        assertThrows(IllegalArgumentException.class,
            () -> new MissionDefinition(1, " ", "Brief", 10, List.of(MissionDifficulty.EASY)));
        assertThrows(IllegalArgumentException.class,
            () -> new MissionDefinition(1, "Op", " ", 10, List.of(MissionDifficulty.EASY)));
        assertThrows(IllegalArgumentException.class,
            () -> new MissionDefinition(1, "Op", "Brief", 0, List.of(MissionDifficulty.EASY)));
        assertThrows(IllegalArgumentException.class,
            () -> new MissionDefinition(1, "Op", "Brief", 10, List.of()));
        assertThrows(IllegalArgumentException.class,
            () -> new MissionDefinition(
                1,
                "Op",
                "Brief",
                10,
                List.of(MissionDifficulty.EASY, MissionDifficulty.MEDIUM, MissionDifficulty.HARD, MissionDifficulty.CRITICAL)
            ));
    }
}
