package com.group24.app.game;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import org.junit.jupiter.api.Test;

class AttackSeverityTest {

    @Test
    void valuesExposeExpectedOrder() {
        assertArrayEquals(
            new AttackSeverity[] {AttackSeverity.LOW, AttackSeverity.MEDIUM, AttackSeverity.HIGH, AttackSeverity.CRITICAL},
            AttackSeverity.values()
        );
    }
}
