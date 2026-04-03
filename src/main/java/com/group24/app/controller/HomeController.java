/**
 * Controls home-screen navigation, mission launch flow, and mission panel updates.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.controller;

import java.util.List;

import com.group24.app.game.MissionCatalog;
import com.group24.app.game.MissionDefinition;
import com.group24.app.game.MissionMode;
import com.group24.app.game.MissionResult;
import com.group24.app.game.MissionWordPool;
import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.MenuMusicPlayer;
import com.group24.app.service.PlayerSession;
import com.group24.app.service.ProgressSaveService;
import com.group24.app.view.GameplayScreen;
import com.group24.app.view.HomeView;
import com.group24.app.view.MissionCardState;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

/**
 * Controller for the Home view.
 * <p>
 * Manages user interactions in the home scene, including navigation to other scenes
 * and handling main application actions.
 * </p>
 *
 */
public class HomeController {

    private final HomeView view;
    private final SceneNavigator navigator;
    private final PlayerSession playerSession;
    private final ProgressSaveService progressSaveService;
    private final GameplayScreen gameplayScreen;
    private final PlayerDashboardController playerDashboardController;
    private final SettingsController settingsController;
    private final TutorialController tutorialController;
    private final MenuMusicPlayer menuMusicPlayer;
    private int featuredMissionNumber = 1;
    private boolean featuredMissionExplicitlySelected;

    /**
    * Creates a new HomeController and binds view actions.
    *
    * @param view the Home view to control
    * @param navigator the scene navigator for handling transitions
    * @param playerSession current user and stats snapshot for persistence
    * @param progressSaveService writes progress on logout
    * @param gameplayScreen used to reset demo state before starting the standard mission
    * @param playerDashboardController refreshes the player dashboard before navigation
    * @param settingsController refreshes settings UI when opening the settings scene
    * @param tutorialController hands-on tutorial and static HUD reference
    * @param menuMusicPlayer menu / HUD music mute toggle for the home bar
    */
    public HomeController(HomeView view, SceneNavigator navigator,
                          PlayerSession playerSession, ProgressSaveService progressSaveService,
                          GameplayScreen gameplayScreen, PlayerDashboardController playerDashboardController,
                          SettingsController settingsController,
                          TutorialController tutorialController, MenuMusicPlayer menuMusicPlayer) {
        this.view = view;
        this.navigator = navigator;
        this.playerSession = playerSession;
        this.progressSaveService = progressSaveService;
        this.gameplayScreen = gameplayScreen;
        this.playerDashboardController = playerDashboardController;
        this.settingsController = settingsController;
        this.tutorialController = tutorialController;
        this.menuMusicPlayer = menuMusicPlayer;
        this.gameplayScreen.setMissionResultListener(this::handleMissionResult);
        bindActions();
        syncMenuMusicMuteButton();
        refreshMissionHomeState();
    }

    /**
    * Binds button actions in the home view.
    * <p>
    * Associates buttons with their respective handler methods for navigation and actions.
    * </p>
    */
    private void bindActions() {
        view.getSettingsButton().setOnAction(event -> {
            settingsController.prepareForShow();
            navigator.goTo(SceneType.SETTINGS);
        });
        view.getMuteMenuMusicButton().setOnAction(event -> {
            menuMusicPlayer.setMenuMuted(!menuMusicPlayer.isMenuMuted());
            syncMenuMusicMuteButton();
        });
        view.getMissionModeCombo().valueProperty().addListener((obs, oldMode, newMode) -> refreshMissionHomeState());
        view.getStartMissionButton().setOnAction(event -> handleStartMission());
        view.getTutorialButton().setOnAction(event -> handleTutorial());
        view.getHelpButton().setOnAction(event -> handleHelp());
        view.getCreditsButton().setOnAction(event -> handleCredits());
        view.getLogoutButton().setOnAction(event -> handleLogout());
        view.getProfileButton().setOnAction(event -> handleProfile());

        // Wire up mission card click handlers
        for (int i = 1; i <= MissionCatalog.totalMissions(); i++) {
            final int missionNum = i;
            view.setMissionCardClickHandler(missionNum, event -> handleMissionCardClicked(missionNum));
        }
    }

