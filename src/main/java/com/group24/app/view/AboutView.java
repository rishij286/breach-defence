package com.group24.app.view;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class AboutView extends VBox {
    public AboutView(SceneNavigator navigator) {
        setSpacing(12);
        setPadding(new Insets(24));
        setAlignment(Pos.CENTER);

        Label title = new Label("About Scene");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label description = new Label(
            "Use this scene for credits, app info, or project details.\n"
                + "Replace this with your actual content."
        );
        description.setStyle("-fx-font-size: 14px;");

        Button backHome = new Button("Back to Home");
        backHome.setOnAction(event -> navigator.goTo(SceneType.HOME));

        Button goToSettings = new Button("Go to Settings");
        goToSettings.setOnAction(event -> navigator.goTo(SceneType.SETTINGS));

        getChildren().addAll(title, description, backHome, goToSettings);
    }
}
