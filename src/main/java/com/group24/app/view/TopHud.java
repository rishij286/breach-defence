/**
 * Top HUD bar for gameplay stats, power-ups, and actions.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Rishi Jogia
 */
package com.group24.app.view;

import java.util.ArrayList;
import java.util.List;

import com.group24.app.model.GameplayState;
import com.group24.app.model.PowerUpType;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Top HUD bar for gameplay statistics and actions.
 */
public class TopHud extends VBox {
    private final ProgressBar integrityBar;
    private final Label integrityPercent;
    private final Label scoreValue;
    private final Label highScoreValue;
    private final Label levelValue;
    private final Label wpmValue;
    private final List<StackPane> powerUpSlots;
    private final Button saveButton;
    private final Button pauseButton;
    private final Button exitButton;

    /**
     * Builds the HUD rows for integrity, stats, power-ups, and actions.
     */
    public TopHud() {
        setSpacing(12);
        setPadding(new Insets(18, 18, 12, 18));
        setStyle(CyberTheme.panelStyle());
        setEffect(CyberTheme.softGlow());

        HBox topRow = new HBox(16);
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox integrityBox = new VBox(6);
        integrityBox.setPrefWidth(280);
        Label integrityTitle = CyberTheme.metaLabel("SYSTEM INTEGRITY");
        HBox integrityRow = new HBox(10);
        integrityRow.setAlignment(Pos.CENTER_LEFT);
        integrityBar = new ProgressBar(0.78);
        integrityBar.setPrefHeight(10);
        integrityBar.setMaxWidth(Double.MAX_VALUE);
        integrityBar.setStyle("-fx-accent: " + CyberTheme.CYAN + ";");
        HBox.setHgrow(integrityBar, Priority.ALWAYS);
        integrityPercent = CyberTheme.hudLabel("78%", 12, CyberTheme.CYAN);
        integrityRow.getChildren().addAll(integrityBar, integrityPercent);
        integrityBox.getChildren().addAll(integrityTitle, integrityRow);
        HBox.setHgrow(integrityBox, Priority.ALWAYS);

        HBox statRow = new HBox(10,
            statCard("SCORE", scoreValue = CyberTheme.hudLabel("000000", 15, CyberTheme.TEXT)),
            statCard("HIGH SCORE", highScoreValue = CyberTheme.hudLabel("000000", 15, CyberTheme.CYAN)),
            statCard("LEVEL", levelValue = CyberTheme.hudLabel("ROUND 1", 15, CyberTheme.TEXT)),
            statCard("WPM", wpmValue = CyberTheme.hudLabel("72", 15, CyberTheme.AMBER))
        );

        Region centerSpacer = new Region();
        HBox.setHgrow(centerSpacer, Priority.ALWAYS);

        VBox powerUpBox = new VBox(6);
        powerUpBox.getChildren().add(CyberTheme.metaLabel("POWER-UP SLOTS"));
        HBox slotsRow = new HBox(8);
        powerUpSlots = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            StackPane slot = new StackPane();
            slot.setPrefSize(56, 40);
            slot.setStyle(CyberTheme.insetPanelStyle());
            powerUpSlots.add(slot);
            slotsRow.getChildren().add(slot);
        }
        powerUpBox.getChildren().add(slotsRow);

        saveButton = CyberTheme.accentButton("SAVE");
        pauseButton = CyberTheme.accentButton("PAUSE");
        exitButton = CyberTheme.accentButton("EXIT");
        styleExitButton(false);
        exitButton.setOnMouseEntered(event -> styleExitButton(true));
        exitButton.setOnMouseExited(event -> styleExitButton(false));

        VBox actionBox = new VBox(8, saveButton, pauseButton, exitButton);
        actionBox.setAlignment(Pos.CENTER_RIGHT);

