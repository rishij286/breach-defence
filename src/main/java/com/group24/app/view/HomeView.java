package com.group24.app.view;

import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import com.group24.app.game.MissionMode;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ProgressBar;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.util.Duration;
import javafx.util.StringConverter;

public class HomeView extends StackPane {

    // ── Colours ────────────────────────────────────────────────────────────────
    private static final String BG        = "#050A0F";
    private static final String PANEL     = "#0A1220";
    private static final String CYAN      = "#00FFD1";
    private static final String RED       = "#FF2D55";
    private static final String TEXT_DIM  = "#4A7A8A";
    private static final String TEXT_MID  = "#8AB8C8";
    private static final String BORDER    = "rgba(0,255,209,0.25)";

    // ── Public controls ────────────────────────────────────────────────────────
    private final Label         usernameLabel;
    private final Label         highestWpmLabel;
    private final Label         missionsLabel;
    private final Label         missionTitleLabel;
    private final Label         missionDescLabel;
    private final Button        startMissionButton;
    private final ComboBox<MissionMode> missionModeCombo;
    private final Button        tutorialButton;
    private final Button        helpButton;
    private final Button        creditsButton;
    private final Button        logoutButton;
    private final Button        settingsButton;
    private final Button        profileButton;
    private final ProgressBar   overallProgress;
    private final Label         overallPctLabel;
    private final Label         currentWpmLabel;
    private final MissionCardComponent[] missionCards = new MissionCardComponent[10];
    private final Label         bestSessionLabel;
    private final Label         avgWpmLabel;
    private final Label         accuracyLabel;
    private final Label         totalTimeLabel;
    private final Pane[]        achievementSlots = new Pane[3];

    public HomeView() {
        setStyle("-fx-background-color: " + BG + ";");
        setAlignment(Pos.TOP_CENTER);

        Canvas scanCanvas = new Canvas();
        scanCanvas.widthProperty().bind(widthProperty());
        scanCanvas.heightProperty().bind(heightProperty());
        StackPane.setAlignment(scanCanvas, Pos.TOP_LEFT);
        startScanlines(scanCanvas);
        getChildren().add(scanCanvas);

        Pane hexPane = new Pane();
        CyberDecor.bindHexBackdrop(this, hexPane, CYAN);
        getChildren().add(hexPane);

        BorderPane shell = new BorderPane();
        shell.setStyle("-fx-background-color: transparent;");
        shell.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        shell.prefWidthProperty().bind(widthProperty());
        shell.prefHeightProperty().bind(heightProperty());

        settingsButton      = iconButton("⚙");
        profileButton       = iconButton("👤");
        settingsButton.setFocusTraversable(false);
        profileButton.setFocusTraversable(false);
        shell.setTop(buildTopNav());

        usernameLabel     = cyberLabel("OPERATOR_7749", 13, CYAN);
        highestWpmLabel   = cyberLabel("---",           12, CYAN);
        missionsLabel     = cyberLabel("00/00",         12, CYAN);
        missionTitleLabel = cyberLabel("OPERATION: DARK VECTOR", 15, CYAN);
        missionDescLabel  = cyberLabel(
            "Infiltrate the enemy subnet and neutralize all intrusion attempts before the firewall collapses.",
            11, TEXT_MID);
        missionDescLabel.setWrapText(true);
        overallPctLabel   = cyberLabel("0%",     11, CYAN);
        currentWpmLabel   = cyberLabel("## WPM", 10, CYAN);
        bestSessionLabel  = statValueLabel("--- WPM");
        avgWpmLabel       = statValueLabel("--- WPM");
        accuracyLabel     = statValueLabel("---%");
        totalTimeLabel    = statValueLabel("-- hrs");

        // Initialize 10 mission cards
        for (int i = 0; i < 10; i++) {
            int missionNum = i + 1;
            String missionName = "MISSION " + missionNum;
            missionCards[i] = new MissionCardComponent(missionNum, missionName);
        }
        for (int i = 0; i < 3; i++) achievementSlots[i] = achievementSlot();

        startMissionButton = primaryButton("▶  PRIMARY: START MISSION");
        startMissionButton.setFocusTraversable(false);
        missionModeCombo = createMissionModeCombo();
        missionModeCombo.setFocusTraversable(false);
        overallProgress    = cyberProgressBar(0.0);

        shell.setCenter(buildBody());

        tutorialButton = ghostButton("TUTORIAL");
        helpButton    = ghostButton("HELP");
        creditsButton = ghostButton("CREDITS");
        logoutButton  = dangerButton("LOGOUT / EXIT");
        tutorialButton.setFocusTraversable(false);
        helpButton.setFocusTraversable(false);
        creditsButton.setFocusTraversable(false);
        logoutButton.setFocusTraversable(false);
        shell.setBottom(buildFooter());

        shell.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(700), shell);
        ft.setFromValue(0); ft.setToValue(1);
        ft.setDelay(Duration.millis(100));
        ft.play();

