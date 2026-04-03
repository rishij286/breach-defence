/**
 * Stores the current logged-in player session state.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Yuvraj Sharma
 */
package com.group24.app.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

import com.group24.app.game.Achievement;
import com.group24.app.game.MissionResult;
import com.group24.app.model.GameplayState;

/**
 * Holds the current player session state for persistence.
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

    /**
     * Sets the current logged-in user and clears any previous session stats.
     *
     * @param usernameOrEmail account name or email for the active user
     */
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

    /**
     * Clears the current user and resets the persistence keys.
     */
    public void clearLoggedInUser() {
        this.loggedInUser = null;
        this.loggedInEmail = null;
        this.progressStorageStem = null;
        sessionTimeLimit = ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT;
        wpmHistory.clear();
        unlockedAchievementIds.clear();
    }

    /**
     * Stores the file stem used for progress persistence.
     *
     * @param stem file stem without an extension
     */
    public void setProgressStorageStem(String stem) {
        this.progressStorageStem = stem == null || stem.isBlank() ? null : stem.trim();
    }

    /**
     * Returns the current progress file stem.
     *
     * @return the current progress file stem, or null when none is set
     */
    public String getProgressStorageStem() {
        return progressStorageStem;
    }

    /**
     * Sets the account email from CSV (called after login once username is canonical).
     */
    public void setLoggedInEmail(String email) {
        this.loggedInEmail = email == null || email.isBlank() ? null : email.trim();
    }

    /**
     * Returns the current logged-in email.
     *
     * @return the logged-in email, or an empty string when none is set
     */
    public String getLoggedInEmail() {
        return loggedInEmail == null ? "" : loggedInEmail;
    }

    /**
     * Returns the current session time limit label.
     *
     * @return the stored session time limit or the default label
     */
    public String getSessionTimeLimit() {
        return sessionTimeLimit == null || sessionTimeLimit.isBlank()
            ? ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT
            : sessionTimeLimit;
    }

    /**
     * Updates the session time limit label.
     *
     * @param sessionTimeLimit new session time limit label
     */
    public void setSessionTimeLimit(String sessionTimeLimit) {
        this.sessionTimeLimit = sessionTimeLimit == null || sessionTimeLimit.isBlank()
            ? ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT
            : sessionTimeLimit.trim();
    }

    /**
     * Returns the current logged-in user.
     *
     * @return the current logged-in user name or email
     */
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

    /**
     * Captures the latest gameplay snapshot for the session.
     *
     * @param state gameplay state to copy
     */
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

    /**
     * Sets the best endless survival time.
     *
     * @param seconds best survival time in seconds
     */
    public void setBestSurvivalSeconds(int seconds) {
        this.bestSurvivalSeconds = Math.max(0, seconds);
    }

    /**
     * Returns the best endless survival time.
     *
     * @return the best survival time in seconds
     */
    public int getBestSurvivalSeconds() {
        return bestSurvivalSeconds;
    }

    /**
     * Returns the last recorded WPM.
     *
     * @return the last recorded words per minute value
     */
    public int getLastWpm() {
        return lastWpm;
    }

    /**
     * Returns the last recorded score.
     *
     * @return the last recorded score
     */
    public int getLastScore() {
        return lastScore;
    }

    /**
     * Returns the last recorded level label.
     *
     * @return the last recorded level label
     */
    public String getLastLevel() {
        return lastLevel;
    }

    /**
     * Returns the last recorded high score.
     *
     * @return the last recorded high score
     */
    public int getLastHighScore() {
        return lastHighScore;
    }

    /**
     * Returns the highest completed mission number.
     *
     * @return the highest completed mission number
     */
    public int getHighestCompletedMission() {
        return highestCompletedMission;
    }

    /**
     * Returns the current mission number, clamped to at least 1.
     *
     * @return the current mission number
     */
    public int getCurrentMissionNumber() {
        return Math.max(1, currentMissionNumber);
    }

    /**
     * Updates the current mission number.
     *
     * @param missionNumber mission number to store
     */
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

    /**
     * Returns the next mission number that should be unlocked.
     *
     * @param totalMissions total number of missions in the campaign
     * @return the next unlocked mission number
     */
    public int getNextUnlockedMission(int totalMissions) {
        return Math.min(Math.max(1, totalMissions), highestCompletedMission + 1);
    }

    /**
     * Applies loaded progress values to the current session.
     *
     * @param snapshot loaded progress snapshot
     */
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

    /**
     * Unlocks any achievements whose rules match the current session stats.
     */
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

    /**
     * Returns the unlocked achievement ids in sorted order.
     *
     * @return an immutable list of unlocked achievement ids
     */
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

    /**
     * Adds one completed typing session to the lifetime totals.
     *
     * @param wordsPerMinute words per minute for the session
     * @param totalCharactersTyped total characters typed
     * @param totalMistakes total mistakes made
     * @param wordsNeutralized total words neutralized
     * @param durationSeconds session duration in seconds
     */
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

    /**
     * Trims the WPM history to the configured maximum size.
     */
    private void trimWpmHistory() {
        while (wpmHistory.size() > ProgressSaveService.WPM_HISTORY_MAX_POINTS) {
            wpmHistory.remove(0);
        }
    }

    /**
     * Returns an immutable copy of the WPM history.
     *
     * @return the WPM history points
     */
    public List<ProgressSaveService.WpmHistoryPoint> getWpmHistory() {
        return Collections.unmodifiableList(new ArrayList<>(wpmHistory));
    }

    /**
     * Returns the session accuracy as a percentage.
     *
     * @return accuracy percentage
     */
    public double getAccuracy() {
        return lifetimeTotalCharacters > 0
            ? (1.0 - (double) lifetimeTotalMistakes / lifetimeTotalCharacters) * 100.0
            : 0.0;
    }

    /**
     * Returns the average WPM across all recorded missions.
     *
     * @return the average WPM
     */
    public int getAverageWpm() {
        return lifetimeMissionsPlayed > 0
            ? (int) (lifetimeWpmSum / lifetimeMissionsPlayed)
            : 0;
    }

    /**
     * Returns the total play time in hours.
     *
     * @return total play time in hours
     */
    public double getTotalPlayTimeHours() {
        return lifetimeTotalPlayTimeSeconds / 3600.0;
    }

    /**
     * Returns the total typed characters across the session lifetime.
     *
     * @return total typed characters
     */
    public int getLifetimeTotalCharacters() {
        return lifetimeTotalCharacters;
    }

    /**
     * Returns the total mistakes across the session lifetime.
     *
     * @return total mistakes
     */
    public int getLifetimeTotalMistakes() {
        return lifetimeTotalMistakes;
    }

    /**
     * Returns the total words neutralized across the session lifetime.
     *
     * @return total words neutralized
     */
    public int getLifetimeTotalWordsNeutralized() {
        return lifetimeTotalWordsNeutralized;
    }

    /**
     * Returns the total play time in seconds across the session lifetime.
     *
     * @return total play time in seconds
     */
    public int getLifetimeTotalPlayTimeSeconds() {
        return lifetimeTotalPlayTimeSeconds;
    }

    /**
     * Returns the best session WPM recorded in lifetime stats.
     *
     * @return best session WPM
     */
    public int getLifetimeBestSessionWpm() {
        return lifetimeBestSessionWpm;
    }

    /**
     * Returns the number of missions recorded in lifetime stats.
     *
     * @return missions played
     */
    public int getLifetimeMissionsPlayed() {
        return lifetimeMissionsPlayed;
    }

    /**
     * Returns the sum of all recorded mission WPM values.
     *
     * @return total WPM sum
     */
    public long getLifetimeWpmSum() {
        return lifetimeWpmSum;
    }
}
