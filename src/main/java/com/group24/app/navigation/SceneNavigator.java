package com.group24.app.navigation;

import java.util.EnumMap;
import java.util.Map;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneNavigator {
    private static final String TITLE_KEY = "title";

    private final Stage stage;
    private final Map<SceneType, Scene> scenes = new EnumMap<>(SceneType.class);

    public SceneNavigator(Stage stage) {
        this.stage = stage;
    }

    public void register(SceneType sceneType, Parent root, String title, double width, double height) {
        Scene scene = new Scene(root, width, height);
        scene.getProperties().put(TITLE_KEY, title);
        scenes.put(sceneType, scene);
    }

    public void goTo(SceneType sceneType) {
        Scene scene = scenes.get(sceneType);
        if (scene == null) {
            throw new IllegalStateException("Scene not registered: " + sceneType);
        }

        stage.setScene(scene);
        Object title = scene.getProperties().get(TITLE_KEY);
        if (title instanceof String string) {
            stage.setTitle(string);
        }
        stage.show();
    }
}
