package com.group24.app.service;

import com.group24.app.view.GameplayState;

/**
 * Holds the logged-in account id and the latest gameplay stats to persist on logout.
 */
public final class PlayerSession {

    private volatile String loggedInUser;
    private volatile int lastWpm;
    private volatile int lastScore;
    private volatile String lastLevel = "ROUND 1";
    private volatile int lastHighScore;

    public void setLoggedInUser(String usernameOrEmail) {
        this.loggedInUser = usernameOrEmail == null ? null : usernameOrEmail.trim();
        lastWpm = 0;
        lastScore = 0;
        lastLevel = "ROUND 1";
        lastHighScore = 0;
    }

    public void clearLoggedInUser() {
        this.loggedInUser = null;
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
}
