/**
 * Gameplay screen for breach missions and endless mode.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Rishi Jogia
 */
package com.group24.app.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import com.group24.app.game.EndlessModeEngine;
import com.group24.app.game.MissionDefinition;
import com.group24.app.game.MissionResult;
import com.group24.app.model.BreachGameplayEngine;
import com.group24.app.model.GameplayState;
import com.group24.app.model.PowerUpType;
import com.group24.app.service.EndlessGameplayMusicPlayer;
import com.group24.app.service.MissionGameplayMusicPlayer;
import com.group24.app.service.PlayerSession;
import com.group24.app.service.PowerUpSfxPlayer;
import com.group24.app.service.ProgressSaveService;

import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.util.Duration;

/**
 * Gameplay: breach rounds (sliding hostiles) and Endless Mode (survival, ramping difficulty).
 */
public class GameplayScreen extends StackPane {
    private static final GaussianBlur PAUSE_BLUR = new GaussianBlur(14);

    private final EndlessModeEngine endlessEngine = new EndlessModeEngine();
    private AnimationTimer endlessLoopTimer;
    private boolean endlessModeActive;
    private int endlessStoredBest;
    private PlayerSession endlessSession;
    private ProgressSaveService endlessProgress;
    private javafx.event.EventHandler<KeyEvent> endlessKeyHandler;
    private Runnable endlessGameOverHomeAction;
    private Label gameOverTitleLabel;
    private Label gameOverSurvivalLabel;
    private Label gameOverBestLabel;
    private final StackPane gameOverOverlay;

    private final TopHud topHud;
    private final WaveStatusView waveStatusView;
    private final SystemCoreView systemCoreView;
    private final VBox laneArea;
    private final VBox lanesBox;
    private final BorderPane shell;
    private final StackPane pauseOverlay;
    private Button pauseSettingsButton;
    private Button pauseExitButton;
    private Button completeLevelSaveButton;
    private final ObjectProperty<GameplayState> stateProperty;
    private final EndlessGameplayMusicPlayer endlessMusic = new EndlessGameplayMusicPlayer();
    private final MissionGameplayMusicPlayer missionMusic = new MissionGameplayMusicPlayer();
    private final List<AttackLaneView> laneViews = new ArrayList<>();
    private BreachGameplayEngine engine;
    private Consumer<MissionResult> missionResultListener;
    private boolean missionResultPublished;
    private PowerUpSfxPlayer powerUpSfxPlayer;

