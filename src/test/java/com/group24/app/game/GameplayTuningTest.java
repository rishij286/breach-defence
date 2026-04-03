/**
 * Contains unit tests for gameplay tuning values.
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

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class GameplayTuningTest {

    /**
     * Tests that the easy tuning stays slower and gentler than the hard tuning.
     */
    @Test
    void easyIsSlowerAndGentlerThanHard() {
        GameplayTuning easy = GameplayTuning.fromUi("Easy", 5.5);
        GameplayTuning hard = GameplayTuning.fromUi("Hard", 5.5);
        assertTrue(easy.moveSpeedMultiplier() < hard.moveSpeedMultiplier());
        assertTrue(easy.damageMultiplier() < hard.damageMultiplier());
        assertTrue(easy.spawnIntervalMultiplier() > hard.spawnIntervalMultiplier());
    }

    /**
     * Tests that a higher word speed increases pressure compared with a lower one.
     */
    @Test
    void higherWordSpeedIncreasesPressureVsLow() {
        GameplayTuning low = GameplayTuning.fromUi("Normal", 1.0);
        GameplayTuning high = GameplayTuning.fromUi("Normal", 10.0);
        assertTrue(high.moveSpeedMultiplier() > low.moveSpeedMultiplier());
        assertTrue(high.spawnIntervalMultiplier() < low.spawnIntervalMultiplier());
    }
}
