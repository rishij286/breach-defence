package com.group24.app.view;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * The Home view of the Breach Defense application.
 * <p>
 * Displays the main application interface after login, with navigation to the
 * Settings scene.
 * </p>
 *
 * @version 1.0
 */
public class HomeView extends VBox {

    /**
     * Creates a new HomeView with the given navigator.
     *
     * @param navigator the scene navigator for handling scene transitions
     */
    public HomeView(SceneNavigator navigator) {
        setSpacing(16);
        setPadding(new Insets(24));
        setAlignment(Pos.CENTER);

        Label title = new Label("Home Scene");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");

        Label subtitle = new Label("This is a starter JavaFX app with multiple scenes.");
        subtitle.setStyle("-fx-font-size: 14px;");

        Button goToSettings = new Button("Go to Settings");
        goToSettings.setOnAction(event -> navigator.goTo(SceneType.SETTINGS));


        getChildren().addAll(title, subtitle, goToSettings);
    }
}
