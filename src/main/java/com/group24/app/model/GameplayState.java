package com.group24.app.model;

import java.util.List;

/**
 * Immutable snapshot of gameplay for HUD and lane rendering.
 *
 * @param survivalSeconds elapsed survival time in Endless Mode; {@code null} in demo / breach rounds
 * @param endlessDifficultyTier zero-based difficulty step in Endless; {@code null} if not endless
 * @param endlessWordTimeRemainingSeconds seconds until current word breaches in Endless; {@code null} if not endless
 * @param missionElapsedSeconds elapsed time in seconds for mission mode; {@code null} if not a mission
 * @param missionDurationSeconds total duration in seconds for mission mode; {@code null} if not a mission
 * @param missionProgress progress 0.0-1.0 for mission completion; {@code null} if not a mission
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
    List<ActivePowerEffectState> activePowerEffects,
    PowerUpHudEvent lastPowerUpEvent,
    List<AttackLaneState> lanes,
    Integer survivalSeconds,
    Integer endlessDifficultyTier,
    Double endlessWordTimeRemainingSeconds,
    Integer missionElapsedSeconds,
    Integer missionDurationSeconds,
    Double missionProgress
) {

    /**
     * Active timed power-up effect state for HUD countdown display.
     */
    public record ActivePowerEffectState(
        PowerUpType type,
        double secondsRemaining
    ) {
        public ActivePowerEffectState {
            secondsRemaining = Math.max(0.0, secondsRemaining);
        }
    }

    /**
     * One-shot HUD event used by short activation flashes.
     */
    public record PowerUpHudEvent(
        PowerUpType type,
        String message,
        double secondsRemaining
    ) {
        public PowerUpHudEvent {
            message = message == null ? "" : message;
            secondsRemaining = Math.max(0.0, secondsRemaining);
        }
    }

    /**
     * Per-word visual state inside a lane (left → right motion uses {@code position01}).
     *
     * @param wrongKeyFlash red flash when the player mistyped (Endless)
     * @param strictPerLetterHighlight per-character “next key” styling (Endless); otherwise prefix split only
     */
    public record WordTargetState(
        String text,
        double position01,
        int highlightPrefixLength,
        boolean wrongKeyFlash,
        boolean strictPerLetterHighlight,
        String incorrectLettersChain,
        PowerUpType powerUpType
    ) {
        public WordTargetState(String text, double position01, int highlightPrefixLength) {
            this(text, position01, highlightPrefixLength, false, false, "", null);
        }

        public WordTargetState(
            String text,
            double position01,
            int highlightPrefixLength,
            boolean wrongKeyFlash,
            boolean strictPerLetterHighlight,
            String incorrectLettersChain
        ) {
            this(text, position01, highlightPrefixLength, wrongKeyFlash, strictPerLetterHighlight, incorrectLettersChain, null);
        }

        public WordTargetState {
            position01 = Math.max(0.0, Math.min(1.0, position01));
            highlightPrefixLength = Math.max(0, highlightPrefixLength);
            incorrectLettersChain = incorrectLettersChain == null ? "" : incorrectLettersChain;
        }
    }

    /**
     * Lane UI state used by the gameplay view.
     *
     * @param laneNumber 1-based lane index
     * @param attackProgress attack advancement from 0.0 to 1.0 (leading hostile)
     * @param active whether this is the active input lane
     * @param words word targets with positions along the lane
     * @param attackFamilyLabel catalog attack name for this lane (mission mode); {@code null} to use generic header
     * @param hidePerLaneAttackBar when true, lane UI omits the thin progress bar under the header (mission / endless)
     */
    public record AttackLaneState(
        int laneNumber,
        double attackProgress,
        boolean active,
        List<WordTargetState> words,
        String attackFamilyLabel,
        boolean hidePerLaneAttackBar
    ) {
        public AttackLaneState {
            if (attackFamilyLabel != null && attackFamilyLabel.isBlank()) {
                attackFamilyLabel = null;
            }
        }
    }
}
