/**
 * Contains unit tests for the GameplayState record.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Vinesh Ranganathan
 *
 * Notes:
 * Test cases were designed with some assistance from AI tools to identify edge cases,
 * but all test implementations were written by the team.
 */
package com.group24.app.model;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

class GameplayStateTest {

    /**
     * Tests that nested gameplay state records clamp and normalize their fields.
     */
    @Test
    void nestedRecordsClampAndNormalizeFields() {
        GameplayState.ActivePowerEffectState effect =
            new GameplayState.ActivePowerEffectState(PowerUpType.FREEZE, -3.0);
        assertEquals(0.0, effect.secondsRemaining(), 1e-9);

        GameplayState.PowerUpHudEvent event =
            new GameplayState.PowerUpHudEvent(PowerUpType.FIREWALL_BURST, null, -1.0);
        assertEquals("", event.message());
        assertEquals(0.0, event.secondsRemaining(), 1e-9);

        GameplayState.WordTargetState word =
            new GameplayState.WordTargetState("alpha", 2.0, -4, false, true, null);
        assertEquals(1.0, word.position01(), 1e-9);
        assertEquals(0, word.highlightPrefixLength());
        assertEquals("", word.incorrectLettersChain());

        GameplayState.AttackLaneState lane =
            new GameplayState.AttackLaneState(1, 0.25, true, List.of(word), "   ", false);
        assertNull(lane.attackFamilyLabel());
    }
}
