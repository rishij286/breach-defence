/**
 * Contains unit tests for the TutorialPracticeEngine class.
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.group24.app.model.GameplayState;

class TutorialPracticeEngineTest {

    /**
     * Tests that configuring health clamps the value to at least one.
     */
    @Test
    void configureHealthClampsToAtLeastOne() {
        TutorialPracticeEngine engine = new TutorialPracticeEngine();
        engine.configureHealth(0);
        assertEquals(1, engine.getMaxHealth());
        assertEquals(1, engine.getHealthUnits());
        engine.configureHealth(5);
        assertEquals(5, engine.getMaxHealth());
    }

    /**
     * Tests that resetting a lesson restores health and clears transient flags.
     */
    @Test
    void resetLessonRestoresHealthAndClearsFlags() {
        TutorialPracticeEngine engine = new TutorialPracticeEngine();
        engine.resetLesson(0.5);
        assertEquals(3, engine.getHealthUnits());
        assertFalse(engine.isGameOver());
        assertFalse(engine.pollBreachEvent());
        assertFalse(engine.pollClearEvent());
        assertNotBlank(engine.getCurrentWord());
    }

    /**
     * Tests that frozen state skips tick advancement.
     */
    @Test
    void frozenSkipsTickAdvancement() {
        TutorialPracticeEngine engine = new TutorialPracticeEngine();
        engine.resetLesson(1.0);
        double before = engine.toLaneState().attackProgress();
        engine.setFrozen(true);
        engine.tick(1.0);
        assertEquals(before, engine.toLaneState().attackProgress(), 1e-9);
        engine.setFrozen(false);
    }

    /**
     * Tests that a breach damages health and only fires the breach event once.
     */
    @Test
    void breachDamagesHealthAndPollBreachEventFiresOnce() {
        TutorialPracticeEngine engine = new TutorialPracticeEngine();
        engine.resetLesson(10.0);
        int startHealth = engine.getHealthUnits();
        engine.tick(0.2);
        assertTrue(engine.pollBreachEvent());
        assertFalse(engine.pollBreachEvent());
        assertEquals(startHealth - 1, engine.getHealthUnits());
    }

    /**
     * Tests that repeated breaches end the game and stop further progress.
     */
    @Test
    void repeatedBreachesEndGameAndTickStopsProgress() {
        TutorialPracticeEngine engine = new TutorialPracticeEngine();
        engine.configureHealth(1);
        engine.resetLesson(50.0);
        engine.tick(0.1);
        assertTrue(engine.isGameOver());
        double progressAfter = engine.toLaneState().attackProgress();
        engine.tick(5.0);
        assertEquals(progressAfter, engine.toLaneState().attackProgress(), 1e-9);
    }

    /**
     * Tests that correct typing completes the word and raises the clear event once.
     */
    @Test
    void correctTypingCompletesWordAndPollClearEvent() {
        TutorialPracticeEngine engine = new TutorialPracticeEngine();
        engine.resetLesson(0.01);
        String word = engine.getCurrentWord();
        for (char c : word.toCharArray()) {
            assertTrue(engine.handleTypedChar(c));
        }
        assertTrue(engine.pollClearEvent());
        assertFalse(engine.pollClearEvent());
        assertEquals(0.0, engine.toLaneState().attackProgress(), 1e-9);
    }

    /**
     * Tests that a wrong key sets feedback and progress resumes after backspace.
     */
    @Test
    void wrongKeySetsFeedbackAndCorrectProgressResumesAfterBackspace() {
        TutorialPracticeEngine engine = new TutorialPracticeEngine();
        engine.resetLesson(0.01);
        String word = engine.getCurrentWord();
        char first = word.charAt(0);
        // Digit cannot be the next correct letter in tutorial alpha-only words
        char wrong = '7';
        assertTrue(engine.handleTypedChar(first));
        assertFalse(engine.handleTypedChar(wrong));
        GameplayState.WordTargetState chip = engine.toLaneState().words().get(0);
        assertTrue(chip.wrongKeyFlash());
        engine.handleBackspace();
        assertTrue(engine.handleTypedChar(word.charAt(0)));
        if (word.length() > 1) {
            assertTrue(engine.handleTypedChar(word.charAt(1)));
        }
    }

    /**
     * Tests that spawning a word from the left resets progress like a new threat.
     */
    @Test
    void spawnWordFromLeftResetsProgressLikeNewThreat() {
        TutorialPracticeEngine engine = new TutorialPracticeEngine();
        engine.resetLesson(1.0);
        engine.tick(0.5);
        engine.spawnWordFromLeft(1.0);
        assertEquals(0.0, engine.toLaneState().attackProgress(), 1e-9);
        assertEquals(3, engine.getHealthUnits());
    }

    /**
     * Tests that the lane state exposes a small bounded set of chips.
     */
    @Test
    void toLaneStateHasUpToThreeChips() {
        TutorialPracticeEngine engine = new TutorialPracticeEngine();
        engine.resetLesson(0.1);
        GameplayState.AttackLaneState lane = engine.toLaneState();
        assertEquals(1, lane.laneNumber());
        assertTrue(lane.words().size() >= 1 && lane.words().size() <= 3);
    }

    private static void assertNotBlank(String s) {
        assertTrue(s != null && !s.isEmpty());
    }
}
