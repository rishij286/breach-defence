package com.group24.app.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

import com.group24.app.game.Achievement;
import com.group24.app.game.MissionResult;
import com.group24.app.model.GameplayState;

/**
 * Holds the logged-in account id and the latest gameplay stats to persist on logout.
 */
public final class PlayerSession {

    private volatile String loggedInUser;
    /** Email from {@code users.csv} for the logged-in row; cleared on logout. */
    private volatile String loggedInEmail;
    /**
     * Basename (no {@code .json}) of the progress file on disk. When set (after login), saves use this path
     * even if the account username changes (e.g. in-place rename in {@code player_progress}).
     */
    private volatile String progressStorageStem;
    private volatile int lastWpm;
    private volatile int lastScore;
    private volatile String lastLevel = "ROUND 1";
    private volatile int lastHighScore;
    private volatile int bestSurvivalSeconds;
    private volatile int highestCompletedMission;
    private volatile int currentMissionNumber = 1;
    private volatile String sessionTimeLimit = ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT;

    // Lifetime typing statistics (accumulated across missions, persisted to disk)
    private volatile int lifetimeTotalCharacters;
    private volatile int lifetimeTotalMistakes;
    private volatile int lifetimeTotalWordsNeutralized;
    private volatile int lifetimeTotalPlayTimeSeconds;
    private volatile int lifetimeBestSessionWpm;
    private volatile int lifetimeMissionsPlayed;
    private volatile long lifetimeWpmSum;

    private final ArrayList<ProgressSaveService.WpmHistoryPoint> wpmHistory = new ArrayList<>();
    /** Persisted achievement ids (subset of {@link Achievement}); sorted for stable saves. */
    private final TreeSet<String> unlockedAchievementIds = new TreeSet<>();

    public void setLoggedInUser(String usernameOrEmail) {
        this.loggedInUser = usernameOrEmail == null ? null : usernameOrEmail.trim();
        this.loggedInEmail = null;
        lastWpm = 0;
        lastScore = 0;
        lastLevel = "ROUND 1";
        lastHighScore = 0;
        bestSurvivalSeconds = 0;
        highestCompletedMission = 0;
        currentMissionNumber = 1;
        sessionTimeLimit = ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT;
        lifetimeTotalCharacters = 0;
        lifetimeTotalMistakes = 0;
        lifetimeTotalWordsNeutralized = 0;
        lifetimeTotalPlayTimeSeconds = 0;
        lifetimeBestSessionWpm = 0;
        lifetimeMissionsPlayed = 0;
        lifetimeWpmSum = 0;
        wpmHistory.clear();
        unlockedAchievementIds.clear();
        this.progressStorageStem = null;
    }

    public void clearLoggedInUser() {
        this.loggedInUser = null;
        this.loggedInEmail = null;
        this.progressStorageStem = null;
        sessionTimeLimit = ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT;
        wpmHistory.clear();
        unlockedAchievementIds.clear();
    }

    public void setProgressStorageStem(String stem) {
        this.progressStorageStem = stem == null || stem.isBlank() ? null : stem.trim();
    }

    public String getProgressStorageStem() {
        return progressStorageStem;
    }

    /**
     * Sets the account email from CSV (called after login once username is canonical).
     */
    public void setLoggedInEmail(String email) {
        this.loggedInEmail = email == null || email.isBlank() ? null : email.trim();
    }

