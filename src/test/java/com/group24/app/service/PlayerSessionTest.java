/**
 * Contains unit tests for the PlayerSession class.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Vinesh Ranganathan
 *
 * Notes:
 * Test cases were designed with some assistance from AI tools to identify edge cases,
 * but all test implementations were written by the team.
 */
package com.group24.app.service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.group24.app.game.MissionResult;
import com.group24.app.model.GameplayState;

class PlayerSessionTest {

    /**
     * Tests that setting the logged-in user trims values and resets progress fields.
     */
    @Test
    void setLoggedInUserTrimsAndResetsAllProgressFields() {
        PlayerSession s = new PlayerSession();
        s.setLoggedInUser("u1");
        s.setSessionTimeLimit("60 minutes");
        s.recordMissionSuccess(2, 10);
        s.unlockAchievement("first_defense");
        s.accumulateMissionStats(new MissionResult(1, true, 50, 10, 0, 10, 1, 1, 30.0));

        s.setLoggedInUser("  u2  ");

        assertEquals("u2", s.getLoggedInUser());
        assertEquals(0, s.getHighestCompletedMission());
        assertEquals(1, s.getCurrentMissionNumber());
        assertEquals(ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT, s.getSessionTimeLimit());
        assertTrue(s.getUnlockedAchievementIds().isEmpty());
        assertEquals(0, s.getLifetimeMissionsPlayed());
    }

    /**
     * Tests that clearing the logged-in user clears identity fields but keeps gameplay numbers.
     */
    @Test
    void clearLoggedInUserClearsIdentityAndAchievementsButNotGameplayNumbers() {
        PlayerSession s = new PlayerSession();
        s.setLoggedInUser("u");
        s.recordMissionSuccess(1, 10);
        s.unlockAchievement("first_defense");

        s.clearLoggedInUser();

        assertNull(s.getLoggedInUser());
        assertEquals("", s.getLoggedInEmail());
        assertEquals(null, s.getProgressStorageStem());
        assertTrue(s.getUnlockedAchievementIds().isEmpty());
        assertEquals(1, s.getHighestCompletedMission());
    }

    /**
     * Tests that logged-in email and progress stem values trim correctly and blank input becomes empty.
     */
    @Test
    void loggedInEmailAndProgressStemTrimAndBlankBecomesEmpty() {
        PlayerSession s = new PlayerSession();
        s.setLoggedInEmail("  a@b.com  ");
        assertEquals("a@b.com", s.getLoggedInEmail());
        s.setLoggedInEmail(null);
        assertEquals("", s.getLoggedInEmail());
        s.setProgressStorageStem("  stem  ");
        assertEquals("stem", s.getProgressStorageStem());
        s.setProgressStorageStem("   ");
        assertEquals(null, s.getProgressStorageStem());
    }

    /**
     * Tests that the session time limit falls back to defaults for null or blank values.
     */
    @Test
    void sessionTimeLimitDefaultsWhenNullOrBlank() {
        PlayerSession s = new PlayerSession();
        s.setSessionTimeLimit(null);
        assertEquals(ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT, s.getSessionTimeLimit());
        s.setSessionTimeLimit("  ");
        assertEquals(ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT, s.getSessionTimeLimit());
        s.setSessionTimeLimit(" 45 minutes ");
        assertEquals("45 minutes", s.getSessionTimeLimit());
    }

    /**
     * Tests that replacing the logged-in username is a no-op when the input is invalid.
     */
    @Test
    void replaceLoggedInUsernameNoOpWhenInvalid() {
        PlayerSession s = new PlayerSession();
        s.setLoggedInUser("keep");
        s.replaceLoggedInUsername(null);
        s.replaceLoggedInUsername("   ");
        assertEquals("keep", s.getLoggedInUser());
        s.replaceLoggedInUsername("newName");
        assertEquals("newName", s.getLoggedInUser());
    }

    /**
     * Tests that recording a null gameplay snapshot does not change session stats.
     */
    @Test
    void recordGameplaySnapshotIgnoresNull() {
        PlayerSession s = new PlayerSession();
        s.setLoggedInUser("u");
        s.recordGameplaySnapshot(null);
        assertEquals(0, s.getLastScore());
    }

