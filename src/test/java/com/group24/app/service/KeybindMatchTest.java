package com.group24.app.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

class KeybindMatchTest {

    @Test
    void functionLabelsAndAliasesMatchPressedEvents() {
        KeyEvent f2Pressed = new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.F2, false, false, false, false);

        assertTrue(KeybindMatch.matches(f2Pressed, "F2"));
        assertTrue(KeybindMatch.matches(f2Pressed, " l2 "));
        assertFalse(KeybindMatch.matches(f2Pressed, "F3"));
    }

    @Test
    void singleLetterMatchesTypedCharacterCaseInsensitively() {
        KeyEvent typedA = new KeyEvent(KeyEvent.KEY_TYPED, "a", "a", KeyCode.UNDEFINED, false, false, false, false);

        assertTrue(KeybindMatch.matches(typedA, "A"));
        assertFalse(KeybindMatch.matches(typedA, "b"));
    }

    @Test
    void nullOrBlankLabelsDoNotMatch() {
        KeyEvent f1Pressed = new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.F1, false, false, false, false);

        assertFalse(KeybindMatch.matches(null, "F1"));
        assertFalse(KeybindMatch.matches(f1Pressed, null));
        assertFalse(KeybindMatch.matches(f1Pressed, "   "));
    }
}
