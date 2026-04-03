/**
 * Immutable snapshot of current gameplay state for HUD and view rendering.
 *
 * <p>
 * Contains all information needed to display the game interface including hosile
 * positions, scores, lane states, and power-up effects. Designed for efficient
 * transfer from game engine to UI layer.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.model;

import java.util.List;
/**
 * Immutable snapshot of gameplay for HUD and lane rendering.
 *
 * @param systemIntegrity current integrity value from 0.0 to 1.0
 * @param score current score
 * @param highScore highest score achieved
 * @param level display name for current level
 * @param currentWave current wave number
 * @param totalWaves total waves in mission
 * @param waveProgress completion progress 0.0 to 1.0
 * @param threatsRemaining hostile count on screen
 * @param threatLevel threat classification string
 * @param wordsPerMinute calculated WPM
 * @param powerUps available power-up names
 * @param activePowerEffects currently active power-up effects
 * @param lastPowerUpEvent most recent power-up HUD event
 * @param lanes per-lane gameplay state data
 * @param survivalSeconds elapsed survival time (null in demo/rounds)
 * @param endlessDifficultyTier zero-based difficulty (null if not endless)
 * @param endlessWordTimeRemainingSeconds time until word breaches (null if not endless)
 * @param missionElapsedSeconds elapsed mission time (null if not mission)
 * @param missionDurationSeconds mission total duration (null if not mission)
 * @param missionProgress mission completion 0.0-1.0 (null if not mission)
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
     *
     * @param type the power-up type active
     * @param secondsRemaining seconds until effect ends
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
     *
     * @param type the power-up type triggered
     * @param message display message for the event
     * @param secondsRemaining seconds to display message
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
     * Per-word visual state inside a lane.
     *
     * @param text the word to display
     * @param position01 horizontal position from 0.0 (left) to 1.0 (right)
     * @param highlightPrefixLength number of correctly typed characters to highlight
     * @param wrongKeyFlash true for red flash on mistyped input
     * @param strictPerLetterHighlight true for per-character "next key" styling
     * @param incorrectLettersChain chain of incorrect characters typed
     * @param powerUpType power-up on this word, or null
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
        /**
         * Creates a basic word target state.
         *
         * @param text word to display
         * @param position01 position 0.0 to 1.0
         * @param highlightPrefixLength characters to highlight
         */
        public WordTargetState(String text, double position01, int highlightPrefixLength) {
            this(text, position01, highlightPrefixLength, false, false, "", null);
        }

        /**
         * Creates a word target state without power-up.
         *
         * @param text word to display
         * @param position01 position 0.0 to 1.0
         * @param highlightPrefixLength characters to highlight
         * @param wrongKeyFlash flash on wrong input
         * @param strictPerLetterHighlight strict per-character highlighting
         * @param incorrectLettersChain incorrect characters typed
         */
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
     * Lane UI state used by gameplay view rendering.
     *
     * @param laneNumber 1-based lane index for display
     * @param attackProgress attack advancement from 0.0 to 1.0 (leading hostile)
     * @param active true if this is the current input lane
     * @param words word targets with positions along the lane
     * @param attackFamilyLabel mission-mode attack display name (null for generic header)
     * @param hidePerLaneAttackBar true to omit thin progress bar (mission/endless mode)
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
