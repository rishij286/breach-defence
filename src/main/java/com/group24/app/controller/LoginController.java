/**
 * Handles login validation, session setup, and navigation to the home screen.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.controller;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.CsvAuthService;
import com.group24.app.service.MenuMusicPlayer;
import com.group24.app.service.PlayerSession;
import com.group24.app.service.ProgressSaveService;
import com.group24.app.view.LoginView;

/**
 * Controller for the Login view.
 * <p>
 * Manages user interactions in the login scene, including input validation and
 * CSV-based authentication. Only navigates to Home when credentials match a user
 * stored in user.csv.
 * </p>
 *
 * @version 1.0
 */
public class LoginController {

    private final LoginView view;
    private final SceneNavigator navigator;
    private final CsvAuthService authService;
    private final PlayerSession playerSession;
    private final ProgressSaveService progressSaveService;
    private final Runnable homePrepareForShow;
    private final MenuMusicPlayer menuMusicPlayer;

    /**
     * Creates a new LoginController and binds view actions.
     *
     * @param view the Login view to control
     * @param navigator the scene navigator for handling transitions
     * @param authService the CSV auth service for validating credentials
     * @param playerSession session state for the logged-in user and progress saves
     * @param progressSaveService loads persisted progress on login
     * @param menuMusicPlayer shared menu music for mute control on this screen
     * @param homePrepareForShow refreshes home when login succeeds
     */
    public LoginController(LoginView view, SceneNavigator navigator, CsvAuthService authService,
                           PlayerSession playerSession, ProgressSaveService progressSaveService,
                           MenuMusicPlayer menuMusicPlayer, Runnable homePrepareForShow) {
        this.view = view;
        this.navigator = navigator;
        this.authService = authService;
        this.playerSession = playerSession;
        this.progressSaveService = progressSaveService;
        this.menuMusicPlayer = menuMusicPlayer;
        this.homePrepareForShow = homePrepareForShow;
        bindActions();
    }

    /**
     * Binds button actions in the login view.
     * <p>
     * Associates the login button with {@link #handleLogin()} and the create account button
     * with navigation to the registration scene.
     * </p>
     */
    private void bindActions() {
        view.getLoginButton().setOnAction(event -> handleLogin());
        view.getCreateAccountButton().setOnAction(event -> navigator.goTo(SceneType.REGISTER));
        view.getMuteMenuMusicButton().setOnAction(event -> {
            menuMusicPlayer.toggleMenuMuted();
            syncMuteButtonWithPlayer();
        });
        syncMuteButtonWithPlayer();
    }

    /**
     * Keeps the mute control label in sync with {@link #MenuMusicPlayer()} (e.g. after scene navigation).
     */
    public void syncMuteButtonWithPlayer() {
        boolean muted = menuMusicPlayer.isMenuMuted();
        view.getMuteMenuMusicButton().setText(muted ? "UNMUTE" : "MUTE");
    }

    /**
     * Resets the form and mute label when the login scene is shown.
     */
    public void prepareForShow() {
        view.clearForm();
        syncMuteButtonWithPlayer();
    }

    /**
     * Handles login button action.
     * <p>
     * Validates username/email and password against user.csv. Navigates to Home
     * only when credentials match; otherwise shows an error.
     * </p>
     *
     * This method was implemented with assistance from Claude Haiku 4.5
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
            view.showError("User is not registered.");
            return;
        }

        String canonicalIdentity = authService.resolveCanonicalIdentity(usernameOrEmail);
        if (canonicalIdentity == null || canonicalIdentity.isBlank()) {
            canonicalIdentity = usernameOrEmail;
        }
        playerSession.setLoggedInUser(canonicalIdentity);
        authService.lookupProfile(canonicalIdentity)
            .ifPresent(p -> playerSession.setLoggedInEmail(p.email()));
        ProgressSaveService.LoadedProgress loaded =
            progressSaveService.loadProgressWithStem(canonicalIdentity, usernameOrEmail);
        playerSession.setProgressStorageStem(loaded.storageStem());
        playerSession.applyLoadedProgress(loaded.snapshot());
        if (homePrepareForShow != null) {
            homePrepareForShow.run();
        }
        navigator.startSessionTimer();
        navigator.goTo(SceneType.HOME);
    }
}
