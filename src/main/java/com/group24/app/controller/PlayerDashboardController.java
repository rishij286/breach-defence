package com.group24.app.controller;

import com.group24.app.game.GameplayTuning;
import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.CsvAuthService;
import com.group24.app.service.PlayerSession;
import com.group24.app.service.ProgressSaveService;
import com.group24.app.service.UiSettingsService;
import com.group24.app.view.GameplayScreen;
import com.group24.app.view.PlayerDashboardView;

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
    private final CsvAuthService authService;
    private final UiSettingsService uiSettingsService;

    /**
     * Creates a new PlayerDashboardController and binds view actions.
     *
     * @param view the dashboard view
     * @param navigator scene navigator for app transitions
     * @param playerSession current user and stats snapshot for persistence
     * @param progressSaveService writes progress on logout
     * @param gameplayScreen used to launch Endless Mode
     * @param settingsController refreshes settings UI when opening the settings scene
     * @param authService reads {@code user.csv} for profile fields
     * @param uiSettingsService gameplay difficulty settings for Endless Mode
     */
    public PlayerDashboardController(PlayerDashboardView view, SceneNavigator navigator,
                                     PlayerSession playerSession, ProgressSaveService progressSaveService,
                                     GameplayScreen gameplayScreen, SettingsController settingsController,
                                     CsvAuthService authService, UiSettingsService uiSettingsService) {
        this.view = view;
        this.navigator = navigator;
        this.playerSession = playerSession;
        this.progressSaveService = progressSaveService;
        this.gameplayScreen = gameplayScreen;
        this.settingsController = settingsController;
        this.authService = authService;
        this.uiSettingsService = uiSettingsService;
        bindActions();
    }

    /** Fills username and email from {@code user.csv} for the logged-in user. */
    public void prepareForShow() {
        String id = playerSession.getLoggedInUser();
        if (id == null || id.isBlank()) {
            return;
        }
        authService.findProfile(id).ifPresentOrElse(
            p -> {
                view.setProfileUsername(p.username());
                view.setProfileEmail(p.email());
            },
            () -> {
                view.setProfileUsername(id);
                view.setProfileEmail("—");
            }
        );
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
            navigator.goTo(SceneType.LOGIN);
        });

        view.getChangeAvatarButton().setOnAction(event -> logPlaceholder("Change Avatar clicked"));
        view.getEndlessModeButton().setOnAction(event -> {
            String u = playerSession.getLoggedInUser();
            GameplayTuning tuning = GameplayTuning.normal();
            if (u != null && !u.isBlank()) {
                UiSettingsService.UiSettings ui = uiSettingsService.load(u);
                tuning = GameplayTuning.fromUi(ui.difficulty(), ui.wordSpeed());
            }
            gameplayScreen.startEndlessMode(playerSession, progressSaveService, tuning);
            navigator.goTo(SceneType.GAMEPLAY);
        });
    }

    private void logPlaceholder(String message) {
        // Hook these into user/profile services when persistence is implemented.
        System.out.println(message);
    }
}
