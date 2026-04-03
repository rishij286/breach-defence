/**
 * Manages scene navigation and transitions in the JavaFX application.
 *
 * <p>
 * Maintains a registry of scenes and handles switching between them with automatic
 * music control. Stores scene metadata in properties and manages session timeouts
 * with visual countdown display. Automatically pauses menu music when entering
 * gameplay scenes and resumes when returning to menu scenes.
 *
 * <p>
 * This class was implemented with assistance from Claude Haiku 4.5.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.navigation;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import com.group24.app.service.MenuMusicPlayer;
import com.group24.app.service.PlayerSession;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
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
     * Gets the primary stage used for display and navigation.
     *
     * @return the JavaFX Stage managing all scenes
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * Gets the scene type currently displayed on the stage.
     *
     * @return current scene type, or null before first navigation
     */
    public SceneType getCurrentSceneType() {
        return currentSceneType;
    }

    /**
     * Creates a new scene navigator with music and session management.
     *
     * <p>
     * Sets up navigation infrastructure with background music support and optional
     * session time tracking for logged-in users.
     *
     * @param stage the primary stage for display
     * @param musicPlayer music player for menu scenes (must not be null)
     * @param playerSession player session for timeout tracking (may be null)
     */
    public SceneNavigator(Stage stage, MenuMusicPlayer musicPlayer, PlayerSession playerSession) {
        this.stage = stage;
        this.musicPlayer = musicPlayer;
        this.playerSession = playerSession;
    }

    /**
     * Creates a new scene navigator with music support and no session management.
     *
     * @param stage the primary stage for display
     * @param musicPlayer music player for menu scenes
     */
    public SceneNavigator(Stage stage, MenuMusicPlayer musicPlayer) {
        this(stage, musicPlayer, null);
    }

    /**
     * Creates a new scene navigator without music support (backwards compatibility).
     *
     * <p>
     * Provided for unit tests and environments that do not require music playback.
     * Uses default menu music player internally.
     *
     * @param stage the primary stage for display
     */
    public SceneNavigator(Stage stage) {
        this(stage, new MenuMusicPlayer(), null);
    }

    /**
     * Starts the visible session countdown timer.
     *
     * <p>
     * Begins displaying time remaining from the session limit. Resets the expiry state
     * and begins a 1-second refresh loop. Shows timer bars on applicable screens.
     * Call after successful user authentication.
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
     * Stops and clears the session timer.
     *
     * <p>
     * Stops the countdown animation and clears all timer display text. Hides timer bars.
     * Also clears the play-blocked state to allow gameplay again if needed.
     * Call on logout to disable session expiry enforcement.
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

    /**
     * Applies default timer label styling (cyan text on dark background).
     *
     * @param label the label to style
     */
    private static void resetTimerLabelStyle(Label label) {
        label.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #46E6FF;");
    }

    /**
     * Applies warning timer label styling (red text for urgency).
     *
     * @param label the label to style
     */
    private static void warnTimerLabelStyle(Label label) {
        label.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #FF4D6D;");
    }

    /**
     * Parses saved session time limit string.
     *
     * <p>
     * Converts session limit settings (30/60/90 minutes) from player session
     * into total seconds. Defaults to 30 minutes if parsing fails.
     *
     * @param session player session with configured time limit
     * @return limit in seconds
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

    /**
     * Updates timer labels with remaining time in HH:MM:SS format.
     *
     * <p>
     * Calculates elapsed and remaining time, applies warning color when under 5 minutes,
     * and triggers expiry handling when time reaches zero. This method was implemented
     * with assistance from Claude Haiku 4.5.
     */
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

    /**
     * Handles session expiry by blocking gameplay and showing alert.
     *
     * <p>
     * Invokes the optional save hook on the JavaFX thread, sets the play-blocked flag,
     * navigates to home, and displays an informational alert. This method was
     * implemented with assistance from Claude Haiku 4.5.
     */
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
     * Sets a hook to run when session expires before navigating home.
     *
     * <p>
     * Used for saving game state or progress when time limit is reached.
     * The hook is run on the JavaFX thread with best-effort semantics.
     *
     * @param hook runnable to execute on session expiry (null to clear)
     */
    public void setSessionExpiredSaveHook(Runnable hook) {
        this.sessionExpiredSaveHook = hook;
    }

    /**
     * Checks if gameplay is blocked due to session expiry.
     *
     * <p>
     * Returns true after session time reaches zero until a new session starts
     * or timer is stopped (e.g., logout).
     *
     * @return true if gameplay is blocked
     */
    public boolean isSessionPlayBlocked() {
        return sessionPlayBlocked;
    }

    /**
     * Hides session timer bars on all scenes.
     */
    private void hideAllSessionTimerBars() {
        for (HBox bar : sessionTimerBars.values()) {
            bar.setVisible(false);
            bar.setManaged(false);
        }
    }

    /**
     * Updates visibility of session timer bars based on current scene and login state.
     *
     * <p>
     * Shows timer bar only on non-login scenes when a user is logged in and
     * session timer is active. This method was implemented with assistance from
     * Claude Haiku 4.5.
     */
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
     * Registers a scene with the navigator for later display.
     *
     * <p>
     * Wraps the root in a BorderPane with session timer bar, stores metadata (title),
     * and configures responsive sizing. All scenes are sized to standard dimensions.
     * This method was implemented with assistance from Claude Haiku 4.5.
     *
     * @param sceneType the type of scene being registered
     * @param root the root node containing the scene content
     * @param title window title to display when navigating to this scene
     * @param designWidth design width in pixels
     * @param designHeight design height in pixels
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
     * Navigates to the specified scene, updating the stage and controlling music.
     *
     * <p>
     * Sets the scene, title, and tracks navigation history. Automatically starts menu music
     * for menu scenes and stops for gameplay scenes. Initializes stage dimensions on first
     * navigation. Fails with IllegalStateException if scene is not registered. This method
     * was implemented with assistance from Claude Haiku 4.5.
     *
     * @param sceneType the scene type to navigate to
     * @throws IllegalStateException if the scene type is not registered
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

        stage.setFullScreen(false);
        stage.setResizable(false);
        stage.setScene(scene);
        Object title = scene.getProperties().get(TITLE_KEY);
        if (title instanceof String string) {
            stage.setTitle(string);
        }
        if (!stageInitialized) {
            stage.setWidth(GLOBAL_WIDTH);
            stage.setHeight(GLOBAL_HEIGHT);
            stage.setMinWidth(GLOBAL_WIDTH);
            stage.setMinHeight(GLOBAL_HEIGHT);
            stage.setMaxWidth(GLOBAL_WIDTH);
            stage.setMaxHeight(GLOBAL_HEIGHT);
            stageInitialized = true;
        }
        stage.show();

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
     * Registers a listener to be invoked after each scene navigation.
     *
     * @param listener callback receiving the destination scene type (null to clear)
     */
    public void setAfterNavigate(Consumer<SceneType> listener) {
        this.afterNavigate = listener;
    }

    /**
     * Navigates to the previously visited scene, or a fallback if unavailable.
     *
     * <p>
     * Provides back-button functionality by returning to the scene viewed before
     * the current one. Falls back to specified scene if no history exists.
     *
     * @param fallback default scene to navigate to if history is unavailable
     */
    public void goBackOr(SceneType fallback) {
        SceneType target = previousSceneType != null ? previousSceneType : fallback;
        goTo(target);
    }
}
