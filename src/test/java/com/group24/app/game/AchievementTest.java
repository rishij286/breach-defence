/**
 * Contains unit tests for the Achievement catalog.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Yuvraj Sharma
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

import com.group24.app.service.PlayerSession;

class AchievementTest {

    /**
     * Tests that only known achievement ids are accepted as valid ids.
     */
    @Test
    void isValidIdAcceptsKnownIdsOnly() {
        assertTrue(Achievement.isValidId("first_defense"));
        assertFalse(Achievement.isValidId("nope"));
        assertFalse(Achievement.isValidId(null));
        assertFalse(Achievement.isValidId("   "));
    }

    /**
     * Tests that the full achievement list stays in display order and includes eight entries.
     */
    @Test
    void allInDisplayOrderHasEightEntriesSortedById() {
        assertEquals(8, Achievement.allInDisplayOrder().size());
        assertTrue(Achievement.allInDisplayOrder().get(0).id().compareTo(
            Achievement.allInDisplayOrder().get(1).id()) < 0);
    }

    /**
     * Tests that unlocked status is driven by the session predicate state.
     */
    @Test
    void isUnlockedDelegatesToPredicate() {
        PlayerSession s = new PlayerSession();
        assertFalse(Achievement.FIRST_DEFENSE.isUnlocked(null));
        assertFalse(Achievement.FIRST_DEFENSE.isUnlocked(s));
        s.recordMissionSuccess(1, 10);
        assertTrue(Achievement.FIRST_DEFENSE.isUnlocked(s));
    }
}
