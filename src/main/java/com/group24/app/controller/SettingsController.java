package com.group24.app.controller;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.PlayerSession;
import com.group24.app.service.ProgressSaveService;
import com.group24.app.view.SettingsView;

/**
 * Controller for the Settings view.
 * <p>
 * Manages user interactions in the settings scene, including saving settings
 * and navigation back to other scenes.
 * </p>
 *
 * @version 1.0
 */
public class SettingsController {

    private final SettingsView view;
    private final SceneNavigator navigator;
    private final PlayerSession playerSession;
    private final ProgressSaveService progressSaveService;

    /**
     * Creates a new SettingsController and binds view actions.
     *
     * @param view the Settings view to control
     * @param navigator the scene navigator for handling transitions
     * @param playerSession current user and stats snapshot for persistence
     * @param progressSaveService writes progress on logout
     */
    public SettingsController(SettingsView view, SceneNavigator navigator,
                              PlayerSession playerSession, ProgressSaveService progressSaveService) {
        this.view = view;
        this.navigator = navigator;
        this.playerSession = playerSession;
        this.progressSaveService = progressSaveService;
        bindActions();
    }

    /**
     * Binds button actions in the settings view.
     * <p>
     * Associates the save and back buttons with their respective handler methods.
     * </p>
     */
    private void bindActions() {
        view.getSaveButton().setOnAction(event -> handleSave());
        view.getBackHomeButton().setOnAction(event -> navigator.goTo(SceneType.HOME));
        view.getCancelButton().setOnAction(event -> navigator.goBackOr(SceneType.HOME));
        view.getLogoutButton().setOnAction(event -> handleLogout());
    }

    /**
     * Handles save button action.
     * <p>
     * Processes and saves the user settings.
     * Currently a placeholder implementation.
     * </p>
     */
    private void handleSave() {
        String username = view.getUsernameField().getText();
        // TODO: Implement actual settings save logic
        System.out.println("Save clicked for: " + username);
    }

    /**
     * Handles logout action from the account tab.
     * <p>
     * Navigates back to the login scene.
     * </p>
     */
    private void handleLogout() {
        progressSaveService.save(playerSession);
        playerSession.clearLoggedInUser();
        navigator.goTo(SceneType.LOGIN);
    }
}