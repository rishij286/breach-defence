package com.group24.app.view;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * The Settings view of the Breach Defense application.
 * <p>
 * Provides a settings interface where users can modify application preferences and settings.
 * Includes navigation buttons to access other scenes (Home and About).
 * </p>
 * @version 1.0
 */
public class SettingsView extends VBox {
    /**
     * Creates a new SettingsView.
     *
     * @param navigator the scene navigator for handling scene transitions
     */
    public SettingsView(SceneNavigator navigator) {
        setSpacing(14);
        setPadding(new Insets(24));
        setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Settings Scene");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Example setting: username");
        usernameField.setMaxWidth(320);

        Button saveButton = new Button("Save (placeholder)");
        saveButton.setOnAction(event -> System.out.println("Save clicked for: " + usernameField.getText()));

        Button backHome = new Button("Back to Home");
        backHome.setOnAction(event -> navigator.goTo(SceneType.HOME));

        getChildren().addAll(title, usernameField, saveButton, backHome);
    }
}
