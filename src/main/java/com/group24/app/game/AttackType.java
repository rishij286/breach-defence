package com.group24.app.game;

import java.util.Objects;

/**
 * Attack family metadata that can be assigned to a mission lane.
 */
public record AttackType(String id, String displayName, AttackSeverity severity) {

    public AttackType {
        id = Objects.requireNonNull(id).trim();
        displayName = Objects.requireNonNull(displayName).trim();
        severity = Objects.requireNonNull(severity);
        if (id.isEmpty()) {
            throw new IllegalArgumentException("id cannot be blank");
        }
        if (displayName.isEmpty()) {
            throw new IllegalArgumentException("displayName cannot be blank");
        }
    }
}
