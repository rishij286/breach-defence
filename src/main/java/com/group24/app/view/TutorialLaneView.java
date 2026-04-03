/**
 * Tutorial lane view for the hands-on drill and server-side target row.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Yuvraj Sharma
 */
package com.group24.app.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.group24.app.model.GameplayState;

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

/**
 * Tutorial lane: queued words sit on the left; the active word slides left-to-right along the
 * track and stops at the inner edge of a {@linkplain #setServerSidePanel server column} on the same row,
 * so motion reads as traveling toward the defended system.
 */
public class TutorialLaneView extends VBox {

    private static final double TRACK_PAD = 14;
    private static final double TRACK_H = 92;
    private static final double GHOST_GAP = 10;
    private static final double ACTIVE_LEAD_GAP = 14;
    /** Breathing room so the chip does not clip the divider before the server column. */
    private static final double TRACK_END_PAD = 8;

    private final Label headerLabel;
    private final ProgressBar attackBar;
    private final Pane slideTrack;
    private final StackPane laneShell;
    private final HBox laneRow;

    private final List<WordTargetView> chips = new ArrayList<>();
    private List<String> lastWords = List.of();
    private Integer lastPfx = null;
    private boolean lastFlash;
    private double lastProgress;
    private Region serverSidePanel;
    /** Active word string — used for stable slide layout (width no longer jitters each keystroke). */
    private String lastActiveWord = "";

    /**
     * Builds the tutorial lane shell and sliding track.
     */
    public TutorialLaneView() {
        setSpacing(4);
        setPadding(new Insets(0));
        setFillWidth(true);

        headerLabel = CyberTheme.hudLabel("ATTACK PROGRESS — QUEUE → SERVER", 10, CyberTheme.CYAN);
        headerLabel.setStyle(headerLabel.getStyle() + "-fx-letter-spacing: 0.65;");

        attackBar = new ProgressBar(0);
        attackBar.setMaxWidth(Double.MAX_VALUE);
        attackBar.setPrefHeight(6);
        attackBar.setStyle(
            "-fx-accent: " + CyberTheme.RED + ";"
                + "-fx-control-inner-background: rgba(42, 14, 24, 0.95);"
        );

        slideTrack = new Pane();
        slideTrack.setMinHeight(TRACK_H);
        slideTrack.setPrefHeight(TRACK_H);
        slideTrack.setMaxHeight(TRACK_H);
        slideTrack.setMinWidth(200);
        slideTrack.setStyle(
            CyberTheme.panelStyle()
                + "-fx-background-color: linear-gradient(to right, rgba(0,255,209,0.06), rgba(10,18,32,0.92));"
        );
        VBox.setVgrow(slideTrack, Priority.NEVER);

        laneShell = new StackPane(slideTrack);
        laneShell.setPadding(new Insets(6));
        laneShell.setMinHeight(TRACK_H + 12);
        laneShell.setMaxWidth(Double.MAX_VALUE);
        laneShell.setStyle(CyberTheme.panelStyle());
        laneShell.setEffect(CyberTheme.softGlow());

        slideTrack.prefWidthProperty().bind(laneShell.widthProperty());
        slideTrack.maxWidthProperty().bind(laneShell.widthProperty());

        slideTrack.widthProperty().addListener((o, a, b) -> layoutChips(lastProgress));
        slideTrack.heightProperty().addListener((o, a, b) -> layoutChipsVertically());

        laneRow = new HBox(10);
        laneRow.setAlignment(Pos.CENTER_LEFT);
        laneRow.setFillHeight(false);
        HBox.setHgrow(laneShell, Priority.ALWAYS);
        laneRow.getChildren().add(laneShell);

        getChildren().addAll(headerLabel, attackBar, laneRow);
    }

    /**
     * Places a fixed-width panel (e.g. {@link SystemCoreView} + label) on the same row as the word track.
     * The active chip’s path ends at the track’s right edge, flush with this column.
     */
    /**
     * Places a fixed-width panel on the same row as the word track.
     *
     * @param panel the server-side panel to show, or {@code null}
     */
    public void setServerSidePanel(Region panel) {
        if (serverSidePanel != null) {
            laneRow.getChildren().remove(serverSidePanel);
        }
        serverSidePanel = panel;
        if (panel != null) {
            panel.setPickOnBounds(false);
            panel.setMinWidth(Region.USE_PREF_SIZE);
            laneRow.getChildren().add(panel);
        }
        layoutChips(lastProgress);
    }

