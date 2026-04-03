/**
 * Processes user registration input, validation, and CSV account persistence.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.controller;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.CsvAuthService;
import com.group24.app.service.MenuMusicPlayer;
import com.group24.app.view.RegisterView;

import javafx.application.Platform;

/**
 * Controller for the Registration view.
 * <p>
 * Manages user registration, including input validation (username, email, password) and
 * appending new users to {@code user.csv} via {@link CsvAuthService}. No backend server is used.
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
    private final CsvAuthService authService;
    private final MenuMusicPlayer menuMusicPlayer;

    /**
     * Creates a new RegisterController and binds view actions.
     *
     * @param view the Registration view to control
     * @param navigator the scene navigator for handling transitions
     * @param authService CSV auth service for duplicate checks and appending users
      * @param menuMusicPlayer shared menu music player for mute toggling in this scene
     */
    public RegisterController(RegisterView view, SceneNavigator navigator, CsvAuthService authService,
                              MenuMusicPlayer menuMusicPlayer) {
        this.view = view;
        this.navigator = navigator;
        this.authService = authService;
        this.menuMusicPlayer = menuMusicPlayer;
        bindActions();
    }

    /**
     * Binds button actions in the registration view.
     * <p>
     * Associates the register button with the handleRegister method and the back button with navigation to the login scene.
     * </p>
     */
    private void bindActions() {
        view.getRegisterButton().setOnAction(event -> handleRegister());
        view.getBackToLoginButton().setOnAction(event -> navigator.goTo(SceneType.LOGIN));
        view.getMuteMenuMusicButton().setOnAction(event -> {
            menuMusicPlayer.toggleMenuMuted();
            syncMuteButtonWithPlayer();
        });
        syncMuteButtonWithPlayer();
    }

    /**
     * Synchronizes the mute button text with the menu music mute state.
     */
    public void syncMuteButtonWithPlayer() {
        boolean muted = menuMusicPlayer.isMenuMuted();
        view.getMuteMenuMusicButton().setText(muted ? "UNMUTE" : "MUTE");
    }

    /**
     * Resets the form and mute label when the register scene is shown.
     */
    public void prepareForShow() {
        view.clearForm();
        syncMuteButtonWithPlayer();
    }

    /**
     * Handles registration button action.
     * <p>
     * Validates all input fields (username, email, password confirmation, password strength), displays error messages if validation fails,
     * then appends the user to user.csv when valid.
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
            view.showError("Password must include upper, lower, number, and a special character (8+ chars).");
            return;
        }

        view.showInfo("Creating account...");
        view.getRegisterButton().setDisable(true);

        final String u = username;
        final String e = email;
        final String p = password;

        CompletableFuture.runAsync(() -> persistUser(e, u, p))
            .exceptionally(error -> {
                Platform.runLater(() -> {
                    view.getRegisterButton().setDisable(false);
                    view.showError("Registration failed unexpectedly.");
                });
                return null;
            });
    }

    /**
     * Ensures CSV exists, rejects duplicates, appends row. Runs off the JavaFX thread.
     * This method was implemented with assistance from Claude Haiku 4.5     
     * 
     * @param email user email to store
     * @param username user name to store
     * @param password raw password to append through the auth service path
     */

    private void persistUser(String email, String username, String password) {
        try {
            authService.ensureFileExists();
            if (authService.existsByUsernameOrEmail(username) || authService.existsByUsernameOrEmail(email)) {
                Platform.runLater(() -> {
                    view.getRegisterButton().setDisable(false);
                    view.showError("Username or email already exists.");
                });
                return;
            }
            authService.appendUser(email, username, password);
            Platform.runLater(() -> {
                view.getRegisterButton().setDisable(false);
                view.showInfo("Account created. Please log in.");
                navigator.goTo(SceneType.LOGIN);
            });
        } catch (IOException ex) {
            Platform.runLater(() -> {
                view.getRegisterButton().setDisable(false);
                view.showError("Could not save account. Try again.");
            });
        }
    }
}
