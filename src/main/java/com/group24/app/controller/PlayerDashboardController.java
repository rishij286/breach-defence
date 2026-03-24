package com.group24.app.controller;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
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

    /**
     * Creates a new PlayerDashboardController and binds view actions.
     *
     * @param view the dashboard view
     * @param navigator scene navigator for app transitions
     */
    public PlayerDashboardController(PlayerDashboardView view, SceneNavigator navigator) {
        this.view = view;
        this.navigator = navigator;
        bindActions();
    }

    private void bindActions() {
        view.getBackToMenuButton().setOnAction(event -> navigator.goTo(SceneType.HOME));
        view.getSettingsButton().setOnAction(event -> navigator.goTo(SceneType.SETTINGS));
        view.getLogoutButton().setOnAction(event -> navigator.goTo(SceneType.LOGIN));

        view.getChangeAvatarButton().setOnAction(event -> logPlaceholder("Change Avatar clicked"));
    }

    private void logPlaceholder(String message) {
        // Hook these into user/profile services when persistence is implemented.
        System.out.println(message);
    }
}
