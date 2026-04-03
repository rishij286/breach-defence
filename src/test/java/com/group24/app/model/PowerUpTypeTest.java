/**
 * Contains unit tests for the PowerUpType enum.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 *
 * Notes:
 * Test cases were designed with some assistance from AI tools to identify edge cases,
 * but all test implementations were written by the team.
 */
package com.group24.app.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class PowerUpTypeTest {

    /**
     * Tests that each power-up exposes the expected display metadata.
     */
    @Test
    void eachPowerUpExposesDisplayMetadata() {
        assertEquals("Freeze", PowerUpType.FREEZE.displayName());
        assertEquals("#7EC4F4", PowerUpType.FREEZE.colorHex());

        assertEquals("Firewall Burst", PowerUpType.FIREWALL_BURST.displayName());
        assertEquals("#FF9D4D", PowerUpType.FIREWALL_BURST.colorHex());

        assertEquals("Integrity Patch", PowerUpType.INTEGRITY_PATCH.displayName());
        assertEquals("#57D47D", PowerUpType.INTEGRITY_PATCH.colorHex());
    }
}
