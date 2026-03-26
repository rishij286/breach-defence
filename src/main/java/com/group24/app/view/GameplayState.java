package com.group24.app.view;

import java.util.List;

/**
 * Immutable demo state for the gameplay screen.
 *
 * @param systemIntegrity overall health value from 0.0 to 1.0
 * @param score current score
 * @param highScore best score
 * @param level current level or round label
 * @param currentWave current wave number
 * @param totalWaves total wave count for the encounter
 * @param waveProgress progress through the current wave from 0.0 to 1.0
 * @param threatsRemaining currently visible threats remaining in this wave
 * @param threatLevel textual severity for the current wave
 * @param wordsPerMinute current typing speed
 * @param powerUps visible power-up slot labels
 * @param lanes visible attack lanes
 * @param survivalSeconds elapsed survival time in Endless Mode; {@code null} in demo levels
 * @param endlessDifficultyTier zero-based difficulty step (increases every 60s in Endless); {@code null} if not endless
 * @param endlessWordTimeRemainingSeconds seconds until the current word times out (breach); {@code null} if not endless
 */
public record GameplayState(
    double systemIntegrity,
    int score,
    int highScore,
    String level,
    int currentWave,
    int totalWaves,
    double waveProgress,
    int threatsRemaining,
    String threatLevel,
    int wordsPerMinute,
    List<String> powerUps,
    List<AttackLaneState> lanes,
    Integer survivalSeconds,
    Integer endlessDifficultyTier,
    Double endlessWordTimeRemainingSeconds
) {

    /**
     * Lane UI state used by the gameplay demo.
     *
     * @param laneNumber 1-based lane index
     * @param attackProgress attack advancement from 0.0 to 1.0
     * @param active whether this is the active input lane
     * @param words current word targets in the lane
     * @param typedPrefixLength for strict typing UIs (e.g. Endless): number of correct leading characters typed on the first word; {@code null} when unused
     * @param wrongKeyFlash brief visual hint that the last key was incorrect (Endless)
     */
    public record AttackLaneState(
        int laneNumber,
        double attackProgress,
        boolean active,
        List<String> words,
        Integer typedPrefixLength,
        boolean wrongKeyFlash
    ) {
    }
}