        topRow.getChildren().addAll(integrityBox, statRow, centerSpacer, powerUpBox, actionBox);
        getChildren().add(topRow);
    }

    /**
     * Updates the HUD from the current gameplay state.
     *
     * @param state the gameplay state to display
     */
    public void applyState(GameplayState state) {
        updateIntegrity(state.systemIntegrity());
        scoreValue.setText(String.format("%06d", state.score()));
        highScoreValue.setText(String.format("%06d", state.highScore()));
        levelValue.setText(state.level());
        wpmValue.setText(Integer.toString(state.wordsPerMinute()));
        updatePowerUps(state);
    }

    /**
     * Returns the save button.
     *
     * @return the save button
     */
    public Button getSaveButton() {
        return saveButton;
    }

    /**
     * Returns the pause button.
     *
     * @return the pause button
     */
    public Button getPauseButton() {
        return pauseButton;
    }

    /**
     * Returns the exit button.
     *
     * @return the exit button
     */
    public Button getExitButton() {
        return exitButton;
    }

    /**
     * Builds a compact stat card with a title and value.
     *
     * @param title the stat title
     * @param value the stat value label
     * @return the stat card container
     */
    private StackPane statCard(String title, Label value) {
        VBox body = new VBox(4, CyberTheme.metaLabel(title), value);
        StackPane wrapper = new StackPane(body);
        wrapper.setPadding(new Insets(10, 12, 10, 12));
        wrapper.setStyle(CyberTheme.insetPanelStyle());
        return wrapper;
    }

    /**
     * Applies the exit button style for the hover state.
     *
     * @param hovered {@code true} when the pointer is over the button
     */
    private void styleExitButton(boolean hovered) {
        String borderColor = hovered ? "rgba(255,77,109,0.85)" : "rgba(255,77,109,0.55)";
        String background = hovered ? "rgba(255,77,109,0.2)" : "rgba(255,77,109,0.12)";
        exitButton.setStyle("-fx-background-color: " + background + ";"
            + "-fx-border-color: " + borderColor + ";"
            + "-fx-border-width: 1;"
            + "-fx-text-fill: " + CyberTheme.RED + ";"
            + "-fx-font-family: 'Courier New';"
            + "-fx-font-weight: bold;"
            + "-fx-font-size: 11px;"
            + "-fx-padding: 8 14 8 14;");
    }

    /**
     * Animates the integrity bar and percent label.
     *
     * @param progress the integrity value from 0.0 to 1.0
     */
    private void updateIntegrity(double progress) {
        Timeline update = new Timeline(
            new KeyFrame(Duration.millis(250),
                new KeyValue(integrityBar.progressProperty(), progress, Interpolator.EASE_BOTH))
        );
        update.play();
        integrityPercent.setText((int) Math.round(progress * 100) + "%");
    }

    /**
     * Refreshes the visible power-up slots from the current state.
     *
     * @param state the gameplay state to display
     */
    private void updatePowerUps(GameplayState state) {
        GameplayState.ActivePowerEffectState freeze = state.activePowerEffects().stream()
            .filter(effect -> effect.type() == PowerUpType.FREEZE)
            .findFirst()
            .orElse(null);
        GameplayState.PowerUpHudEvent event = state.lastPowerUpEvent();

        // Slot 0: freeze countdown when active.
        if (freeze != null) {
            setPowerUpSlot(powerUpSlots.get(0), "FREEZE " + String.format("%.1fs", freeze.secondsRemaining()), PowerUpType.FREEZE);
        } else {
            setPowerUpSlot(powerUpSlots.get(0), "EMPTY", null);
        }

        // Slot 1: firewall burst activation flash.
        if (event != null && event.type() == PowerUpType.FIREWALL_BURST && event.secondsRemaining() > 1e-9) {
            setPowerUpSlot(powerUpSlots.get(1), "BURST", PowerUpType.FIREWALL_BURST);
        } else {
            setPowerUpSlot(powerUpSlots.get(1), "EMPTY", null);
        }

        // Slot 2: integrity patch activation flash.
        if (event != null && event.type() == PowerUpType.INTEGRITY_PATCH && event.secondsRemaining() > 1e-9) {
            setPowerUpSlot(powerUpSlots.get(2), "PATCH", PowerUpType.INTEGRITY_PATCH);
        } else {
            setPowerUpSlot(powerUpSlots.get(2), "EMPTY", null);
        }

        // Fallback to legacy static labels when there is no active effect/event.
        if (freeze == null && (event == null || event.secondsRemaining() <= 1e-9)) {
            List<String> legacy = state.powerUps();
            for (int i = 0; i < powerUpSlots.size() && i < legacy.size(); i++) {
                setPowerUpSlot(powerUpSlots.get(i), legacy.get(i), null);
            }
        }
    }

    /**
     * Sets the text and styling for one power-up slot.
     *
     * @param slot the slot container
     * @param text the text to show
     * @param type the power-up type, or {@code null} for an empty slot
     */
    private void setPowerUpSlot(StackPane slot, String text, PowerUpType type) {
        slot.getChildren().clear();
        String color = type == null ? CyberTheme.TEXT_DIM : type.colorHex();
        Label label = CyberTheme.hudLabel(text, 9, color);
        label.setWrapText(true);
        slot.getChildren().add(label);

        if (type == null) {
            slot.setStyle(CyberTheme.insetPanelStyle());
            return;
        }

        slot.setStyle("-fx-background-color: rgba(8,14,24,0.88);"
            + "-fx-border-color: " + type.colorHex() + ";"
            + "-fx-border-width: 1.2;"
            + "-fx-border-radius: 6;"
            + "-fx-background-radius: 6;");
    }
}
