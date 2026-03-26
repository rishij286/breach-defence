package com.group24.app.view;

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

    public TutorialView() {
        setStyle("-fx-background-color: " + BG + ";");
        setAlignment(Pos.TOP_CENTER);

        Canvas scanCanvas = new Canvas();
        scanCanvas.widthProperty().bind(widthProperty());
        scanCanvas.heightProperty().bind(heightProperty());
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

        BorderPane shell = new BorderPane();
        shell.setStyle("-fx-background-color: transparent;");
        shell.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        shell.prefWidthProperty().bind(widthProperty());
        shell.prefHeightProperty().bind(heightProperty());

        shell.setTop(buildTopNav());
        shell.setCenter(wrapScroll(pageStack));
        shell.setBottom(buildFooter());

        showPage(0);

        StackPane.setAlignment(shell, Pos.TOP_LEFT);
        getChildren().add(shell);
    }

    public Button getBackButton() {
        return backButton;
    }

    public Button getPrevButton() {
        return prevButton;
    }

    public Button getNextButton() {
        return nextButton;
    }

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

    public int getPageCount() {
        return PAGE_COUNT;
    }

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
        Label title = CyberTheme.hudLabel("HELP", 13, CYAN);
        Label sub = CyberTheme.metaLabel("BREACH DEFENSE  ·  QUICK GUIDE");
        titles.getChildren().addAll(title, sub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox dots = new HBox(10);
        dots.setAlignment(Pos.CENTER_RIGHT);
        dots.getChildren().addAll(stepDots);

        nav.getChildren().addAll(mark, titles, spacer, dots);
        return nav;
    }

    private ScrollPane wrapScroll(StackPane pageStack) {
        ScrollPane scroll = new ScrollPane(pageStack);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scroll.setPadding(new Insets(10, 18, 8, 18));
        return scroll;
    }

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

    private VBox buildPageTyping() {
        VBox root = pageShell(
            buildHero("⌨", "HOW TO PLAY", "Type fast. Type clean. Don't let words through."),
            miniHudStrip("LANES", "WORDS → CORE", "YOU", null)
        );
        VBox tips = new VBox(10);
        tips.getChildren().addAll(
            tipRow("1", "START A RUN", "From home, hit START MISSION — words roll down lanes toward your core."),
            tipRow("2", "TYPE IN ORDER", "Match each character left-to-right. Typos sting your accuracy."),
            tipRow("3", "CLEAR = SAFE", "Finish the word before it arrives. Quick, clean clears boost WPM."),
            tipRow("4", "NEED A BREAK?", "PAUSE in-game, or EXIT to return here.")
        );
        root.getChildren().add(tips);
        return root;
    }

    private VBox buildPageBreach() {
        VBox root = pageShell(
            buildHero("▮", "BREACH METER", "Rising pressure when you're losing the wave."),
            breachPreview()
        );
        VBox tips = new VBox(10);
        tips.getChildren().addAll(
            tipRow("◆", "WHERE TO LOOK", "Above the lanes: wave bar + threat level — that's your breach pressure."),
            tipRow("⚡", "WHAT HAPPENS", "Fall behind and the bar climbs; threat goes HIGH when it's serious."),
            tipRow("✓", "FIGHT BACK", "Keep clearing targets — pressure drops when you're ahead of the wave.")
        );
        root.getChildren().add(tips);
        return root;
    }

    private VBox buildPageHealth() {
        VBox root = pageShell(
            buildHero("♥", "YOUR HEALTH", "Shown as SYSTEM INTEGRITY on the top bar."),
            integrityPreview()
        );
        VBox tips = new VBox(10);
        tips.getChildren().addAll(
            tipRow("%", "ONE BAR", "Cyan integrity + percent — that's all your hull has."),
            tipRow("↓", "IT DROPS WHEN…", "You eat mistakes, miss words, or leak damage to the core."),
            tipRow("0", "GAME OVER", "At 0% integrity the defense folds — reset and run it again.")
        );
        root.getChildren().add(tips);
        return root;
    }

    private VBox buildPageScore() {
        VBox root = pageShell(
            buildHero("★", "SCORING", "Points for clears — track your best run."),
            scorePreview()
        );
        VBox tips = new VBox(10);
        tips.getChildren().addAll(
            tipRow("▢", "THIS RUN", "SCORE ticks up as you wipe threats and push the wave."),
            tipRow("▣", "YOUR BEST", "HIGH SCORE is the watermark to beat next time."),
            tipRow("W", "PACING", "WPM + LEVEL update live — nail accuracy, speed follows.")
        );
        root.getChildren().add(tips);
        return root;
    }

    private VBox pageShell(Region... topBits) {
        VBox box = new VBox(14);
        box.setPadding(new Insets(4, 6, 16, 6));
        for (Region r : topBits) {
            box.getChildren().add(r);
        }
        return box;
    }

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
            "-fx-font-family: 'Courier New'; -fx-font-size: 10.5px; -fx-text-fill: " + TEXT_MID + "; -fx-line-spacing: 2px;"
        );
        copy.getChildren().addAll(h, body);
        HBox.setHgrow(copy, Priority.ALWAYS);

        row.getChildren().addAll(badge, copy);
        return row;
    }

    /** Slim “fake HUD” strip for context. */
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

    private StackPane hudChip(String text) {
        Label l = new Label(text);
        l.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-font-weight: bold; -fx-text-fill: " + CYAN + ";"
        );
        StackPane p = new StackPane(l);
        p.setPadding(new Insets(6, 10, 6, 10));
        p.setStyle(
            "-fx-background-color: rgba(0,255,209,0.06); -fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );
        return p;
    }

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

        Label cap = CyberTheme.metaLabel("WAVE PROGRESS  ·  BREACH PRESSURE");
        block.getChildren().addAll(row, bar, cap);
        return block;
    }

    private VBox integrityPreview() {
        VBox block = new VBox(8);
        block.setPadding(new Insets(12, 14, 12, 14));
        block.setStyle(CyberTheme.panelStyle());

        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        Label meta = CyberTheme.metaLabel("SYSTEM INTEGRITY");
        ProgressBar bar = new ProgressBar(0.72);
        bar.setPrefHeight(9);
        HBox.setHgrow(bar, Priority.ALWAYS);
        bar.setStyle("-fx-accent: " + CYAN + ";");
        Label pct = CyberTheme.hudLabel("72%", 12, CYAN);
        row.getChildren().addAll(meta, bar, pct);

        block.getChildren().add(row);
        return block;
    }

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
        wrap.getChildren().addAll(row, CyberTheme.metaLabel("TOP HUD  ·  LIVE STATS"));
        return wrap;
    }

    private VBox miniLabel(String k, String v) {
        VBox vb = new VBox(3);
        vb.getChildren().addAll(CyberTheme.metaLabel(k), CyberTheme.hudLabel(v, 12, TEXT));
        return vb;
    }

    private StackPane scoreChip(String title, String value) {
        VBox inner = new VBox(4, CyberTheme.metaLabel(title), CyberTheme.hudLabel(value, 14, CYAN));
        StackPane p = new StackPane(inner);
        p.setPadding(new Insets(10, 12, 10, 12));
        HBox.setHgrow(p, Priority.ALWAYS);
        p.setStyle(CyberTheme.insetPanelStyle());
        return p;
    }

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
