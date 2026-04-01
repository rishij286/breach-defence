package com.group24.app.navigation;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import com.group24.app.service.MenuMusicPlayer;
import com.group24.app.service.PlayerSession;

import javafx.animation.Animation;
import javafx.application.Platform;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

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
    private final PlayerSession playerSession;
    private final Map<SceneType, Label> sessionTimerLabels = new EnumMap<>(SceneType.class);
    private final Map<SceneType, HBox> sessionTimerBars = new EnumMap<>(SceneType.class);
    private Timeline sessionTicker;
    private long sessionStartEpochMs;
    /** After expiry we navigate home once; reset on {@link #startSessionTimer()} / {@link #stopSessionTimer()}. */
    private boolean sessionLimitHandled;
    /** Invoked once when session time hits zero (e.g. save gameplay) before navigating home. */
    private Runnable sessionExpiredSaveHook;
    /** True after session expiry until {@link #stopSessionTimer()} or a new {@link #startSessionTimer()}. */
    private volatile boolean sessionPlayBlocked;
    private boolean stageInitialized;
    private SceneType currentSceneType;
    private SceneType previousSceneType;

    /** Optional hook after each successful navigation (e.g. resume gameplay-only audio). */
    private Consumer<SceneType> afterNavigate;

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
    public SceneNavigator(Stage stage, MenuMusicPlayer musicPlayer, PlayerSession playerSession) {
        this.stage = stage;
        this.musicPlayer = musicPlayer;
        this.playerSession = playerSession;
    }

    /**
     * @param playerSession may be {@code null} (session timer hidden)
     */
    public SceneNavigator(Stage stage, MenuMusicPlayer musicPlayer) {
        this(stage, musicPlayer, null);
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
        this(stage, new MenuMusicPlayer(), null);
    }

    /**
     * Starts the visible session countdown from {@link PlayerSession#getSessionTimeLimit()}.
     * Call after successful authentication.
     */
    public void startSessionTimer() {
        sessionPlayBlocked = false;
        sessionStartEpochMs = System.currentTimeMillis();
        sessionLimitHandled = false;
        if (sessionTicker == null) {
            sessionTicker = new Timeline(new KeyFrame(Duration.seconds(1), e -> refreshSessionTimerText()));
            sessionTicker.setCycleCount(Animation.INDEFINITE);
        }
        refreshSessionTimerText();
        sessionTicker.play();
        refreshSessionTimerBarsVisibility();
    }

    /**
     * Stops and clears the session clock (e.g. on logout).
     */
    public void stopSessionTimer() {
        sessionPlayBlocked = false;
        sessionStartEpochMs = 0;
        sessionLimitHandled = false;
        if (sessionTicker != null) {
            sessionTicker.stop();
        }
        for (Label label : sessionTimerLabels.values()) {
            label.setText("");
            resetTimerLabelStyle(label);
        }
        hideAllSessionTimerBars();
    }

    private static void resetTimerLabelStyle(Label label) {
        label.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #46E6FF;");
    }

    private static void warnTimerLabelStyle(Label label) {
        label.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #FF4D6D;");
    }

    /**
     * Parses saved session limit strings (same as Settings combo / progress JSON).
     */
    private static int sessionLimitSeconds(PlayerSession session) {
        if (session == null) {
            return 30 * 60;
        }
        String raw = session.getSessionTimeLimit();
        if (raw == null || raw.isBlank()) {
            return 30 * 60;
        }
        String v = raw.trim();
        if ("60 minutes".equals(v)) {
            return 60 * 60;
        }
        if ("90 minutes".equals(v)) {
            return 90 * 60;
        }
        if ("30 minutes".equals(v)) {
            return 30 * 60;
        }
        return 30 * 60;
    }

    private void refreshSessionTimerText() {
        if (sessionStartEpochMs <= 0) {
            return;
        }
        int limitSec = sessionLimitSeconds(playerSession);
        long elapsedSec = (System.currentTimeMillis() - sessionStartEpochMs) / 1000L;
        long remainingSec = Math.max(0, limitSec - elapsedSec);
        long h = remainingSec / 3600;
        long m = (remainingSec % 3600) / 60;
        long s = remainingSec % 60;
        String text = String.format("Time left %02d:%02d:%02d", h, m, s);
        boolean urgent = remainingSec <= 5 * 60 && remainingSec > 0;
        boolean expired = remainingSec == 0;
        for (Label label : sessionTimerLabels.values()) {
            label.setText(text);
            if (expired || urgent) {
                warnTimerLabelStyle(label);
            } else {
                resetTimerLabelStyle(label);
            }
        }
        if (expired && !sessionLimitHandled) {
            sessionLimitHandled = true;
            onSessionTimeExpired();
        }
    }

    private void onSessionTimeExpired() {
        Platform.runLater(() -> {
            Runnable hook = sessionExpiredSaveHook;
            if (hook != null) {
                try {
                    hook.run();
                } catch (RuntimeException ignored) {
                    // Best-effort save; still enforce session end.
                }
            }
            sessionPlayBlocked = true;
            if (scenes.containsKey(SceneType.HOME)) {
                goTo(SceneType.HOME);
            }
            Alert a = new Alert(AlertType.INFORMATION);
            a.setTitle("Session limit");
            a.setHeaderText("Session time limit reached");
            a.setContentText("You have used your allowed session time for this login. Log out and sign in again to play.");
            Stage owner = stage;
            if (owner != null) {
                a.initOwner(owner);
            }
            a.show();
        });
    }

    /**
     * Runs on the JavaFX thread when session time reaches zero, before navigating home (e.g. snapshot + save).
     */
    public void setSessionExpiredSaveHook(Runnable hook) {
        this.sessionExpiredSaveHook = hook;
    }

    /**
     * After session expiry, starting gameplay is blocked until logout clears the timer.
     */
    public boolean isSessionPlayBlocked() {
        return sessionPlayBlocked;
    }

    private void hideAllSessionTimerBars() {
        for (HBox bar : sessionTimerBars.values()) {
            bar.setVisible(false);
            bar.setManaged(false);
        }
    }

    private void refreshSessionTimerBarsVisibility() {
        hideAllSessionTimerBars();
        if (currentSceneType == null) {
            return;
        }
        boolean show = sessionStartEpochMs > 0
            && playerSession != null
            && playerSession.getLoggedInUser() != null
            && !playerSession.getLoggedInUser().isBlank()
            && currentSceneType != SceneType.LOGIN
            && currentSceneType != SceneType.REGISTER;
        if (show) {
            HBox bar = sessionTimerBars.get(currentSceneType);
            if (bar != null) {
                bar.setVisible(true);
                bar.setManaged(true);
            }
        }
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
            region.setMinSize(800, 520);
            region.setPrefSize(designWidth, designHeight);
            region.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        }

        Label timerLabel = new Label("");
        timerLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #46E6FF;");
        HBox timerBar = new HBox(timerLabel);
        timerBar.setPadding(new Insets(4, 14, 4, 14));
        timerBar.setStyle("-fx-background-color: rgba(5,10,15,0.92); -fx-border-color: rgba(0,255,209,0.25);"
            + "-fx-border-width: 0 0 1 0;");
        timerBar.setVisible(false);
        timerBar.setManaged(false);
        sessionTimerLabels.put(sceneType, timerLabel);
        sessionTimerBars.put(sceneType, timerBar);

        BorderPane shell = new BorderPane();
        shell.setTop(timerBar);
        shell.setCenter(root);

        Scene scene = new Scene(shell, designWidth, designHeight);
        scene.setFill(Color.web("#050A0F"));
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

        // Replacing the scene can resize the stage and drop fullscreen (platform-dependent).
        boolean wasFullScreen = stage.isFullScreen();
        stage.setScene(scene);
        Object title = scene.getProperties().get(TITLE_KEY);
        if (title instanceof String string) {
            stage.setTitle(string);
        }
        if (!stageInitialized) {
            // setWidth/setHeight while fullscreen exits fullscreen; skip size apply in that case.
            if (!stage.isFullScreen()) {
                stage.setWidth(GLOBAL_WIDTH);
                stage.setHeight(GLOBAL_HEIGHT);
            }
            stage.setMinWidth(800);
            stage.setMinHeight(520);
            stageInitialized = true;
        }
        // Re-enter fullscreen in this pulse; deferring with only runLater shows one windowed frame on macOS.
        if (wasFullScreen) {
            stage.setFullScreen(true);
        }
        stage.show();
        if (wasFullScreen && !stage.isFullScreen()) {
            stage.setFullScreen(true);
        }
        if (wasFullScreen && !stage.isFullScreen()) {
            Platform.runLater(() -> {
                if (!stage.isFullScreen()) {
                    stage.setFullScreen(true);
                }
                if (!stage.isFullScreen()) {
                    Platform.runLater(() -> {
                        if (!stage.isFullScreen()) {
                            stage.setFullScreen(true);
                        }
                    });
                }
            });
        }

        refreshSessionTimerBarsVisibility();

        // Start or pause music based on whether this is a menu scene.
        if (MENU_SCENES.contains(sceneType)) {
            musicPlayer.playMenuMusic();
        } else {
            musicPlayer.stopMenuMusic();
        }

        if (afterNavigate != null) {
            afterNavigate.accept(sceneType);
        }
    }

    /**
     * Sets a listener invoked after each {@link #goTo(SceneType)} with the destination scene type.
     *
     * @param listener callback, or {@code null} to clear
     */
    public void setAfterNavigate(Consumer<SceneType> listener) {
        this.afterNavigate = listener;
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
