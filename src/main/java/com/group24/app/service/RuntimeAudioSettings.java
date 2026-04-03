/**
 * Stores the current audio settings used at runtime.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Vinesh Ranganathan
 */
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

    /**
     * Updates the current runtime audio settings.
     *
     * @param masterPercent master volume percentage
     * @param musicPercent music volume percentage
     * @param sfxPercent sound effect volume percentage
     * @param muteAll true when all audio should be muted
     */
    public synchronized void apply(int masterPercent, int musicPercent, int sfxPercent, boolean muteAll) {
        this.masterPercent = clampPercent(masterPercent);
        this.musicPercent = clampPercent(musicPercent);
        this.sfxPercent = clampPercent(sfxPercent);
        this.muteAll = muteAll;
    }

    /**
     * Returns the master volume percentage.
     *
     * @return the master volume percentage
     */
    public synchronized int masterPercent() {
        return masterPercent;
    }

    /**
     * Returns the music volume percentage.
     *
     * @return the music volume percentage
     */
    public synchronized int musicPercent() {
        return musicPercent;
    }

    /**
     * Returns the sound effect volume percentage.
     *
     * @return the sound effect volume percentage
     */
    public synchronized int sfxPercent() {
        return sfxPercent;
    }

    /**
     * Returns whether all audio is muted.
     *
     * @return true when audio is muted
     */
    public synchronized boolean muteAll() {
        return muteAll;
    }

    /**
     * Computes the effective menu music volume.
     *
     * @return the effective music volume between 0.0 and 1.0
     */
    public synchronized double effectiveMenuMusicVolume() {
        if (muteAll) {
            return 0.0;
        }
        double master01 = masterPercent / 100.0;
        double music01 = musicPercent / 100.0;
        return clamp01(MENU_MUSIC_BASE * master01 * music01);
    }

    /**
     * Computes the effective sound effect volume.
     *
     * @return the effective SFX volume between 0.0 and 1.0
     */
    public synchronized double effectiveSfxVolume() {
        if (muteAll) {
            return 0.0;
        }
        double master01 = masterPercent / 100.0;
        double sfx01 = sfxPercent / 100.0;
        return clamp01(master01 * sfx01);
    }

    /**
     * Clamps a percentage to the valid range.
     *
     * @param percent value to clamp
     * @return a value between 0 and 100
     */
    private static int clampPercent(int percent) {
        return Math.max(0, Math.min(100, percent));
    }

    /**
     * Clamps a floating point volume to the valid range.
     *
     * @param value value to clamp
     * @return a value between 0.0 and 1.0
     */
    private static double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
