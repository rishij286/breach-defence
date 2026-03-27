package com.group24.app.game;

/**
 * Lane difficulty tiers for mission definitions.
 */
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

    public AttackSeverity getSeverity() {
        return severity;
    }

    public double getSpeedMultiplierVsLow() {
        return speedMultiplierVsLow;
    }

    public int getMinWordLength() {
        return minWordLength;
    }

    public int getMaxWordLength() {
        return maxWordLength;
    }
}
