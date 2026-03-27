package com.group24.app.view;

/**
 * Represents the state of a mission card in the home screen tracker.
 */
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

    MissionCardState(String displayName, String color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getColor() {
        return color;
    }
}
