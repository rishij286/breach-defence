package com.group24.app.controller;

import java.io.IOException;
import java.util.regex.Pattern;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.CsvAuthService;
import com.group24.app.view.RegisterView;

/**
 * Controller for the Registration view.
 * <p>
 * Manages user registration, including input validation (username, email, password)
 * and persisting new users to the CSV file. No backend required.
 * </p>
 *
 * @version 1.0
 */
public class RegisterController {

    /** Regex pattern for validating email addresses */
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    /** Regex pattern for enforcing strong password requirements: uppercase, lowercase, digits, special chars, 8-128 length */
    private static final Pattern PASSWORD_PATTERN =
        Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d]).{8,128}$");

    private final RegisterView view;
    private final SceneNavigator navigator;
    /** CSV-based auth service for persisting new users and checking duplicates. */
    private final CsvAuthService authService;

    /**
     * Creates a new RegisterController and binds view actions.
     *
     * @param view the Registration view to control
     * @param navigator the scene navigator for handling transitions
     * @param authService the CSV auth service for user persistence
     */
    public RegisterController(RegisterView view, SceneNavigator navigator, CsvAuthService authService) {
        this.view = view;
        this.navigator = navigator;
        this.authService = authService;
        bindActions();
    }

    /**
     * Binds button actions in the registration view.
     */
    private void bindActions() {
        view.getRegisterButton().setOnAction(event -> handleRegister());
        view.getBackToLoginButton().setOnAction(event -> navigator.goTo(SceneType.LOGIN));
    }

    /**
     * Handles registration button action.
     * <p>
     * Validates username, email, password confirmation, and password strength. Ensures the CSV
     * file exists, checks for duplicate username/email via {@link CsvAuthService#existsByUsernameOrEmail(String)},
     * then appends the new user via {@link CsvAuthService#appendUser(String, String, String)}.
     * On success, shows a message and navigates to the login scene. No backend server required.
     * </p>
     */
    private void handleRegister() {
        view.clearStatus();

        String username = view.getUsername().trim();
        String email = view.getEmail().trim();
        String password = view.getPassword();
        String confirmPassword = view.getConfirmPassword();

        if (username.isEmpty() || email.isEmpty() || password == null || password.isEmpty()) {
            view.showError("Username, email, and password are required.");
            return;
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            view.showError("Please enter a valid email address.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            view.showError("Passwords do not match.");
            return;
        }

        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            view.showError("Password must include: upper, lower, numbers");
            return;
        }

        authService.ensureFileExists();

        if (authService.existsByUsernameOrEmail(username) || authService.existsByUsernameOrEmail(email)) {
            view.showError("Username or email already exists.");
            return;
        }

        try {
            authService.appendUser(email, username, password);
            view.showInfo("Account created. Please log in.");
            navigator.goTo(SceneType.LOGIN);
        } catch (IOException e) {
            view.showError("Failed to save account. Please try again.");
        }
    }
}
