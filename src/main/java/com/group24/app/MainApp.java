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

import java.nio.file.Files;
import java.nio.file.Path;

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
        Path csvPath = resolveUsersCsvPath();
        System.err.println("[CsvAuth] Reading users.csv from: " + csvPath.toAbsolutePath());
        CsvAuthService authService = new CsvAuthService(csvPath);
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

    /**
     * Resolves users.csv path to the project root (directory containing pom.xml).
     * Prioritizes user.dir when it contains pom.xml (typical for IDE runs), then
     * falls back to class-location-based resolution. Never uses target/ subdirs.
     */
    private static Path resolveUsersCsvPath() {
        Path userDir = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        if (Files.exists(userDir.resolve("pom.xml")) && !userDir.toString().contains("target")) {
            return userDir.resolve("users.csv");
        }
        try {
            Path classPath = Path.of(MainApp.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI()).toAbsolutePath().normalize();
            Path current = classPath;
            for (int i = 0; i < 10; i++) {
                if (Files.exists(current.resolve("pom.xml"))) {
                    Path resolved = current.resolve("users.csv");
                    if (!current.toString().contains("target")) {
                        return resolved;
                    }
                }
                Path parent = current.getParent();
                if (parent == null || parent.equals(current)) {
                    break;
                }
                current = parent;
            }
        } catch (Exception ignored) {
        }
        return userDir.resolve("users.csv");
    }
}
