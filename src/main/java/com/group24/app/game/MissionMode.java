/**
 * Playable mission types selectable from the home screen.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.game;
public enum MissionMode {

    STORY_OPS(
        "MISSION",
        "DARK VECTOR",
        "Infiltrate the enemy subnet and neutralize all intrusion attempts before the firewall collapses."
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

    /**
     * Returns the display name for this mission mode (shown on the Home screen).
     *
     * @return display string (e.g., "MISSION", "ENDLESS SURVIVAL")
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the operation name for this mission mode (shown as subtitle).
     *
     * @return operation name string
     */
    public String getOperationName() {
        return operationName;
    }

    /**
     * Returns the briefing text for this mission mode.
     *
     * @return briefing description
     */
    public String getBriefing() {
        return briefing;
    }
}
