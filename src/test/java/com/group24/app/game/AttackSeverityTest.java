/**
 * Contains unit tests for attack severity ordering.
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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import org.junit.jupiter.api.Test;

class AttackSeverityTest {

    /**
     * Tests that attack severity values expose the expected order.
     */
    @Test
    void valuesExposeExpectedOrder() {
        assertArrayEquals(
            new AttackSeverity[] {AttackSeverity.LOW, AttackSeverity.MEDIUM, AttackSeverity.HIGH, AttackSeverity.CRITICAL},
            AttackSeverity.values()
        );
    }
}
