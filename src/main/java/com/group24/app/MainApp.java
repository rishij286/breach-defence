package com.group24.app;

import java.util.Objects;

import com.group24.app.controller.HomeController;
import com.group24.app.controller.LoginController;
import com.group24.app.controller.PlayerDashboardController;
import com.group24.app.controller.RegisterController;
import com.group24.app.controller.NotificationsController;
import com.group24.app.controller.ProfileController;
import com.group24.app.controller.SettingsController;
import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.CsvAuthService;
import com.group24.app.service.MenuMusicPlayer;
import com.group24.app.view.GameplayScreen;
import com.group24.app.view.HomeView;
import com.group24.app.view.LoginView;
import com.group24.app.view.PlayerDashboardView;
import com.group24.app.view.NotificationsView;
import com.group24.app.view.RegisterView;
import com.group24.app.view.ProfileView;
import com.group24.app.view.SettingsView;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main entry point for the Breach Defense JavaFX application.
 * <p>
 * Initializes the multi-scene application (Login, Register, Home, Gameplay, Settings, Player Dashboard),
 * CSV authentication, menu music via {@link SceneNavigator}, and launches the login flow.
 * </p>
 *
 * @version 1.1
 */
public class MainApp extends Application {

    /** Shared music player – disposed on application stop. */
    private MenuMusicPlayer menuMusicPlayer;

    /**
     * Starts the JavaFX application and initializes all scenes and controllers.
     *
     * @param stage the primary Stage provided by the JavaFX runtime
     */
    @Override
    public void start(Stage stage) {
        menuMusicPlayer = new MenuMusicPlayer();
        SceneNavigator navigator = new SceneNavigator(stage, menuMusicPlayer);

        CsvAuthService authService = new CsvAuthService();
        authService.ensureFileExists();

        LoginView loginView = new LoginView();
        RegisterView registerView = new RegisterView();
        HomeView homeView = new HomeView();
        SettingsView settingsView = new SettingsView();
        GameplayScreen gameplayScreen = new GameplayScreen();
        PlayerDashboardView playerDashboardView = new PlayerDashboardView();
        ProfileView profileView = new ProfileView();
        NotificationsView notificationsView = new NotificationsView();

        LoginController loginController = new LoginController(loginView, navigator, authService);
        RegisterController registerController = new RegisterController(registerView, navigator, authService);
        HomeController homeController = new HomeController(homeView, navigator);
        SettingsController settingsController = new SettingsController(settingsView, navigator);
        PlayerDashboardController playerDashboardController =
            new PlayerDashboardController(playerDashboardView, navigator);
        ProfileController profileController = new ProfileController(profileView, navigator);
        NotificationsController notificationsController =
            new NotificationsController(notificationsView, navigator);

        Objects.requireNonNull(loginController);
        Objects.requireNonNull(registerController);
        Objects.requireNonNull(homeController);
        Objects.requireNonNull(settingsController);
        Objects.requireNonNull(playerDashboardController);

        gameplayScreen.getExitButton().setOnAction(event -> navigator.goTo(SceneType.HOME));
        gameplayScreen.getPauseExitButton().setOnAction(event -> {
            gameplayScreen.hidePauseOverlay();
            navigator.goTo(SceneType.HOME);
        });
        gameplayScreen.getPauseSettingsButton().setOnAction(event -> {
            gameplayScreen.hidePauseOverlay();
            navigator.goTo(SceneType.SETTINGS);
        });
        Objects.requireNonNull(profileController);

        navigator.register(SceneType.LOGIN, loginView, "Login", 900, 600);
        navigator.register(SceneType.REGISTER, registerView, "Register", 900, 600);
        navigator.register(SceneType.HOME, homeView, "Home", 900, 600);
        navigator.register(SceneType.GAMEPLAY, gameplayScreen, "Gameplay Demo", 1280, 820);
        navigator.register(SceneType.SETTINGS, settingsView, "Settings", 900, 600);
        navigator.register(SceneType.PLAYER_DASHBOARD, playerDashboardView, "Player Dashboard", 900, 600);
        navigator.register(SceneType.PROFILE, profileView, "Profile", 900, 600);
        navigator.register(SceneType.NOTIFICATIONS, notificationsView, "Notifications", 900, 600);

        navigator.goTo(SceneType.LOGIN);
    }

    @Override
    public void stop() {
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
