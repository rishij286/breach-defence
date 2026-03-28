package com.group24.app.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProgressSaveServiceTest {

    @TempDir
    Path tempDir;

    private ProgressSaveService service;

    @BeforeEach
    void setUp() {
        service = new ProgressSaveService(tempDir.resolve("player_progress"));
    }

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

    @Test
    void deleteProgressReturnsFalseWhenSaveDoesNotExist() {
        assertFalse(service.deleteProgress("missingUser"));
    }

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

    @Test
    void saveAndLoadRoundTripKeepsSessionTimeLimit() {
        PlayerSession session = new PlayerSession();
        session.setLoggedInUser("timeUser");
        session.setSessionTimeLimit("60 minutes");
        assertTrue(service.save(session));

        ProgressSaveService.ProgressSnapshot loaded = service.loadProgress("timeUser");
        assertEquals("60 minutes", loaded.sessionTimeLimit());
    }
}
