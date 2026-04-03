/**
 * Main entry point for the Breach Defense JavaFX application.
 *
 * <p>
 * Initializes the multi-scene application (Login, Register, Home, Gameplay, Settings, Tutorial),
 * CSV authentication, menu music via SceneNavigator, and launches the login flow.
 * </p>
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */

package com.group24.app;

import java.util.Objects;

import com.group24.app.controller.HomeController;
import com.group24.app.controller.LoginController;
import com.group24.app.controller.PlayerDashboardController;
import com.group24.app.controller.RegisterController;
import com.group24.app.controller.SettingsController;
import com.group24.app.controller.TutorialController;
import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.AudioSettingsPersistenceService;
import com.group24.app.service.CsvAuthService;
import com.group24.app.service.MenuMusicPlayer;
import com.group24.app.service.PlayerSession;
import com.group24.app.service.PowerUpSfxPlayer;
import com.group24.app.service.ProgressSaveService;
import com.group24.app.service.RuntimeAudioSettings;
import com.group24.app.view.GameplayScreen;
import com.group24.app.view.HomeView;
import com.group24.app.view.LoginView;
import com.group24.app.view.PlayerDashboardView;
import com.group24.app.view.RegisterView;
import com.group24.app.view.SettingsView;
import com.group24.app.view.TutorialView;

