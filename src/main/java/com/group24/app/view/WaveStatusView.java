/**
 * Wave and threat status strip shown above the gameplay lanes.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Rishi Jogia
 */
package com.group24.app.view;

import com.group24.app.model.GameplayState;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Wave progress and threat status strip above the lanes.
 */
public class WaveStatusView extends VBox {
    private final Label waveSectionMeta;
    private final Label waveValue;
    private final Label threatsValue;
    private final Label threatLevelValue;
    private final Label wordTimeValue;
    private final VBox wordTimeBox;
    private final ProgressBar waveProgressBar;

    /**
     * Builds the wave status strip and progress bar.
     */
    public WaveStatusView() {
        setSpacing(8);
        setPadding(new Insets(10, 12, 10, 12));
        setStyle(CyberTheme.panelStyle());
        setEffect(CyberTheme.softGlow());

        HBox topRow = new HBox(14);
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox waveBox = new VBox(4);
        waveBox.getChildren().add(waveSectionMeta = CyberTheme.metaLabel("ACTIVE WAVE"));
        waveValue = CyberTheme.hudLabel("WAVE 1 / 3", 17, CyberTheme.CYAN);
        waveBox.getChildren().add(waveValue);

        VBox threatBox = new VBox(4);
        threatBox.getChildren().add(CyberTheme.metaLabel("THREATS REMAINING"));
        threatsValue = CyberTheme.hudLabel("03 HOSTILES", 13, CyberTheme.TEXT);
        threatBox.getChildren().add(threatsValue);

        VBox severityBox = new VBox(4);
        severityBox.getChildren().add(CyberTheme.metaLabel("THREAT LEVEL"));
        threatLevelValue = CyberTheme.hudLabel("LOW", 13, CyberTheme.AMBER);
        severityBox.getChildren().add(threatLevelValue);

        wordTimeBox = new VBox(4);
        wordTimeBox.getChildren().add(CyberTheme.metaLabel("WORD TIME LEFT"));
        wordTimeValue = CyberTheme.hudLabel("—", 17, CyberTheme.CYAN_SOFT);
        wordTimeBox.getChildren().add(wordTimeValue);
        wordTimeBox.setVisible(false);
        wordTimeBox.setManaged(false);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topRow.getChildren().addAll(waveBox, threatBox, severityBox, wordTimeBox, spacer);

        waveProgressBar = new ProgressBar(0);
        waveProgressBar.setPrefHeight(9);
        waveProgressBar.setMaxWidth(Double.MAX_VALUE);
        waveProgressBar.setStyle(
            "-fx-accent: " + CyberTheme.CYAN_SOFT + ";"
                + "-fx-control-inner-background: rgba(255,255,255,0.14);");

        getChildren().addAll(topRow, waveProgressBar);
    }

    /**
     * Updates the strip from the current gameplay state.
     *
     * @param state the gameplay state to display
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    public void applyState(GameplayState state) {
        double barProgress = state.waveProgress();
        if (state.missionProgress() != null) {
            barProgress = state.missionProgress();
        }

        if (state.survivalSeconds() != null) {
            waveSectionMeta.setText("ENDLESS");
            int sec = state.survivalSeconds();
            waveValue.setText(String.format("SURVIVAL %02d:%02d", sec / 60, sec % 60));
            threatsValue.setText(String.format("HEALTH %d  |  NEXT RAMP IN %ds",
                state.threatsRemaining(),
                Math.max(0, (int) Math.ceil(60 * (1.0 - state.waveProgress())))));
            threatLevelValue.setText(state.threatLevel());

            Double wordT = state.endlessWordTimeRemainingSeconds();
            if (wordT != null) {
                wordTimeBox.setVisible(true);
                wordTimeBox.setManaged(true);
                double t = Math.max(0, wordT);
                wordTimeValue.setText(String.format("%.1f s", t));
                String color = t <= 2.0 ? CyberTheme.RED : (t <= 4.0 ? CyberTheme.AMBER : CyberTheme.CYAN_SOFT);
                wordTimeValue.setStyle("-fx-font-family: 'Courier New';"
                    + "-fx-font-size: 17px;"
                    + "-fx-font-weight: bold;"
                    + "-fx-text-fill: " + color + ";");
            } else {
                wordTimeBox.setVisible(false);
                wordTimeBox.setManaged(false);
            }
        } else if (state.missionProgress() != null) {
            wordTimeBox.setVisible(false);
            wordTimeBox.setManaged(false);
            waveSectionMeta.setText("MISSION TIMER");
            int el = state.missionElapsedSeconds() != null ? state.missionElapsedSeconds() : 0;
            int dur = state.missionDurationSeconds() != null ? state.missionDurationSeconds() : 1;
            int rem = Math.max(0, dur - el);
            waveValue.setText(String.format("%02d:%02d  /  %02d:%02d  ·  %02d:%02d LEFT",
                el / 60, el % 60,
                dur / 60, dur % 60,
                rem / 60, rem % 60));
            int hostileCount = state.lanes() == null ? 0
                : state.lanes().stream().mapToInt(l -> l.words() == null ? 0 : l.words().size()).sum();
            threatsValue.setText(String.format("%02d HOSTILES ON SCREEN", hostileCount));
            threatLevelValue.setText(state.threatLevel());
        } else {
            wordTimeBox.setVisible(false);
            wordTimeBox.setManaged(false);
            waveSectionMeta.setText("ACTIVE WAVE");
            waveValue.setText("WAVE " + state.currentWave() + " / " + state.totalWaves());
            // In breach/demo rounds, derive HOSTILES from the actual lane word chips
            // to ensure the HUD stays consistent with what the player sees.
            int hostileCount = state.lanes() == null ? 0
                : state.lanes().stream().mapToInt(l -> l.words() == null ? 0 : l.words().size()).sum();
            threatsValue.setText(String.format("%02d HOSTILES", hostileCount));
            threatLevelValue.setText(state.threatLevel());
        }
        threatLevelValue.setStyle("-fx-font-family: 'Courier New';"
            + "-fx-font-size: 13px;"
            + "-fx-font-weight: bold;"
            + "-fx-text-fill: " + switch (state.threatLevel()) {
                case "LOW" -> CyberTheme.AMBER;
                case "HIGH", "EXTREME" -> CyberTheme.RED;
                default -> CyberTheme.CYAN;
            } + ";");

        Timeline update = new Timeline(
            new KeyFrame(Duration.millis(280),
                new KeyValue(waveProgressBar.progressProperty(), barProgress, Interpolator.EASE_BOTH))
        );
        update.play();
    }
}
