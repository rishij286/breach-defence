package com.group24.app.game;

/**
 * Result of a mission run in Story Ops mode.
 */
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
