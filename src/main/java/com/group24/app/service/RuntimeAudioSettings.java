package com.group24.app.service;

/**
 * Holds runtime audio controls and computes effective playback volumes.
 */
public final class RuntimeAudioSettings {

    private static final double MENU_MUSIC_BASE = 0.6;

    private int masterPercent = 100;
    private int musicPercent = 100;
    private int sfxPercent = 100;
    private boolean muteAll;

    public synchronized void apply(int masterPercent, int musicPercent, int sfxPercent, boolean muteAll) {
        this.masterPercent = clampPercent(masterPercent);
        this.musicPercent = clampPercent(musicPercent);
        this.sfxPercent = clampPercent(sfxPercent);
        this.muteAll = muteAll;
    }

    public synchronized int masterPercent() {
        return masterPercent;
    }

    public synchronized int musicPercent() {
        return musicPercent;
    }

    public synchronized int sfxPercent() {
        return sfxPercent;
    }

    public synchronized boolean muteAll() {
        return muteAll;
    }

    public synchronized double effectiveMenuMusicVolume() {
        if (muteAll) {
            return 0.0;
        }
        double master01 = masterPercent / 100.0;
        double music01 = musicPercent / 100.0;
        return clamp01(MENU_MUSIC_BASE * master01 * music01);
    }

    public synchronized double effectiveSfxVolume() {
        if (muteAll) {
            return 0.0;
        }
        double master01 = masterPercent / 100.0;
        double sfx01 = sfxPercent / 100.0;
        return clamp01(master01 * sfx01);
    }

    private static int clampPercent(int percent) {
        return Math.max(0, Math.min(100, percent));
    }

    private static double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