    /**
     * Builds the gameplay shell, overlays, HUD, and input handlers.
     */
    public GameplayScreen() {
        setStyle("-fx-background-color: " + CyberTheme.BG + ";");
        setAlignment(Pos.CENTER);
        setFocusTraversable(true);

        Canvas scanCanvas = new Canvas();
        scanCanvas.widthProperty().bind(widthProperty());
        scanCanvas.heightProperty().bind(heightProperty());
        StackPane.setAlignment(scanCanvas, Pos.TOP_LEFT);
        startScanlines(scanCanvas);
        getChildren().add(scanCanvas);

        Pane gridPane = new Pane();
        CyberDecor.bindGameplayGrid(this, gridPane);
        getChildren().add(gridPane);

        Pane corners = CyberDecor.buildResizableFrameCorners();
        StackPane.setAlignment(corners, Pos.TOP_LEFT);
        corners.prefWidthProperty().bind(widthProperty());
        corners.prefHeightProperty().bind(heightProperty());
        corners.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        getChildren().add(corners);

        shell = new BorderPane();
        shell.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        shell.prefWidthProperty().bind(widthProperty());
        shell.prefHeightProperty().bind(heightProperty());
        shell.setPadding(new Insets(20));

        topHud = new TopHud();
        shell.setTop(topHud);
        BorderPane.setMargin(topHud, new Insets(0, 0, 10, 0));

        waveStatusView = new WaveStatusView();
        systemCoreView = new SystemCoreView();
        laneArea = new VBox();
        laneArea.setAlignment(Pos.CENTER);
        lanesBox = new VBox(8);
        lanesBox.setFillWidth(true);
        laneArea.getChildren().add(lanesBox);
        VBox.setVgrow(laneArea, Priority.ALWAYS);

        VBox playfield = new VBox(8, buildSectionHeader(), waveStatusView, laneArea);
        playfield.setFillWidth(true);
        HBox.setHgrow(playfield, Priority.ALWAYS);

        HBox battlefield = new HBox(12, playfield, systemCoreView);
        battlefield.setAlignment(Pos.TOP_LEFT);
        shell.setCenter(battlefield);

        shell.setOpacity(0);
        FadeTransition fadeTransition = new FadeTransition(Duration.millis(650), shell);
        fadeTransition.setFromValue(0);
        fadeTransition.setToValue(1);
        fadeTransition.play();

        StackPane.setAlignment(shell, Pos.TOP_LEFT);
        getChildren().add(shell);

        pauseOverlay = buildPauseOverlay();
        pauseOverlay.setVisible(false);
        pauseOverlay.setManaged(false);
        getChildren().add(pauseOverlay);

        gameOverOverlay = buildGameOverOverlay();
        gameOverOverlay.setVisible(false);
        gameOverOverlay.setManaged(false);
        getChildren().add(gameOverOverlay);

        stateProperty = new SimpleObjectProperty<>();
        stateProperty.addListener((obs, oldState, newState) -> onStateChanged(oldState, newState));

        engine = BreachGameplayEngine.roundOneDefaults();
        installInputHandlers();
        startGameLoop();
        syncStateFromEngine();

        topHud.getPauseButton().setOnAction(event -> showPauseOverlay());

        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(this::requestFocus);
            }
        });
    }

    /**
     * Installs the key handlers used for breach mode input.
     */
    private void installInputHandlers() {
        addEventFilter(KeyEvent.KEY_TYPED, event -> {
            if (endlessModeActive || pauseOverlay.isVisible() || engine.isGameOver()) {
                return;
            }
            String ch = event.getCharacter();
            if (ch != null && !ch.isEmpty()) {
                char c = ch.charAt(0);
                if (!Character.isISOControl(c)) {
                    engine.onCharacterTyped(ch);
                    event.consume();
                }
            }
        });
        addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (endlessModeActive || pauseOverlay.isVisible() || engine.isGameOver()) {
                return;
            }
            if (event.getCode() == KeyCode.BACK_SPACE) {
                engine.onBackspace();
                event.consume();
            } else if (event.getCode() == KeyCode.TAB) {
                engine.cycleActiveLane();
                syncStateFromEngine();
                event.consume();
            }
        });
    }

    /**
     * Starts the main gameplay loop for breach and mission modes.
     */
    private void startGameLoop() {
        final long[] lastNanos = { System.nanoTime() };
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (endlessModeActive) {
                    return;
                }
                double dt = (now - lastNanos[0]) / 1_000_000_000.0;
                lastNanos[0] = now;
                if (dt > 0.2) {
                    dt = 0.2;
                }
                long wallMs = System.currentTimeMillis();
                engine.setPaused(pauseOverlay.isVisible());
                if (!pauseOverlay.isVisible()) {
                    engine.tick(dt, wallMs);
                }
                syncStateFromEngine();
                boolean over = engine.isGameOver();
                if (over) {
                    if (engine.isMissionMode()) {
                        missionMusic.stop();
                        GameplayState state = getState();
                        boolean success = engine.isMissionCompleted();
                        gameOverTitleLabel.setText(success ? "MISSION COMPLETED" : "MISSION FAILED");
                        gameOverTitleLabel.setTextFill(Color.web(CyberTheme.CYAN));
                        gameOverSurvivalLabel.setText(success
                            ? "Core integrity held."
                            : "System integrity depleted.");
                        gameOverBestLabel.setText("");
                        publishMissionResultOnce(state, success);
                    } else {
                        gameOverTitleLabel.setText("SYSTEM BREACH — GAME OVER");
                        gameOverTitleLabel.setTextFill(Color.web(CyberTheme.RED));
                        gameOverSurvivalLabel.setText("CONTAINMENT FAILURE");
                        gameOverBestLabel.setText("System integrity depleted.");
                    }
                    gameOverOverlay.setVisible(true);
                    gameOverOverlay.setManaged(true);
                    shell.setEffect(PAUSE_BLUR);
                } else if (!pauseOverlay.isVisible()) {
                    shell.setEffect(null);
                }
            }
        };
        timer.start();
    }

    /**
     * Pushes the current engine state into the view model.
     */
    private void syncStateFromEngine() {
        setState(engine.toGameplayState(System.currentTimeMillis()));
    }

    /**
     * Resets breach demo and exits Endless Mode.
     */
    /**
     * Resets breach demo mode and exits endless mode.
     */
    public void startDemoMode() {
        endlessMusic.stop();
        missionMusic.stop();
        stopEndlessLoop();
        hideGameOverOverlay();
        missionResultPublished = false;
        endlessModeActive = false;
        endlessSession = null;
        endlessProgress = null;
        removeEndlessKeys();
        engine = BreachGameplayEngine.roundOneDefaults();
        syncStateFromEngine();
    }

    /**
     * Starts a mission with continuous word spawning.
     * 
     * @param mission the mission definition (lane count, difficulties, duration)
     * @param availableWords pool of words to spawn during the mission
     */
    /**
     * Starts a mission with the supplied mission definition and word pool.
     *
     * @param mission the mission definition
     * @param availableWords the words available for spawning
     */
    public void startMissionMode(MissionDefinition mission, List<String> availableWords) {
        if (mission == null || availableWords == null || availableWords.isEmpty()) {
            return;
        }
        endlessMusic.stop();
        stopEndlessLoop();
        hideGameOverOverlay();
        missionResultPublished = false;
        endlessModeActive = false;
        endlessSession = null;
        endlessProgress = null;
        removeEndlessKeys();
        engine = BreachGameplayEngine.fromMissionDefinition(mission, availableWords);
        syncStateFromEngine();
        missionMusic.play();
        Platform.runLater(this::requestFocus);
    }

    /**
     * Starts endless mode for the given player session.
     *
     * @param session the active player session
     * @param progressSaveService the progress persistence service
     */
    public void startEndlessMode(PlayerSession session, ProgressSaveService progressSaveService) {
        if (session == null || session.getLoggedInUser() == null || session.getLoggedInUser().isBlank()) {
            return;
        }
        missionMusic.stop();
        stopEndlessLoop();
        hideGameOverOverlay();
        missionResultPublished = false;
        hidePauseOverlay();
        endlessSession = session;
        endlessProgress = progressSaveService;
        endlessStoredBest = progressSaveService.loadBestSurvivalSeconds(session.getLoggedInUser());
        session.setBestSurvivalSeconds(Math.max(session.getBestSurvivalSeconds(), endlessStoredBest));
        endlessEngine.reset();
        endlessModeActive = true;
        setState(endlessEngine.toGameplayState(endlessStoredBest));
        installEndlessKeys();
        startEndlessLoop();
        endlessMusic.play();
        Platform.runLater(this::requestFocus);
    }

    /**
     * Sets the action used when endless mode returns to the home screen.
     *
     * @param action the home navigation action
     */
    public void setEndlessGameOverHomeAction(Runnable action) {
        this.endlessGameOverHomeAction = action;
    }

    /**
     * Sets the listener that receives mission results.
     *
     * @param missionResultListener the mission result listener
     */
    public void setMissionResultListener(Consumer<MissionResult> missionResultListener) {
        this.missionResultListener = missionResultListener;
    }

    /**
     * Publishes the mission result once when a mission ends.
     *
     * @param state the final gameplay state
     * @param success whether the mission was completed
     */
    private void publishMissionResultOnce(GameplayState state, boolean success) {
        if (missionResultPublished || missionResultListener == null || state == null) {
            return;
        }
        Integer missionNo = engine.getMissionNumber();
        missionResultListener.accept(new MissionResult(
            missionNo == null ? 1 : missionNo,
            success,
            state.score(),
            state.wordsPerMinute(),
            state.systemIntegrity(),
            engine.getTotalCharactersTyped(),
            engine.getTotalMistakes(),
            engine.getTotalWordsNeutralized(),
            engine.getMissionElapsedSeconds()
        ));
        missionResultPublished = true;
    }

    /**
     * Starts the endless mode animation loop.
     */
    private void startEndlessLoop() {
        stopEndlessLoop();
        final long[] lastNano = { System.nanoTime() };
        endlessLoopTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!endlessModeActive || gameOverOverlay.isVisible()) {
                    lastNano[0] = now;
                    return;
                }
                if (!isGameplaySceneActive()) {
                    lastNano[0] = now;
                    return;
                }
                if (pauseOverlay.isVisible()) {
                    lastNano[0] = now;
                    return;
                }
                double dt = (now - lastNano[0]) / 1.0e9;
                lastNano[0] = now;
                if (dt > 0.25) {
                    dt = 0.25;
                }
                endlessEngine.tick(dt);
                setState(endlessEngine.toGameplayState(endlessStoredBest));
                if (endlessEngine.isGameOver()) {
                    onEndlessGameOver();
                }
            }
        };
        endlessLoopTimer.start();
    }

    /**
     * Checks whether the gameplay scene is still visible.
     *
     * @return {@code true} when the scene is showing
     */
    private boolean isGameplaySceneActive() {
        Scene scene = getScene();
        return scene != null && scene.getWindow() != null && scene.getWindow().isShowing();
    }

    /**
     * Stops the endless mode animation loop.
     */
    private void stopEndlessLoop() {
        if (endlessLoopTimer != null) {
            endlessLoopTimer.stop();
            endlessLoopTimer = null;
        }
    }

    /**
     * Installs the key handlers used for endless mode input.
     */
    private void installEndlessKeys() {
        removeEndlessKeys();
        endlessKeyHandler = event -> {
            if (!endlessModeActive || pauseOverlay.isVisible() || gameOverOverlay.isVisible()) {
                return;
            }
            if (event.getCode() == KeyCode.BACK_SPACE) {
                endlessEngine.handleBackspace();
                setState(endlessEngine.toGameplayState(endlessStoredBest));
                event.consume();
                return;
            }
            String text = event.getText();
            if (text != null && !text.isEmpty()) {
                char c = text.charAt(0);
                if (Character.isLetterOrDigit(c) || c == '_' || c == '-') {
                    endlessEngine.handleTypedChar(c);
                    setState(endlessEngine.toGameplayState(endlessStoredBest));
                    event.consume();
                }
            }
        };
        addEventFilter(KeyEvent.KEY_PRESSED, endlessKeyHandler);
    }

    /**
     * Removes the endless mode key handlers.
     */
    private void removeEndlessKeys() {
        if (endlessKeyHandler != null) {
            removeEventFilter(KeyEvent.KEY_PRESSED, endlessKeyHandler);
            endlessKeyHandler = null;
        }
    }

    /**
     * Handles the endless mode game-over flow.
     */
    private void onEndlessGameOver() {
        endlessMusic.stop();
        missionMusic.stop();
        stopEndlessLoop();
        endlessModeActive = false;
        int survived = endlessEngine.getSurvivalSecondsInt();
        if (endlessSession != null) {
            endlessSession.recordBestSurvivalSecondsIfBetter(survived);
            endlessSession.accumulateEndlessRunStats(
                endlessEngine.computeRunAverageWpm(),
                endlessEngine.getTotalCharactersTyped(),
                endlessEngine.getTotalMistakes(),
                endlessEngine.getWordsNeutralized(),
                endlessEngine.getSurvivalSeconds());
        }
        setState(endlessEngine.toGameplayState(endlessStoredBest));
        if (endlessSession != null) {
            endlessSession.recordGameplaySnapshot(getState());
        }
        if (endlessProgress != null && endlessSession != null) {
            endlessProgress.save(endlessSession);
        }
        endlessStoredBest = Math.max(endlessStoredBest, survived);
        int displayBest = endlessSession != null ? Math.max(endlessSession.getBestSurvivalSeconds(), survived) : survived;
        gameOverTitleLabel.setText("SYSTEM BREACH — GAME OVER");
        gameOverTitleLabel.setTextFill(Color.web(CyberTheme.RED));
        gameOverSurvivalLabel.setText("SURVIVAL TIME: " + formatClock(survived));
        gameOverBestLabel.setText("BEST SURVIVAL: " + formatClock(displayBest));
        gameOverOverlay.setVisible(true);
        gameOverOverlay.setManaged(true);
        shell.setEffect(PAUSE_BLUR);
    }

    /**
     * Formats a time value as mm:ss.
     *
     * @param totalSeconds the total seconds to format
     * @return the formatted clock string
     */
    private static String formatClock(int totalSeconds) {
        int m = totalSeconds / 60;
        int s = totalSeconds % 60;
        return String.format("%02d:%02d", m, s);
    }

    /**
     * Hides the game-over overlay and clears the blur effect.
     */
    private void hideGameOverOverlay() {
        shell.setEffect(null);
        gameOverOverlay.setVisible(false);
        gameOverOverlay.setManaged(false);
    }

    /**
     * Builds the modal shown when the game ends.
     *
     * @return the game-over overlay
     */
    private StackPane buildGameOverOverlay() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(2,6,10,0.55);");
        overlay.setPickOnBounds(true);

        VBox modal = new VBox(14);
        modal.setAlignment(Pos.CENTER);
        modal.setMaxWidth(380);
        modal.setMaxHeight(280);
        modal.setPadding(new Insets(28, 28, 28, 28));
        modal.setStyle(CyberTheme.panelStyle());
        modal.setEffect(CyberTheme.strongGlow());

        gameOverTitleLabel = CyberTheme.hudLabel("MISSION COMPLETED", 22, CyberTheme.CYAN);
        gameOverTitleLabel.setStyle(gameOverTitleLabel.getStyle() + "-fx-letter-spacing: 1.4; -fx-text-alignment: center;");
        gameOverTitleLabel.setMaxWidth(Double.MAX_VALUE);
        gameOverTitleLabel.setWrapText(true);
        
        gameOverSurvivalLabel = CyberTheme.hudLabel("MISSION COMPLETE", 16, CyberTheme.TEXT);
        gameOverSurvivalLabel.setMaxWidth(Double.MAX_VALUE);
        gameOverSurvivalLabel.setWrapText(true);
        gameOverSurvivalLabel.setStyle(gameOverSurvivalLabel.getStyle() + "-fx-text-alignment: center;");
        
        gameOverBestLabel = CyberTheme.metaLabel("BEST SURVIVAL: 00:00");
        gameOverBestLabel.setMaxWidth(Double.MAX_VALUE);
        gameOverBestLabel.setWrapText(true);
        gameOverBestLabel.setStyle(gameOverBestLabel.getStyle() + "-fx-text-alignment: center;");

        Button homeButton = CyberTheme.accentButton("RETURN TO HOME");
        homeButton.setMaxWidth(Double.MAX_VALUE);
        homeButton.setPrefHeight(48);
        homeButton.setOnAction(event -> {
            hideGameOverOverlay();
            startDemoMode();
            if (endlessGameOverHomeAction != null) {
                endlessGameOverHomeAction.run();
            }
        });

        modal.getChildren().addAll(gameOverTitleLabel, gameOverSurvivalLabel, gameOverBestLabel, homeButton);
        overlay.getChildren().add(modal);
        StackPane.setAlignment(modal, Pos.CENTER);
        return overlay;
    }

    /**
     * Binds gameplay snapshots back into the active player session.
     *
     * @param session the player session to update
     */
    public void bindPlayerSession(PlayerSession session) {
        stateProperty.addListener((obs, oldState, newState) -> {
            if (newState != null) {
                session.recordGameplaySnapshot(newState);
            }
        });
        session.recordGameplaySnapshot(getState());
    }

    /**
     * Binds the power-up sound effect player.
     *
     * @param powerUpSfxPlayer the sound effect player to use
     */
    public void bindPowerUpSfxPlayer(PowerUpSfxPlayer powerUpSfxPlayer) {
        this.powerUpSfxPlayer = powerUpSfxPlayer;
    }

    /**
     * Returns the observable gameplay state property.
     *
     * @return the gameplay state property
     */
    public ObjectProperty<GameplayState> stateProperty() {
        return stateProperty;
    }

    /**
     * Updates the current gameplay state.
     *
     * @param state the new gameplay state
     */
    public void setState(GameplayState state) {
        stateProperty.set(state);
    }

    /**
     * Returns the current gameplay state.
     *
     * @return the current gameplay state
     */
    public GameplayState getState() {
        return stateProperty.get();
    }

    /**
     * Returns the gameplay exit button.
     *
     * @return the exit button
     */
    public Button getExitButton() {
        return topHud.getExitButton();
    }

    /**
     * Returns the gameplay save button.
     *
     * @return the save button
     */
    public Button getSaveButton() {
        return topHud.getSaveButton();
    }

    /**
     * Returns the end-level save button.
     *
     * @return the end-level save button
     */
    public Button getCompleteLevelSaveButton() {
        return completeLevelSaveButton;
    }

    /**
     * Returns the pause overlay settings button.
     *
     * @return the settings button
     */
    public Button getPauseSettingsButton() {
        return pauseSettingsButton;
    }

    /**
     * Returns the pause overlay exit button.
     *
     * @return the exit button
     */
    public Button getPauseExitButton() {
        return pauseExitButton;
    }

    /**
     * Shows the pause overlay and pauses active gameplay audio.
     */
    public void showPauseOverlay() {
        shell.setEffect(PAUSE_BLUR);
        pauseOverlay.setVisible(true);
        pauseOverlay.setManaged(true);
        if (endlessModeActive) {
            endlessMusic.pause();
        } else if (isMissionGameplayActive()) {
            missionMusic.pause();
        }
    }

    /**
     * Hides the pause overlay and resumes audio when appropriate.
     */
    public void hidePauseOverlay() {
        hidePauseOverlay(true);
    }

    /**
     * @param resumeBackgroundMusic if {@code true} and Endless or Mission mode is active, resumes that BGM
     *                                (e.g. Resume). Use {@code false} when leaving the gameplay scene (e.g. Settings)
     *                                so music does not restart under menu music; {@link #notifyNavigatedToGameplay()}
     *                                restores it on return.
     */
    /**
     * Hides the pause overlay and optionally resumes background music.
     *
     * @param resumeBackgroundMusic {@code true} to resume the active mode music
     */
    public void hidePauseOverlay(boolean resumeBackgroundMusic) {
        pauseOverlay.setVisible(false);
        pauseOverlay.setManaged(false);
        if (!gameOverOverlay.isVisible()) {
            shell.setEffect(null);
        }
        if (resumeBackgroundMusic && endlessModeActive) {
            endlessMusic.play();
        } else if (resumeBackgroundMusic && isMissionGameplayActive()) {
            missionMusic.play();
        }
    }

    /**
     * Checks whether mission gameplay is currently active.
     *
     * @return {@code true} when mission mode is active
     */
    private boolean isMissionGameplayActive() {
        return !endlessModeActive && engine != null && engine.isMissionMode();
    }

    /**
     * Called when the stage navigates back to the gameplay scene (e.g. from Settings) so endless or mission BGM
     * can resume if the player is still in that mode and not paused or in game over.
     */
    /**
     * Resumes gameplay music after navigation returns to this screen.
     */
    public void notifyNavigatedToGameplay() {
        if (pauseOverlay.isVisible() || gameOverOverlay.isVisible()) {
            return;
        }
        if (endlessModeActive) {
            endlessMusic.play();
        } else if (isMissionGameplayActive()) {
            missionMusic.play();
        }
    }

    /**
     * Creates the default round-one gameplay state.
     *
     * @return the round-one state
     */
    public static GameplayState createRoundOneState() {
        return BreachGameplayEngine.roundOneDefaults().toGameplayState(System.currentTimeMillis());
    }

    /**
     * Creates the default three-lane gameplay state.
     *
     * @return the three-lane state
     */
    public static GameplayState createThreeLaneState() {
        return BreachGameplayEngine.threeLaneDefaults().toGameplayState(System.currentTimeMillis());
    }

    /**
     * Reacts to gameplay state updates by updating the HUD and SFX.
     *
     * @param oldState the previous state
     * @param newState the new state
     */
    private void onStateChanged(GameplayState oldState, GameplayState newState) {
        playPowerUpSfxOnEventEdge(oldState, newState);
        renderState(newState);
    }

    /**
     * Plays the power-up SFX when a new HUD event appears.
     *
     * @param oldState the previous state
     * @param newState the new state
     */
    private void playPowerUpSfxOnEventEdge(GameplayState oldState, GameplayState newState) {
        if (powerUpSfxPlayer == null || newState == null) {
            return;
        }
        GameplayState.PowerUpHudEvent newEvent = newState.lastPowerUpEvent();
        if (newEvent == null || newEvent.type() == null || newEvent.secondsRemaining() <= 1.0e-9) {
            return;
        }

        GameplayState.PowerUpHudEvent oldEvent = oldState == null ? null : oldState.lastPowerUpEvent();
        boolean oldWasActive = oldEvent != null && oldEvent.secondsRemaining() > 1.0e-9;
        boolean sameIdentity = oldWasActive
            && oldEvent != null
            && oldEvent.type() != null
            && oldEvent.type() == newEvent.type()
            && Objects.equals(oldEvent.message(), newEvent.message());
        boolean timerRefreshed = sameIdentity
            && newEvent.secondsRemaining() > (oldEvent.secondsRemaining() + 1.0e-6);
        if (sameIdentity && !timerRefreshed) {
            return;
        }

        PowerUpType type = newEvent.type();
        powerUpSfxPlayer.play(type);
    }

    /**
     * Renders the current gameplay state into all visible subviews.
     *
     * @param state the gameplay state to render
     */
    private void renderState(GameplayState state) {
        if (state == null) {
            return;
        }

        topHud.applyState(state);
        waveStatusView.applyState(state);
        systemCoreView.applyState(state);

        List<GameplayState.AttackLaneState> lanes = state.lanes();
        while (laneViews.size() < lanes.size()) {
            AttackLaneView laneView = new AttackLaneView();
            laneView.setMaxWidth(Double.MAX_VALUE);
            VBox.setVgrow(laneView, Priority.NEVER);
            laneViews.add(laneView);
            lanesBox.getChildren().add(laneView);
        }
        while (laneViews.size() > lanes.size()) {
            AttackLaneView removed = laneViews.remove(laneViews.size() - 1);
            lanesBox.getChildren().remove(removed);
        }
        for (int i = 0; i < lanes.size(); i++) {
            laneViews.get(i).applyState(lanes.get(i));
        }
        laneArea.setAlignment(lanes.size() < 3 ? Pos.CENTER : Pos.TOP_CENTER);
    }

    /**
     * Builds the section header above the playfield.
     *
     * @return the header container
     */
    private VBox buildSectionHeader() {
        VBox header = new VBox(8);
        header.setPadding(new Insets(2, 4, 4, 4));

        HBox titleRow = new HBox(12);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label title = CyberTheme.hudLabel("LIVE BREACH CONTAINMENT", 18, CyberTheme.CYAN);
        title.setStyle(title.getStyle() + "-fx-letter-spacing: 2.8;");

        Label subtitle = CyberTheme.metaLabel("MULTI-LANE INTRUSION TRAFFIC");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label status = CyberTheme.metaLabel("● SECURE SYSTEM UPLINK");
        Timeline blink = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(status.opacityProperty(), 1.0)),
            new KeyFrame(Duration.millis(850), new KeyValue(status.opacityProperty(), 0.25)),
            new KeyFrame(Duration.millis(1700), new KeyValue(status.opacityProperty(), 1.0))
        );
        blink.setCycleCount(Animation.INDEFINITE);
        blink.play();

        titleRow.getChildren().addAll(title, subtitle, spacer, status);

        header.getChildren().add(titleRow);
        return header;
    }

    /**
     * Builds the pause modal overlay.
     *
     * @return the pause overlay
     */
    private StackPane buildPauseOverlay() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(2,6,10,0.46);");
        overlay.setPickOnBounds(true);

        VBox modal = new VBox(14);
        modal.setAlignment(Pos.CENTER);
        modal.setMaxWidth(320);
        modal.setPadding(new Insets(24, 24, 24, 24));
        modal.setStyle(CyberTheme.panelStyle());
        modal.setEffect(CyberTheme.strongGlow());

        Label title = CyberTheme.hudLabel("GAME PAUSED", 24, CyberTheme.CYAN);
        title.setStyle(title.getStyle() + "-fx-letter-spacing: 2.2;");

        Label hint = CyberTheme.metaLabel("TAB — switch lane  ·  BACKSPACE — clear prefix");

        Button resumeButton = CyberTheme.accentButton("RESUME");
        resumeButton.setMaxWidth(Double.MAX_VALUE);
        resumeButton.setPrefHeight(48);
        resumeButton.setOnAction(event -> hidePauseOverlay());

        completeLevelSaveButton = CyberTheme.accentButton("END LEVEL & SAVE");
        completeLevelSaveButton.setMaxWidth(Double.MAX_VALUE);

        pauseSettingsButton = CyberTheme.accentButton("SETTINGS");
        pauseSettingsButton.setMaxWidth(Double.MAX_VALUE);

        pauseExitButton = CyberTheme.accentButton("EXIT TO HOME");
        pauseExitButton.setMaxWidth(Double.MAX_VALUE);

        modal.getChildren().addAll(
            title, hint, resumeButton, completeLevelSaveButton, pauseSettingsButton, pauseExitButton);
        overlay.getChildren().add(modal);
        StackPane.setAlignment(modal, Pos.CENTER);
        return overlay;
    }

    /**
     * Animates the scanline background effect.
     *
     * @param canvas the canvas to draw on
     */
    private void startScanlines(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        final double[] offset = {0};

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double width = canvas.getWidth();
                double height = canvas.getHeight();

                gc.clearRect(0, 0, width, height);
                gc.setFill(new LinearGradient(
                    0,
                    0,
                    1,
                    1,
                    true,
                    CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#02060A")),
                    new Stop(0.45, Color.web(CyberTheme.BG)),
                    new Stop(1, Color.web("#09101A"))
                ));
                gc.fillRect(0, 0, width, height);

                gc.setStroke(Color.web(CyberTheme.CYAN, 0.05));
                gc.setLineWidth(1);
                for (double y = offset[0]; y < height; y += 4) {
                    gc.strokeLine(0, y, width, y);
                }

                offset[0] = (offset[0] + 0.28) % 4;
            }
        };
        timer.start();
    }

    /**
     * Releases JavaFX media resources; call from {@link javafx.application.Application#stop()}.
     */
    /**
     * Releases the audio resources used by the gameplay screen.
     */
    public void disposeAudioResources() {
        endlessMusic.dispose();
        missionMusic.dispose();
    }
}
