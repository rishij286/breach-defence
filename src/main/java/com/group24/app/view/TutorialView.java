/**
 * Tutorial view for the Breach Defense application.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Yuvraj Sharma
 */
package com.group24.app.view;

import com.group24.app.model.GameplayState;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.transform.Scale;
import javafx.util.Duration;

/**
 * Multi-page operator tutorial with visual hierarchy: hero blocks, tip tiles, and HUD cues.
 */
public class TutorialView extends StackPane {

    private static final String BG       = CyberTheme.BG;
    private static final String PANEL    = CyberTheme.PANEL;
    private static final String CYAN     = CyberTheme.CYAN;
    private static final String AMBER    = CyberTheme.AMBER;
    private static final String TEXT     = CyberTheme.TEXT;
    private static final String TEXT_MID = CyberTheme.TEXT_MID;
    private static final String TEXT_DIM = CyberTheme.TEXT_DIM;
    private static final String BORDER   = CyberTheme.BORDER;
    private static final String BORDER_BRIGHT = CyberTheme.BORDER_BRIGHT;

    private static final int PAGE_COUNT = 4;

    private final Button backButton;
    private final Button prevButton;
    private final Button nextButton;
    private final Label pageIndicator;
    private final Circle[] stepDots = new Circle[PAGE_COUNT];
    private final VBox[] pages = new VBox[PAGE_COUNT];

    private final BorderPane guideShell;
    private final BorderPane practiceShell;
    private Label practiceInstruction;
    private ProgressBar practiceIntegrityBar;
    private Label practiceLivesLabel;
    private TutorialLaneView practiceLane;
    private Button practiceBackButton;
    private Button referenceFromPracticeButton;
    private Button continueLessonButton;
    private HBox practiceGateRow;
    private Region typingFocusSink;
    private Label practiceTypingGateHint;
    private Timeline gateHintPulse;

    /**
     * Builds the tutorial guide pages and the hands-on practice layer.
     */
    public TutorialView() {
        setStyle("-fx-background-color: " + BG + ";");
        setAlignment(Pos.TOP_CENTER);

        Canvas scanCanvas = new Canvas();
        scanCanvas.widthProperty().bind(widthProperty());
        scanCanvas.heightProperty().bind(heightProperty());
        scanCanvas.setMouseTransparent(true);
        StackPane.setAlignment(scanCanvas, Pos.TOP_LEFT);
        startScanlines(scanCanvas);
        getChildren().add(scanCanvas);

        backButton = outlineButton("← BACK TO MENU");
        prevButton = outlineButton("← PREV");
        nextButton = outlineButton("NEXT →");
        pageIndicator = CyberTheme.metaLabel("");

        for (int i = 0; i < PAGE_COUNT; i++) {
            Circle d = new Circle(5);
            d.setStroke(Color.web(CYAN, 0.4));
            d.setStrokeWidth(1);
            stepDots[i] = d;
        }

        pages[0] = buildPageTyping();
        pages[1] = buildPageBreach();
        pages[2] = buildPageHealth();
        pages[3] = buildPageScore();

        StackPane pageStack = new StackPane();
        for (VBox page : pages) {
            page.setMaxWidth(1400);
            page.prefWidthProperty().bind(Bindings.createDoubleBinding(
                () -> Math.min(Math.max(getWidth() - 48, 400), 1400),
                widthProperty()));
            StackPane.setAlignment(page, Pos.TOP_CENTER);
            pageStack.getChildren().add(page);
        }

        guideShell = new BorderPane();
        guideShell.setStyle("-fx-background-color: transparent;");
        guideShell.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        guideShell.prefWidthProperty().bind(widthProperty());
        guideShell.prefHeightProperty().bind(heightProperty());

        guideShell.setTop(buildTopNav());
        guideShell.setCenter(wrapScroll(pageStack));
        guideShell.setBottom(buildFooter());

        showPage(0);

        practiceShell = buildPracticeShell();

        StackPane.setAlignment(guideShell, Pos.TOP_LEFT);
        StackPane.setAlignment(practiceShell, Pos.TOP_LEFT);
        getChildren().addAll(guideShell, practiceShell);
        showPracticeLayer(false);
    }

