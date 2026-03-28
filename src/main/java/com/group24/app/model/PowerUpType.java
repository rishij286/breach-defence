package com.group24.app.model;

/**
 * Supported gameplay power-up threat types.
 */
public enum PowerUpType {
    FREEZE("Freeze", "#7EC4F4"),
    FIREWALL_BURST("Firewall Burst", "#FF9D4D"),
    INTEGRITY_PATCH("Integrity Patch", "#57D47D");

    private final String displayName;
    private final String colorHex;

    PowerUpType(String displayName, String colorHex) {
        this.displayName = displayName;
        this.colorHex = colorHex;
    }

    public String displayName() {
        return displayName;
    }

    public String colorHex() {
        return colorHex;
    }
}
