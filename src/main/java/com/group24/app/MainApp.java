package com.group24.app;
import java.util.Objects;

import com.group24.app.controller.HomeController;
import com.group24.app.service.CsvAuthService;
import com.group24.app.controller.LoginController;
import com.group24.app.controller.RegisterController;
import com.group24.app.controller.SettingsController;
import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.MenuMusicPlayer;
import com.group24.app.view.GameplayScreen;
import com.group24.app.view.HomeView;
import com.group24.app.view.LoginView;
import com.group24.app.view.RegisterView;
import com.group24.app.view.SettingsView;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main entry point for the Breach Defense JavaFX application.
 * <p>
 * This class initializes the multi-scene application, registers all available scenes (Login, Register, Home, Settings, About),
 * sets up their controllers, and launches the authentication flow. A {@link MenuMusicPlayer} is created here
 * and shared via the {@link SceneNavigator} so that menu music plays globally across all menu scenes.
 * </p>
 * @version 1.1
 */
public class MainApp extends Application {

    /** Shared music player – kept as a field so it can be disposed on application stop. */
    private MenuMusicPlayer menuMusicPlayer;

    /**
     * Starts the JavaFX application and initializes all scenes and controllers.
     * <p>
     * Creates a {@link MenuMusicPlayer} and a {@link SceneNavigator} to manage scene transitions,
     * instantiates all views (Login, Register, Home, Settings), binds their controllers, and
     * displays the Home scene as the entry point. Menu music starts automatically on the first scene.
     * </p>
     *
     * @param stage the primary Stage provided by the JavaFX runtime
     */
    @Override
    public void start(Stage stage) {
        // Initialise background music before the navigator so it is ready on the first scene.
        menuMusicPlayer = new MenuMusicPlayer();
        SceneNavigator navigator = new SceneNavigator(stage, menuMusicPlayer);

        CsvAuthService authService = new CsvAuthService();
        authService.ensureFileExists();

        // Create all views
        LoginView loginView = new LoginView();
        RegisterView registerView = new RegisterView();
        HomeView homeView = new HomeView();
        SettingsView settingsView = new SettingsView();
        GameplayScreen gameplayScreen = new GameplayScreen();

        // Create all controllers with their respective views and navigator
        LoginController loginController = new LoginController(loginView, navigator, authService);
        RegisterController registerController = new RegisterController(registerView, navigator);
        HomeController homeController = new HomeController(homeView, navigator);
        SettingsController settingsController = new SettingsController(settingsView, navigator);

        // Controllers are constructed for side-effects (event binding); this keeps intent explicit.
        Objects.requireNonNull(loginController);
        Objects.requireNonNull(registerController);
        Objects.requireNonNull(homeController);
        Objects.requireNonNull(settingsController);

        gameplayScreen.getExitButton().setOnAction(event -> navigator.goTo(SceneType.HOME));
        gameplayScreen.getPauseExitButton().setOnAction(event -> {
            gameplayScreen.hidePauseOverlay();
            navigator.goTo(SceneType.HOME);
        });
        gameplayScreen.getPauseSettingsButton().setOnAction(event -> {
            gameplayScreen.hidePauseOverlay();
            navigator.goTo(SceneType.SETTINGS);
        });

        // Register all scenes with the navigator
        navigator.register(SceneType.LOGIN, loginView, "Login", 900, 600);
        navigator.register(SceneType.REGISTER, registerView, "Register", 900, 600);
        navigator.register(SceneType.HOME, homeView, "Home", 900, 600);
        navigator.register(SceneType.GAMEPLAY, gameplayScreen, "Gameplay Demo", 1280, 820);
        navigator.register(SceneType.SETTINGS, settingsView, "Settings", 900, 600);

        navigator.goTo(SceneType.LOGIN);

    }

    /**
     * Called by the JavaFX runtime when the application is shutting down.
     * <p>
     * Disposes the {@link MenuMusicPlayer} to release all media resources cleanly.
     * </p>
     */
    @Override
    public void stop() {
        if (menuMusicPlayer != null) {
            menuMusicPlayer.dispose();
        }
    }

    /**
     * The main method that serves as the entry point for the application.
     * <p>
     * Initializes and launches the JavaFX application.
     * </p>
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
