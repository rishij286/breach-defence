package com.group24.app.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class MissionResultTest {

    @Test
    void recordStoresMissionOutcomeFields() {
        MissionResult result = new MissionResult(2, true, 1800, 72, 0.84, 300, 4, 28, 90.0);

        assertEquals(2, result.missionNumber());
        assertTrue(result.success());
        assertEquals(1800, result.score());
        assertEquals(72, result.wordsPerMinute());
        assertEquals(0.84, result.finalSystemIntegrity(), 1e-9);
        assertEquals(300, result.totalCharactersTyped());
        assertEquals(4, result.totalMistakes());
        assertEquals(28, result.totalWordsNeutralized());
        assertEquals(90.0, result.missionDurationSeconds(), 1e-9);
    }
}
