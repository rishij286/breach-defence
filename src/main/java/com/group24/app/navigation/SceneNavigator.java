package com.group24.app.navigation;

import java.util.EnumMap;
<<<<<<< HEAD
import java.util.Map;
=======
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import com.group24.app.service.MenuMusicPlayer;
>>>>>>> 0f4cec464a9a22e9857678caa1f61303f9dd0d5d

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

<<<<<<< HEAD
public class SceneNavigator {
    private static final String TITLE_KEY = "title";

    private final Stage stage;
    private final Map<SceneType, Scene> scenes = new EnumMap<>(SceneType.class);

    public SceneNavigator(Stage stage) {
        this.stage = stage;
    }

=======
/**
 * Manages scene navigation and transitions in the JavaFX application.
 * <p>
 * SceneNavigator maintains a registry of scenes and handles switching between them.
 * It stores scene metadata (such as titles) in the scene properties for later retrieval.
 * When a {@link MenuMusicPlayer} is supplied, it automatically starts menu music when
 * navigating to a menu scene (HOME, LOGIN, REGISTER, SETTINGS) and pauses it when
 * navigating to any other scene (e.g., a game scene).
 * </p>
 *
 * @version 1.1
 */
public class SceneNavigator {
    private static final String TITLE_KEY = "title";

    /**
     * The set of scenes considered "menu" scenes.
     * Music plays on these scenes and is paused on all others.
     */
    private static final Set<SceneType> MENU_SCENES = EnumSet.of(
        SceneType.HOME,
        SceneType.LOGIN,
        SceneType.REGISTER,
        SceneType.SETTINGS
    );

    private final Stage stage;
    private final Map<SceneType, Scene> scenes = new EnumMap<>(SceneType.class);
    private final MenuMusicPlayer musicPlayer;

    /**
     * Creates a new SceneNavigator for the given stage, with background music support.
     *
     * @param stage       the primary Stage where scenes will be displayed
     * @param musicPlayer the music player to use for menu scenes; must not be {@code null}
     */
    public SceneNavigator(Stage stage, MenuMusicPlayer musicPlayer) {
        this.stage = stage;
        this.musicPlayer = musicPlayer;
    }

    /**
     * Creates a new SceneNavigator for the given stage without music support.
     * <p>
     * Provided for backwards-compatibility (e.g., unit tests that do not supply a player).
     * </p>
     *
     * @param stage the primary Stage where scenes will be displayed
     */
    public SceneNavigator(Stage stage) {
        this(stage, new MenuMusicPlayer());
    }

    /**
     * Registers a new scene with the navigator.
     * <p>
     * Stores the scene's root node along with metadata (title and dimensions) for later retrieval and display.
     * </p>
     *
     * @param sceneType the type of scene to register
     * @param root      the root node (Parent) of the scene
     * @param title     the title to display in the window
     * @param width     the scene width in pixels
     * @param height    the scene height in pixels
     */
>>>>>>> 0f4cec464a9a22e9857678caa1f61303f9dd0d5d
    public void register(SceneType sceneType, Parent root, String title, double width, double height) {
        Scene scene = new Scene(root, width, height);
        scene.getProperties().put(TITLE_KEY, title);
        scenes.put(sceneType, scene);
    }

<<<<<<< HEAD
=======
    /**
     * Navigates to the specified scene type.
     * <p>
     * Updates the stage with the scene's root, title, and dimensions.
     * If the destination is a menu scene ({@link #MENU_SCENES}), menu music is started;
     * otherwise it is paused so it can resume when the user returns to a menu scene.
     * If the scene type is not registered, an {@link IllegalStateException} is thrown.
     * </p>
     *
     * @param sceneType the type of scene to navigate to
     * @throws IllegalStateException if the scene type has not been registered
     */
>>>>>>> 0f4cec464a9a22e9857678caa1f61303f9dd0d5d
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
<<<<<<< HEAD
=======

        // Start or pause music based on whether this is a menu scene.
        if (MENU_SCENES.contains(sceneType)) {
            musicPlayer.playMenuMusic();
        } else {
            musicPlayer.stopMenuMusic();
        }
>>>>>>> 0f4cec464a9a22e9857678caa1f61303f9dd0d5d
    }
}
