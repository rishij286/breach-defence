package com.group24.app.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.group24.app.game.MissionCatalog;
import com.group24.app.game.MissionDefinition;
import com.group24.app.game.MissionMode;
import com.group24.app.game.MissionResult;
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
 * @version 1.0
 */
public class HomeController {

    private static final Pattern QUOTED_STRING_PATTERN = Pattern.compile("\\\"([^\\\"]+)\\\"");
    private static final List<String> FALLBACK_MISSION_WORDS = List.of(
        "firewall", "encryption", "protocol", "malware", "phishing", "database", "packet", "cipher",
        "exploit", "sandbox", "security", "identity", "network", "intrusion", "checksum", "gateway"
    );

    private final HomeView view;
    private final SceneNavigator navigator;
    private final PlayerSession playerSession;
    private final ProgressSaveService progressSaveService;
    private final GameplayScreen gameplayScreen;
    private final PlayerDashboardController playerDashboardController;
    private final SettingsController settingsController;
    private final TutorialController tutorialController;
    private final MenuMusicPlayer menuMusicPlayer;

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
                int clamped = Math.max(1, Math.min(total, nextMission));
                MissionDefinition mission = MissionCatalog.mission(clamped);
                gameplayScreen.startMissionMode(mission, loadMissionWordPool());
            }
            case ENDLESS -> gameplayScreen.startEndlessMode(playerSession, progressSaveService);
            default -> gameplayScreen.startDemoMode();
        }
        navigator.goTo(SceneType.GAMEPLAY);
    }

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

    private void refreshMissionHomeState() {
        int total = MissionCatalog.totalMissions();
        int done = Math.min(playerSession.getHighestCompletedMission(), total);
        int next = Math.max(1, Math.min(total, playerSession.getCurrentMissionNumber()));
        MissionDefinition mission = MissionCatalog.mission(next);
        int unlocked = total > 0 ? Math.min(total, done + 1) : 0;
        double overallProgress = total > 0 ? unlocked / (double) total : 0.0;

        view.setMissions(done, total);
        String displayUser = playerSession.getLoggedInUser();
        view.setUsername(displayUser != null && !displayUser.isBlank() ? displayUser : "—");
        view.setHighestWpm(playerSession.getLifetimeBestSessionWpm());
        view.setOverallProgress(overallProgress);
        view.setMissionTitle(mission.operationName());
        view.setMissionDesc(mission.briefing());
        view.setStartMissionLabel("Primary: Start Mission " + next);

        view.setBestSession(playerSession.getLifetimeBestSessionWpm());
        view.setAvgWpm(playerSession.getAverageWpm());
        view.setAccuracy(playerSession.getAccuracy());
        view.setTotalTime(playerSession.getTotalPlayTimeHours());

        playerSession.refreshAchievementsFromStats();
        view.refreshAchievementPreview(playerSession);

        updateMissionCardStates(next, total);
    }

    /**
     * Refreshes Home mission labels/cards right before the scene is shown.
     */
    public void prepareForShow() {
        syncMenuMusicMuteButton();
        refreshMissionHomeState();
    }

    private void syncMenuMusicMuteButton() {
        boolean muted = menuMusicPlayer.isMenuMuted();
        view.getMuteMenuMusicButton().setText(muted ? "UNMUTE" : "MUTE");
    }

    /**
     * Updates the visual state of all mission cards based on player progression.
     * <p>
     * Unlock rule: A mission is UNLOCKED if mission_number <= highestCompletedMission + 1
     * - Completed missions (1 to highestCompleted): shown as UNLOCKED (replayable)
     * - Next mission (highestCompleted + 1): shown as UNLOCKED (currently playable)
     * - Future missions: shown as LOCKED (not yet available)
     * </p>
     *
     * @param nextUncompleted highest completed mission + 1 (the next to play)
     * @param total total number of missions
     */
    private void updateMissionCardStates(int nextUncompleted, int total) {
        for (int i = 1; i <= total; i++) {
            MissionCardState state;
            boolean clickable;

            if (i <= nextUncompleted) {
                // Completed missions and the next playable mission should both show as unlocked.
                state = MissionCardState.UNLOCKED;
                clickable = true;
            } else {
                // Future locked missions
                state = MissionCardState.LOCKED;
                clickable = false;
            }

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
        MissionDefinition mission = MissionCatalog.mission(missionNumber);
        gameplayScreen.startMissionMode(mission, loadMissionWordPool());
        navigator.goTo(SceneType.GAMEPLAY);
    }

    private List<String> loadMissionWordPool() {
        Path path = Path.of("words.json");
        if (!Files.exists(path)) {
            return FALLBACK_MISSION_WORDS;
        }
        try {
            String json = Files.readString(path, StandardCharsets.UTF_8);
            Matcher matcher = QUOTED_STRING_PATTERN.matcher(json);
            List<String> words = new ArrayList<>();
            while (matcher.find()) {
                String value = matcher.group(1).trim();
                if (!value.isEmpty() && !"words".equals(value)) {
                    words.add(value);
                }
            }
            return words.isEmpty() ? FALLBACK_MISSION_WORDS : words;
        } catch (IOException ex) {
            return FALLBACK_MISSION_WORDS;
        }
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
        alert.setHeaderText(null);
        alert.setContentText("Made by Group24 – CS2212");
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
