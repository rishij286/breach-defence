package com.group24.app.controller;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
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

    /**
     * Creates a new HomeController and binds view actions.
     *
     * @param view the Home view to control
     * @param navigator the scene navigator for handling transitions
     */
    public HomeController(HomeView view, SceneNavigator navigator) {
        this.view = view;
        this.navigator = navigator;
        bindActions();
    }

    /**
     * Binds button actions in the home view.
     * <p>
     * Associates buttons with their respective handler methods for navigation and actions.
     * </p>
     */
    private void bindActions() {
        view.getSettingsButton().setOnAction(event -> navigator.goTo(SceneType.SETTINGS));
        view.getStartMissionButton().setOnAction(event -> handleStartMission());
        view.getChangeModeButton().setOnAction(event -> handleChangeMode());
        view.getHelpButton().setOnAction(event -> handleHelp());
        view.getCreditsButton().setOnAction(event -> handleCredits());
        view.getLogoutButton().setOnAction(event -> handleLogout());
        view.getNotificationsButton().setOnAction(event -> handleNotifications());
        view.getProfileButton().setOnAction(event -> handleProfile());
    }

    /**
     * Handles start mission button action.
     * <p>
     * Placeholder for mission start functionality.
     * </p>
     */
    private void handleStartMission() {
        // TODO: Implement mission start logic
        System.out.println("Start Mission clicked");
    }

    /**
     * Handles change mode button action.
     * <p>
     * Placeholder for mode change functionality.
     * </p>
     */
    private void handleChangeMode() {
        // TODO: Implement mode change logic
        System.out.println("Change Mode clicked");
    }

    /**
     * Handles help button action.
     * <p>
     * Placeholder for help display functionality.
     * </p>
     */
    private void handleHelp() {
        // TODO: Implement help display logic
        System.out.println("Help clicked");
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
        navigator.goTo(SceneType.LOGIN);
    }

    /**
     * Handles notifications button action.
     * <p>
     * Placeholder for notifications display functionality.
     * </p>
     */
    private void handleNotifications() {
        // TODO: Implement notifications logic
        System.out.println("Notifications clicked");
    }

    /**
     * Handles profile button action.
     * <p>
     * Placeholder for profile display functionality.
     * </p>
     */
    private void handleProfile() {
        // TODO: Implement profile logic
        System.out.println("Profile clicked");
    }
}