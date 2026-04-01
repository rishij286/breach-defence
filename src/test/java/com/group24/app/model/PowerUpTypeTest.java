package com.group24.app.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class PowerUpTypeTest {

    @Test
    void eachPowerUpExposesDisplayMetadata() {
        assertEquals("Freeze", PowerUpType.FREEZE.displayName());
        assertEquals("#7EC4F4", PowerUpType.FREEZE.colorHex());

        assertEquals("Firewall Burst", PowerUpType.FIREWALL_BURST.displayName());
        assertEquals("#FF9D4D", PowerUpType.FIREWALL_BURST.colorHex());

        assertEquals("Integrity Patch", PowerUpType.INTEGRITY_PATCH.displayName());
        assertEquals("#57D47D", PowerUpType.INTEGRITY_PATCH.colorHex());
    }
}
