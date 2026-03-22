package com.group24.app.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * The Settings view of the Breach Defense application.
 * <p>
 * Provides a settings interface where users can modify application preferences.
 * Exposes controls for controller binding to keep MVC separation.
 * </p>
 */
public class SettingsView extends VBox {

    private final TextField usernameField;
    private final Button saveButton;
    private final Button backHomeButton;
    private final Label statusLabel;

    /**
     * Creates a new SettingsView.
     */
    public SettingsView() {
        setSpacing(14);
        setPadding(new Insets(24));
        setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Settings Scene");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        usernameField = new TextField();
        usernameField.setPromptText("Example setting: username");
        usernameField.setMaxWidth(320);

        saveButton = new Button("Save Settings");
        backHomeButton = new Button("Back to Home");

        statusLabel = new Label("");
        statusLabel.setStyle("-fx-text-fill: #00FFD1;");

        getChildren().addAll(title, usernameField, saveButton, backHomeButton, statusLabel);
    }

    public TextField getUsernameField() {
        return usernameField;
    }

    public Button getSaveButton() {
        return saveButton;
    }

    public Button getBackHomeButton() {
        return backHomeButton;
    }

    public void showInfo(String message) {
        statusLabel.setText(message);
    }
}
