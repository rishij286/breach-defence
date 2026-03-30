package com.group24.app.game;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.Test;

import com.group24.app.model.GameplayState;
import com.group24.app.model.PowerUpType;

class EndlessModeEngineTest {

    private static final double DIFFICULTY_INTERVAL = 60.0;

    private static void invokePowerUpEffect(EndlessModeEngine engine, PowerUpType type) {
        try {
            Method method = EndlessModeEngine.class.getDeclaredMethod("applyPowerUpEffect", PowerUpType.class);
            method.setAccessible(true);
            method.invoke(engine, type);
        } catch (ReflectiveOperationException ex) {
            throw new RuntimeException(ex);
        }
    }

    private static void invokeOnBreach(EndlessModeEngine engine) {
        try {
            Method method = EndlessModeEngine.class.getDeclaredMethod("onBreach");
            method.setAccessible(true);
            method.invoke(engine);
        } catch (ReflectiveOperationException ex) {
            throw new RuntimeException(ex);
        }
    }

    private static void setDoubleField(EndlessModeEngine engine, String fieldName, double value) {
        try {
            var field = EndlessModeEngine.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.setDouble(engine, value);
        } catch (ReflectiveOperationException ex) {
            throw new RuntimeException(ex);
        }
    }

    private static void setIntField(EndlessModeEngine engine, String fieldName, int value) {
        try {
            var field = EndlessModeEngine.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.setInt(engine, value);
        } catch (ReflectiveOperationException ex) {
            throw new RuntimeException(ex);
        }
    }

    private static void setObjectField(EndlessModeEngine engine, String fieldName, Object value) {
        try {
            var field = EndlessModeEngine.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(engine, value);
        } catch (ReflectiveOperationException ex) {
            throw new RuntimeException(ex);
        }
    }

    private static GameplayState.WordTargetState resetUntilWordAtLeast(EndlessModeEngine engine, int minLength) {
        for (int i = 0; i < 50; i++) {
            engine.reset();
            GameplayState.WordTargetState chip = engine.toGameplayState(0).lanes().get(0).words().get(0);
            if (chip.text().length() >= minLength) {
                return chip;
            }
        }
        fail("Could not find a long-enough endless word after repeated resets");
        return null;
    }

    private static char pickDifferent(char expected, char preferred) {
        return Character.toLowerCase(expected) == Character.toLowerCase(preferred)
            ? (preferred == 'x' ? 'z' : 'x')
            : preferred;
    }

    @Test
    void wrongInputBuildsIncorrectChainAndBlocksProgress() {
        EndlessModeEngine engine = new EndlessModeEngine();
        GameplayState.WordTargetState word = resetUntilWordAtLeast(engine, 2);
        String target = word.text();

        char first = target.charAt(0);
        char second = target.charAt(1);
        char wrongA = pickDifferent(second, 'x');
        char wrongB = pickDifferent(second, 'y');

        assertTrue(engine.handleTypedChar(first));
        assertFalse(engine.handleTypedChar(wrongA));
        assertFalse(engine.handleTypedChar(wrongB));

        GameplayState afterWrong = engine.toGameplayState(0);
        GameplayState.WordTargetState chip = afterWrong.lanes().get(0).words().get(0);
        assertEquals(1, chip.highlightPrefixLength());
        assertEquals("" + wrongA + wrongB, chip.incorrectLettersChain());

        // Still blocked until wrong chain is backspaced.
        assertFalse(engine.handleTypedChar(second));
        GameplayState blocked = engine.toGameplayState(0);
        assertEquals(3, blocked.lanes().get(0).words().get(0).incorrectLettersChain().length());
    }

    @Test
    void backspaceClearsIncorrectChainBeforeCorrectProgress() {
        EndlessModeEngine engine = new EndlessModeEngine();
        GameplayState.WordTargetState initial = resetUntilWordAtLeast(engine, 2);
        String target = initial.text();

        char first = target.charAt(0);
        char second = target.charAt(1);
        char wrong = pickDifferent(second, 'q');

        assertTrue(engine.handleTypedChar(first));
        assertFalse(engine.handleTypedChar(wrong));

        engine.handleBackspace();
        GameplayState afterWrongBackspace = engine.toGameplayState(0);
        GameplayState.WordTargetState chip = afterWrongBackspace.lanes().get(0).words().get(0);
        assertEquals(1, chip.highlightPrefixLength());
        assertEquals("", chip.incorrectLettersChain());

        engine.handleBackspace();
        GameplayState afterCorrectBackspace = engine.toGameplayState(0);
        assertEquals(0, afterCorrectBackspace.lanes().get(0).words().get(0).highlightPrefixLength());
    }