    /**
     * Applies the current tutorial lane state.
     *
     * @param state the lane state to display
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    public void applyState(GameplayState.AttackLaneState state) {
        double ap = Math.max(0, Math.min(1, state.attackProgress()));
        attackBar.setProgress(ap);
        lastProgress = ap;

        List<GameplayState.WordTargetState> wordStates = state.words();
        if (wordStates.isEmpty()) {
            slideTrack.getChildren().clear();
            chips.clear();
            lastWords = List.of();
            lastPfx = null;
            lastActiveWord = "";
            return;
        }

        lastActiveWord = wordStates.get(0).text();

        Integer pfx = null;
        boolean flash = false;
        GameplayState.WordTargetState first = wordStates.get(0);
        if (first.strictPerLetterHighlight()) {
            pfx = first.highlightPrefixLength();
        }
        flash = first.wrongKeyFlash();

        List<String> texts = wordStates.stream().map(GameplayState.WordTargetState::text).toList();
        boolean structureChanged = !texts.equals(lastWords);

        if (structureChanged) {
            lastWords = new ArrayList<>(texts);
            lastPfx = pfx;
            lastFlash = flash;
            slideTrack.getChildren().clear();
            chips.clear();

            for (int i = 0; i < wordStates.size(); i++) {
                GameplayState.WordTargetState ws = wordStates.get(i);
                WordTargetView chip = new WordTargetView(ws);
                if (i != 0) {
                    chip.setOpacity(0.45);
                }
                chips.add(chip);
                chip.applyCss();
                chip.layout();
            }
            for (int i = chips.size() - 1; i >= 0; i--) {
                slideTrack.getChildren().add(chips.get(i));
            }
            layoutChipsVertically();
        } else if (!Objects.equals(pfx, lastPfx) || flash != lastFlash) {
            lastPfx = pfx;
            lastFlash = flash;
            if (!chips.isEmpty()) {
                WordTargetView activeChip = chips.get(0);
                int ti = pfx != null ? pfx : 0;
                activeChip.updateEndlessVisual(lastActiveWord, ti, flash);
                activeChip.applyCss();
                activeChip.layout();
            }
        }

        layoutChips(ap);
    }

    /**
     * Estimates the width of the active chip for layout purposes.
     *
     * @param word the active word
     * @return the estimated width
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    private static double estimatedActiveChipWidth(String word) {
        if (word == null || word.isEmpty()) {
            return 76;
        }
        return Math.max(76, 17.5 * word.length() + 48);
    }

    /**
     * Lays out the chips horizontally along the slide track.
     *
     * @param attackProgress the active word progress value
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    private void layoutChips(double attackProgress) {
        if (chips.isEmpty()) {
            return;
        }
        double trackW = slideTrack.getWidth();
        if (trackW <= TRACK_PAD * 2 + 40) {
            return;
        }

        WordTargetView active = chips.get(0);
        active.applyCss();
        active.layout();
        double measuredW = Math.max(active.getBoundsInLocal().getWidth(), active.prefWidth(-1));
        double activeW = Math.max(measuredW, estimatedActiveChipWidth(lastActiveWord));

        double xCursor = TRACK_PAD;
        for (int i = chips.size() - 1; i >= 1; i--) {
            WordTargetView ghost = chips.get(i);
            ghost.applyCss();
            ghost.layout();
            double gw = Math.max(ghost.getBoundsInLocal().getWidth(), ghost.prefWidth(-1));
            ghost.setLayoutX(xCursor);
            xCursor += gw + GHOST_GAP;
        }

        xCursor += ACTIVE_LEAD_GAP;
        double activeStart = xCursor;
        double usableRight = trackW - TRACK_PAD - TRACK_END_PAD;
        double travel = usableRight - activeStart - activeW;
        if (travel < 20) {
            travel = 20;
        }
        double xActive = activeStart + travel * Math.max(0, Math.min(1, attackProgress));
        active.setLayoutX(xActive);
    }

    /**
     * Centers the chips vertically within the slide track.
     */
    private void layoutChipsVertically() {
        double h = slideTrack.getHeight();
        for (WordTargetView chip : chips) {
            double ch = chip.prefHeight(-1);
            chip.setLayoutY(Math.max(0, (h - ch) / 2));
        }
    }
}
