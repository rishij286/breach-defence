/**
 * Contains unit tests for the MissionDifficulty enum.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Rishi Jogia
 *
 * Notes:
 * Test cases were designed with some assistance from AI tools to identify edge cases,
 * but all test implementations were written by the team.
 */
package com.group24.app.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class MissionDifficultyTest {

    /**
     * Tests that each difficulty tier exposes the expected severity and word length bands.
     */
    @Test
    void tiersExposeExpectedSeverityAndWordLengthBands() {
        assertEquals(AttackSeverity.LOW, MissionDifficulty.EASY.getSeverity());
        assertEquals(1, MissionDifficulty.EASY.getMinWordLength());
        assertEquals(5, MissionDifficulty.EASY.getMaxWordLength());

        assertEquals(AttackSeverity.MEDIUM, MissionDifficulty.MEDIUM.getSeverity());
        assertEquals(3, MissionDifficulty.MEDIUM.getMinWordLength());
        assertEquals(7, MissionDifficulty.MEDIUM.getMaxWordLength());

        assertEquals(AttackSeverity.HIGH, MissionDifficulty.HARD.getSeverity());
        assertEquals(5, MissionDifficulty.HARD.getMinWordLength());
        assertEquals(10, MissionDifficulty.HARD.getMaxWordLength());

        assertEquals(AttackSeverity.CRITICAL, MissionDifficulty.CRITICAL.getSeverity());
        assertEquals(7, MissionDifficulty.CRITICAL.getMinWordLength());
        assertEquals(12, MissionDifficulty.CRITICAL.getMaxWordLength());
    }
}