        applyMissionBriefing(MissionMode.STORY_OPS);

        StackPane.setAlignment(shell, Pos.TOP_LEFT);
        getChildren().add(shell);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PUBLIC API
    // ══════════════════════════════════════════════════════════════════════════

    public void setUsername(String name)           { usernameLabel.setText(name); }
    public void setHighestWpm(int wpm)             { highestWpmLabel.setText(wpm + " WPM"); }
    public void setMissions(int done, int total)   { missionsLabel.setText(done + "/" + total); }
    public void setMissionTitle(String t)          { missionTitleLabel.setText("OPERATION: " + t.toUpperCase()); }
    public void setMissionDesc(String d)           { missionDescLabel.setText(d); }
    public void setCurrentWpm(int wpm)             { currentWpmLabel.setText(wpm + " WPM"); }
    public void setOverallProgress(double pct)     {
        double clamped = Math.max(0.0, Math.min(1.0, pct));
        overallProgress.setProgress(clamped);
        overallPctLabel.setText((int) Math.round(clamped * 100) + "%");
    }
    public void setBestSession(int wpm)            { bestSessionLabel.setText(wpm + " WPM"); }
    public void setAvgWpm(int wpm)                 { avgWpmLabel.setText(wpm + " WPM"); }
    public void setAccuracy(double pct)            { accuracyLabel.setText((int)pct + "%"); }
    public void setTotalTime(double hrs)           { totalTimeLabel.setText(String.format("%.1f hrs", hrs)); }
    public void setStartMissionLabel(String s)     { startMissionButton.setText("▶  " + s.toUpperCase()); }

    public Button getStartMissionButton()    { return startMissionButton; }

    public ComboBox<MissionMode> getMissionModeCombo() {
        return missionModeCombo;
    }

    public MissionMode getSelectedMissionMode() {
        MissionMode m = missionModeCombo.getValue();
        return m != null ? m : MissionMode.STORY_OPS;
    }
    public Button getTutorialButton()        { return tutorialButton; }
    public Button getHelpButton()            { return helpButton; }
    public Button getCreditsButton()         { return creditsButton; }
    public Button getLogoutButton()          { return logoutButton; }
    public Button getSettingsButton()        { return settingsButton; }
    public Button getProfileButton()         { return profileButton; }
    public Pane   getAchievementSlot(int i)  { return achievementSlots[i]; }

    /**
     * Returns the mission card at the given index (0-9).
     */
    public MissionCardComponent getMissionCard(int index) {
        if (index < 0 || index >= 10) {
            return null;
        }
        return missionCards[index];
    }

    /**
     * Sets the state of the mission card at the given index.
     */
    public void setMissionCardState(int missionNumber, MissionCardState state) {
        if (missionNumber >= 1 && missionNumber <= 10) {
            missionCards[missionNumber - 1].setState(state);
        }
    }

    /**
     * Sets whether the mission card at the given index is clickable.
     */
    public void setMissionCardClickable(int missionNumber, boolean clickable) {
        if (missionNumber >= 1 && missionNumber <= 10) {
            missionCards[missionNumber - 1].setClickable(clickable);
        }
    }