    /**
     * Returns the back button.
     *
     * @return the back button
     */
    public Button getBackButton() {
        return backButton;
    }

    /**
     * Returns the previous-page button.
     *
     * @return the previous-page button
     */
    public Button getPrevButton() {
        return prevButton;
    }

    /**
     * Returns the next-page button.
     *
     * @return the next-page button
     */
    public Button getNextButton() {
        return nextButton;
    }

    /**
     * Shows the requested tutorial page.
     *
     * @param index the page index
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    public void showPage(int index) {
        int i = Math.max(0, Math.min(index, PAGE_COUNT - 1));
        for (int p = 0; p < PAGE_COUNT; p++) {
            pages[p].setVisible(p == i);
            pages[p].setManaged(p == i);
        }

        String[] titles = { "HOW TO PLAY", "BREACH METER", "YOUR HEALTH", "SCORING" };
        pageIndicator.setText(titles[i] + "  ·  " + (i + 1) + " / " + PAGE_COUNT);

        for (int p = 0; p < PAGE_COUNT; p++) {
            boolean on = p == i;
            stepDots[p].setFill(on ? Color.web(CYAN, 0.95) : Color.web(CYAN, 0.12));
            stepDots[p].setEffect(on ? CyberTheme.softGlow() : null);
        }

        prevButton.setDisable(i == 0);
        nextButton.setDisable(i == PAGE_COUNT - 1);
    }

    /**
     * Returns the number of tutorial pages.
     *
     * @return the page count
     */
    public int getPageCount() {
        return PAGE_COUNT;
    }

    /**
     * Returns whether the practice layer is visible.
     *
     * @return {@code true} when the practice layer is visible
     */
    public boolean isPracticeLayerVisible() {
        return practiceShell.isVisible();
    }

    /**
     * Shows or hides the practice layer.
     *
     * @param show {@code true} to show the practice layer
     */
    public void showPracticeLayer(boolean show) {
        practiceShell.setVisible(show);
        practiceShell.setManaged(show);
        guideShell.setVisible(!show);
        guideShell.setManaged(!show);
        if (!show) {
            stopGateHintPulse();
        }
    }

    /**
     * Sets the practice instruction text.
     *
     * @param text the instruction text
     */
    public void setPracticeInstruction(String text) {
        practiceInstruction.setText(text);
    }

    /**
     * Sets the practice integrity bar value.
     *
     * @param integrity01 the integrity ratio from 0.0 to 1.0
     */
    public void setPracticeIntegrity(double integrity01) {
        practiceIntegrityBar.setProgress(Math.max(0, Math.min(1, integrity01)));
    }

    /**
     * Sets the practice lives counter.
     *
     * @param current the current lives
     * @param max the maximum lives
     */
    public void setPracticeLives(int current, int max) {
        practiceLivesLabel.setText("LIVES  " + current + " / " + max);
    }

    /**
     * Applies the tutorial lane state.
     *
     * @param state the lane state to display
     */
    public void applyPracticeLane(GameplayState.AttackLaneState state) {
        practiceLane.applyState(state);
    }

    /**
     * Shows or hides the continue lesson button.
     *
     * @param visible {@code true} to show the button
     */
    public void setContinueLessonVisible(boolean visible) {
        continueLessonButton.setVisible(visible);
        continueLessonButton.setManaged(visible);
        syncPracticeGateRow();
    }

    /**
     * Shown when the drill is visible but keyboard input is not yet accepted (e.g. before CONTINUE).
     */
    /**
     * Shows or hides the typing gate hint.
     *
     * @param visible {@code true} to show the hint
     */
    public void setPracticeTypingGateHintVisible(boolean visible) {
        practiceTypingGateHint.setVisible(visible);
        practiceTypingGateHint.setManaged(visible);
        if (visible) {
            startGateHintPulse();
        } else {
            stopGateHintPulse();
        }
        syncPracticeGateRow();
    }

    /**
     * Keeps the gate row visible only when one of its controls is visible.
     */
    private void syncPracticeGateRow() {
        if (practiceGateRow == null) {
            return;
        }
        boolean hintOn = practiceTypingGateHint != null && practiceTypingGateHint.isVisible();
        boolean contOn = continueLessonButton != null && continueLessonButton.isVisible();
        practiceGateRow.setVisible(hintOn || contOn);
        practiceGateRow.setManaged(hintOn || contOn);
    }

