package com.group24.app.navigation;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import com.group24.app.service.MenuMusicPlayer;

import javafx.beans.InvalidationListener;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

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
        SceneType.PLAYER_DASHBOARD,
        SceneType.LOGIN,
        SceneType.REGISTER,
        SceneType.SETTINGS,
        SceneType.TUTORIAL
    );

    private static final double GLOBAL_WIDTH = 1280;
    private static final double GLOBAL_HEIGHT = 820;

    private final Stage stage;
    private final Map<SceneType, Scene> scenes = new EnumMap<>(SceneType.class);
    private final MenuMusicPlayer musicPlayer;
    private boolean stageInitialized;
    private SceneType currentSceneType;
    private SceneType previousSceneType;

    /**
     * @return the primary stage used for navigation
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * @return the scene type currently shown, or {@code null} before the first navigation
     */
    public SceneType getCurrentSceneType() {
        return currentSceneType;
    }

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
     * @param designWidth  the design width of the content in pixels
     * @param designHeight the design height of the content in pixels
     */
    public void register(SceneType sceneType, Parent root, String title, double designWidth, double designHeight) {
        if (root instanceof Region region) {
            region.setMinSize(designWidth, designHeight);
            region.setMaxSize(designWidth, designHeight);
            region.setPrefSize(designWidth, designHeight);
        }

        StackPane scaleWrapper = new StackPane(root);
        scaleWrapper.setStyle("-fx-background-color: #050A0F;");
        scaleWrapper.setAlignment(Pos.CENTER);

        InvalidationListener scaleListener = obs -> {
            double w = scaleWrapper.getWidth();
            double h = scaleWrapper.getHeight();
            if (w > 0 && h > 0) {
                double s = Math.min(w / designWidth, h / designHeight);
                root.setScaleX(s);
                root.setScaleY(s);
            }
        };
        scaleWrapper.widthProperty().addListener(scaleListener);
        scaleWrapper.heightProperty().addListener(scaleListener);

        Scene scene = new Scene(scaleWrapper, designWidth, designHeight);
        scene.getProperties().put(TITLE_KEY, title);
        scenes.put(sceneType, scene);
    }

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
    public void goTo(SceneType sceneType) {
        Scene scene = scenes.get(sceneType);
        if (scene == null) {
            throw new IllegalStateException("Scene not registered: " + sceneType);
        }

        // Track immediate navigation history for context-aware back behavior.
        if (currentSceneType != sceneType) {
            previousSceneType = currentSceneType;
            currentSceneType = sceneType;
        }

        stage.setScene(scene);
        Object title = scene.getProperties().get(TITLE_KEY);
        if (title instanceof String string) {
            stage.setTitle(string);
        }
        if (!stageInitialized) {
            stage.setWidth(GLOBAL_WIDTH);
            stage.setHeight(GLOBAL_HEIGHT);
            stage.setMinWidth(800);
            stage.setMinHeight(520);
            stageInitialized = true;
        }
        stage.show();

        // Start or pause music based on whether this is a menu scene.
        if (MENU_SCENES.contains(sceneType)) {
            musicPlayer.playMenuMusic();
        } else {
            musicPlayer.stopMenuMusic();
        }
    }

    /**
     * Navigates to the previously visited scene when available, otherwise to a fallback scene.
     *
     * @param fallback scene to use when no previous scene exists
     */
    public void goBackOr(SceneType fallback) {
        SceneType target = previousSceneType != null ? previousSceneType : fallback;
        goTo(target);
    }
}