    /**
     * Registers a click handler for the mission card at the given index.
     */
    public void setMissionCardClickHandler(int missionNumber, javafx.event.EventHandler<javafx.scene.input.MouseEvent> handler) {
        if (missionNumber >= 1 && missionNumber <= 10) {
            missionCards[missionNumber - 1].setOnMissionCardClicked(handler);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // LAYOUT BUILDERS
    // ══════════════════════════════════════════════════════════════════════════

    private HBox buildTopNav() {
        HBox nav = new HBox(12);
        nav.setAlignment(Pos.CENTER_LEFT);
        nav.setPadding(new Insets(0, 20, 0, 16));
        nav.setMinHeight(52);
        nav.setStyle(
            "-fx-background-color: " + PANEL + ";" +
            "-fx-border-color: transparent transparent " + CYAN + " transparent;" +
            "-fx-border-width: 0 0 1 0;"
        );

        StackPane logoBox = new StackPane();
        logoBox.setPrefSize(44, 36);
        logoBox.setStyle(
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;" +
            "-fx-background-color: rgba(0,255,209,0.05);"
        );
        logoBox.getChildren().add(buildShieldMini());

        Label title = new Label("BREACH DEFENSE");
        title.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 15px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + CYAN + "; -fx-letter-spacing: 3;"
        );
        title.setEffect(new DropShadow(8, Color.web(CYAN, 0.7)));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label ping = new Label("● ONLINE");
        ping.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-text-fill: " + CYAN + ";");

        // FIX 1: Timeline is final — cannot use anonymous subclass {{ }} initializer
        Timeline blink = new Timeline(
            new KeyFrame(Duration.ZERO,        new KeyValue(ping.opacityProperty(), 1.0)),
            new KeyFrame(Duration.millis(900),  new KeyValue(ping.opacityProperty(), 0.15)),
            new KeyFrame(Duration.millis(1800), new KeyValue(ping.opacityProperty(), 1.0))
        );
        blink.setCycleCount(Animation.INDEFINITE);
        blink.play();

        nav.getChildren().addAll(logoBox, title, spacer, ping,
            settingsButton, profileButton);
        return nav;
    }

    private VBox buildBody() {
        VBox body = new VBox(10);
        body.setPadding(new Insets(12, 14, 10, 14));
        body.setStyle("-fx-background-color: transparent;");

        HBox row1 = new HBox(10);
        row1.setPrefHeight(300);

        VBox leftCol = new VBox(10);
        leftCol.setPrefWidth(195);
        leftCol.setMinWidth(195);
        leftCol.getChildren().addAll(buildProfileCard(), buildAchievementsCard());

        VBox rightCol = new VBox(10);
        HBox.setHgrow(rightCol, Priority.ALWAYS);
        rightCol.getChildren().addAll(buildMissionCard(), startMissionButton, buildMissionModeRow());

        row1.getChildren().addAll(leftCol, rightCol);
        VBox.setVgrow(row1, Priority.ALWAYS);

        VBox tracker = buildTrackerPanel();
        body.getChildren().addAll(row1, tracker);
        return body;
    }

    private VBox buildProfileCard() {
        VBox card = new VBox(10);
        card.setPadding(new Insets(12, 14, 12, 14));
        card.setStyle(panelStyle());
        card.setEffect(subtleGlow());

        StackPane avatar = new StackPane();
        avatar.setPrefSize(72, 72);
        avatar.setMaxSize(72, 72);
        avatar.setStyle(
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;" +
            "-fx-background-color: rgba(0,255,209,0.04);"
        );
        Label avatarLbl = new Label("[ AVATAR ]");
        avatarLbl.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 8px; -fx-text-fill: " + TEXT_DIM + ";");
        avatar.getChildren().add(avatarLbl);

        StackPane avatarWrap = new StackPane(avatar);
        avatarWrap.setAlignment(Pos.CENTER);
    
        HBox userBar = new HBox();
        userBar.setAlignment(Pos.CENTER);
        userBar.setPadding(new Insets(6, 10, 6, 10));
        userBar.setStyle(
            "-fx-background-color: rgba(0,255,209,0.08);" +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );
        userBar.getChildren().add(usernameLabel);

        card.getChildren().addAll(sectionHeader("PLAYER PROFILE"), avatarWrap, userBar,
            statRow("Highest WPM:", highestWpmLabel),
            statRow("Missions:",    missionsLabel));
        return card;
    }

    @SuppressWarnings("ManualArrayToCollectionCopy")
    private VBox buildAchievementsCard() {
        VBox card = new VBox(10);
        card.setPadding(new Insets(12, 14, 12, 14));
        card.setStyle(panelStyle());
        card.setEffect(subtleGlow());
        VBox.setVgrow(card, Priority.ALWAYS);

        HBox slots = new HBox(8);
        slots.setAlignment(Pos.CENTER_LEFT);
        for (Pane slot : achievementSlots) slots.getChildren().add(slot);

        card.getChildren().addAll(sectionHeader("ACHIEVEMENTS"), slots);
        return card;
    }

    private VBox buildMissionCard() {
        VBox card = new VBox(10);
        card.setPadding(new Insets(12, 16, 12, 16));
        card.setStyle(panelStyle());
        card.setEffect(subtleGlow());
        VBox.setVgrow(card, Priority.ALWAYS);

        StackPane hero = new StackPane();
        hero.setPrefHeight(110);
        VBox.setVgrow(hero, Priority.ALWAYS);
        hero.setStyle(
            "-fx-background-color: rgba(0,255,209,0.03);" +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;" +
            "-fx-border-style: dashed;"
        );
        Label heroLbl = new Label("[ MISSION BRIEFING VISUAL ]");
        heroLbl.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 10px; -fx-text-fill: " + TEXT_DIM + ";");
        hero.getChildren().add(heroLbl);

        card.getChildren().addAll(sectionHeader("FEATURED MISSION"), hero, missionTitleLabel, missionDescLabel);
        return card;
    }

    private VBox buildMissionModeRow() {
        VBox row = new VBox(6);
        row.setMaxWidth(Double.MAX_VALUE);
        row.getChildren().addAll(sectionHeader("MISSION MODE"), missionModeCombo);
        return row;
    }

    private ComboBox<MissionMode> createMissionModeCombo() {
        ComboBox<MissionMode> combo = new ComboBox<>();
        combo.getItems().addAll(MissionMode.values());
        combo.getSelectionModel().select(MissionMode.STORY_OPS);
        combo.setMaxWidth(Double.MAX_VALUE);
        combo.setConverter(new StringConverter<>() {
            @Override
            public String toString(MissionMode object) {
                return object == null ? "" : object.getDisplayName();
            }

            @Override
            public MissionMode fromString(String string) {
                return null;
            }
        });
        applyMissionModeComboStyle(combo);
        combo.valueProperty().addListener((obs, oldVal, newVal) -> applyMissionBriefing(newVal));
        return combo;
    }

    private void applyMissionBriefing(MissionMode mode) {
        if (mode == null) {
            return;
        }
        setMissionTitle(mode.getOperationName());
        setMissionDesc(mode.getBriefing());
    }

    private void applyMissionModeComboStyle(ComboBox<MissionMode> combo) {
        combo.setStyle(
            "-fx-font-family: 'Courier New'; "
                + "-fx-font-size: 11px; "
                + "-fx-text-fill: " + CYAN + "; "
                + "-fx-background-color: rgba(6,22,28,0.95); "
                + "-fx-border-color: " + BORDER + "; "
                + "-fx-border-width: 1; "
                + "-fx-padding: 8 10 8 10; "
                + "-fx-control-inner-background: rgba(6,22,28,0.95);"
        );
        combo.setButtonCell(new ListCell<MissionMode>() {
            @Override
            protected void updateItem(MissionMode item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getDisplayName());
                }
                setStyle(
                    "-fx-text-fill: " + CYAN + "; -fx-background-color: transparent; "
                        + "-fx-font-family: 'Courier New'; -fx-font-size: 11px;"
                );
            }
        });
        combo.setCellFactory(lv -> new ListCell<MissionMode>() {
            @Override
            protected void updateItem(MissionMode item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getDisplayName());
                }
                setStyle(
                    "-fx-text-fill: " + TEXT_MID + "; -fx-background-color: rgba(0,255,209,0.06); "
                        + "-fx-font-family: 'Courier New'; -fx-font-size: 11px;"
                );
            }
        });
    }

    private VBox buildTrackerPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(14, 16, 14, 16));
        panel.setStyle(panelStyle());
        panel.setEffect(subtleGlow());

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);
        headerRow.getChildren().add(sectionHeader("MISSION TRACKER (10 CAMPAIGNS)"));

        HBox overallRow = new HBox(10);
        overallRow.setAlignment(Pos.CENTER_LEFT);
        Label overallLbl = new Label("Overall Progress");
        overallLbl.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 10px; -fx-text-fill: " + TEXT_MID + ";");
        HBox.setHgrow(overallProgress, Priority.ALWAYS);
        overallRow.getChildren().addAll(overallLbl, overallProgress, overallPctLabel);

        // Build single horizontal row of all 10 mission cards
        HBox missionsRow = new HBox(8);
        missionsRow.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i < 10; i++) {
            missionsRow.getChildren().add(missionCards[i]);
        }

        HBox statsRow = new HBox(8);
        statsRow.getChildren().addAll(
            statTile("Best Session", bestSessionLabel),
            statTile("Avg WPM",      avgWpmLabel),
            statTile("Accuracy",     accuracyLabel),
            statTile("Total Time",   totalTimeLabel)
        );

        panel.getChildren().addAll(headerRow, overallRow, missionsRow, statsRow);
        return panel;
    }

    private HBox buildFooter() {
        HBox footer = new HBox(8);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(10, 16, 10, 16));
        footer.setStyle(
            "-fx-background-color: " + PANEL + ";" +
            "-fx-border-color: " + CYAN + " transparent transparent transparent;" +
            "-fx-border-width: 1 0 0 0;"
        );
        footer.getChildren().addAll(tutorialButton, helpButton, creditsButton);
        Region s = new Region(); HBox.setHgrow(s, Priority.ALWAYS);
        footer.getChildren().addAll(s, logoutButton);
        return footer;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // COMPONENT HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    private Label sectionHeader(String text) {
        Label l = new Label(text);
        l.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9.5px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + TEXT_DIM + "; -fx-letter-spacing: 2;"
        );
        return l;
    }

    private Label cyberLabel(String text, int size, String color) {
        Label l = new Label(text);
        l.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: " + size + "px; -fx-text-fill: " + color + ";");
        return l;
    }

    private Label statValueLabel(String text) {
        Label l = new Label(text);
        l.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 18px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + CYAN + ";"
        );
        l.setEffect(new DropShadow(6, Color.web(CYAN, 0.5)));
        return l;
    }

    private HBox statRow(String labelText, Label valueLabel) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 10px; -fx-text-fill: " + TEXT_DIM + ";");
        Region s = new Region(); HBox.setHgrow(s, Priority.ALWAYS);
        row.getChildren().addAll(lbl, s, valueLabel);
        return row;
    }

    private VBox statTile(String heading, Label valueLabel) {
        VBox tile = new VBox(4);
        tile.setAlignment(Pos.CENTER);
        tile.setPadding(new Insets(10, 14, 10, 14));
        tile.setStyle(
            "-fx-background-color: rgba(0,255,209,0.04);" +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );
        HBox.setHgrow(tile, Priority.ALWAYS);
        Label h = new Label(heading);
        h.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-text-fill: " + TEXT_DIM + ";");
        tile.getChildren().addAll(h, valueLabel);
        return tile;
    }

    private Pane achievementSlot() {
        StackPane slot = new StackPane();
        slot.setPrefSize(52, 52);
        slot.setMinSize(52, 52);
        slot.setStyle(
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;" +
            "-fx-background-color: rgba(0,255,209,0.03);"
        );
        Label q = new Label("?");
        q.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 18px; -fx-text-fill: " + TEXT_DIM + ";");
        slot.getChildren().add(q);
        return slot;
    }

    // ── Buttons ────────────────────────────────────────────────────────────────

    private Button primaryButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        String base =
            "-fx-background-color: " + CYAN + "; -fx-text-fill: " + BG + ";" +
            "-fx-font-family: 'Courier New'; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 0; -fx-padding: 13 0; -fx-cursor: hand;" +
            "-fx-letter-spacing: 1.5;";
        String hover =
            "-fx-background-color: rgba(0,255,209,0.82); -fx-text-fill: " + BG + ";" +
            "-fx-font-family: 'Courier New'; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 0; -fx-padding: 13 0; -fx-cursor: hand;";
        btn.setStyle(base);
        btn.setEffect(new DropShadow(20, Color.web(CYAN, 0.6)));
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e  -> btn.setStyle(base));
        return btn;
    }

    private Button secondaryButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        String base =
            "-fx-background-color: rgba(0,255,209,0.06); -fx-text-fill: " + TEXT_MID + ";" +
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px;" +
            "-fx-background-radius: 0; -fx-border-color: " + BORDER + "; -fx-border-width: 1;" +
            "-fx-padding: 9 0; -fx-cursor: hand; -fx-letter-spacing: 1.5;";
        String hover =
            "-fx-background-color: rgba(0,255,209,0.12); -fx-text-fill: " + CYAN + ";" +
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px;" +
            "-fx-background-radius: 0; -fx-border-color: " + CYAN + "; -fx-border-width: 1;" +
            "-fx-padding: 9 0; -fx-cursor: hand;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e  -> btn.setStyle(base));
        return btn;
    }

    private Button ghostButton(String text) {
        Button btn = new Button(text);
        String base =
            "-fx-background-color: transparent; -fx-text-fill: " + TEXT_DIM + ";" +
            "-fx-font-family: 'Courier New'; -fx-font-size: 9.5px;" +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;" +
            "-fx-background-radius: 0; -fx-padding: 5 12; -fx-cursor: hand;";
        String hover =
            "-fx-background-color: rgba(0,255,209,0.07); -fx-text-fill: " + CYAN + ";" +
            "-fx-font-family: 'Courier New'; -fx-font-size: 9.5px;" +
            "-fx-border-color: " + CYAN + "; -fx-border-width: 1;" +
            "-fx-background-radius: 0; -fx-padding: 5 12; -fx-cursor: hand;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e  -> btn.setStyle(base));
        return btn;
    }

    private Button dangerButton(String text) {
        Button btn = new Button(text);
        String base =
            "-fx-background-color: transparent; -fx-text-fill: " + RED + ";" +
            "-fx-font-family: 'Courier New'; -fx-font-size: 9.5px;" +
            "-fx-border-color: rgba(255,45,85,0.4); -fx-border-width: 1;" +
            "-fx-background-radius: 0; -fx-padding: 5 12; -fx-cursor: hand;";
        String hover =
            "-fx-background-color: rgba(255,45,85,0.1); -fx-text-fill: " + RED + ";" +
            "-fx-font-family: 'Courier New'; -fx-font-size: 9.5px;" +
            "-fx-border-color: " + RED + "; -fx-border-width: 1;" +
            "-fx-background-radius: 0; -fx-padding: 5 12; -fx-cursor: hand;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e  -> btn.setStyle(base));
        return btn;
    }

    private Button iconButton(String icon) {
        Button btn = new Button(icon);
        String base =
            "-fx-background-color: rgba(0,255,209,0.05); -fx-text-fill: " + TEXT_MID + ";" +
            "-fx-font-size: 13px; -fx-background-radius: 0;" +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;" +
            "-fx-padding: 5 9; -fx-cursor: hand;";
        String hover =
            "-fx-background-color: rgba(0,255,209,0.12); -fx-text-fill: " + CYAN + ";" +
            "-fx-font-size: 13px; -fx-background-radius: 0;" +
            "-fx-border-color: " + CYAN + "; -fx-border-width: 1;" +
            "-fx-padding: 5 9; -fx-cursor: hand;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e  -> btn.setStyle(base));
        return btn;
    }

    // ── Progress bar ───────────────────────────────────────────────────────────

    private ProgressBar cyberProgressBar(double progress) {
        ProgressBar pb = new ProgressBar(progress);
        pb.setMaxWidth(Double.MAX_VALUE);
        pb.setMinHeight(10);
        pb.setPrefHeight(10);
        pb.setStyle(
            "-fx-accent: " + CYAN + ";" +
            "-fx-control-inner-background: rgba(0,255,209,0.08);" +
            "-fx-background-radius: 0; -fx-pref-height: 6;"
        );

        Runnable restyle = () -> {
            Node track = pb.lookup(".track");
            if (track != null) {
                track.setStyle(
                    "-fx-background-color: rgba(0,255,209,0.12);" +
                    "-fx-background-insets: 0;" +
                    "-fx-background-radius: 0;" +
                    "-fx-border-color: rgba(0,255,209,0.28);" +
                    "-fx-border-width: 1;"
                );
            }

            Node bar = pb.lookup(".bar");
            if (bar != null) {
                bar.setStyle(
                    "-fx-background-color: linear-gradient(to right, #00FFD1, #0BE7C0);" +
                    "-fx-background-insets: 0;" +
                    "-fx-background-radius: 0;"
                );
            }
        };

        pb.skinProperty().addListener((obs, oldSkin, newSkin) -> Platform.runLater(restyle));
        Platform.runLater(restyle);
        return pb;
    }

    // ── Style helpers ──────────────────────────────────────────────────────────

    private String panelStyle() {
        return "-fx-background-color: " + PANEL + ";" +
               "-fx-border-color: rgba(0,255,209,0.28); -fx-border-width: 1;";
    }

    private DropShadow subtleGlow() {
        return new DropShadow(14, Color.web(CYAN, 0.18));
    }

    // ── Mini shield for nav ────────────────────────────────────────────────────
    private Pane buildShieldMini() {
        Pane p = new Pane();
        p.setPrefSize(26, 30);

        // FIX 2: getPoints().addAll() avoids the Double[] vs double... varargs clash
        Polygon outer = new Polygon();
        outer.getPoints().addAll(
            13.0,  0.0,
            26.0,  6.0,
            26.0, 16.5,
            13.0, 30.0,
             0.0, 16.5,
             0.0,  6.0
        );
        outer.setFill(Color.TRANSPARENT);
        outer.setStroke(Color.web(CYAN, 0.8));
        outer.setStrokeWidth(1.2);

        Line v = new Line(13, 5,  13, 23); v.setStroke(Color.web(CYAN, 0.4));
        Line h = new Line( 6, 14, 20, 14); h.setStroke(Color.web(CYAN, 0.4));

        p.getChildren().addAll(outer, v, h);
        p.setMaxSize(26, 30);
        return p;
    }

    // ── Scanlines ──────────────────────────────────────────────────────────────
    private void startScanlines(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double[] offset = {0};
        new AnimationTimer() {
            @Override public void handle(long now) {
                double w = canvas.getWidth();
                double h = canvas.getHeight();
                if (w <= 0 || h <= 0) {
                    return;
                }
                gc.clearRect(0, 0, w, h);
                gc.setStroke(Color.web(CYAN, 0.018));
                gc.setLineWidth(1);
                for (double y = 0; y < h; y += 3) {
                    gc.strokeLine(0, y, w, y);
                }
                double by = (offset[0] % (h + 60)) - 30;
                gc.setFill(new LinearGradient(0, by, 0, by + 60, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.TRANSPARENT),
                    new Stop(0.5, Color.web(CYAN, 0.035)),
                    new Stop(1, Color.TRANSPARENT)));
                gc.fillRect(0, by, w, 60);
                offset[0] += 1.0;
            }
        }.start();
    }
}