    /**
     * Starts the hint pulse animation.
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    private void startGateHintPulse() {
        stopGateHintPulse();
        practiceTypingGateHint.setOpacity(1);
        gateHintPulse = new Timeline(
            new KeyFrame(Duration.ZERO, e -> practiceTypingGateHint.setOpacity(1)),
            new KeyFrame(Duration.millis(1100), e -> practiceTypingGateHint.setOpacity(0.78)),
            new KeyFrame(Duration.millis(2200), e -> practiceTypingGateHint.setOpacity(1))
        );
        gateHintPulse.setCycleCount(Timeline.INDEFINITE);
        gateHintPulse.play();
    }

    /**
     * Stops the hint pulse animation.
     */
    private void stopGateHintPulse() {
        if (gateHintPulse != null) {
            gateHintPulse.stop();
            gateHintPulse = null;
        }
        if (practiceTypingGateHint != null) {
            practiceTypingGateHint.setOpacity(1);
        }
    }

    /**
     * Returns the practice back button.
     *
     * @return the practice back button
     */
    public Button getPracticeBackButton() {
        return practiceBackButton;
    }

    /**
     * Returns the HUD reference button.
     *
     * @return the HUD reference button
     */
    public Button getReferenceFromPracticeButton() {
        return referenceFromPracticeButton;
    }

    /**
     * Returns the continue lesson button.
     *
     * @return the continue lesson button
     */
    public Button getContinueLessonButton() {
        return continueLessonButton;
    }

    /**
     * Moves keyboard focus to an invisible sink over the practice area so key events are delivered
     * reliably (buttons no longer own focus after CONTINUE).
     */
    /**
     * Requests keyboard focus for the invisible practice sink.
     */
    public void requestTypingFocus() {
        if (typingFocusSink == null) {
            return;
        }
        javafx.application.Platform.runLater(() -> {
            if (!practiceShell.isVisible()) {
                return;
            }
            typingFocusSink.requestFocus();
            javafx.application.Platform.runLater(() -> {
                if (practiceShell.isVisible()) {
                    typingFocusSink.requestFocus();
                }
            });
        });
    }

