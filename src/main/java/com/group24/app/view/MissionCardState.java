/**
 * Mission card states used by the home screen tracker.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.view;

public enum MissionCardState {
    /**
     * Mission is locked and cannot be played yet; requires prior completion.
     */
    LOCKED("LOCKED", "#4A7A8A"),

    /**
     * Mission is unlocked and ready to play; current next mission.
     */
    UNLOCKED("UNLOCKED", "#00FFD1"),

    /**
     * Mission has been completed; available for replay.
     */
    COMPLETED("COMPLETE", "#00D994"),

    /**
     * Mission is the currently featured mission (in the featured panel).
     * Note: Featured mission status is separate from card display state.
     */
    FEATURED("FEATURED", "#00FFD1");

    private final String displayName;
    private final String color;

    /**
     * Creates a mission card state with display metadata.
     *
     * @param displayName the label shown on the card
     * @param color the colour associated with the state
     */
    MissionCardState(String displayName, String color) {
        this.displayName = displayName;
        this.color = color;
    }

    /**
     * Returns the display name for the state.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the colour associated with the state.
     *
     * @return the colour hex string
     */
    public String getColor() {
        return color;
    }
}
