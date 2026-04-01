package com.group24.app.controller;

import com.group24.app.view.MissionCardState;

final class HomeMissionFlow {

    private HomeMissionFlow() {
    }

    static boolean isCampaignComplete(int highestCompletedMission, int totalMissions) {
        return totalMissions > 0 && highestCompletedMission >= totalMissions;
    }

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

    static int resolveMissionToLaunch(
        int highestCompletedMission,
        int currentMissionNumber,
        int selectedMissionNumber,
        int totalMissions
    ) {
        return resolveFeaturedMission(highestCompletedMission, currentMissionNumber, selectedMissionNumber, totalMissions);
    }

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

    static boolean isMissionClickable(int missionNumber, int highestCompletedMission, int totalMissions) {
        if (missionNumber < 1 || missionNumber > totalMissions) {
            return false;
        }
        return isCampaignComplete(highestCompletedMission, totalMissions)
            || missionNumber <= Math.min(totalMissions, highestCompletedMission + 1);
    }

    private static int clampMissionNumber(int missionNumber, int totalMissions) {
        if (totalMissions <= 0) {
            return 1;
        }
        return Math.max(1, Math.min(totalMissions, missionNumber));
    }
}