    /**
     * Builds the practice mode shell.
     *
     * @return the practice shell
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    private BorderPane buildPracticeShell() {
        BorderPane bp = new BorderPane();
        bp.setStyle("-fx-background-color: transparent;");
        bp.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        bp.prefWidthProperty().bind(widthProperty());
        bp.prefHeightProperty().bind(heightProperty());

        practiceBackButton = outlineButton("← BACK TO MENU");
        referenceFromPracticeButton = outlineButton("HUD REFERENCE");
        continueLessonButton = CyberTheme.accentButton("CONTINUE →");
        continueLessonButton.setVisible(false);
        continueLessonButton.setManaged(false);

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(8, 16, 8, 16));
        top.setMinHeight(44);
        top.setStyle(
            "-fx-background-color: " + PANEL + ";"
                + "-fx-border-color: transparent transparent " + CYAN + " transparent;"
                + "-fx-border-width: 0 0 1 0;"
        );
        StackPane mark = new StackPane();
        mark.setPrefSize(36, 32);
        mark.setStyle(
            "-fx-background-color: rgba(0,255,209,0.06); -fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );
        Label markLbl = new Label("▶");
        markLbl.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + CYAN + ";"
        );
        mark.getChildren().add(markLbl);
        VBox titles = new VBox(2);
        titles.getChildren().addAll(
            CyberTheme.hudLabel("HANDS-ON TUTORIAL", 13, CYAN),
            CyberTheme.tutorialHelperLabel("Short drill — you'll type on the next step.")
        );
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);
        top.getChildren().addAll(mark, titles, topSpacer);
        bp.setTop(top);

        practiceInstruction = CyberTheme.tutorialMissionLabel("");

        javafx.beans.binding.DoubleBinding drillContentWidth = Bindings.createDoubleBinding(
            () -> Math.min(960, Math.max(480, getWidth() - 56)),
            widthProperty());

        practiceIntegrityBar = new ProgressBar(1);
        practiceIntegrityBar.setMaxWidth(Double.MAX_VALUE);
        practiceIntegrityBar.setPrefHeight(7);
        practiceIntegrityBar.setStyle("-fx-accent: " + CYAN + ";");

        practiceLivesLabel = CyberTheme.drillStatLabel("LIVES  3 / 3");

        HBox integrityRow = new HBox(10);
        integrityRow.setAlignment(Pos.CENTER_LEFT);
        Label integMeta = CyberTheme.drillStatLabel("SYSTEM INTEGRITY");
        Region integGrow = new Region();
        HBox.setHgrow(integGrow, Priority.ALWAYS);
        practiceLivesLabel.setMinWidth(Region.USE_PREF_SIZE);
        integrityRow.getChildren().addAll(integMeta, practiceIntegrityBar, integGrow, practiceLivesLabel);

        practiceLane = new TutorialLaneView();
        practiceLane.maxWidthProperty().bind(drillContentWidth);

        SystemCoreView serverCore = new SystemCoreView();
        serverCore.setPickOnBounds(false);
        Scale shrink = new Scale(0.46, 0.46, 110, 180);
        serverCore.getTransforms().add(shrink);

        VBox serverCol = new VBox(2);
        serverCol.setAlignment(Pos.CENTER);
        serverCol.setMaxWidth(148);
        serverCol.setMinWidth(128);
        serverCol.setPrefWidth(136);
        serverCol.setPickOnBounds(false);
        Label serverTag = CyberTheme.hudLabel("SERVER", 10, CYAN);
        serverTag.setStyle(serverTag.getStyle() + "-fx-letter-spacing: 1.2;");
        serverCol.getChildren().addAll(serverCore, serverTag);

        practiceLane.setServerSidePanel(serverCol);

        Label caption = CyberTheme.tutorialHelperLabel(
            "Dim = queue. Bright = type this. It moves right as the red bar fills — clear it before the server."
        );
        caption.maxWidthProperty().bind(Bindings.subtract(drillContentWidth, 28));
        caption.setStyle(caption.getStyle() + "-fx-font-size: 11px; -fx-line-spacing: 2px;");

        VBox laneTip = new VBox(5);
        laneTip.setPadding(new Insets(8, 10, 8, 12));
        laneTip.setStyle(
            "-fx-background-color: rgba(0,255,209,0.06);"
                + "-fx-border-color: rgba(0,255,209,0.35) transparent transparent rgba(0,255,209,0.55);"
                + "-fx-border-width: 1 0 0 4;"
        );
        Label laneTipHead = CyberTheme.hudLabel("READ THE LANE", 10, CYAN);
        laneTip.getChildren().addAll(laneTipHead, caption);

        practiceTypingGateHint = CyberTheme.tutorialCalloutLabel(
            "Press CONTINUE — then type the bright word only."
        );
        practiceTypingGateHint.maxWidthProperty().bind(Bindings.subtract(drillContentWidth, 200));
        practiceTypingGateHint.setVisible(false);
        practiceTypingGateHint.setManaged(false);

        Region gateMidSpacer = new Region();
        HBox.setHgrow(gateMidSpacer, Priority.ALWAYS);

        practiceGateRow = new HBox(12);
        practiceGateRow.setAlignment(Pos.CENTER_LEFT);
        practiceGateRow.setPadding(new Insets(2, 0, 0, 0));
        practiceGateRow.getChildren().addAll(practiceTypingGateHint, gateMidSpacer, continueLessonButton);
        practiceGateRow.setVisible(false);
        practiceGateRow.setManaged(false);

        VBox missionShell = new VBox(8);
        missionShell.setPadding(new Insets(10, 14, 10, 14));
        missionShell.maxWidthProperty().bind(drillContentWidth);
        missionShell.setStyle(
            "-fx-background-color: rgba(6, 14, 26, 0.72);"
                + "-fx-border-color: transparent transparent transparent rgba(0,255,209,0.45);"
                + "-fx-border-width: 0 0 0 3;"
        );
        missionShell.getChildren().addAll(practiceInstruction, practiceGateRow);

        VBox drillCard = new VBox(8);
        drillCard.setPadding(new Insets(10, 12, 12, 12));
        drillCard.maxWidthProperty().bind(drillContentWidth);
        drillCard.setStyle(
            "-fx-background-color: rgba(7, 16, 28, 0.96);"
                + "-fx-border-color: rgba(0,255,209,0.45) rgba(0,255,209,0.18) rgba(0,255,209,0.18) rgba(0,255,209,0.18);"
                + "-fx-border-width: 1;"
                + "-fx-background-radius: 2;"
                + "-fx-border-radius: 2;"
        );
        drillCard.setEffect(CyberTheme.softGlow());
        drillCard.getChildren().addAll(laneTip, integrityRow, practiceLane);

        VBox centerContent = new VBox(10);
        centerContent.setPadding(new Insets(6, 16, 8, 16));
        centerContent.maxWidthProperty().bind(drillContentWidth);
        centerContent.getChildren().addAll(missionShell, drillCard);

        continueLessonButton.setMinWidth(132);
        continueLessonButton.setMinHeight(34);

        typingFocusSink = new Region();
        typingFocusSink.setFocusTraversable(true);
        typingFocusSink.setMouseTransparent(true);
        typingFocusSink.setOpacity(0);
        StackPane centerOuter = new StackPane(centerContent);
        StackPane.setAlignment(centerContent, Pos.TOP_CENTER);

        StackPane centerStack = new StackPane(centerOuter, typingFocusSink);
        StackPane.setAlignment(centerOuter, Pos.TOP_CENTER);
        StackPane.setAlignment(typingFocusSink, Pos.CENTER);
        typingFocusSink.prefWidthProperty().bind(centerStack.widthProperty());
        typingFocusSink.prefHeightProperty().bind(centerStack.heightProperty());

        ScrollPane practiceScroll = new ScrollPane(centerStack);
        practiceScroll.setFitToWidth(true);
        practiceScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        practiceScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        practiceScroll.setPadding(new Insets(6, 0, 6, 0));

        BorderPane.setAlignment(practiceScroll, Pos.TOP_CENTER);
        bp.setCenter(practiceScroll);

        HBox bot = new HBox(12);
        bot.setPadding(new Insets(10, 16, 12, 16));
        bot.setMinHeight(50);
        bot.setAlignment(Pos.CENTER_LEFT);
        bot.setStyle(
            "-fx-background-color: " + PANEL + ";"
                + "-fx-border-color: " + CYAN + " transparent transparent transparent;"
                + "-fx-border-width: 1 0 0 0;"
        );
        Region botSpacer = new Region();
        HBox.setHgrow(botSpacer, Priority.ALWAYS);
        bot.getChildren().addAll(practiceBackButton, referenceFromPracticeButton, botSpacer);
        bp.setBottom(bot);

        return bp;
    }

    /**
     * Builds the tutorial top navigation bar.
     *
     * @return the top navigation bar
     */
    private HBox buildTopNav() {
        HBox nav = new HBox(12);
        nav.setAlignment(Pos.CENTER_LEFT);
        nav.setPadding(new Insets(10, 18, 10, 18));
        nav.setMinHeight(48);
        nav.setStyle(
            "-fx-background-color: " + PANEL + ";"
                + "-fx-border-color: transparent transparent " + CYAN + " transparent;"
                + "-fx-border-width: 0 0 1 0;"
        );

        StackPane mark = new StackPane();
        mark.setPrefSize(36, 32);
        mark.setStyle(
            "-fx-background-color: rgba(0,255,209,0.06); -fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );
        Label markLbl = new Label("?");
        markLbl.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + CYAN + ";"
        );
        mark.getChildren().add(markLbl);

        VBox titles = new VBox(2);
        Label title = CyberTheme.hudLabel("HUD REFERENCE", 14, CYAN);
        Label sub = CyberTheme.tutorialHelperLabel("Skim anytime — open from home or from the drill.");
        titles.getChildren().addAll(title, sub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox dots = new HBox(10);
        dots.setAlignment(Pos.CENTER_RIGHT);
        dots.getChildren().addAll(stepDots);

        nav.getChildren().addAll(mark, titles, spacer, dots);
        return nav;
    }

    /**
     * Wraps the page stack in a scroll pane.
     *
     * @param pageStack the page stack to wrap
     * @return the scroll pane
     */
    private ScrollPane wrapScroll(StackPane pageStack) {
        ScrollPane scroll = new ScrollPane(pageStack);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scroll.setPadding(new Insets(10, 18, 8, 18));
        return scroll;
    }

    /**
     * Builds the tutorial footer row.
     *
     * @return the footer row
     */
    private HBox buildFooter() {
        HBox bar = new HBox(14);
        bar.setPadding(new Insets(12, 18, 14, 18));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle(
            "-fx-background-color: " + PANEL + ";"
                + "-fx-border-color: " + BORDER + " transparent transparent transparent;"
                + "-fx-border-width: 1 0 0 0;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        pageIndicator.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 10px; -fx-text-fill: " + TEXT_MID + ";"
                + "-fx-letter-spacing: 0.5;"
        );

        HBox navCluster = new HBox(12);
        navCluster.setAlignment(Pos.CENTER_RIGHT);
        navCluster.getChildren().addAll(prevButton, nextButton);

        bar.getChildren().addAll(backButton, spacer, pageIndicator, navCluster);
        return bar;
    }

    // ── Pages ─────────────────────────────────────────────────────────────────

    /**
     * Builds the typing tutorial page.
     *
     * @return the typing page
     */
    private VBox buildPageTyping() {
        VBox root = pageShell(
            buildHero("⌨", "HOW TO PLAY", "Type each word before it reaches your core."),
            miniHudStrip("LANES", "WORDS → CORE", "YOU", null)
        );
        VBox tips = new VBox(10);
        tips.getChildren().addAll(
            tipRow("1", "START", "From home: START MISSION. Words move toward you — clear them in order."),
            tipRow("2", "CLEAR", "Finish the active word before it hits. PAUSE or EXIT when you need a break.")
        );
        root.getChildren().add(tips);
        return root;
    }

    /**
     * Builds the breach meter tutorial page.
     *
     * @return the breach page
     */
    private VBox buildPageBreach() {
        VBox root = pageShell(
            buildHero("▮", "BREACH METER", "Pressure rises when you fall behind the wave."),
            breachPreview()
        );
        VBox tips = new VBox(10);
        tips.getChildren().addAll(
            tipRow("◆", "WATCH THE BAR", "Wave progress and threat level sit above the lanes."),
            tipRow("✓", "STAY AHEAD", "Keep clearing — pressure drops when you're on top of the wave.")
        );
        root.getChildren().add(tips);
        return root;
    }

    /**
     * Builds the health tutorial page.
     *
     * @return the health page
     */
    private VBox buildPageHealth() {
        VBox root = pageShell(
            buildHero("♥", "YOUR HEALTH", "One integrity bar — don't let it hit zero."),
            integrityPreview()
        );
        VBox tips = new VBox(10);
        tips.getChildren().addAll(
            tipRow("%", "INTEGRITY", "Cyan bar + percent = how much you can absorb."),
            tipRow("0", "GAME OVER", "At 0% you're out — reset and run again.")
        );
        root.getChildren().add(tips);
        return root;
    }

    /**
     * Builds the scoring tutorial page.
     *
     * @return the score page
     */
    private VBox buildPageScore() {
        VBox root = pageShell(
            buildHero("★", "SCORING", "Score goes up as you clear — beat your best."),
            scorePreview()
        );
        VBox tips = new VBox(10);
        tips.getChildren().addAll(
            tipRow("▢", "THIS RUN", "SCORE and WPM update live as you play."),
            tipRow("▣", "HIGH SCORE", "Your best run is saved — try to top it next time.")
        );
        root.getChildren().add(tips);
        return root;
    }

    /**
     * Wraps the top content blocks for a tutorial page.
     *
     * @param topBits the content blocks to include
     * @return the page shell
     */
    private VBox pageShell(Region... topBits) {
        VBox box = new VBox(14);
        box.setPadding(new Insets(4, 6, 16, 6));
        for (Region r : topBits) {
            box.getChildren().add(r);
        }
        return box;
    }

    /**
     * Builds a large tutorial hero block.
     *
     * @param glyph the icon glyph
     * @param title the hero title
     * @param tagline the hero tagline
     * @return the hero row
     */
    private HBox buildHero(String glyph, String title, String tagline) {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);

        StackPane badge = new StackPane();
        badge.setMinSize(72, 72);
        badge.setMaxSize(72, 72);
        badge.setStyle(
            "-fx-background-color: rgba(0,255,209,0.07); -fx-border-color: " + BORDER_BRIGHT + "; -fx-border-width: 1;"
        );
        Label g = new Label(glyph);
        g.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 28px; -fx-text-fill: " + CYAN + ";"
        );
        badge.getChildren().add(g);
        badge.setEffect(CyberTheme.softGlow());

