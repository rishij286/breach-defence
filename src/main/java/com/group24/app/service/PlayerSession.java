package com.group24.app.service;

import com.group24.app.model.GameplayState;

/**
 * Holds the logged-in account id and the latest gameplay stats to persist on logout.
 */
public final class PlayerSession {

    private volatile String loggedInUser;
    private volatile int lastWpm;
    private volatile int lastScore;
    private volatile String lastLevel = "ROUND 1";
    private volatile int lastHighScore;
    private volatile int bestSurvivalSeconds;
    private volatile int highestCompletedMission;
    private volatile int currentMissionNumber = 1;
    private volatile String sessionTimeLimit = ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT;

    public void setLoggedInUser(String usernameOrEmail) {
        this.loggedInUser = usernameOrEmail == null ? null : usernameOrEmail.trim();
        lastWpm = 0;
        lastScore = 0;
        lastLevel = "ROUND 1";
        lastHighScore = 0;
        bestSurvivalSeconds = 0;
        highestCompletedMission = 0;
        currentMissionNumber = 1;
        sessionTimeLimit = ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT;
    }

    public void clearLoggedInUser() {
        this.loggedInUser = null;
        sessionTimeLimit = ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT;
    }

    public String getSessionTimeLimit() {
        return sessionTimeLimit == null || sessionTimeLimit.isBlank()
            ? ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT
            : sessionTimeLimit;
    }

    public void setSessionTimeLimit(String sessionTimeLimit) {
        this.sessionTimeLimit = sessionTimeLimit == null || sessionTimeLimit.isBlank()
            ? ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT
            : sessionTimeLimit.trim();
    }

    public String getLoggedInUser() {
        return loggedInUser;
    }

    public void recordGameplaySnapshot(GameplayState state) {
        if (state == null) {
            return;
        }
        lastWpm = state.wordsPerMinute();
        lastScore = state.score();
        lastLevel = state.level();
        lastHighScore = state.highScore();
    }

    /**
     * Updates stored best survival time (seconds) when a new endless run beats the previous best.
     */
    public void recordBestSurvivalSecondsIfBetter(int seconds) {
        if (seconds > bestSurvivalSeconds) {
            bestSurvivalSeconds = seconds;
        }
    }

    public void setBestSurvivalSeconds(int seconds) {
        this.bestSurvivalSeconds = Math.max(0, seconds);
    }

    public int getBestSurvivalSeconds() {
        return bestSurvivalSeconds;
    }

    public int getLastWpm() {
        return lastWpm;
    }

    public int getLastScore() {
        return lastScore;
    }

    public String getLastLevel() {
        return lastLevel;
    }

    public int getLastHighScore() {
        return lastHighScore;
    }

    public int getHighestCompletedMission() {
        return highestCompletedMission;
    }

    public int getCurrentMissionNumber() {
        return Math.max(1, currentMissionNumber);
    }

    public void setCurrentMissionNumber(int missionNumber) {
        this.currentMissionNumber = Math.max(1, missionNumber);
    }

    /**
     * Records successful completion and returns the next unlocked mission number.
     */
    public int recordMissionSuccess(int missionNumber, int totalMissions) {
        int boundedMission = Math.max(1, missionNumber);
        highestCompletedMission = Math.max(highestCompletedMission, boundedMission);
        int nextUnlocked = Math.min(totalMissions, highestCompletedMission + 1);
        currentMissionNumber = Math.max(1, nextUnlocked);
        return currentMissionNumber;
    }

    /**
     * On failure, keep retrying the same mission.
     */
    public void recordMissionFailure(int missionNumber) {
        currentMissionNumber = Math.max(1, missionNumber);
    }

    public int getNextUnlockedMission(int totalMissions) {
        return Math.min(Math.max(1, totalMissions), highestCompletedMission + 1);
    }

    public void applyLoadedProgress(ProgressSaveService.ProgressSnapshot snapshot) {
        if (snapshot == null) {
            return;
        }
        lastWpm = Math.max(0, snapshot.wpm());
        lastScore = Math.max(0, snapshot.score());
        lastLevel = snapshot.level() == null || snapshot.level().isBlank() ? "ROUND 1" : snapshot.level();
        lastHighScore = Math.max(0, snapshot.highScore());
        bestSurvivalSeconds = Math.max(0, snapshot.bestSurvivalSeconds());
        highestCompletedMission = Math.max(0, snapshot.highestCompletedMission());
        // Ensure currentMissionNumber is always the next unlocked mission (after highest completed).
        currentMissionNumber = Math.max(1, highestCompletedMission + 1);
        sessionTimeLimit = snapshot.sessionTimeLimit() == null || snapshot.sessionTimeLimit().isBlank()
            ? ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT
            : snapshot.sessionTimeLimit().trim();
    }
}
