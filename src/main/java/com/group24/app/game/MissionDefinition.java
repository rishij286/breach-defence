package com.group24.app.game;

import java.util.List;
import java.util.Objects;

/**
 * Immutable mission specification used by the mission campaign.
 */
public record MissionDefinition(
    int missionNumber,
    String operationName,
    String briefing,
    int durationSeconds,
    List<MissionDifficulty> laneDifficulties
) {

    public MissionDefinition {
        if (missionNumber < 1) {
            throw new IllegalArgumentException("missionNumber must be >= 1");
        }
        operationName = Objects.requireNonNull(operationName).trim();
        briefing = Objects.requireNonNull(briefing).trim();
        if (operationName.isEmpty()) {
            throw new IllegalArgumentException("operationName cannot be blank");
        }
        if (briefing.isEmpty()) {
            throw new IllegalArgumentException("briefing cannot be blank");
        }
        if (durationSeconds <= 0) {
            throw new IllegalArgumentException("durationSeconds must be positive");
        }
        laneDifficulties = List.copyOf(Objects.requireNonNull(laneDifficulties));
        if (laneDifficulties.isEmpty() || laneDifficulties.size() > 3) {
            throw new IllegalArgumentException("mission must define 1 to 3 lanes");
        }
    }

    public int laneCount() {
        return laneDifficulties.size();
    }

    public List<MissionDifficulty> getLaneDifficulties() {
        return laneDifficulties;
    }
}
