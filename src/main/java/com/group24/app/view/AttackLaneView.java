package com.group24.app.view;

import java.util.List;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Visual lane showing attack progress and word targets.
 */
public class AttackLaneView extends VBox {
    private final Label headerLabel;
    private final Label activeLabel;
    private final ProgressBar attackBar;
    private final StackPane laneShell;
    private final FlowPane wordCloud;
    private final Timeline activePulse;
    private final Rectangle activeRail;

    public AttackLaneView() {
        setSpacing(5);
        setPadding(new Insets(0));
        setFillWidth(true);

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        headerLabel = CyberTheme.hudLabel("ATTACK PROGRESS - LANE 1", 10, CyberTheme.CYAN);
        headerLabel.setStyle(headerLabel.getStyle() + "-fx-letter-spacing: 1.3;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        activeLabel = CyberTheme.metaLabel("[ ACTIVE INPUT ]");
        activeLabel.setVisible(false);
        activeLabel.setManaged(false);

        header.getChildren().addAll(headerLabel, spacer, activeLabel);

        attackBar = new ProgressBar(0);
        attackBar.setMaxWidth(Double.MAX_VALUE);
        attackBar.setPrefHeight(7);
        attackBar.setStyle("-fx-accent: " + CyberTheme.RED + ";");

        wordCloud = new FlowPane();
        wordCloud.setHgap(8);
        wordCloud.setVgap(8);
        wordCloud.setAlignment(Pos.CENTER_LEFT);
        wordCloud.setPadding(new Insets(14, 18, 14, 18));
        wordCloud.setPrefWrapLength(640);
        HBox laneContent = new HBox(wordCloud);
        laneContent.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(wordCloud, Priority.ALWAYS);
        laneContent.setPrefHeight(82);

        activeRail = new Rectangle(4, 62, Color.web(CyberTheme.CYAN, 0.7));
        activeRail.setArcWidth(4);
        activeRail.setArcHeight(4);
        activeRail.setVisible(false);
        activeRail.managedProperty().bind(activeRail.visibleProperty());

        laneShell = new StackPane(new HBox(14, activeRail, laneContent));
        laneShell.setAlignment(Pos.CENTER_LEFT);
        laneShell.setPadding(new Insets(8));
        laneShell.setMinHeight(92);
        laneShell.setMaxWidth(Double.MAX_VALUE);
        laneShell.setStyle(CyberTheme.panelStyle());
        laneShell.setEffect(CyberTheme.softGlow());

        activePulse = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(laneShell.opacityProperty(), 1.0)),
            new KeyFrame(Duration.millis(900), new KeyValue(laneShell.opacityProperty(), 0.9, Interpolator.EASE_BOTH)),
            new KeyFrame(Duration.millis(1800), new KeyValue(laneShell.opacityProperty(), 1.0, Interpolator.EASE_BOTH))
        );
        activePulse.setCycleCount(Animation.INDEFINITE);

        getChildren().addAll(header, attackBar, laneShell);
    }

    public void applyState(GameplayState.AttackLaneState state) {
        headerLabel.setText("ATTACK PROGRESS - LANE " + state.laneNumber());
        setProgress(state.attackProgress());
        setWords(state.words(), state.typedPrefixLength(), state.wrongKeyFlash());
        setActive(state.active());
    }

    public void setProgress(double progress) {
        Timeline update = new Timeline(
            new KeyFrame(Duration.millis(220),
                new KeyValue(attackBar.progressProperty(), progress, Interpolator.EASE_BOTH))
        );
        update.play();
    }

    public void setWords(List<String> words, Integer typedPrefixLength, boolean wrongKeyFlash) {
        wordCloud.getChildren().clear();
        for (int i = 0; i < words.size(); i++) {
            String word = words.get(i);
            boolean first = i == 0;
            Integer prefix = (typedPrefixLength != null && first) ? typedPrefixLength : null;
            boolean flash = wrongKeyFlash && first;
            wordCloud.getChildren().add(new WordTargetView(word, prefix, flash));
        }
    }

    public void setActive(boolean active) {
        activeRail.setVisible(active);
        activeLabel.setVisible(active);
        activeLabel.setManaged(active);

        if (active) {
            laneShell.setStyle("-fx-background-color: linear-gradient(to right, rgba(0,255,209,0.08), rgba(10,18,32,0.95));"
                + "-fx-border-color: " + CyberTheme.CYAN + ";"
                + "-fx-border-width: 1.1;");
            laneShell.setEffect(CyberTheme.strongGlow());
            activePulse.play();
        } else {
            laneShell.setStyle(CyberTheme.panelStyle());
            laneShell.setEffect(CyberTheme.softGlow());
            activePulse.stop();
            laneShell.setOpacity(1.0);
        }
    }
}
