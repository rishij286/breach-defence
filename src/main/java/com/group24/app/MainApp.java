package com.group24.app;

import com.group24.app.controller.LoginController;
import com.group24.app.controller.RegisterController;
import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.view.AboutView;
import com.group24.app.view.HomeView;
import com.group24.app.view.LoginView;
import com.group24.app.view.RegisterView;
import com.group24.app.view.SettingsView;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        SceneNavigator navigator = new SceneNavigator(stage);

        LoginView loginView = new LoginView();
        RegisterView registerView = new RegisterView();
        new LoginController(loginView, navigator);
        new RegisterController(registerView, navigator);

        navigator.register(SceneType.LOGIN, loginView, "Login", 900, 600);
        navigator.register(SceneType.REGISTER, registerView, "Register", 900, 600);
        navigator.register(SceneType.HOME, new HomeView(navigator), "Home", 900, 600);
        navigator.register(SceneType.SETTINGS, new SettingsView(navigator), "Settings", 900, 600);
        navigator.register(SceneType.ABOUT, new AboutView(navigator), "About", 900, 600);

        navigator.goTo(SceneType.LOGIN);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
