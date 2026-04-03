/**
 * Lane difficulty tiers for mission definitions.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.game;

public enum MissionDifficulty {
    EASY(AttackSeverity.LOW, 0.85, 1, 5),
    MEDIUM(AttackSeverity.MEDIUM, 1.00, 3, 7),
    HARD(AttackSeverity.HIGH, 1.05, 5, 10),
    CRITICAL(AttackSeverity.CRITICAL, 1.15, 7, 12);

    private final AttackSeverity severity;
    private final double speedMultiplierVsLow;
    private final int minWordLength;
    private final int maxWordLength;

    MissionDifficulty(AttackSeverity severity, double speedMultiplierVsLow, int minWordLength, int maxWordLength) {
        this.severity = severity;
        this.speedMultiplierVsLow = speedMultiplierVsLow;
        this.minWordLength = minWordLength;
        this.maxWordLength = maxWordLength;
    }

    /**
     * Returns the attack severity level for this difficulty tier.
     *
     * @return the corresponding AttackSeverity
     */
    public AttackSeverity getSeverity() {
        return severity;
    }

    /**
     * Returns the attack speed multiplier relative to EASY lane.
     *
     * @return speed scaling factor
     */
    public double getSpeedMultiplierVsLow() {
        return speedMultiplierVsLow;
    }

    /**
     * Returns the minimum word length for this difficulty tier.
     *
     * @return minimum character count for words
     */
    public int getMinWordLength() {
        return minWordLength;
    }

    /**
     * Returns the maximum word length for this difficulty tier.
     *
     * @return maximum character count for words
     */
    public int getMaxWordLength() {
        return maxWordLength;
    }
}
