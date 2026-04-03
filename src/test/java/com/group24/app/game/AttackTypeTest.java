/**
 * Contains unit tests for the AttackType record.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 *
 * Notes:
 * Test cases were designed with some assistance from AI tools to identify edge cases,
 * but all test implementations were written by the team.
 */
package com.group24.app.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.Test;

class AttackTypeTest {

    /**
     * Tests that the compact constructor trims field values and preserves severity.
     */
    @Test
    void compactConstructorTrimsFields() {
        AttackType type = new AttackType("  phishing  ", "  Phishing  ", AttackSeverity.MEDIUM);

        assertEquals("phishing", type.id());
        assertEquals("Phishing", type.displayName());
        assertEquals(AttackSeverity.MEDIUM, type.severity());
    }

    /**
     * Tests that blank ids or display names are rejected by the constructor.
     */
    @Test
    void blankIdOrDisplayNameIsRejected() {
        try {
            AttackType type = new AttackType(" ", "X", AttackSeverity.LOW);
            if (type != null) {
                fail("Expected IllegalArgumentException for blank id");
            }
        } catch (IllegalArgumentException expected) {
        }

        try {
            AttackType type = new AttackType("x", " ", AttackSeverity.LOW);
            if (type != null) {
                fail("Expected IllegalArgumentException for blank display name");
            }
        } catch (IllegalArgumentException expected) {
        }
    }
}
