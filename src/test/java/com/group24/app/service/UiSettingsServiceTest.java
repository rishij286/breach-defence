package com.group24.app.service;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class UiSettingsServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void saveAndLoad_roundTrip() {
        UiSettingsService svc = new UiSettingsService(tempDir);
        UiSettingsService.UiSettings in = new UiSettingsService.UiSettings(
            "Hard",
            7.5,
            false,
            true,
            "Windowed",
            "1600 x 900",
            42,
            55,
            66,
            true,
            "60 minutes",
            true,
            false
        );
        assertTrue(svc.save("alice", in));
        UiSettingsService.UiSettings out = svc.load("alice");
        assertEquals("Hard", out.difficulty());
        assertEquals(7.5, out.wordSpeed(), 1e-9);
        assertEquals(false, out.powerUpsEnabled());
        assertEquals(true, out.showAttackProgress());
        assertEquals("Windowed", out.screenMode());
        assertEquals("1600 x 900", out.resolution());
        assertEquals(42, out.volume());
        assertEquals(55, out.musicVolume());
        assertEquals(66, out.sfxVolume());
        assertEquals(true, out.muteAll());
        assertEquals("60 minutes", out.sessionTimeLimit());
        assertEquals(true, out.requireBreaks());
        assertEquals(false, out.progressReports());
    }

    @Test
    void delete_removesFile() {
        UiSettingsService svc = new UiSettingsService(tempDir);
        svc.save("bob", UiSettingsService.UiSettings.defaults());
        assertTrue(svc.delete("bob"));
        assertEquals(UiSettingsService.UiSettings.defaults(), svc.load("bob"));
    }
}
