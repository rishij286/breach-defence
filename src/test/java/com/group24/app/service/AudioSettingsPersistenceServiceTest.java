/**
 * Contains unit tests for the AudioSettingsPersistenceService class.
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

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AudioSettingsPersistenceServiceTest {

    @TempDir
    Path tempDir;

    private AudioSettingsPersistenceService service;
    private Path settingsFile;

    @BeforeEach
    void setUp() {
        settingsFile = tempDir.resolve("player_progress").resolve("audio_settings.json");
        service = new AudioSettingsPersistenceService(settingsFile);
    }

    /**
     * Tests that loading missing audio settings creates a default file and returns defaults.
     */
    @Test
    void loadOrDefaultCreatesDefaultFileWhenMissing() {
        AudioSettingsPersistenceService.AudioSettingsSnapshot snapshot = service.loadOrDefault();

        assertEquals(100, snapshot.masterPercent());
        assertEquals(100, snapshot.musicPercent());
        assertEquals(100, snapshot.sfxPercent());
        assertFalse(snapshot.muteAll());
        assertTrue(Files.exists(settingsFile));
    }

    /**
     * Tests that saving and loading audio settings round trips out-of-range values safely.
     */
    @Test
    void saveAndLoadRoundTripNormalizesOutOfRangeValues() {
        AudioSettingsPersistenceService.AudioSettingsSnapshot input =
            new AudioSettingsPersistenceService.AudioSettingsSnapshot(-5, 65, 150, true, 1L, 7);

        assertTrue(service.save(input));
        AudioSettingsPersistenceService.AudioSettingsSnapshot loaded = service.loadOrDefault();

        assertEquals(0, loaded.masterPercent());
        assertEquals(65, loaded.musicPercent());
        assertEquals(100, loaded.sfxPercent());
        assertTrue(loaded.muteAll());
    }

    /**
     * Tests that invalid JSON falls back to defaults and rewrites the settings file.
     */
    @Test
    void invalidJsonFallsBackToDefaultsAndRewritesFile() throws Exception {
        Files.createDirectories(settingsFile.getParent());
        Files.writeString(settingsFile, "not-json", StandardCharsets.UTF_8);

        AudioSettingsPersistenceService.AudioSettingsSnapshot loaded = service.loadOrDefault();

        assertEquals(100, loaded.masterPercent());
        assertEquals(100, loaded.musicPercent());
        assertEquals(100, loaded.sfxPercent());
        assertFalse(loaded.muteAll());

        String rewritten = Files.readString(settingsFile, StandardCharsets.UTF_8);
        assertTrue(rewritten.contains("\"masterPercent\""));
        assertTrue(rewritten.contains("\"sfxPercent\""));
    }
}