    /**
    * Handles start mission button action.
    * <p>
    * Navigates to the gameplay scene.
    * </p>
    */
    private void handleStartMission() {
        if (blockIfSessionPlayBlocked()) {
            return;
        }
        MissionMode mode = view.getSelectedMissionMode();
        switch (mode) {
            case STORY_OPS -> {
                int nextMission = playerSession.getCurrentMissionNumber();
                int total = MissionCatalog.totalMissions();
                int missionNumber = HomeMissionFlow.resolveMissionToLaunch(
                    playerSession.getHighestCompletedMission(),
                    nextMission,
                    featuredMissionNumber,
                    total
                );
                MissionDefinition mission = MissionCatalog.mission(missionNumber);
                gameplayScreen.startMissionMode(mission, loadMissionWordPool());
            }
            case ENDLESS -> gameplayScreen.startEndlessMode(playerSession, progressSaveService);
        }
        navigator.goTo(SceneType.GAMEPLAY);
    }

    /**
    * Applies mission results to player session stats and persisted progress.
    *
    * @param result mission result payload from gameplay, or null when no result is available
    */
    private void handleMissionResult(MissionResult result) {
        if (result == null) {
            return;
        }
        int total = MissionCatalog.totalMissions();
        if (result.success()) {
            playerSession.recordMissionSuccess(result.missionNumber(), total);
        } else {
            playerSession.recordMissionFailure(result.missionNumber());
        }
        playerSession.accumulateMissionStats(result);
        progressSaveService.save(playerSession);
        refreshMissionHomeState();
    }

    /**
    * Refreshes all home-screen mission state, spotlight text, and profile summaries.
    *
    */
    private void refreshMissionHomeState() {
        int total = MissionCatalog.totalMissions();
        int done = Math.min(playerSession.getHighestCompletedMission(), total);
        boolean campaignComplete = HomeMissionFlow.isCampaignComplete(done, total);
        if (!campaignComplete) {
            featuredMissionExplicitlySelected = false;
            featuredMissionNumber = playerSession.getCurrentMissionNumber();
        } else if (!featuredMissionExplicitlySelected) {
            featuredMissionNumber = playerSession.getCurrentMissionNumber();
        }
        featuredMissionNumber = HomeMissionFlow.resolveFeaturedMission(
            done,
            playerSession.getCurrentMissionNumber(),
            featuredMissionNumber,
            total
        );
        MissionDefinition mission = MissionCatalog.mission(featuredMissionNumber);
        MissionMode selectedMode = view.getSelectedMissionMode();
        int unlocked = total > 0 ? Math.min(total, done + 1) : 0;
        double overallProgress = total > 0 ? unlocked / (double) total : 0.0;

        view.setMissions(done, total);
        String displayUser = playerSession.getLoggedInUser();
        view.setUsername(displayUser != null && !displayUser.isBlank() ? displayUser : "—");
        view.setHighestWpm(playerSession.getLifetimeBestSessionWpm());
        view.setOverallProgress(overallProgress);

        view.setBestSession(playerSession.getLifetimeBestSessionWpm());
        view.setAvgWpm(playerSession.getAverageWpm());
        view.setAccuracy(playerSession.getAccuracy());
        view.setTotalTime(playerSession.getTotalPlayTimeHours());

        playerSession.refreshAchievementsFromStats();
        view.refreshAchievementPreview(playerSession);

        applyModeSpotlight(selectedMode, mission);
        updateMissionCardStates(done, featuredMissionNumber, total);
    }

    /**
     * Refreshes Home mission labels/cards right before the scene is shown.
     */
    public void prepareForShow() {
        syncMenuMusicMuteButton();
        refreshMissionHomeState();
    }

    /**
     * Updates the spotlight panel based on the selected mission mode.
     *
     * @param mode mission mode currently selected on the Home view
     * @param mission mission definition to display when Story Ops mode is active
     */
    private void applyModeSpotlight(MissionMode mode, MissionDefinition mission) {
        if (mode == MissionMode.ENDLESS) {
            view.updateModeSpotlight(
                MissionMode.ENDLESS,
                MissionMode.ENDLESS.getOperationName(),
                "SURVIVAL RECORD: " + formatClock(playerSession.getBestSurvivalSeconds()),
                MissionMode.ENDLESS.getBriefing(),
                "BEST WPM: " + playerSession.getLifetimeBestSessionWpm()
                    + "\nRAMP: DIFFICULTY + WORD SIZE EVERY 60 SEC",
                "PRIMARY: START ENDLESS"
            );
            return;
        }

        String threatSummary = String.join(" / ", MissionCatalog.laneThreatLabelsForMission(mission));
        view.updateModeSpotlight(
            MissionMode.STORY_OPS,
            mission.operationName(),
            "STATUS: MISSION " + mission.missionNumber() + " READY FOR DEPLOYMENT",
            mission.briefing(),
            "PROFILE: " + mission.laneCount() + " LANES | " + mission.durationSeconds() + " SEC"
                + "\nTHREATS: " + threatSummary,
            "PRIMARY: START MISSION " + mission.missionNumber()
        );
    }

