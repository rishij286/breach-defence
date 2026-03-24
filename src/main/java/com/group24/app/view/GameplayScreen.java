package com.group24.app.view;

import java.util.List;

import com.group24.app.service.PlayerSession;

import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.GaussianBlur;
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
import javafx.scene.shape.Line;
import javafx.util.Duration;

/**
 * Standalone gameplay screen demo for Breach Defense.
 */
public class GameplayScreen extends StackPane {
    private static final GaussianBlur PAUSE_BLUR = new GaussianBlur(14);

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

    public GameplayScreen() {
        setStyle("-fx-background-color: " + CyberTheme.BG + ";");
        setAlignment(Pos.CENTER);

        Canvas scanCanvas = new Canvas(1280, 820);
        startScanlines(scanCanvas);
        getChildren().add(scanCanvas);
        getChildren().add(buildGridOverlay(1280, 820));
        getChildren().add(CyberDecor.buildFrameCorners(1280, 820));

        shell = new BorderPane();
        shell.setMaxWidth(1220);
        shell.setMaxHeight(820);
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

        getChildren().add(shell);

        pauseOverlay = buildPauseOverlay();
        pauseOverlay.setVisible(false);
        pauseOverlay.setManaged(false);
        getChildren().add(pauseOverlay);

        stateProperty = new SimpleObjectProperty<>();
        stateProperty.addListener((obs, oldState, newState) -> renderState(newState));
        setState(createRoundOneState());

        topHud.getPauseButton().setOnAction(event -> showPauseOverlay());
    }

    /**
     * Keeps {@link PlayerSession} in sync whenever gameplay state changes (for logout saves).
     */
    public void bindPlayerSession(PlayerSession session) {
        stateProperty.addListener((obs, oldState, newState) -> {
            if (newState != null) {
                session.recordGameplaySnapshot(newState);
            }
        });
        session.recordGameplaySnapshot(getState());
    }

    public ObjectProperty<GameplayState> stateProperty() {
        return stateProperty;
    }

    public void setState(GameplayState state) {
        stateProperty.set(state);
    }

    public GameplayState getState() {
        return stateProperty.get();
    }

    public Button getExitButton() {
        return topHud.getExitButton();
    }

    public Button getSaveButton() {
        return topHud.getSaveButton();
    }

    public Button getCompleteLevelSaveButton() {
        return completeLevelSaveButton;
    }

    public Button getPauseSettingsButton() {
        return pauseSettingsButton;
    }

    public Button getPauseExitButton() {
        return pauseExitButton;
    }

    public void showPauseOverlay() {
        shell.setEffect(PAUSE_BLUR);
        pauseOverlay.setVisible(true);
        pauseOverlay.setManaged(true);
    }

    public void hidePauseOverlay() {
        shell.setEffect(null);
        pauseOverlay.setVisible(false);
        pauseOverlay.setManaged(false);
    }

    public static GameplayState createRoundOneState() {
        return new GameplayState(
            0.92,
            1850,
            8420,
            "ROUND 1",
            1,
            3,
            0.22,
            3,
            "LOW",
            61,
            List.of("SHIELD", "BOOST"),
            List.of(
                new GameplayState.AttackLaneState(1, 0.28, true, List.of("encryption", "password", "protocol"))
            )
        );
    }

    public static GameplayState createTwoLaneState() {
        return new GameplayState(
            0.74,
            6240,
            12450,
            "ROUND 2",
            2,
            3,
            0.58,
            6,
            "MEDIUM",
            78,
            List.of("EMP", "PATCH", "FREEZE"),
            List.of(
                new GameplayState.AttackLaneState(1, 0.52, false, List.of("firewall", "database")),
                new GameplayState.AttackLaneState(2, 0.33, true, List.of("authentication", "malware", "exploit"))
            )
        );
    }

    public static GameplayState createThreeLaneState() {
        return new GameplayState(
            0.48,
            12940,
            18760,
            "ROUND 3",
            3,
            3,
            0.86,
            10,
            "HIGH",
            92,
            List.of("PURGE", "SCRAMBLE", "OVERCLOCK"),
            List.of(
                new GameplayState.AttackLaneState(1, 0.68, false, List.of("encryption", "phishing")),
                new GameplayState.AttackLaneState(2, 0.39, false, List.of("database", "malware", "exploit")),
                new GameplayState.AttackLaneState(3, 0.58, true, List.of("authentication", "firewall"))
            )
        );
    }

    private void renderState(GameplayState state) {
        if (state == null) {
            return;
        }

        topHud.applyState(state);
        waveStatusView.applyState(state);
        systemCoreView.applyState(state);
        lanesBox.getChildren().clear();
        for (GameplayState.AttackLaneState laneState : state.lanes()) {
            AttackLaneView laneView = new AttackLaneView();
            laneView.applyState(laneState);
            laneView.setMaxWidth(Double.MAX_VALUE);
            VBox.setVgrow(laneView, Priority.NEVER);
            lanesBox.getChildren().add(laneView);
        }
        laneArea.setAlignment(state.lanes().size() < 3 ? Pos.CENTER : Pos.TOP_CENTER);
    }

    private VBox buildSectionHeader() {
        VBox header = new VBox(8);
        header.setPadding(new Insets(2, 4, 4, 4));

        HBox titleRow = new HBox(12);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label title = CyberTheme.hudLabel("LIVE BREACH CONTAINMENT", 18, CyberTheme.CYAN);
        title.setStyle(title.getStyle() + "-fx-letter-spacing: 2.8;");

        Label subtitle = CyberTheme.metaLabel("[ MULTI-LANE INTRUSION TRAFFIC ]");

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

        Button resumeButton = CyberTheme.accentButton("RESUME");
        resumeButton.setMaxWidth(Double.MAX_VALUE);
        resumeButton.setPrefHeight(48);
        resumeButton.setOnAction(event -> hidePauseOverlay());

        pauseSettingsButton = CyberTheme.accentButton("SETTINGS");
        pauseSettingsButton.setMaxWidth(Double.MAX_VALUE);

        pauseExitButton = CyberTheme.accentButton("EXIT TO HOME");
        pauseExitButton.setMaxWidth(Double.MAX_VALUE);

        completeLevelSaveButton = CyberTheme.accentButton("END LEVEL & SAVE");
        completeLevelSaveButton.setMaxWidth(Double.MAX_VALUE);

        modal.getChildren().addAll(
            title, resumeButton, completeLevelSaveButton, pauseSettingsButton, pauseExitButton);
        overlay.getChildren().add(modal);
        StackPane.setAlignment(modal, Pos.CENTER);
        return overlay;
    }

    private Pane buildGridOverlay(double width, double height) {
        Pane pane = new Pane();
        pane.setPickOnBounds(false);
        pane.setMouseTransparent(true);
        pane.setPrefSize(width, height);

        for (double x = 80; x < width; x += 80) {
            Line line = new Line(x, 0, x, height);
            line.setStroke(Color.web(CyberTheme.CYAN, 0.05));
            pane.getChildren().add(line);
        }
        for (double y = 70; y < height; y += 70) {
            Line line = new Line(0, y, width, y);
            line.setStroke(Color.web(CyberTheme.CYAN, 0.04));
            pane.getChildren().add(line);
        }
        return pane;
    }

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
}