    @Test
    void freezeSlowsEndlessThreatAndShowsCountdown() {
        EndlessModeEngine engine = new EndlessModeEngine();
        engine.reset();

        invokePowerUpEffect(engine, PowerUpType.FREEZE);
        GameplayState initial = engine.toGameplayState(0);
        assertFalse(initial.activePowerEffects().isEmpty());
        assertEquals(5.0, initial.activePowerEffects().get(0).secondsRemaining(), 1e-6);

        engine.tick(1.0);
        GameplayState afterTick = engine.toGameplayState(0);
        assertEquals(0.05, afterTick.lanes().get(0).words().get(0).position01(), 1e-6);
        assertTrue(afterTick.activePowerEffects().get(0).secondsRemaining() < 5.0);
    }

    @Test
    void freezeRefreshUsesMaxRemainingAndCapsAtEight() {
        EndlessModeEngine engine = new EndlessModeEngine();
        engine.reset();

        invokePowerUpEffect(engine, PowerUpType.FREEZE);
        engine.tick(1.2);
        invokePowerUpEffect(engine, PowerUpType.FREEZE);
        GameplayState refreshed = engine.toGameplayState(0);
        assertEquals(5.0, refreshed.activePowerEffects().get(0).secondsRemaining(), 1e-6);

        setDoubleField(engine, "activeFreezeSeconds", 9.0);
        invokePowerUpEffect(engine, PowerUpType.FREEZE);
        GameplayState capped = engine.toGameplayState(0);
        assertEquals(8.0, capped.activePowerEffects().get(0).secondsRemaining(), 1e-9);
    }

    @Test
    void integrityPatchHealsFortyPercentAndCapsAtMax() {
        EndlessModeEngine engine = new EndlessModeEngine();
        engine.reset();

        setDoubleField(engine, "systemIntegrity", 0.30);
        invokePowerUpEffect(engine, PowerUpType.INTEGRITY_PATCH);
        assertEquals(0.70, engine.toGameplayState(0).systemIntegrity(), 1e-9);

        setDoubleField(engine, "systemIntegrity", 0.85);
        invokePowerUpEffect(engine, PowerUpType.INTEGRITY_PATCH);
        assertEquals(1.0, engine.toGameplayState(0).systemIntegrity(), 1e-9);
    }

    @Test
    void firewallBurstResetsCurrentThreatStateAndFlashesHudEvent() {
        EndlessModeEngine engine = new EndlessModeEngine();
        engine.reset();

        engine.tick(0.9);
        GameplayState.WordTargetState chipBefore = engine.toGameplayState(0).lanes().get(0).words().get(0);
        if (!chipBefore.text().isEmpty()) {
            engine.handleTypedChar(chipBefore.text().charAt(0));
        }

        invokePowerUpEffect(engine, PowerUpType.FIREWALL_BURST);
        GameplayState after = engine.toGameplayState(0);
        GameplayState.WordTargetState chipAfter = after.lanes().get(0).words().get(0);

        assertEquals(0.0, chipAfter.position01(), 1e-9);
        assertEquals(0, chipAfter.highlightPrefixLength());
        assertEquals("", chipAfter.incorrectLettersChain());
        assertTrue(after.lastPowerUpEvent() != null && after.lastPowerUpEvent().type() == PowerUpType.FIREWALL_BURST);
    }

    @Test
    void poweredWordBreachDoesNotTriggerItsPowerUp() {
        EndlessModeEngine engine = new EndlessModeEngine();
        engine.reset();

        setObjectField(engine, "currentWordPowerUpType", PowerUpType.FREEZE);
        setIntField(engine, "activePoweredWordCount", 1);
        invokeOnBreach(engine);

        GameplayState state = engine.toGameplayState(0);
        assertTrue(state.activePowerEffects().isEmpty());
        assertTrue(state.lastPowerUpEvent() == null || state.lastPowerUpEvent().type() != PowerUpType.FREEZE);
    }

