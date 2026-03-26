package com.group24.app.controller;

import com.group24.app.game.MissionMode;
import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.PlayerSession;
import com.group24.app.service.ProgressSaveService;
import com.group24.app.view.GameplayScreen;
import com.group24.app.view.HomeView;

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

    private final HomeView view;
    private final SceneNavigator navigator;
    private final PlayerSession playerSession;
    private final ProgressSaveService progressSaveService;
    private final GameplayScreen gameplayScreen;
    private final SettingsController settingsController;
    private final TutorialController tutorialController;

    /**
     * Creates a new HomeController and binds view actions.
     *
     * @param view the Home view to control
     * @param navigator the scene navigator for handling transitions
     * @param playerSession current user and stats snapshot for persistence
     * @param progressSaveService writes progress on logout
     * @param gameplayScreen used to reset demo state before starting the standard mission
     * @param settingsController refreshes settings UI when opening the settings scene
     * @param tutorialController hands-on tutorial and static HUD reference
     */
    public HomeController(HomeView view, SceneNavigator navigator,
                          PlayerSession playerSession, ProgressSaveService progressSaveService,
                          GameplayScreen gameplayScreen, SettingsController settingsController,
                          TutorialController tutorialController) {
        this.view = view;
        this.navigator = navigator;
        this.playerSession = playerSession;
        this.progressSaveService = progressSaveService;
        this.gameplayScreen = gameplayScreen;
        this.settingsController = settingsController;
        this.tutorialController = tutorialController;
        bindActions();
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
        view.getStartMissionButton().setOnAction(event -> handleStartMission());
        view.getTutorialButton().setOnAction(event -> handleTutorial());
        view.getHelpButton().setOnAction(event -> handleHelp());
        view.getCreditsButton().setOnAction(event -> handleCredits());
        view.getLogoutButton().setOnAction(event -> handleLogout());
        view.getProfileButton().setOnAction(event -> handleProfile());
    }

    /**
     * Handles start mission button action.
     * <p>
     * Navigates to the gameplay scene.
     * </p>
     */
    private void handleStartMission() {
        MissionMode mode = view.getSelectedMissionMode();
        switch (mode) {
            case STORY_OPS -> gameplayScreen.startDemoMode();
            case WAVE_ASSAULT -> gameplayScreen.startTwoLaneDemoMode();
            case ENDLESS -> gameplayScreen.startEndlessMode(playerSession, progressSaveService);
            default -> gameplayScreen.startDemoMode();
        }
        navigator.goTo(SceneType.GAMEPLAY);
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
     * Handles credits button action.
     * <p>
     * Placeholder for credits display functionality.
     * </p>
     */
    private void handleCredits() {
        // TODO: Implement credits display logic
        System.out.println("Credits clicked");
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
        navigator.goTo(SceneType.LOGIN);
    }

    /**
     * Handles profile button action.
     * <p>
     * Navigates to the player dashboard scene.
     * </p>
     */
    private void handleProfile() {
        navigator.goTo(SceneType.PLAYER_DASHBOARD);
    }
}
