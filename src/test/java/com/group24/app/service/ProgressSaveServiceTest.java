/**
 * Contains unit tests for the ProgressSaveService class.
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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.group24.app.game.MissionResult;
import com.group24.app.model.GameplayState;

class ProgressSaveServiceTest {

    @TempDir
    Path tempDir;

    private ProgressSaveService service;

    @BeforeEach
    void setUp() {
        service = new ProgressSaveService(tempDir.resolve("player_progress"));
    }

    /**
     * Tests that saving and loading round trips mission fields correctly.
     */
    @Test
    void saveAndLoadRoundTripIncludesMissionFields() {
        PlayerSession session = new PlayerSession();
        session.setLoggedInUser("alphaUser");
        session.setBestSurvivalSeconds(42);
        session.recordMissionSuccess(3, 10);

        boolean saved = service.save(session);
        assertTrue(saved);

        ProgressSaveService.ProgressSnapshot loaded = service.loadProgress("alphaUser");
        assertEquals(42, loaded.bestSurvivalSeconds());
        assertEquals(3, loaded.highestCompletedMission());
        assertEquals(4, loaded.currentMissionNumber());
        assertEquals(ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT, loaded.sessionTimeLimit());
        assertEquals(ProgressSaveService.CURRENT_SCHEMA_VERSION, loaded.schemaVersion());
    }

    /**
     * Tests that legacy JSON without mission fields migrates to the new schema.
     */
    @Test
    void loadProgressMigratesLegacyJsonWithoutMissionFields() throws IOException {
        Path progressDir = tempDir.resolve("player_progress");
        Files.createDirectories(progressDir);
        Path file = progressDir.resolve("legacyUser.json");
        String legacyJson = "{\n"
            + "  \"username\": \"legacyUser\",\n"
            + "  \"wpm\": 35,\n"
            + "  \"score\": 1200,\n"
            + "  \"level\": \"ROUND 1\",\n"
            + "  \"highScore\": 1800,\n"
            + "  \"bestSurvivalSeconds\": 77,\n"
            + "  \"savedAtEpochMs\": 1000\n"
            + "}\n";
        Files.writeString(file, legacyJson, StandardCharsets.UTF_8);

        ProgressSaveService.ProgressSnapshot loaded = service.loadProgress("legacyUser");
        assertEquals(77, loaded.bestSurvivalSeconds());
        assertEquals(0, loaded.highestCompletedMission());
        assertEquals(1, loaded.currentMissionNumber());

        String migrated = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(migrated.contains("\"schemaVersion\""));
        assertTrue(migrated.contains("\"highestCompletedMission\""));
        assertTrue(migrated.contains("\"currentMissionNumber\""));
        assertTrue(migrated.contains("\"sessionTimeLimit\""));
        assertEquals(ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT, loaded.sessionTimeLimit());
    }

    /**
     * Tests that alias loading migrates data to the canonical save file.
     */
    @Test
    void loadProgressUsesAliasAndMigratesToCanonicalFile() throws IOException {
        Path progressDir = tempDir.resolve("player_progress");
        Files.createDirectories(progressDir);

        Path emailFile = progressDir.resolve("user_test.com.json");
        String json = "{\n"
            + "  \"username\": \"user@test.com\",\n"
            + "  \"wpm\": 12,\n"
            + "  \"score\": 100,\n"
            + "  \"level\": \"ROUND 1\",\n"
            + "  \"highScore\": 100,\n"
            + "  \"bestSurvivalSeconds\": 33,\n"
            + "  \"savedAtEpochMs\": 1000\n"
            + "}\n";
        Files.writeString(emailFile, json, StandardCharsets.UTF_8);

        ProgressSaveService.ProgressSnapshot loaded = service.loadProgress("user", "user@test.com");
        assertEquals("user", loaded.username());
        assertEquals(33, loaded.bestSurvivalSeconds());

        Path canonicalFile = progressDir.resolve("user.json");
        assertTrue(Files.exists(canonicalFile));
    }

    /**
     * Tests that current mission numbers are normalized to the first uncompleted mission.
     */
    @Test
    void loadProgressNormalizesCurrentMissionToFirstUncompleted() throws IOException {
        Path progressDir = tempDir.resolve("player_progress");
        Files.createDirectories(progressDir);

        Path file = progressDir.resolve("normalizeUser.json");
        String json = "{\n"
            + "  \"schemaVersion\": 2,\n"
            + "  \"username\": \"normalizeUser\",\n"
            + "  \"wpm\": 22,\n"
            + "  \"score\": 300,\n"
            + "  \"level\": \"MISSION\",\n"
            + "  \"highScore\": 300,\n"
            + "  \"bestSurvivalSeconds\": 15,\n"
            + "  \"highestCompletedMission\": 4,\n"
            + "  \"currentMissionNumber\": 1,\n"
            + "  \"savedAtEpochMs\": 1000\n"
            + "}\n";
        Files.writeString(file, json, StandardCharsets.UTF_8);

        ProgressSaveService.ProgressSnapshot loaded = service.loadProgress("normalizeUser");
        assertEquals(4, loaded.highestCompletedMission());
        assertEquals(5, loaded.currentMissionNumber());
    }

    /**
     * Tests that saving and reloading keeps mission progression consistent.
     */
    @Test
    void saveThenReloadKeepsMissionProgressionConsistent() {
        PlayerSession session = new PlayerSession();
        session.setLoggedInUser("flowUser");
        session.recordMissionSuccess(1, 10);
        session.recordMissionSuccess(2, 10);

        assertTrue(service.save(session));

        ProgressSaveService.ProgressSnapshot loaded = service.loadProgress("flowUser");
        assertEquals(2, loaded.highestCompletedMission());
        assertEquals(3, loaded.currentMissionNumber());
    }

    /**
     * Tests that deleting progress removes saved data and future loads return defaults.
     */
    @Test
    void deleteProgressRemovesSavedDataAndFutureLoadsReturnDefaults() {
        PlayerSession session = new PlayerSession();
        session.setLoggedInUser("resetUser");
        session.setBestSurvivalSeconds(99);
        session.recordMissionSuccess(4, 10);
        assertTrue(service.save(session));

        assertTrue(service.deleteProgress("resetUser"));

        ProgressSaveService.ProgressSnapshot loaded = service.loadProgress("resetUser");
        assertEquals(0, loaded.wpm());
        assertEquals(0, loaded.score());
        assertEquals("ROUND 1", loaded.level());
        assertEquals(0, loaded.highScore());
        assertEquals(0, loaded.bestSurvivalSeconds());
        assertEquals(0, loaded.highestCompletedMission());
        assertEquals(1, loaded.currentMissionNumber());
    }

    /**
     * Tests that deleting missing progress returns false.
     */
    @Test
    void deleteProgressReturnsFalseWhenSaveDoesNotExist() {
        assertFalse(service.deleteProgress("missingUser"));
    }

    /**
     * Tests that resetting progress creates default data when no save file exists.
     */
    @Test
    void resetProgressCreatesDefaultsWhenNoExistingSaveFile() {
        assertTrue(service.resetProgress("freshResetUser"));

        ProgressSaveService.ProgressSnapshot loaded = service.loadProgress("freshResetUser");
        assertEquals(0, loaded.wpm());
        assertEquals(0, loaded.score());
        assertEquals("ROUND 1", loaded.level());
        assertEquals(0, loaded.highScore());
        assertEquals(0, loaded.bestSurvivalSeconds());
        assertEquals(0, loaded.highestCompletedMission());
        assertEquals(1, loaded.currentMissionNumber());
    }

    /**
     * Tests that loading a new user creates a default progress file.
     */
    @Test
    void loadProgressCreatesDefaultFileForNewUser() {
        ProgressSaveService.ProgressSnapshot loaded = service.loadProgress("brandNewUser");
        assertEquals("brandNewUser", loaded.username());
        assertEquals(0, loaded.wpm());
        assertEquals(1, loaded.currentMissionNumber());
        assertEquals(ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT, loaded.sessionTimeLimit());

        Path file = tempDir.resolve("player_progress").resolve("brandNewUser.json");
        assertTrue(Files.exists(file));
    }

    /**
     * Tests that the session time limit survives a save and load round trip.
     */
    @Test
    void saveAndLoadRoundTripKeepsSessionTimeLimit() {
        PlayerSession session = new PlayerSession();
        session.setLoggedInUser("timeUser");
        session.setSessionTimeLimit("60 minutes");
        assertTrue(service.save(session));

        ProgressSaveService.ProgressSnapshot loaded = service.loadProgress("timeUser");
        assertEquals("60 minutes", loaded.sessionTimeLimit());
    }

    /**
     * Tests that typing statistics survive a save and load round trip.
     */
    @Test
    void saveAndLoadRoundTripKeepsTypingStatistics() {
        PlayerSession session = new PlayerSession();
        session.setLoggedInUser("statsUser");
        session.accumulateMissionStats(new MissionResult(1, true, 500, 45, 0.8, 120, 5, 10, 60.0));
        session.accumulateMissionStats(new MissionResult(2, true, 800, 55, 0.9, 200, 8, 15, 90.0));
        assertTrue(service.save(session));

        ProgressSaveService.ProgressSnapshot loaded = service.loadProgress("statsUser");
        assertEquals(320, loaded.lifetimeTotalCharacters());
        assertEquals(13, loaded.lifetimeTotalMistakes());
        assertEquals(25, loaded.lifetimeTotalWordsNeutralized());
        assertEquals(150, loaded.lifetimeTotalPlayTimeSeconds());
        assertEquals(55, loaded.lifetimeBestSessionWpm());
        assertEquals(2, loaded.lifetimeMissionsPlayed());
        assertEquals(100, loaded.lifetimeWpmSum());
        assertEquals(2, loaded.wpmHistory().size());
        assertEquals(45, loaded.wpmHistory().get(0).wpm());
        assertEquals(55, loaded.wpmHistory().get(1).wpm());
    }

    /**
     * Tests that legacy schema version 3 JSON without typing stats migrates correctly.
     */
    @Test
    void loadProgressMigratesV3JsonWithoutTypingStats() throws IOException {
        Path progressDir = tempDir.resolve("player_progress");
        Files.createDirectories(progressDir);
        Path file = progressDir.resolve("v3User.json");
        String v3Json = "{\n"
            + "  \"schemaVersion\": 3,\n"
            + "  \"username\": \"v3User\",\n"
            + "  \"wpm\": 20,\n"
            + "  \"score\": 500,\n"
            + "  \"level\": \"MISSION\",\n"
            + "  \"highScore\": 500,\n"
            + "  \"bestSurvivalSeconds\": 30,\n"
            + "  \"highestCompletedMission\": 2,\n"
            + "  \"currentMissionNumber\": 3,\n"
            + "  \"sessionTimeLimit\": \"60 minutes\",\n"
            + "  \"savedAtEpochMs\": 1000\n"
            + "}\n";
        Files.writeString(file, v3Json, StandardCharsets.UTF_8);

        ProgressSaveService.ProgressSnapshot loaded = service.loadProgress("v3User");
        assertEquals(0, loaded.lifetimeTotalCharacters());
        assertEquals(0, loaded.lifetimeTotalMistakes());
        assertEquals(0, loaded.lifetimeTotalWordsNeutralized());
        assertEquals(0, loaded.lifetimeBestSessionWpm());
        assertEquals(0, loaded.lifetimeMissionsPlayed());

        String migrated = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(migrated.contains("\"lifetimeTotalCharacters\""));
        assertTrue(migrated.contains("\"lifetimeBestSessionWpm\""));

        ProgressSaveService.ProgressSnapshot reloaded = service.loadProgress("v3User");
        assertEquals(ProgressSaveService.CURRENT_SCHEMA_VERSION, reloaded.schemaVersion());
    }

    /**
     * Tests that renaming progress updates the existing file in place.
     */
    @Test
    void renameProgressUsernameUpdatesSameFileInPlace() throws IOException {
        Path progressDir = tempDir.resolve("player_progress");
        Files.createDirectories(progressDir);
        Path file = progressDir.resolve("group24.json");
        String json = "{\n"
            + "  \"schemaVersion\": 5,\n"
            + "  \"username\": \"group24\",\n"
            + "  \"wpm\": 10,\n"
            + "  \"score\": 100,\n"
            + "  \"level\": \"ROUND 1\",\n"
            + "  \"highScore\": 100,\n"
            + "  \"bestSurvivalSeconds\": 5,\n"
            + "  \"highestCompletedMission\": 1,\n"
            + "  \"currentMissionNumber\": 2,\n"
            + "  \"sessionTimeLimit\": \"30 minutes\",\n"
            + "  \"lifetimeTotalCharacters\": 0,\n"
            + "  \"lifetimeTotalMistakes\": 0,\n"
            + "  \"lifetimeTotalWordsNeutralized\": 0,\n"
            + "  \"lifetimeTotalPlayTimeSeconds\": 0,\n"
            + "  \"lifetimeBestSessionWpm\": 0,\n"
            + "  \"lifetimeMissionsPlayed\": 0,\n"
            + "  \"lifetimeWpmSum\": 0,\n"
            + "  \"wpmHistory\": [],\n"
            + "  \"savedAtEpochMs\": 1000\n"
            + "}\n";
        Files.writeString(file, json, StandardCharsets.UTF_8);

        assertTrue(service.renameProgressUsername("group24", "newname"));
        assertTrue(Files.exists(file));
        assertFalse(Files.exists(progressDir.resolve("newname.json")));

        String updated = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(updated.contains("\"username\": \"newname\""));
        assertEquals(100, service.loadProgress("newname").score());
    }

    /**
     * Tests that loading by storage stem uses the JSON username when the canonical file is missing.
     */
    @Test
    void loadProgressWithStemUsesJsonUsernameWhenCanonicalFileMissing() throws IOException {
        Path progressDir = tempDir.resolve("player_progress");
        Files.createDirectories(progressDir);
        Path file = progressDir.resolve("group24.json");
        String json = "{\n"
            + "  \"schemaVersion\": 5,\n"
            + "  \"username\": \"renamedUser\",\n"
            + "  \"wpm\": 0,\n"
            + "  \"score\": 0,\n"
            + "  \"level\": \"ROUND 1\",\n"
            + "  \"highScore\": 0,\n"
            + "  \"bestSurvivalSeconds\": 0,\n"
            + "  \"highestCompletedMission\": 0,\n"
            + "  \"currentMissionNumber\": 1,\n"
            + "  \"sessionTimeLimit\": \"30 minutes\",\n"
            + "  \"lifetimeTotalCharacters\": 0,\n"
            + "  \"lifetimeTotalMistakes\": 0,\n"
            + "  \"lifetimeTotalWordsNeutralized\": 0,\n"
            + "  \"lifetimeTotalPlayTimeSeconds\": 0,\n"
            + "  \"lifetimeBestSessionWpm\": 0,\n"
            + "  \"lifetimeMissionsPlayed\": 0,\n"
            + "  \"lifetimeWpmSum\": 0,\n"
            + "  \"wpmHistory\": [],\n"
            + "  \"savedAtEpochMs\": 1\n"
            + "}\n";
        Files.writeString(file, json, StandardCharsets.UTF_8);

        ProgressSaveService.LoadedProgress lp = service.loadProgressWithStem("renamedUser");
        assertEquals("group24", lp.storageStem());
        assertEquals("renamedUser", lp.snapshot().username());

        PlayerSession session = new PlayerSession();
        session.setLoggedInUser("renamedUser");
        session.setProgressStorageStem(lp.storageStem());
        session.applyLoadedProgress(lp.snapshot());
        session.recordGameplaySnapshot(new GameplayState(
            1.0, 999, 0, "ROUND 1", 0, 0, 0.0, 0, "", 0,
            List.of(),
            List.of(),
            null,
            List.of(),
            null, null, null, null, null, null));
        assertTrue(service.save(session));

        String saved = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(saved.contains("\"score\": 999"));
        assertFalse(Files.exists(progressDir.resolve("renamedUser.json")));
    }

    /**
     * Tests that achievements survive a save and load round trip.
     */
    @Test
    void saveAndLoadRoundTripKeepsAchievementsUnlocked() {
        PlayerSession session = new PlayerSession();
        session.setLoggedInUser("achUser");
        session.unlockAchievement("first_defense");
        session.unlockAchievement("speed_demon");
        session.refreshAchievementsFromStats();
        assertTrue(service.save(session));

        ProgressSaveService.ProgressSnapshot loaded = service.loadProgress("achUser");
        assertTrue(loaded.achievementsUnlocked().contains("first_defense"));
        assertTrue(loaded.achievementsUnlocked().contains("speed_demon"));
        assertEquals(2, loaded.achievementsUnlocked().size());
    }

    /**
     * Tests that player session accumulation still derives the expected summary stats.
     */
    @Test
    void playerSessionAccumulatesAndDeriveStatsCorrectly() {
        PlayerSession session = new PlayerSession();
        session.setLoggedInUser("deriveUser");
        session.accumulateMissionStats(new MissionResult(1, true, 100, 40, 1.0, 100, 10, 8, 45.0));
        session.accumulateMissionStats(new MissionResult(2, false, 200, 60, 0.5, 200, 20, 12, 55.0));

        assertEquals(50, (int) session.getAverageWpm());
        assertEquals(60, session.getLifetimeBestSessionWpm());
        assertEquals(20, session.getLifetimeTotalWordsNeutralized());
        double accuracy = session.getAccuracy();
        assertTrue(accuracy > 89.0 && accuracy < 91.0);
        assertTrue(session.getTotalPlayTimeHours() > 0.0);
    }

    /**
     * Tests that loading best survival seconds matches the main loadProgress path.
     */
    @Test
    void loadBestSurvivalSecondsMatchesLoadProgress() {
        PlayerSession session = new PlayerSession();
        session.setLoggedInUser("survUser");
        session.setBestSurvivalSeconds(88);
        assertTrue(service.save(session));
        assertEquals(88, service.loadBestSurvivalSeconds("survUser"));
        assertEquals(88, service.loadProgress("survUser").bestSurvivalSeconds());
    }

    /**
     * Tests that the legacy save overload preserves mission progress and merges best survival.
     */
    @Test
    void saveLegacyOverloadPreservesMissionProgressAndMergesBestSurvival() {
        PlayerSession session = new PlayerSession();
        session.setLoggedInUser("legacySaveUser");
        session.recordMissionSuccess(4, 10);
        session.setBestSurvivalSeconds(50);
        assertTrue(service.save(session));

        assertTrue(service.save("legacySaveUser", 30, 200, "MISSION", 200, 40));
        ProgressSaveService.ProgressSnapshot loaded = service.loadProgress("legacySaveUser");
        assertEquals(30, loaded.wpm());
        assertEquals(200, loaded.score());
        assertEquals(4, loaded.highestCompletedMission());
        assertEquals(50, loaded.bestSurvivalSeconds());
    }

    /**
     * Tests that saving progress rejects null or blank usernames.
     */
    @Test
    void saveProgressNullOrBlankUsernameReturnsFalse() {
        assertFalse(service.saveProgress(null));
        assertFalse(service.saveProgress(ProgressSaveService.ProgressSnapshot.defaults("")));
    }

    /**
     * Tests that saving a progress snapshot writes a loadable file.
     */
    @Test
    void saveProgressRoundTripWritesFile() {
        ProgressSaveService.ProgressSnapshot snap = new ProgressSaveService.ProgressSnapshot(
            "snapUser",
            25,
            400,
            "MISSION",
            400,
            33,
            2,
            3,
            "45 minutes",
            System.currentTimeMillis(),
            ProgressSaveService.CURRENT_SCHEMA_VERSION,
            10, 1, 5, 100, 40, 2, 80L,
            List.of(new ProgressSaveService.WpmHistoryPoint(1L, 25)),
            List.of("first_defense")
        );
        assertTrue(service.saveProgress(snap));
        ProgressSaveService.ProgressSnapshot loaded = service.loadProgress("snapUser");
        assertEquals(25, loaded.wpm());
        assertEquals(2, loaded.highestCompletedMission());
        assertEquals(33, loaded.bestSurvivalSeconds());
        assertTrue(loaded.achievementsUnlocked().contains("first_defense"));
    }
}
