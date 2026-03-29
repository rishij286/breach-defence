package com.group24.app.service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class PlayerSessionMissionProgressionTest {

    @Test
    void missionSuccessUnlocksNextMissionImmediately() {
        PlayerSession session = new PlayerSession();
        session.setLoggedInUser("tester");

        int next = session.recordMissionSuccess(1, 10);

        assertEquals(1, session.getHighestCompletedMission());
        assertEquals(2, session.getCurrentMissionNumber());
        assertEquals(2, next);
    }

    @Test
    void missionFailureKeepsCurrentMissionForRetry() {
        PlayerSession session = new PlayerSession();
        session.setLoggedInUser("tester");
        session.recordMissionSuccess(2, 10);

        session.recordMissionFailure(3);

        assertEquals(2, session.getHighestCompletedMission());
        assertEquals(3, session.getCurrentMissionNumber());
    }

    @Test
    void applyLoadedProgressUsesFirstUncompletedAsCurrentMission() {
        PlayerSession session = new PlayerSession();
        session.setLoggedInUser("tester");

        ProgressSaveService.ProgressSnapshot snapshot = new ProgressSaveService.ProgressSnapshot(
            "tester",
            40,
            1000,
            "MISSION",
            1000,
            90,
            5,
            1,
            ProgressSaveService.DEFAULT_SESSION_TIME_LIMIT,
            System.currentTimeMillis(),
            ProgressSaveService.CURRENT_SCHEMA_VERSION,
            0, 0, 0, 0, 0, 0, 0L,
            List.of(),
            List.of()
        );

        session.applyLoadedProgress(snapshot);

        assertEquals(5, session.getHighestCompletedMission());
        assertEquals(6, session.getCurrentMissionNumber());
    }

    @Test
    void completedMissionCanBeReplayedWithoutLosingUnlockProgress() {
        PlayerSession session = new PlayerSession();
        session.setLoggedInUser("tester");
        session.recordMissionSuccess(3, 10);

        session.setCurrentMissionNumber(2);

        assertEquals(3, session.getHighestCompletedMission());
        assertEquals(2, session.getCurrentMissionNumber());
        assertEquals(4, session.getNextUnlockedMission(10));
    }
}
