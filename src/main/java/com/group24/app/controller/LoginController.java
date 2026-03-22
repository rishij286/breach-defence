package com.group24.app.controller;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.CsvAuthService;
import com.group24.app.view.LoginView;

/**
 * Controller for the Login view.
 * <p>
 * Manages user interactions in the login scene, including input validation and
 * CSV-based authentication. Only allows navigation to Home when credentials
 * match a user stored in users.csv.
 * </p>
 *
 * @version 1.0
 */
public class LoginController {

    private final LoginView view;
    private final SceneNavigator navigator;
    private final CsvAuthService authService;

    /**
     * Creates a new LoginController and binds view actions.
     *
     * @param view the Login view to control
     * @param navigator the scene navigator for handling transitions
     * @param authService the CSV auth service for validating credentials
     */
    public LoginController(LoginView view, SceneNavigator navigator, CsvAuthService authService) {
        this.view = view;
        this.navigator = navigator;
        this.authService = authService;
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
     * Validates username/email and password against users.csv. Only navigates to
     * the home scene if the user exists in the CSV with matching credentials.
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

        if (!authService.validateUser(usernameOrEmail, password)) {
            view.showError("Invalid credentials. User must be registered in users.csv.");
            return;
        }

        navigator.goTo(SceneType.HOME);
    }
}
