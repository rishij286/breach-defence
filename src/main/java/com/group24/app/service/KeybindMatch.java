/**
 * Matches saved key labels against JavaFX key events.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Yuvraj Sharma
 */
package com.group24.app.service;

import java.util.Locale;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/**
 * Matches saved key labels against JavaFX key events.
 */
public final class KeybindMatch {

    /**
     * Prevents instantiation.
     */
    private KeybindMatch() {
    }

    /**
     * Checks whether a key event matches the stored label.
     *
     * @param event      typically {@link KeyEvent#KEY_PRESSED} for function keys
     * @param label      user text from settings (trimmed)
     * @return true when the event matches the stored label
     */
    public static boolean matches(KeyEvent event, String label) {
        if (event == null || label == null) {
            return false;
        }
        String s = label.trim();
        if (s.isEmpty()) {
            return false;
        }
        String u = s.toUpperCase(Locale.ROOT);
        if (u.matches("F([1-9]|1[0-2])")) {
            try {
                KeyCode code = KeyCode.valueOf(u);
                return event.getCode() == code && event.getEventType() == KeyEvent.KEY_PRESSED;
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        if ("L1".equals(u)) {
            return event.getCode() == KeyCode.F1 && event.getEventType() == KeyEvent.KEY_PRESSED;
        }
        if ("L2".equals(u)) {
            return event.getCode() == KeyCode.F2 && event.getEventType() == KeyEvent.KEY_PRESSED;
        }
        if ("L3".equals(u)) {
            return event.getCode() == KeyCode.F3 && event.getEventType() == KeyEvent.KEY_PRESSED;
        }
        if (u.length() == 1) {
            char want = u.charAt(0);
            if (event.getEventType() == KeyEvent.KEY_TYPED) {
                String t = event.getCharacter();
                return t != null && t.length() == 1
                    && Character.toLowerCase(t.charAt(0)) == Character.toLowerCase(want);
            }
            return event.getEventType() == KeyEvent.KEY_PRESSED
                && event.getText() != null && event.getText().length() == 1
                && Character.toLowerCase(event.getText().charAt(0)) == Character.toLowerCase(want);
        }
        return false;
    }
}
