package com.group24.app;
import com.group24.app.controller.LoginController;
import com.group24.app.controller.RegisterController;
import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.CsvAuthService;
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
 * sets up their controllers, and launches the authentication flow.
 * </p>
 * @version 1.0
 */
public class MainApp extends Application {

    /**
     * Starts the JavaFX application and initializes all scenes and controllers.
     * <p>
     * Creates a SceneNavigator to manage scene transitions, instantiates a CsvAuthService for
     * CSV-based authentication (team account and registered users), ensures the users.csv file
     * exists with the team account, instantiates all views (Login, Register, Home, Settings, About),
     * binds their respective controllers with the auth service, and displays the Login scene as
     * the entry point.
     * </p>
     *
     * @param stage the primary Stage provided by the Java FX runtime
     */
    @Override
    public void start(Stage stage) {
        SceneNavigator navigator = new SceneNavigator(stage);
        CsvAuthService authService = new CsvAuthService();
        authService.ensureFileExists();

        LoginView loginView = new LoginView();
        RegisterView registerView = new RegisterView();
        new LoginController(loginView, navigator, authService);
        new RegisterController(registerView, navigator, authService);

        navigator.register(SceneType.LOGIN, loginView, "Login", 900, 600);
        navigator.register(SceneType.REGISTER, registerView, "Register", 900, 600);
        navigator.register(SceneType.HOME, new HomeView(navigator), "Home", 900, 600);
        navigator.register(SceneType.SETTINGS, new SettingsView(navigator), "Settings", 900, 600);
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