    /**
     * Converts total seconds into a two-digit minutes and seconds clock string.
     *
     * @param totalSeconds time value in seconds
     * @return formatted time in mm:ss
     */
    private static String formatClock(int totalSeconds) {
        int clamped = Math.max(0, totalSeconds);
        int minutes = clamped / 60;
        int seconds = clamped % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    /**
     * Synchronizes the mute button label with current menu music state.
     */
    private void syncMenuMusicMuteButton() {
        boolean muted = menuMusicPlayer.isMenuMuted();
        view.getMuteMenuMusicButton().setText(muted ? "UNMUTE" : "MUTE");
    }

    /**
     * Recomputes and applies visual state and clickability for each mission card.
     *
     * @param highestCompletedMission highest mission number completed by the player
     * @param featuredMission mission currently featured in the tracker
     * @param total total number of missions
     */
    private void updateMissionCardStates(int highestCompletedMission, int featuredMission, int total) {
        for (int i = 1; i <= total; i++) {
            MissionCardState state = HomeMissionFlow.resolveMissionCardState(i, highestCompletedMission, featuredMission, total);
            boolean clickable = HomeMissionFlow.isMissionClickable(i, highestCompletedMission, total);

            view.setMissionCardState(i, state);
            view.setMissionCardClickable(i, clickable);
        }
    }

    /**
     * Handles a mission card click from the tracker panel.
     * <p>
     * Clicked mission must be either UNLOCKED (current) or COMPLETED (replay).
     * Locked missions have no click handler registered.
     * </p>
     *
     * @param missionNumber the mission number (1-10) that was clicked
     */
    private void handleMissionCardClicked(int missionNumber) {
        if (blockIfSessionPlayBlocked()) {
            return;
        }
        int total = MissionCatalog.totalMissions();
        if (missionNumber < 1 || missionNumber > total) {
            return;
        }
        if (HomeMissionFlow.isCampaignComplete(playerSession.getHighestCompletedMission(), total)) {
            featuredMissionNumber = missionNumber;
            featuredMissionExplicitlySelected = true;
            refreshMissionHomeState();
            return;
        }

        MissionDefinition mission = MissionCatalog.mission(missionNumber);
        gameplayScreen.startMissionMode(mission, loadMissionWordPool());
        navigator.goTo(SceneType.GAMEPLAY);
    }

    /**
     * Loads the standard story-mode word pool.
     *
     * @return immutable mission word list source from the catalog loader
     */
    private List<String> loadMissionWordPool() {
        return MissionWordPool.loadStandardPool();
    }

    /**
     * Opens the interactive hands-on tutorial (typing drill).
     */
    private void handleTutorial() {
        navigator.goTo(SceneType.TUTORIAL);
        tutorialController.openHandsOnTutorial();
    }

    /**
     * Opens the static multi-page HUD reference guide.
     */
    private void handleHelp() {
        navigator.goTo(SceneType.TUTORIAL);
        tutorialController.openReferenceGuideOnly();
    }

    /**
     * Shows credits for the course project.
     */
    private void handleCredits() {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Credits");
        alert.setHeaderText("Breach Defense");
        alert.setContentText("""
            CS2212 — Group 24

            Breach Defense: typing-based perimeter defense, story missions, endless survival, and operator-style HUD.

            Thank you for playing.
            """);
        alert.getDialogPane().setMinWidth(420);
        if (navigator.getStage() != null) {
            alert.initOwner(navigator.getStage());
        }
        alert.show();
    }

    /**
     * Handles logout button action.
     * <p>
     * Navigates back to the login scene.
     * </p>
     */
    private void handleLogout() {
        progressSaveService.save(playerSession);
        playerSession.clearLoggedInUser();
        navigator.stopSessionTimer();
        navigator.goTo(SceneType.LOGIN);
    }

    /**
     * Blocks gameplay actions when the active timed session has already expired.
     *
     * @return true if gameplay was blocked and a warning dialog was shown
     */
    private boolean blockIfSessionPlayBlocked() {
        if (!navigator.isSessionPlayBlocked()) {
            return false;
        }
        Alert a = new Alert(AlertType.WARNING);
        a.setTitle("Session ended");
        a.setHeaderText("Session time limit reached");
        a.setContentText("Log out and sign in again to start a new session.");
        if (navigator.getStage() != null) {
            a.initOwner(navigator.getStage());
        }
        a.show();
        return true;
    }

    /**
     * Handles profile button action.
     * <p>
     * Navigates to the player dashboard scene.
     * </p>
     */
    private void handleProfile() {
        playerDashboardController.prepareForShow();
        navigator.goTo(SceneType.PLAYER_DASHBOARD);
    }
}
