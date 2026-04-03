/**
 * Utility helpers for mission selection and mission card state in the Home screen.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.controller;

import com.group24.app.view.MissionCardState;

final class HomeMissionFlow {

    /**
     * Prevents construction of this utility class.
     */
    private HomeMissionFlow() {
    }

    /**
     * Checks whether all story missions have been completed.
     *
     * @param highestCompletedMission highest mission number completed by the player
     * @param totalMissions total number of story missions
     * @return true when campaign completion has been reached
     */
    static boolean isCampaignComplete(int highestCompletedMission, int totalMissions) {
        return totalMissions > 0 && highestCompletedMission >= totalMissions;
    }

    /**
     * Resolves which mission should be highlighted as featured on the Home screen.
     *
     * @param highestCompletedMission highest mission number completed by the player
     * @param currentMissionNumber next mission number based on progression
     * @param selectedMissionNumber mission chosen by the player when replay is available
     * @param totalMissions total number of story missions
     * @return a mission number clamped to the valid mission range
     */
    static int resolveFeaturedMission(
        int highestCompletedMission,
        int currentMissionNumber,
        int selectedMissionNumber,
        int totalMissions
    ) {
        if (totalMissions <= 0) {
            return 1;
        }
        if (isCampaignComplete(highestCompletedMission, totalMissions)) {
            return clampMissionNumber(selectedMissionNumber, totalMissions);
        }
        return clampMissionNumber(currentMissionNumber, totalMissions);
    }

    /**
     * Resolves which mission should launch when the player starts story mode.
     *
     * @param highestCompletedMission highest mission number completed by the player
     * @param currentMissionNumber next mission number based on progression
     * @param selectedMissionNumber mission chosen by the player when replay is available
     * @param totalMissions total number of story missions
     * @return the mission number to launch
     */
    static int resolveMissionToLaunch(
        int highestCompletedMission,
        int currentMissionNumber,
        int selectedMissionNumber,
        int totalMissions
    ) {
        return resolveFeaturedMission(highestCompletedMission, currentMissionNumber, selectedMissionNumber, totalMissions);
    }

    /**
     * Resolves the visual state for one mission card in the tracker panel.
     *
     * @param missionNumber mission card being rendered
     * @param highestCompletedMission highest mission number completed by the player
     * @param featuredMissionNumber currently featured mission
     * @param totalMissions total number of story missions
     * @return card state to render for the mission
     */
    static MissionCardState resolveMissionCardState(
        int missionNumber,
        int highestCompletedMission,
        int featuredMissionNumber,
        int totalMissions
    ) {
        if (missionNumber < 1 || missionNumber > totalMissions) {
            return MissionCardState.LOCKED;
        }

        if (isCampaignComplete(highestCompletedMission, totalMissions)) {
            return missionNumber == clampMissionNumber(featuredMissionNumber, totalMissions)
                ? MissionCardState.FEATURED
                : MissionCardState.COMPLETED;
        }

        return missionNumber <= Math.min(totalMissions, highestCompletedMission + 1)
            ? MissionCardState.UNLOCKED
            : MissionCardState.LOCKED;
    }

    /**
     * Checks whether a mission card should be clickable.
     *
     * @param missionNumber mission card being checked
     * @param highestCompletedMission highest mission number completed by the player
     * @param totalMissions total number of story missions
     * @return true when clicking that mission card should be enabled
     */
    static boolean isMissionClickable(int missionNumber, int highestCompletedMission, int totalMissions) {
        if (missionNumber < 1 || missionNumber > totalMissions) {
            return false;
        }
        return isCampaignComplete(highestCompletedMission, totalMissions)
            || missionNumber <= Math.min(totalMissions, highestCompletedMission + 1);
    }

    /**
     * Clamps a mission number to a valid range.
     *
     * @param missionNumber mission number to clamp
     * @param totalMissions total number of story missions
     * @return a mission number between 1 and totalMissions
     */
    private static int clampMissionNumber(int missionNumber, int totalMissions) {
        if (totalMissions <= 0) {
            return 1;
        }
        return Math.max(1, Math.min(totalMissions, missionNumber));
    }
}