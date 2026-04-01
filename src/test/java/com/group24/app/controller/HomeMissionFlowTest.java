package com.group24.app.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group24.app.view.MissionCardState;
import org.junit.jupiter.api.Test;

class HomeMissionFlowTest {

    @Test
    void incompleteCampaignKeepsNextMissionAsFeaturedAndLaunchTarget() {
        int total = 10;

        assertFalse(HomeMissionFlow.isCampaignComplete(9, total));
        assertEquals(10, HomeMissionFlow.resolveFeaturedMission(9, 10, 3, total));
        assertEquals(10, HomeMissionFlow.resolveMissionToLaunch(9, 10, 3, total));
        assertEquals(MissionCardState.UNLOCKED, HomeMissionFlow.resolveMissionCardState(10, 9, 10, total));
        assertEquals(MissionCardState.LOCKED, HomeMissionFlow.resolveMissionCardState(10, 8, 9, total));
        assertTrue(HomeMissionFlow.isMissionClickable(10, 9, total));
        assertFalse(HomeMissionFlow.isMissionClickable(10, 8, total));
    }

    @Test
    void completedCampaignUsesSelectedMissionForFeaturedAndPlayFlow() {
        int total = 10;

        assertTrue(HomeMissionFlow.isCampaignComplete(10, total));
        assertEquals(4, HomeMissionFlow.resolveFeaturedMission(10, 10, 4, total));
        assertEquals(4, HomeMissionFlow.resolveMissionToLaunch(10, 10, 4, total));
        assertEquals(MissionCardState.FEATURED, HomeMissionFlow.resolveMissionCardState(4, 10, 4, total));
        assertEquals(MissionCardState.COMPLETED, HomeMissionFlow.resolveMissionCardState(5, 10, 4, total));
        assertTrue(HomeMissionFlow.isMissionClickable(1, 10, total));
        assertTrue(HomeMissionFlow.isMissionClickable(10, 10, total));
    }
}