import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    /** Shared music player - disposed on application stop. */
    private MenuMusicPlayer menuMusicPlayer;

    private GameplayScreen gameplayScreen;

    /**
     * Starts the JavaFX application and initializes all scenes and controllers.
     *
     * <p>
     * This method orchestrates the complete application initialization: creates and wires all views,
     * controllers, and services together; registers all scenes with the navigator; and sets up
     * event handlers for gameplay, save operations, and scene transitions.
     * </p>
     *
     * @param stage the primary Stage provided by the JavaFX runtime
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    @Override
    public void start(Stage stage) {
        menuMusicPlayer = new MenuMusicPlayer();

        CsvAuthService authService = new CsvAuthService();
        authService.ensureFileExists();

        PlayerSession playerSession = new PlayerSession();
        SceneNavigator navigator = new SceneNavigator(stage, menuMusicPlayer, playerSession);
        ProgressSaveService progressSaveService = new ProgressSaveService();
        RuntimeAudioSettings runtimeAudioSettings = new RuntimeAudioSettings();
        AudioSettingsPersistenceService audioSettingsPersistenceService = new AudioSettingsPersistenceService();
        PowerUpSfxPlayer powerUpSfxPlayer = new PowerUpSfxPlayer();

        LoginView loginView = new LoginView();
        RegisterView registerView = new RegisterView();
        HomeView homeView = new HomeView();
        PlayerDashboardView playerDashboardView = new PlayerDashboardView();
        SettingsView settingsView = new SettingsView();
        TutorialView tutorialView = new TutorialView();
        gameplayScreen = new GameplayScreen();

        // Deferred: afterNavigate is set below after controllers are created.

        SettingsController settingsController =
            new SettingsController(
                settingsView,
                navigator,
                playerSession,
                progressSaveService,
                menuMusicPlayer,
                runtimeAudioSettings,
                audioSettingsPersistenceService,
                powerUpSfxPlayer,
                authService
            );
        TutorialController tutorialController = new TutorialController(tutorialView, navigator);

        PlayerDashboardController playerDashboardController =
            new PlayerDashboardController(playerDashboardView, navigator, authService, playerSession, progressSaveService,
                settingsController);
        HomeController homeController =
            new HomeController(homeView, navigator, playerSession, progressSaveService, gameplayScreen,
                playerDashboardController, settingsController, tutorialController, menuMusicPlayer);
        settingsController.setHomePrepareForShow(homeController::prepareForShow);
        LoginController loginController =
            new LoginController(loginView, navigator, authService, playerSession, progressSaveService,
                menuMusicPlayer, homeController::prepareForShow);
        RegisterController registerController =
            new RegisterController(registerView, navigator, authService, menuMusicPlayer);

        Objects.requireNonNull(loginController);
        Objects.requireNonNull(registerController);
        Objects.requireNonNull(homeController);
        Objects.requireNonNull(playerDashboardController);
        Objects.requireNonNull(settingsController);
        Objects.requireNonNull(tutorialController);

        navigator.setAfterNavigate(sceneType -> {
            if (sceneType == SceneType.GAMEPLAY) {
                gameplayScreen.notifyNavigatedToGameplay();
            } else if (sceneType == SceneType.PLAYER_DASHBOARD) {
                playerDashboardController.prepareForShow();
            } else if (sceneType == SceneType.HOME) {
                homeController.prepareForShow();
            } else if (sceneType == SceneType.LOGIN) {
                loginController.prepareForShow();
            } else if (sceneType == SceneType.REGISTER) {
                registerController.prepareForShow();
            }
        });

        gameplayScreen.bindPlayerSession(playerSession);
        gameplayScreen.bindPowerUpSfxPlayer(powerUpSfxPlayer);
        gameplayScreen.setEndlessGameOverHomeAction(() -> {
            playerSession.recordGameplaySnapshot(gameplayScreen.getState());
            progressSaveService.save(playerSession);
            navigator.goTo(SceneType.HOME);
        });

        gameplayScreen.getSaveButton().setOnAction(event -> {
            playerSession.recordGameplaySnapshot(gameplayScreen.getState());
            progressSaveService.save(playerSession);
        });

        gameplayScreen.getCompleteLevelSaveButton().setOnAction(event -> {
            playerSession.recordGameplaySnapshot(gameplayScreen.getState());
            progressSaveService.save(playerSession);
            gameplayScreen.startDemoMode();
            gameplayScreen.hidePauseOverlay();
            navigator.goTo(SceneType.HOME);
        });

        gameplayScreen.getExitButton().setOnAction(event -> {
            playerSession.recordGameplaySnapshot(gameplayScreen.getState());
            progressSaveService.save(playerSession);
            gameplayScreen.startDemoMode();
            navigator.goTo(SceneType.HOME);
        });
        gameplayScreen.getPauseExitButton().setOnAction(event -> {
            playerSession.recordGameplaySnapshot(gameplayScreen.getState());
            progressSaveService.save(playerSession);
            gameplayScreen.startDemoMode();
            gameplayScreen.hidePauseOverlay();
            navigator.goTo(SceneType.HOME);
        });
        gameplayScreen.getPauseSettingsButton().setOnAction(event -> {
            playerSession.recordGameplaySnapshot(gameplayScreen.getState());
            progressSaveService.save(playerSession);
            gameplayScreen.hidePauseOverlay(false);
            settingsController.prepareForShow();
            navigator.goTo(SceneType.SETTINGS);
        });

        navigator.setSessionExpiredSaveHook(() -> {
            if (navigator.getCurrentSceneType() == SceneType.GAMEPLAY) {
                playerSession.recordGameplaySnapshot(gameplayScreen.getState());
                progressSaveService.save(playerSession);
                gameplayScreen.startDemoMode();
            }
        });

        navigator.register(SceneType.LOGIN, loginView, "Login", 1280, 820);
        navigator.register(SceneType.REGISTER, registerView, "Register", 1280, 820);
        navigator.register(SceneType.HOME, homeView, "Home", 1280, 820);
        navigator.register(SceneType.PLAYER_DASHBOARD, playerDashboardView, "Player Dashboard", 1280, 820);
        navigator.register(SceneType.GAMEPLAY, gameplayScreen, "Breach Defense", 1280, 820);
        navigator.register(SceneType.SETTINGS, settingsView, "Settings", 1280, 820);
        navigator.register(SceneType.TUTORIAL, tutorialView, "Tutorial", 1280, 820);

        navigator.goTo(SceneType.LOGIN);
    }

    /**
     * Cleans up application resources when the application is closing.
     *
     * <p>
     * Disposes audio resources from the gameplay screen and menu music player to ensure
     * proper cleanup of native audio resources before application termination.
     * </p>
     */
    @Override
    public void stop() {
        if (gameplayScreen != null) {
            gameplayScreen.disposeAudioResources();
        }
        if (menuMusicPlayer != null) {
            menuMusicPlayer.dispose();
        }
    }

    /**
     * Application entry point.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
