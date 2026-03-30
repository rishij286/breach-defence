package com.group24.app.service;

import java.util.List;

import com.group24.app.game.MissionResult;
import com.group24.app.model.GameplayState;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class PlayerSessionTest {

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

    @Test
    void recordGameplaySnapshotIgnoresNull() {
        PlayerSession s = new PlayerSession();
        s.setLoggedInUser("u");
        s.recordGameplaySnapshot(null);
        assertEquals(0, s.getLastScore());
    }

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

    @Test
    void currentMissionNumberClampsToAtLeastOne() {
        PlayerSession s = new PlayerSession();
        s.setCurrentMissionNumber(0);
        assertEquals(1, s.getCurrentMissionNumber());
        s.setCurrentMissionNumber(7);
        assertEquals(7, s.getCurrentMissionNumber());
    }

    @Test
    void recordMissionSuccessCapsNextUnlockedByTotalMissions() {
        PlayerSession s = new PlayerSession();
        int next = s.recordMissionSuccess(10, 10);
        assertEquals(10, s.getHighestCompletedMission());
        assertEquals(10, next);
        assertEquals(10, s.getCurrentMissionNumber());
    }

    @Test
    void getNextUnlockedMissionNeverExceedsTotal() {
        PlayerSession s = new PlayerSession();
        s.recordMissionSuccess(10, 10);
        assertEquals(10, s.getNextUnlockedMission(10));
        assertEquals(5, s.getNextUnlockedMission(5));
    }

    @Test
    void unlockAchievementIgnoresUnknownIds() {
        PlayerSession s = new PlayerSession();
        s.unlockAchievement("not_a_real_achievement");
        s.unlockAchievement("");
        assertTrue(s.getUnlockedAchievementIds().isEmpty());
        s.unlockAchievement("first_defense");
        assertEquals(List.of("first_defense"), s.getUnlockedAchievementIds());
    }

    @Test
    void accumulateMissionStatsAndEndlessRunStatsIgnoreNull() {
        PlayerSession s = new PlayerSession();
        s.accumulateMissionStats(null);
        s.accumulateEndlessRunStats(40, 0, 0, 0, 0);
        assertEquals(1, s.getLifetimeMissionsPlayed());
    }

    @Test
    void applyLoadedProgressIgnoresNull() {
        PlayerSession s = new PlayerSession();
        s.setLoggedInUser("u");
        s.recordMissionSuccess(3, 10);
        s.applyLoadedProgress(null);
        assertEquals(3, s.getHighestCompletedMission());
    }

    @Test
    void refreshAchievementsFromStatsUnlocksFirstDefenseWhenMissionComplete() {
        PlayerSession s = new PlayerSession();
        s.recordMissionSuccess(1, 10);
        s.refreshAchievementsFromStats();
        assertTrue(s.getUnlockedAchievementIds().contains("first_defense"));
    }
}