    /**
     * Tests that recording a gameplay snapshot copies the expected HUD fields.
     */
    @Test
    void recordGameplaySnapshotCopiesHudFields() {
        PlayerSession s = new PlayerSession();
        GameplayState state = new GameplayState(
            0.8, 500, 900, "ENDLESS", 2, 5, 0.3, 3, "HIGH", 72,
            List.of(),
            List.of(),
            null,
            List.of(),
            10,
            1,
            5.0,
            null,
            null,
            null);
        s.recordGameplaySnapshot(state);
        assertEquals(72, s.getLastWpm());
        assertEquals(500, s.getLastScore());
        assertEquals("ENDLESS", s.getLastLevel());
        assertEquals(900, s.getLastHighScore());
    }

    /**
     * Tests that survival seconds only update when the new value is better.
     */
    @Test
    void recordBestSurvivalSecondsIfBetterAndSetBestSurvivalSeconds() {
        PlayerSession s = new PlayerSession();
        s.recordBestSurvivalSecondsIfBetter(10);
        s.recordBestSurvivalSecondsIfBetter(5);
        assertEquals(10, s.getBestSurvivalSeconds());
        s.recordBestSurvivalSecondsIfBetter(20);
        assertEquals(20, s.getBestSurvivalSeconds());
        s.setBestSurvivalSeconds(-5);
        assertEquals(0, s.getBestSurvivalSeconds());
    }

    /**
     * Tests that the current mission number clamps to at least one.
     */
    @Test
    void currentMissionNumberClampsToAtLeastOne() {
        PlayerSession s = new PlayerSession();
        s.setCurrentMissionNumber(0);
        assertEquals(1, s.getCurrentMissionNumber());
        s.setCurrentMissionNumber(7);
        assertEquals(7, s.getCurrentMissionNumber());
    }

    /**
     * Tests that mission success caps the next unlocked mission by the total mission count.
     */
    @Test
    void recordMissionSuccessCapsNextUnlockedByTotalMissions() {
        PlayerSession s = new PlayerSession();
        int next = s.recordMissionSuccess(10, 10);
        assertEquals(10, s.getHighestCompletedMission());
        assertEquals(10, next);
        assertEquals(10, s.getCurrentMissionNumber());
    }

    /**
     * Tests that the next unlocked mission never exceeds the total available missions.
     */
    @Test
    void getNextUnlockedMissionNeverExceedsTotal() {
        PlayerSession s = new PlayerSession();
        s.recordMissionSuccess(10, 10);
        assertEquals(10, s.getNextUnlockedMission(10));
        assertEquals(5, s.getNextUnlockedMission(5));
    }

    /**
     * Tests that unlocking an unknown achievement id is ignored.
     */
    @Test
    void unlockAchievementIgnoresUnknownIds() {
        PlayerSession s = new PlayerSession();
        s.unlockAchievement("not_a_real_achievement");
        s.unlockAchievement("");
        assertTrue(s.getUnlockedAchievementIds().isEmpty());
        s.unlockAchievement("first_defense");
        assertEquals(List.of("first_defense"), s.getUnlockedAchievementIds());
    }

    /**
     * Tests that accumulated mission and endless run stats ignore null inputs.
     */
    @Test
    void accumulateMissionStatsAndEndlessRunStatsIgnoreNull() {
        PlayerSession s = new PlayerSession();
        s.accumulateMissionStats(null);
        s.accumulateEndlessRunStats(40, 0, 0, 0, 0);
        assertEquals(1, s.getLifetimeMissionsPlayed());
    }

    /**
     * Tests that applying loaded progress ignores null input.
     */
    @Test
    void applyLoadedProgressIgnoresNull() {
        PlayerSession s = new PlayerSession();
        s.setLoggedInUser("u");
        s.recordMissionSuccess(3, 10);
        s.applyLoadedProgress(null);
        assertEquals(3, s.getHighestCompletedMission());
    }

    /**
     * Tests that refreshing achievements from stats unlocks the first defense achievement when mission stats are complete.
     */
    @Test
    void refreshAchievementsFromStatsUnlocksFirstDefenseWhenMissionComplete() {
        PlayerSession s = new PlayerSession();
        s.recordMissionSuccess(1, 10);
        s.refreshAchievementsFromStats();
        assertTrue(s.getUnlockedAchievementIds().contains("first_defense"));
    }
}
