package com.group24.app.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.Test;

import com.group24.app.model.GameplayState;

class EndlessModeEngineTest {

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
}
