/**
 * Enumeration of available power-up types in Breach Defense.
 *
 * <p>
 * Each power-up provides a unique gameplay benefit when collected by typing
 * the corresponding word. Includes freeze, firewall burst, and integrity patch.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.model;

public enum PowerUpType {
    FREEZE("Freeze", "#7EC4F4"),
    FIREWALL_BURST("Firewall Burst", "#FF9D4D"),
    INTEGRITY_PATCH("Integrity Patch", "#57D47D");

    private final String displayName;
    private final String colorHex;

    /**
     * Creates a power-up type with display name and color.
     *
     * @param displayName human-readable name for the power-up
     * @param colorHex hexadecimal color code for UI display
     */
    PowerUpType(String displayName, String colorHex) {
        this.displayName = displayName;
        this.colorHex = colorHex;
    }

    /**
     * Gets the display name for this power-up type.
     *
     * @return human-readable power-up name
     */
    public String displayName() {
        return displayName;
    }

    /**
     * Gets the hex color code for UI rendering.
     *
     * @return color in format #RRGGBB
     */
    public String colorHex() {
        return colorHex;
    }
}
