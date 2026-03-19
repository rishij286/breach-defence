package com.group24.app.controller;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.view.LoginView;

/**
 * Controller for the Login view.
 * <p>
 * Manages user interactions in the login scene, including input validation and navigation.
 * Currently provides temporary UI-flow behavior; full backend authentication integration pending.
 * </p>
 *
 * @version 1.0
 */
public class LoginController {

    private final LoginView view;
    private final SceneNavigator navigator;

    /**
     * Creates a new LoginController and binds view actions.
     *
     * @param view the Login view to control
     * @param navigator the scene navigator for handling transitions
     */
    public LoginController(LoginView view, SceneNavigator navigator) {
        this.view = view;
        this.navigator = navigator;
        bindActions();
    }

    /**
     * Binds button actions in the login view.
     * <p>
     * Associates the login button with the handleLogin method and the create account button with navigation to the registration scene.
     * </p>
     */
    private void bindActions() {
        view.getLoginButton().setOnAction(event -> handleLogin());
        view.getCreateAccountButton().setOnAction(event -> navigator.goTo(SceneType.REGISTER));
    }

    /**
     * Handles login button action.
     * <p>
     * Validates username/email and password input fields and navigates to the home scene if valid.
     * Shows an error message if validation fails.
     * </p>
     */
    private void handleLogin() {
        view.clearStatus();

        String usernameOrEmail = view.getUsernameOrEmail().trim();
        String password = view.getPassword();

        if (usernameOrEmail.isEmpty() || password == null || password.isEmpty()) {
            view.showError("Username/email and password are required.");
            return;
        }

        // Temporary UI-flow behavior until ApiClient login integration is added.
        navigator.goTo(SceneType.HOME);
    }
}
