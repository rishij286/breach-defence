package com.group24.app.game;

/**
 * Playable mission types selectable from the home screen.
 */
public enum MissionMode {

    STORY_OPS(
        "STORY OPERATIONS",
        "DARK VECTOR",
        "Infiltrate the enemy subnet and neutralize all intrusion attempts before the firewall collapses."
    ),
    WAVE_ASSAULT(
        "WAVE ASSAULT — 2 LANES",
        "TWIN CHANNEL",
        "Dual-lane intrusion traffic. Race against escalating pressure on both vectors."
    ),
    ENDLESS(
        "ENDLESS SURVIVAL",
        "INFINITE BREACH",
        "Survive as long as possible. Attack speed and word length increase every 60 seconds until health reaches zero."
    );

    private final String displayName;
    private final String operationName;
    private final String briefing;

    MissionMode(String displayName, String operationName, String briefing) {
        this.displayName = displayName;
        this.operationName = operationName;
        this.briefing = briefing;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Subtitle after \"OPERATION:\" on the mission card. */
    public String getOperationName() {
        return operationName;
    }

    public String getBriefing() {
        return briefing;
    }
}