    public String getLoggedInEmail() {
        return loggedInEmail == null ? "" : loggedInEmail;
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

    /**
     * Updates the logged-in username without clearing gameplay state (used after CSV rename).
     */
    public void replaceLoggedInUsername(String newUsername) {
        if (newUsername == null || newUsername.isBlank()) {
            return;
        }
        this.loggedInUser = newUsername.trim();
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
        currentMissionNumber = Math.max(1, highestCompletedMission + 1);
        sessionTimeLimit = snapshot.sessionTimeLimit() == null || snapshot.sessionTimeLimit().isBlank()
            ? ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT
            : snapshot.sessionTimeLimit().trim();
        lifetimeTotalCharacters = Math.max(0, snapshot.lifetimeTotalCharacters());
        lifetimeTotalMistakes = Math.max(0, snapshot.lifetimeTotalMistakes());
        lifetimeTotalWordsNeutralized = Math.max(0, snapshot.lifetimeTotalWordsNeutralized());
        lifetimeTotalPlayTimeSeconds = Math.max(0, snapshot.lifetimeTotalPlayTimeSeconds());
        lifetimeBestSessionWpm = Math.max(0, snapshot.lifetimeBestSessionWpm());
        lifetimeMissionsPlayed = Math.max(0, snapshot.lifetimeMissionsPlayed());
        lifetimeWpmSum = Math.max(0, snapshot.lifetimeWpmSum());
        wpmHistory.clear();
        if (snapshot.wpmHistory() != null) {
            wpmHistory.addAll(snapshot.wpmHistory());
        }
        trimWpmHistory();

        unlockedAchievementIds.clear();
        if (snapshot.achievementsUnlocked() != null) {
            for (String id : snapshot.achievementsUnlocked()) {
                unlockAchievement(id);
            }
        }
        refreshAchievementsFromStats();
    }

    /** Unlocks any achievements whose rules match current session stats. */
    public void refreshAchievementsFromStats() {
        for (Achievement a : Achievement.values()) {
            if (a.isUnlocked(this)) {
                unlockAchievement(a.id());
            }
        }
    }

    /**
     * Records a persisted achievement id if it is one of the known {@link Achievement} ids.
     */
    public void unlockAchievement(String achievementId) {
        if (Achievement.isValidId(achievementId)) {
            unlockedAchievementIds.add(achievementId);
        }
    }

    public List<String> getUnlockedAchievementIds() {
        return List.copyOf(unlockedAchievementIds);
    }

    /**
     * Accumulates per-mission typing statistics into lifetime totals (Player Dashboard, achievements).
     */
    public void accumulateMissionStats(MissionResult result) {
        if (result == null) {
            return;
        }
        accumulateTypingSession(
            result.wordsPerMinute(),
            result.totalCharactersTyped(),
            result.totalMistakes(),
            result.totalWordsNeutralized(),
            result.missionDurationSeconds());
    }

    /**
     * Accumulates one Endless run into the same lifetime stats as story missions (dashboard + achievements).
     */
    public void accumulateEndlessRunStats(
        int wordsPerMinute,
        int totalCharactersTyped,
        int totalMistakes,
        int wordsNeutralized,
        double durationSeconds) {
        accumulateTypingSession(
            wordsPerMinute,
            totalCharactersTyped,
            totalMistakes,
            wordsNeutralized,
            durationSeconds);
    }

    private void accumulateTypingSession(
        int wordsPerMinute,
        int totalCharactersTyped,
        int totalMistakes,
        int wordsNeutralized,
        double durationSeconds) {
        int wpm = Math.max(0, wordsPerMinute);
        lifetimeTotalCharacters += Math.max(0, totalCharactersTyped);
        lifetimeTotalMistakes += Math.max(0, totalMistakes);
        lifetimeTotalWordsNeutralized += Math.max(0, wordsNeutralized);
        lifetimeTotalPlayTimeSeconds += Math.max(0, (int) durationSeconds);
        lifetimeBestSessionWpm = Math.max(lifetimeBestSessionWpm, wpm);
        lifetimeMissionsPlayed++;
        lifetimeWpmSum += wpm;
        wpmHistory.add(new ProgressSaveService.WpmHistoryPoint(System.currentTimeMillis(), wpm));
        trimWpmHistory();
    }

    private void trimWpmHistory() {
        while (wpmHistory.size() > ProgressSaveService.WPM_HISTORY_MAX_POINTS) {
            wpmHistory.remove(0);
        }
    }

    public List<ProgressSaveService.WpmHistoryPoint> getWpmHistory() {
        return Collections.unmodifiableList(new ArrayList<>(wpmHistory));
    }

    public double getAccuracy() {
        return lifetimeTotalCharacters > 0
            ? (1.0 - (double) lifetimeTotalMistakes / lifetimeTotalCharacters) * 100.0
            : 0.0;
    }

    public int getAverageWpm() {
        return lifetimeMissionsPlayed > 0
            ? (int) (lifetimeWpmSum / lifetimeMissionsPlayed)
            : 0;
    }

    public double getTotalPlayTimeHours() {
        return lifetimeTotalPlayTimeSeconds / 3600.0;
    }

    public int getLifetimeTotalCharacters() {
        return lifetimeTotalCharacters;
    }

    public int getLifetimeTotalMistakes() {
        return lifetimeTotalMistakes;
    }

    public int getLifetimeTotalWordsNeutralized() {
        return lifetimeTotalWordsNeutralized;
    }

    public int getLifetimeTotalPlayTimeSeconds() {
        return lifetimeTotalPlayTimeSeconds;
    }

    public int getLifetimeBestSessionWpm() {
        return lifetimeBestSessionWpm;
    }

    public int getLifetimeMissionsPlayed() {
        return lifetimeMissionsPlayed;
    }

    public long getLifetimeWpmSum() {
        return lifetimeWpmSum;
    }
}
