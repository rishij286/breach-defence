package com.group24.app.navigation;

import java.util.EnumMap;
import java.util.Map;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Manages scene navigation and transitions in the JavaFX application.
 * <p>
 * SceneNavigator maintains a registry of scenes and handles switching between them.
 * It stores scene metadata (such as titles) in the scene properties for later retrieval.
 * </p>
 *
 * @version 1.0
 */
public class SceneNavigator {

    /** Key used to store scene title in scene properties. */
    private static final String TITLE_KEY = "title";

    /** The primary stage where scenes are displayed. */
    private final Stage stage;
    /** Registry of registered scenes by type. */
    private final Map<SceneType, Scene> scenes = new EnumMap<>(SceneType.class);

    /**
     * Creates a new SceneNavigator for the given stage.
     *
     * @param stage the primary Stage where scenes will be displayed
     */
    public SceneNavigator(Stage stage) {
        this.stage = stage;
    }

    /**
     * Registers a new scene with the navigator.
     * <p>
     * Stores the scene's root node along with metadata (title and dimensions) for later retrieval and display.
     * </p>
     *
     * @param sceneType the type of scene to register
     * @param root the root node (Parent) of the scene
     * @param title the title to display in the window
     * @param width the scene width in pixels
     * @param height the scene height in pixels
     */
    public void register(SceneType sceneType, Parent root, String title, double width, double height) {
        Scene scene = new Scene(root, width, height);
        scene.getProperties().put(TITLE_KEY, title);
        scenes.put(sceneType, scene);
    }

    /**
     * Navigates to the specified scene type.
     * <p>
     * Updates the stage with the scene's root, title, and dimensions. If the scene type is not registered,
     * an IllegalStateException is thrown.
     * </p>
     *
     * @param sceneType the type of scene to navigate to
     * @throws IllegalStateException if the scene type has not been registered
     */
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