        VBox text = new VBox(6);
        Label t = CyberTheme.hudLabel(title, 18, CYAN);
        t.setEffect(new DropShadow(10, Color.web(CYAN, 0.35)));
        Label tag = new Label(tagline);
        tag.setWrapText(true);
        tag.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12px; -fx-text-fill: " + TEXT_MID + "; -fx-line-spacing: 2px;"
        );
        text.getChildren().addAll(t, tag);
        HBox.setHgrow(text, Priority.ALWAYS);

        row.getChildren().addAll(badge, text);
        row.setPadding(new Insets(0, 0, 4, 0));
        return row;
    }

    /**
     * Builds a tutorial tip row.
     *
     * @param badgeText the badge text
     * @param headline the headline text
     * @param line the body text
     * @return the tip row
     */
    private HBox tipRow(String badgeText, String headline, String line) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.TOP_LEFT);
        row.setPadding(new Insets(12, 14, 12, 14));
        row.setStyle(CyberTheme.insetPanelStyle());

        StackPane badge = new StackPane();
        badge.setMinSize(40, 40);
        badge.setMaxSize(40, 40);
        badge.setStyle(
            "-fx-background-color: rgba(0,255,209,0.1); -fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );
        Label b = new Label(badgeText);
        b.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + AMBER + ";"
        );
        badge.getChildren().add(b);

        VBox copy = new VBox(4);
        Label h = new Label(headline);
        h.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px; -fx-font-weight: bold;"
                + "-fx-text-fill: " + TEXT + "; -fx-letter-spacing: 1.2;"
        );
        Label body = new Label(line);
        body.setWrapText(true);
        body.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px; -fx-text-fill: " + TEXT_MID + "; -fx-line-spacing: 3px;"
        );
        copy.getChildren().addAll(h, body);
        HBox.setHgrow(copy, Priority.ALWAYS);

        row.getChildren().addAll(badge, copy);
        return row;
    }

    /** Slim "fake HUD" strip for context. */
    /**
     * Builds the compact HUD strip for the tutorial page.
     *
     * @param left the left chip text
     * @param mid the middle chip text
     * @param right the right chip text
     * @param extra the optional extra chip text
     * @return the HUD strip
     */
    private HBox miniHudStrip(String left, String mid, String right, String extra) {
        HBox strip = new HBox(8);
        strip.setAlignment(Pos.CENTER_LEFT);
        strip.setPadding(new Insets(10, 12, 10, 12));
        strip.setStyle(CyberTheme.panelStyle());
        strip.setEffect(CyberTheme.softGlow());

        strip.getChildren().add(hudChip(left));
        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);
        strip.getChildren().addAll(hudChip(mid), grow, hudChip(right));
        if (extra != null) {
            strip.getChildren().add(hudChip(extra));
        }
        return strip;
    }

    /**
     * Builds a small HUD chip.
     *
     * @param text the chip text
     * @return the chip container
     */
    private StackPane hudChip(String text) {
        Label l = new Label(text);
        l.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + CYAN + ";"
        );
        StackPane p = new StackPane(l);
        p.setPadding(new Insets(6, 10, 6, 10));
        p.setStyle(
            "-fx-background-color: rgba(0,255,209,0.06); -fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );
        return p;
    }

    /**
     * Builds the breach preview panel.
     *
     * @return the breach preview panel
     */
    private VBox breachPreview() {
        VBox block = new VBox(8);
        block.setPadding(new Insets(12, 14, 12, 14));
        block.setStyle(CyberTheme.panelStyle());

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getChildren().addAll(
            miniLabel("WAVE", "2 / 3"),
            miniLabel("THREAT", "MED")
        );
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        row.getChildren().add(sp);

        ProgressBar bar = new ProgressBar(0.55);
        bar.setPrefHeight(8);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setStyle("-fx-accent: " + CyberTheme.CYAN_SOFT + ";");
        VBox.setVgrow(bar, Priority.NEVER);

        Label cap = CyberTheme.tutorialHelperLabel("WAVE PROGRESS  ·  BREACH PRESSURE");
        block.getChildren().addAll(row, bar, cap);
        return block;
    }

    /**
     * Builds the integrity preview panel.
     *
     * @return the integrity preview panel
     */
    private VBox integrityPreview() {
        VBox block = new VBox(8);
        block.setPadding(new Insets(12, 14, 12, 14));
        block.setStyle(CyberTheme.panelStyle());

        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        Label meta = CyberTheme.statTickLabel("SYSTEM INTEGRITY");
        ProgressBar bar = new ProgressBar(0.72);
        bar.setPrefHeight(9);
        HBox.setHgrow(bar, Priority.ALWAYS);
        bar.setStyle("-fx-accent: " + CYAN + ";");
        Label pct = CyberTheme.hudLabel("72%", 12, CYAN);
        row.getChildren().addAll(meta, bar, pct);

        block.getChildren().add(row);
        return block;
    }

    /**
     * Builds the score preview panel.
     *
     * @return the score preview panel
     */
    private VBox scorePreview() {
        HBox row = new HBox(10);
        row.getChildren().addAll(
            scoreChip("SCORE", "024580"),
            scoreChip("HIGH", "051200"),
            scoreChip("WPM", "68")
        );
        VBox wrap = new VBox(8);
        wrap.setPadding(new Insets(12, 14, 12, 14));
        wrap.setStyle(CyberTheme.panelStyle());
        wrap.getChildren().addAll(row, CyberTheme.tutorialHelperLabel("TOP HUD  ·  LIVE STATS"));
        return wrap;
    }

    /**
     * Builds a small label/value pair for preview panels.
     *
     * @param k the key text
     * @param v the value text
     * @return the label pair container
     */
    private VBox miniLabel(String k, String v) {
        VBox vb = new VBox(3);
        vb.getChildren().addAll(CyberTheme.metaLabel(k), CyberTheme.hudLabel(v, 12, TEXT));
        return vb;
    }

    /**
     * Builds a score chip for the score preview panel.
     *
     * @param title the chip title
     * @param value the chip value
     * @return the score chip
     */
    private StackPane scoreChip(String title, String value) {
        VBox inner = new VBox(4, CyberTheme.metaLabel(title), CyberTheme.hudLabel(value, 14, CYAN));
        StackPane p = new StackPane(inner);
        p.setPadding(new Insets(10, 12, 10, 12));
        HBox.setHgrow(p, Priority.ALWAYS);
        p.setStyle(CyberTheme.insetPanelStyle());
        return p;
    }

    /**
     * Builds an outline-style button for tutorial navigation.
     *
     * @param text the button text
     * @return the styled button
     */
    private Button outlineButton(String text) {
        Button b = new Button(text);
        String base =
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px; -fx-font-weight: bold;"
                + "-fx-text-fill: " + CYAN + "; -fx-background-color: transparent;"
                + "-fx-padding: 8 16 8 16; -fx-border-color: " + BORDER + "; -fx-border-width: 1;";
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(
            base + "-fx-background-color: rgba(0,255,209,0.1);"));
        b.setOnMouseExited(e -> b.setStyle(base));
        return b;
    }

    /**
     * Animates the tutorial scanline background.
     *
     * @param canvas the canvas to draw on
     */
    private void startScanlines(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        Timeline scanlineAnimation = new Timeline(new KeyFrame(Duration.millis(50), event -> {
            double cw = canvas.getWidth();
            double ch = canvas.getHeight();
            if (cw <= 0 || ch <= 0) {
                return;
            }
            gc.setFill(Color.web(BG));
            gc.fillRect(0, 0, cw, ch);
            gc.setStroke(Color.web("rgba(0, 255, 209, 0.02)"));
            gc.setLineWidth(1);
            for (int y = 0; y < ch; y += 3) {
                gc.strokeLine(0, y, cw, y);
            }
        }));
        scanlineAnimation.setCycleCount(Timeline.INDEFINITE);
        scanlineAnimation.play();
    }
}
