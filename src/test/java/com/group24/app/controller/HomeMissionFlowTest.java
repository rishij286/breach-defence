/**
 * Contains unit tests for Home mission flow decisions.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Vinesh Ranganathan
 *
 * Notes:
 * Test cases were designed with some assistance from AI tools to identify edge cases,
 * but all test implementations were written by the team.
 */
package com.group24.app.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
 
import com.group24.app.view.MissionCardState;


class HomeMissionFlowTest {

    /**
     * Tests that an incomplete campaign keeps the next mission featured and ready to launch.
     * This test case was designed with assistance from Claude Haiku 4.5 to help identify edge cases.
     */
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

    /**
     * Tests that a completed campaign uses the selected mission for the featured and play flow.
     */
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