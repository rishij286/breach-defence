/**
 * Manages dashboard actions and profile/stat refresh for the logged-in player.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.controller;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.CsvAuthService;
import com.group24.app.service.PlayerSession;
import com.group24.app.service.ProgressSaveService;
import com.group24.app.view.PlayerDashboardView;

/**
 * Controller for the Player Dashboard view.
 * <p>
 * Handles dashboard navigation and profile refresh from session and saved progress.
 * </p>
 */
public class PlayerDashboardController {

    private final PlayerDashboardView view;
    private final SceneNavigator navigator;
    private final CsvAuthService authService;
    private final PlayerSession playerSession;
    private final ProgressSaveService progressSaveService;
    private final SettingsController settingsController;

    /**
     * Creates a new PlayerDashboardController and binds view actions.
     *
     * @param view the dashboard view
     * @param navigator scene navigator for app transitions
     * @param authService resolves account email for the profile panel
     * @param playerSession current user and stats snapshot for persistence
     * @param progressSaveService loads last-save metadata for the profile panel
     * @param settingsController refreshes settings UI when opening the settings scene
     */
    public PlayerDashboardController(PlayerDashboardView view, SceneNavigator navigator,
                                     CsvAuthService authService,
                                     PlayerSession playerSession, ProgressSaveService progressSaveService,
                                     SettingsController settingsController) {
        this.view = view;
        this.navigator = navigator;
        this.authService = authService;
        this.playerSession = playerSession;
        this.progressSaveService = progressSaveService;
        this.settingsController = settingsController;
        bindActions();
        prepareForShow();
    }

    /**
     * Binds dashboard navigation and account action handlers.
     */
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
    }

    /**
     * Refreshes dashboard stats and profile before the scene is shown.
     */
    public void prepareForShow() {
        ProgressSaveService.ProgressSnapshot snap =
            progressSaveService.loadProgress(playerSession.getLoggedInUser());
        if (snap.achievementsUnlocked() != null) {
            for (String id : snap.achievementsUnlocked()) {
                playerSession.unlockAchievement(id);
            }
        }
        playerSession.refreshAchievementsFromStats();
        String user = playerSession.getLoggedInUser();
        if (user != null && !user.isBlank()) {
            playerSession.setLoggedInEmail(authService.resolveEmail(user));
        }
        view.refresh(playerSession, snap);
    }
}
