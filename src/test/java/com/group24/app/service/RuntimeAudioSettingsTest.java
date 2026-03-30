package com.group24.app.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RuntimeAudioSettingsTest {

    @Test
    void effectiveVolumesRespectMasterChannelsAndMute() {
        RuntimeAudioSettings settings = new RuntimeAudioSettings();
        settings.apply(100, 100, 100, false);

        assertEquals(0.6, settings.effectiveMenuMusicVolume(), 1e-9);
        assertEquals(1.0, settings.effectiveSfxVolume(), 1e-9);

        settings.apply(50, 80, 40, false);
        assertEquals(0.24, settings.effectiveMenuMusicVolume(), 1e-9);
        assertEquals(0.20, settings.effectiveSfxVolume(), 1e-9);

        settings.apply(50, 80, 40, true);
        assertEquals(0.0, settings.effectiveMenuMusicVolume(), 1e-9);
        assertEquals(0.0, settings.effectiveSfxVolume(), 1e-9);
    }

    @Test
    void applyClampsPercentRanges() {
        RuntimeAudioSettings settings = new RuntimeAudioSettings();
        settings.apply(-10, 400, 120, false);

        assertEquals(0, settings.masterPercent());
        assertEquals(100, settings.musicPercent());
        assertEquals(100, settings.sfxPercent());
        assertEquals(0.0, settings.effectiveMenuMusicVolume(), 1e-9);
        assertEquals(0.0, settings.effectiveSfxVolume(), 1e-9);
    }
}