    @Test
    void resetStartsFullHealthAndZeroSurvival() {
        EndlessModeEngine engine = new EndlessModeEngine();
        engine.reset();
        assertFalse(engine.isGameOver());
        assertEquals(0, engine.getSurvivalSecondsInt());
        assertEquals(0, engine.getDifficultyTier());
        assertEquals("LOW", engine.threatLevelLabel());
    }

    @Test
    void tickAdvancesSurvivalAndCanBreach() {
        EndlessModeEngine engine = new EndlessModeEngine();
        engine.reset();
        engine.tick(5.0);
        assertTrue(engine.getSurvivalSeconds() >= 5.0 - 1e-9);
        double secToBreach = engine.getSecondsUntilWordBreach();
        assertTrue(secToBreach > 0);
        engine.tick(secToBreach + 0.5);
        assertEquals(2, engine.toGameplayState(0).threatsRemaining());
    }

    @Test
    void threeBreachesEndsRun() {
        EndlessModeEngine engine = new EndlessModeEngine();
        engine.reset();
        for (int i = 0; i < 3; i++) {
            double w = engine.getSecondsUntilWordBreach();
            engine.tick(w + 0.1);
        }
        assertTrue(engine.isGameOver());
        assertEquals(0, engine.toGameplayState(0).threatsRemaining());
    }

    @Test
    void tickEverySixtySecondsRaisesDifficultyTier() {
        EndlessModeEngine engine = new EndlessModeEngine();
        engine.reset();
        assertFalse(engine.tick(59.0));
        assertTrue(engine.tick(1.5));
        assertEquals(1, engine.getDifficultyTier());
        assertEquals("MEDIUM", engine.threatLevelLabel());
        assertTrue(engine.getSecondsUntilNextDifficulty() <= DIFFICULTY_INTERVAL + 1e-6);
    }

    @Test
    void completingWordIncrementsNeutralizedAndResetsProgress() {
        EndlessModeEngine engine = new EndlessModeEngine();
        engine.reset();
        GameplayState.WordTargetState word = resetUntilWordAtLeast(engine, 1);
        String target = word.text();
        for (char c : target.toCharArray()) {
            assertTrue(engine.handleTypedChar(c));
        }
        assertEquals(1, engine.getWordsNeutralized());
        assertEquals(0.0, engine.toGameplayState(0).lanes().get(0).words().get(0).position01(), 1e-9);
    }

    @Test
    void computeRunAverageWpmUsesWordsOverElapsedSeconds() {
        EndlessModeEngine engine = new EndlessModeEngine();
        engine.reset();
        GameplayState.WordTargetState word = resetUntilWordAtLeast(engine, 1);
        for (char c : word.text().toCharArray()) {
            engine.handleTypedChar(c);
        }
        engine.tick(60.0);
        int wpm = engine.computeRunAverageWpm();
        assertTrue(wpm >= 0);
        GameplayState state = engine.toGameplayState(0);
        assertEquals(wpm, state.wordsPerMinute());
    }

    @Test
    void threatLevelLabelEscalatesWithTier() {
        EndlessModeEngine engine = new EndlessModeEngine();
        engine.reset();
        assertEquals("LOW", engine.threatLevelLabel());
        engine.tick(DIFFICULTY_INTERVAL + 1);
        assertEquals("MEDIUM", engine.threatLevelLabel());
        engine.tick(DIFFICULTY_INTERVAL);
        engine.tick(DIFFICULTY_INTERVAL);
        assertEquals("HIGH", engine.threatLevelLabel());
    }

    @Test
    void getWaveProgressForUiIncreasesWithinInterval() {
        EndlessModeEngine engine = new EndlessModeEngine();
        engine.reset();
        engine.tick(30.0);
        assertEquals(0.5, engine.getWaveProgressForUi(), 1e-9);
    }

    @Test
    void whenGameOverSecondsUntilWordBreachIsZero() {
        EndlessModeEngine engine = new EndlessModeEngine();
        engine.reset();
        for (int i = 0; i < 3; i++) {
            engine.tick(engine.getSecondsUntilWordBreach() + 0.05);
        }
        assertEquals(0.0, engine.getSecondsUntilWordBreach(), 1e-9);
    }
}
