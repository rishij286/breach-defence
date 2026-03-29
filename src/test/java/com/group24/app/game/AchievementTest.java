package com.group24.app.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.group24.app.service.PlayerSession;

class AchievementTest {

    @Test
    void isValidIdAcceptsKnownIdsOnly() {
        assertTrue(Achievement.isValidId("first_defense"));
        assertFalse(Achievement.isValidId("nope"));
        assertFalse(Achievement.isValidId(null));
        assertFalse(Achievement.isValidId("   "));
    }

    @Test
    void allInDisplayOrderHasEightEntriesSortedById() {
        assertEquals(8, Achievement.allInDisplayOrder().size());
        assertTrue(Achievement.allInDisplayOrder().get(0).id().compareTo(
            Achievement.allInDisplayOrder().get(1).id()) < 0);
    }

    @Test
    void isUnlockedDelegatesToPredicate() {
        PlayerSession s = new PlayerSession();
        assertFalse(Achievement.FIRST_DEFENSE.isUnlocked(null));
        assertFalse(Achievement.FIRST_DEFENSE.isUnlocked(s));
        s.recordMissionSuccess(1, 10);
        assertTrue(Achievement.FIRST_DEFENSE.isUnlocked(s));
    }
}
