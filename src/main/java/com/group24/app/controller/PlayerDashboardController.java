package com.group24.app.controller;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.PlayerSession;
import com.group24.app.service.ProgressSaveService;
import com.group24.app.view.GameplayScreen;
import com.group24.app.view.PlayerDashboardView;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

/**
 * Controller for the Player Dashboard view.
 * <p>
 * Handles dashboard navigation and button action placeholders.
 * </p>
 */
public class PlayerDashboardController {

    private final PlayerDashboardView view;
    private final SceneNavigator navigator;
    private final PlayerSession playerSession;
    private final ProgressSaveService progressSaveService;
    private final GameplayScreen gameplayScreen;
    private final SettingsController settingsController;

    /**
     * Creates a new PlayerDashboardController and binds view actions.
     *
     * @param view the dashboard view
     * @param navigator scene navigator for app transitions
     * @param playerSession current user and stats snapshot for persistence
     * @param progressSaveService writes progress on logout
     * @param gameplayScreen used to launch Endless Mode
     * @param settingsController refreshes settings UI when opening the settings scene
     */
    public PlayerDashboardController(PlayerDashboardView view, SceneNavigator navigator,
                                     PlayerSession playerSession, ProgressSaveService progressSaveService,
                                     GameplayScreen gameplayScreen, SettingsController settingsController) {
        this.view = view;
        this.navigator = navigator;
        this.playerSession = playerSession;
        this.progressSaveService = progressSaveService;
        this.gameplayScreen = gameplayScreen;
        this.settingsController = settingsController;
        bindActions();
    }

    private void bindActions() {
        view.getBackToMenuButton().setOnAction(event -> navigator.goTo(SceneType.HOME));
        view.getSettingsButton().setOnAction(event -> {
            settingsController.prepareForShow();
            navigator.goTo(SceneType.SETTINGS);
        });
        view.getLogoutButton().setOnAction(event -> {
            progressSaveService.save(playerSession);
            playerSession.clearLoggedInUser();
            navigator.stopSessionTimer();
            navigator.goTo(SceneType.LOGIN);
        });

        view.getChangeAvatarButton().setOnAction(event -> logPlaceholder("Change Avatar clicked"));
        view.getEndlessModeButton().setOnAction(event -> {
            if (navigator.isSessionPlayBlocked()) {
                Alert a = new Alert(AlertType.WARNING);
                a.setTitle("Session ended");
                a.setHeaderText("Session time limit reached");
                a.setContentText("Log out and sign in again to start a new session.");
                if (navigator.getStage() != null) {
                    a.initOwner(navigator.getStage());
                }
                a.show();
                return;
            }
            gameplayScreen.startEndlessMode(playerSession, progressSaveService);
            navigator.goTo(SceneType.GAMEPLAY);
        });
    }

    private void logPlaceholder(String message) {
        // Hook these into user/profile services when persistence is implemented.
        System.out.println(message);
    }
}
