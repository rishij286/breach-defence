/**
 * Result of a mission run in Story Ops mode.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.game;
public record MissionResult(
    int missionNumber,
    boolean success,
    int score,
    int wordsPerMinute,
    double finalSystemIntegrity,
    int totalCharactersTyped,
    int totalMistakes,
    int totalWordsNeutralized,
    double missionDurationSeconds
) {
}
