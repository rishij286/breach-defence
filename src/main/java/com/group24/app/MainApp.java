package com.group24.app;
import java.util.Objects;

import com.group24.app.controller.HomeController;
import com.group24.app.controller.LoginController;
import com.group24.app.controller.PlayerDashboardController;
import com.group24.app.controller.RegisterController;
import com.group24.app.controller.SettingsController;
import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.view.HomeView;
import com.group24.app.view.LoginView;
import com.group24.app.view.PlayerDashboardView;
import com.group24.app.view.RegisterView;
import com.group24.app.view.SettingsView;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main entry point for the Breach Defense JavaFX application.
 * <p>
 * This class initializes the multi-scene application, registers all available scenes (Login, Register, Home, Settings, About),
 * sets up their controllers, and launches the authentication flow.
 * </p>
 * @version 1.0
 */
public class MainApp extends Application {

    /**
     * Starts the JavaFX application and initializes all scenes and controllers.
     * <p>
     * Creates a SceneNavigator to manage scene transitions, instantiates all views (Login, Register, Home, Settings, About),
     * binds their respective controllers, and displays the Login scene as the entry point.
     * </p>
     *
     * @param stage the primary Stage provided by the Java FX runtime
     */
    @Override
    public void start(Stage stage) {
        SceneNavigator navigator = new SceneNavigator(stage);

        // Create all views
        LoginView loginView = new LoginView();
        RegisterView registerView = new RegisterView();
        HomeView homeView = new HomeView();
        SettingsView settingsView = new SettingsView();
        PlayerDashboardView playerDashboardView = new PlayerDashboardView();

        // Create all controllers with their respective views and navigator
        LoginController loginController = new LoginController(loginView, navigator);
        RegisterController registerController = new RegisterController(registerView, navigator);
        HomeController homeController = new HomeController(homeView, navigator);
        SettingsController settingsController = new SettingsController(settingsView, navigator);
        PlayerDashboardController playerDashboardController = new PlayerDashboardController(playerDashboardView, navigator);

        // Controllers are constructed for side-effects (event binding); this keeps intent explicit.
        Objects.requireNonNull(loginController);
        Objects.requireNonNull(registerController);
        Objects.requireNonNull(homeController);
        Objects.requireNonNull(settingsController);
        Objects.requireNonNull(playerDashboardController);

        // Register all scenes with the navigator
        navigator.register(SceneType.LOGIN, loginView, "Login", 900, 600);
        navigator.register(SceneType.REGISTER, registerView, "Register", 900, 600);
        navigator.register(SceneType.HOME, homeView, "Home", 900, 600);
        navigator.register(SceneType.SETTINGS, settingsView, "Settings", 900, 600);
        navigator.register(SceneType.PLAYER_DASHBOARD, playerDashboardView, "Player Dashboard", 900, 600);

        navigator.goTo(SceneType.LOGIN);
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
