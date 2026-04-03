/**
 * Attack lane view for showing attack progress and moving word targets.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Rishi Jogia
 */
package com.group24.app.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.group24.app.model.GameplayState;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Visual lane showing attack progress and horizontally sliding word targets.
 */
public class AttackLaneView extends VBox {
    private static final double LANE_PAD = 14;
    private static final double RIGHT_RESERVE = 28;

    private final HBox headerRow;
    private final Label headerLabel;
    private final Label activeLabel;
    private final ProgressBar attackBar;
    private final StackPane laneShell;
    private final WordLanePane wordTrack;
    private final Timeline activePulse;
    private final Rectangle activeRail;

    /**
     * Creates the lane header, progress bar, and word track for a single attack lane.
     */
    public AttackLaneView() {
        setSpacing(5);
        setPadding(new Insets(0));
        setFillWidth(true);

        headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        headerLabel = CyberTheme.hudLabel("ATTACK PROGRESS - LANE 1", 10, CyberTheme.CYAN);
        headerLabel.setStyle(headerLabel.getStyle() + "-fx-letter-spacing: 1.3;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        activeLabel = CyberTheme.metaLabel("ACTIVE INPUT");
        activeLabel.setVisible(false);
        activeLabel.setManaged(false);

        headerRow.getChildren().addAll(headerLabel, spacer, activeLabel);

        attackBar = new ProgressBar(0);
        attackBar.setMaxWidth(Double.MAX_VALUE);
        attackBar.setPrefHeight(7);
        attackBar.setStyle("-fx-accent: " + CyberTheme.RED + ";");

        wordTrack = new WordLanePane();
        wordTrack.setMinHeight(82);
        wordTrack.setPrefHeight(82);
        HBox laneContent = new HBox(wordTrack);
        HBox.setHgrow(laneContent, Priority.ALWAYS);
        laneContent.setAlignment(Pos.CENTER_LEFT);
        laneContent.setMinHeight(82);
        laneContent.setPrefHeight(82);
        wordTrack.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(wordTrack, Priority.ALWAYS);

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

        getChildren().addAll(headerRow, attackBar, laneShell);
    }

    /**
     * Applies the current lane state to the progress bar, labels, and word track.
     *
     * @param state the lane state to display
     */
    public void applyState(GameplayState.AttackLaneState state) {
        String family = state.attackFamilyLabel();
        // Mission & endless: keep header; hide per-lane progress bar (word motion still shows threat).
        attackBar.setVisible(!state.hidePerLaneAttackBar());
        attackBar.setManaged(!state.hidePerLaneAttackBar());

        if (family != null) {
            headerLabel.setText(family.toUpperCase(Locale.ROOT) + "  ·  LANE " + state.laneNumber());
        } else {
            headerLabel.setText("ATTACK PROGRESS  ·  LANE " + state.laneNumber());
        }
        setProgress(state.attackProgress());
        wordTrack.setWordStates(state.words());
        setActive(state.active());
    }

    /**
     * Animates the visible progress bar to the given value.
     *
     * @param progress the progress value from 0.0 to 1.0
     */
    public void setProgress(double progress) {
        Timeline update = new Timeline(
            new KeyFrame(Duration.millis(220),
                new KeyValue(attackBar.progressProperty(), progress, Interpolator.EASE_BOTH))
        );
        update.play();
    }

    /**
     * Toggles the active visual state for the lane shell and active input label.
     *
     * @param active {@code true} when this lane is the focused lane
     */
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

    /**
     * Positions word chips along the X axis from left (0) toward the defended core on the right (1).
     */
    private static final class WordLanePane extends Pane {
        private final List<GameplayState.WordTargetState> states = new ArrayList<>();
        private final List<WordTargetView> chips = new ArrayList<>();

        /**
         * Updates the displayed word chips to match the current lane state.
         *
         * @param words the words currently present in the lane
         */
        void setWordStates(List<GameplayState.WordTargetState> words) {
            states.clear();
            states.addAll(words);
            // Reuse chip nodes to keep layout stable and avoid flicker/disappearing text.
            while (chips.size() < words.size()) {
                WordTargetView chip = new WordTargetView(words.get(chips.size()));
                chips.add(chip);
                getChildren().add(chip);
            }
            while (chips.size() > words.size()) {
                int lastIdx = chips.size() - 1;
                WordTargetView removed = chips.remove(lastIdx);
                getChildren().remove(removed);
            }
            for (int i = 0; i < words.size(); i++) {
                chips.get(i).applyState(words.get(i));
            }
            requestLayout();
        }
        /**
         * Lays out each word chip along the lane based on its logical position.
         */
        // This method was implemented with assistance from Claude Haiku 4.5
        @Override
        protected void layoutChildren() {
            double w = getWidth();
            double h = getHeight();
            if (w <= 0 || h <= 0 || chips.isEmpty()) {
                return;
            }
            double usable = Math.max(48, w - LANE_PAD - RIGHT_RESERVE - LANE_PAD);
            for (int i = 0; i < chips.size(); i++) {
                WordTargetView chip = chips.get(i);
                GameplayState.WordTargetState st = states.get(i);
                // In a Pane, children are not auto-resized. If we don't resizeRelocate,
                // Region width/height can remain 0 and TextFlow will wrap vertically.
                double pw = chip.prefWidth(-1);
                double ph = chip.prefHeight(-1);
                int len = Math.max(1, st.text().length());
                boolean strict = st.strictPerLetterHighlight();
                double perChar = strict ? 10.0 : 8.0;
                double estimatedMinWidth = len * perChar + (strict ? 48 : 40);

                // If layout isn't done yet, pref sizes can still be ~0; fall back to an estimate
                // based on word length so the text has room to render horizontally.
                if (pw <= 1.0) {
                    pw = estimatedMinWidth;
                } else {
                    pw = Math.max(pw, estimatedMinWidth);
                }
                if (ph <= 1.0) {
                    ph = strict ? 34 : 28;
                }

                double x = LANE_PAD + st.position01() * usable;
                if (x + pw > w - RIGHT_RESERVE) {
                    x = Math.max(LANE_PAD, w - RIGHT_RESERVE - pw);
                }
                double y = Math.max(0, (h - ph) / 2);
                chip.resizeRelocate(x, y, pw, ph);
            }
        }
    }
}
