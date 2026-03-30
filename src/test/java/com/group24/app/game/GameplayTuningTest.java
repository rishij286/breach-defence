package com.group24.app.game;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class GameplayTuningTest {

    @Test
    void easyIsSlowerAndGentlerThanHard() {
        GameplayTuning easy = GameplayTuning.fromUi("Easy", 5.5);
        GameplayTuning hard = GameplayTuning.fromUi("Hard", 5.5);
        assertTrue(easy.moveSpeedMultiplier() < hard.moveSpeedMultiplier());
        assertTrue(easy.damageMultiplier() < hard.damageMultiplier());
        assertTrue(easy.spawnIntervalMultiplier() > hard.spawnIntervalMultiplier());
    }

    @Test
    void higherWordSpeedIncreasesPressureVsLow() {
        GameplayTuning low = GameplayTuning.fromUi("Normal", 1.0);
        GameplayTuning high = GameplayTuning.fromUi("Normal", 10.0);
        assertTrue(high.moveSpeedMultiplier() > low.moveSpeedMultiplier());
        assertTrue(high.spawnIntervalMultiplier() < low.spawnIntervalMultiplier());
    }
}
