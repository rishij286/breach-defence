package com.group24.app.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class AttackTypeTest {

    @Test
    void compactConstructorTrimsFields() {
        AttackType type = new AttackType("  phishing  ", "  Phishing  ", AttackSeverity.MEDIUM);

        assertEquals("phishing", type.id());
        assertEquals("Phishing", type.displayName());
        assertEquals(AttackSeverity.MEDIUM, type.severity());
    }

    @Test
    void blankIdOrDisplayNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new AttackType(" ", "X", AttackSeverity.LOW));
        assertThrows(IllegalArgumentException.class, () -> new AttackType("x", " ", AttackSeverity.LOW));
    }
}
