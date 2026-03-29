package com.group24.app.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.Test;

import com.group24.app.model.GameplayState;

class EndlessModeEngineTest {

    private static final double DIFFICULTY_INTERVAL = 60.0;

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
