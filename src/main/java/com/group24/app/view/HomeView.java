/**
 * Home view for the Breach Defense application.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.view;

import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import com.group24.app.game.Achievement;
import com.group24.app.game.MissionCatalog;
import com.group24.app.game.MissionMode;
import com.group24.app.service.PlayerSession;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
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
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.text.TextAlignment;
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
    private final Label         spotlightMetaLabel;
    private final Button        startMissionButton;
    private final ComboBox<MissionMode> missionModeCombo;
    private final Button        tutorialButton;
    private final Button        helpButton;
    private final Button        creditsButton;
    private final Button        logoutButton;
    private final Button        settingsButton;
    private final Button        profileButton;
    private final Button        muteMenuMusicButton;
    private final ProgressBar   overallProgress;
    private final Label         overallPctLabel;
    private final Label         currentWpmLabel;
    private final MissionCardComponent[] missionCards = new MissionCardComponent[10];
    private final Label         bestSessionLabel;
    private final Label         avgWpmLabel;
    private final Label         accuracyLabel;
    private final Label         totalTimeLabel;
    private static final int ACHIEVEMENT_COUNT = Achievement.values().length; // 8
    private final StackPane[]   achievementIconCells = new StackPane[ACHIEVEMENT_COUNT];
    private final Label[]       achievementCaptionLabels = new Label[ACHIEVEMENT_COUNT];
    private Label               achievementSummaryLabel;

    /**
     * Builds the home screen shell, mission tracker, and summary panels.
     */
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
        muteMenuMusicButton = new Button("MUTE");
        muteMenuMusicButton.setFocusTraversable(false);
        muteMenuMusicButton.setCursor(Cursor.HAND);
        CyberTheme.applyMenuMusicMuteButtonStyle(muteMenuMusicButton);
        shell.setTop(buildTopNav());

        usernameLabel     = cyberLabel("—", 13, CYAN);
        highestWpmLabel   = cyberLabel("0 WPM", 12, CYAN);
        missionsLabel     = cyberLabel("00/00",         12, CYAN);
        missionTitleLabel = cyberLabel("OPERATION: DARK VECTOR", 18, CYAN);
        missionTitleLabel.setWrapText(true);
        missionTitleLabel.setMaxWidth(Double.MAX_VALUE);
        missionTitleLabel.setMinHeight(32);
        missionTitleLabel.setAlignment(Pos.CENTER);
        missionTitleLabel.setTextAlignment(TextAlignment.CENTER);
        missionTitleLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + CYAN + ";"
                + "-fx-letter-spacing: 0.8;"
        );
        missionDescLabel  = cyberLabel(
            "Infiltrate the enemy subnet and neutralize all intrusion attempts before the firewall collapses.",
            15, TEXT_MID);
        missionDescLabel.setWrapText(true);
        missionDescLabel.setMaxWidth(Double.MAX_VALUE);
        missionDescLabel.setAlignment(Pos.TOP_LEFT);
        missionDescLabel.setMinHeight(20);
        missionDescLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 15px; -fx-text-fill: " + TEXT_MID + ";"
                + "-fx-line-spacing: 3px;"
        );
        spotlightMetaLabel = cyberLabel("", 10, TEXT_DIM);
        spotlightMetaLabel.setWrapText(true);
        spotlightMetaLabel.setMaxWidth(640);
        spotlightMetaLabel.setAlignment(Pos.TOP_LEFT);
        spotlightMetaLabel.setMinHeight(60);
        spotlightMetaLabel.setManaged(false);
        spotlightMetaLabel.setVisible(false);
        spotlightMetaLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 10px; -fx-text-fill: " + TEXT_DIM + ";"
                + "-fx-letter-spacing: 0.4; -fx-line-spacing: 4px;"
        );
        overallPctLabel   = cyberLabel("0%",     11, CYAN);
        currentWpmLabel   = cyberLabel("## WPM", 10, CYAN);
        bestSessionLabel  = statValueLabel("--- WPM");
        avgWpmLabel       = statValueLabel("--- WPM");
        accuracyLabel     = statValueLabel("---%");
        totalTimeLabel    = statValueLabel("-- hrs");

        // Initialize 10 mission cards
        for (int i = 0; i < 10; i++) {
            int missionNum = i + 1;
            String missionName = MissionCatalog.mission(missionNum).operationName();
            missionCards[i] = new MissionCardComponent(missionNum, missionName);
        }
        for (int i = 0; i < ACHIEVEMENT_COUNT; i++) {
            buildAchievementPreviewColumn(i);
        }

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

    /**
     * Sets the displayed username.
     *
     * @param name the username to show
     */
    public void setUsername(String name)           { usernameLabel.setText(name); }

    /**
     * Sets the highest WPM summary value.
     *
     * @param wpm the highest WPM value
     */
    public void setHighestWpm(int wpm)             { highestWpmLabel.setText(wpm + " WPM"); }

    /**
     * Sets the mission completion counter.
     *
     * @param done the completed mission count
     * @param total the total mission count
     */
    public void setMissions(int done, int total)   { missionsLabel.setText(done + "/" + total); }

    /**
     * Sets the mission title shown in the featured mission card.
     *
     * @param t the mission title text
     */
    public void setMissionTitle(String t)          { missionTitleLabel.setText("OPERATION: " + t.toUpperCase()); }

    /**
     * Sets the mission description shown in the featured mission card.
     *
     * @param d the mission description text
     */
    public void setMissionDesc(String d)           { missionDescLabel.setText(d); }

    /**
     * Sets the spotlight metadata shown under the featured mission.
     *
     * @param text the metadata text
     */
    public void setSpotlightMeta(String text) {
        String safe = text == null ? "" : text.trim();
        spotlightMetaLabel.setText(safe.toUpperCase(Locale.ROOT));
        boolean show = !safe.isEmpty();
        spotlightMetaLabel.setVisible(show);
        spotlightMetaLabel.setManaged(show);
    }
    /**
     * Sets the current WPM readout.
     *
     * @param wpm the current WPM value
     */
    public void setCurrentWpm(int wpm)             { currentWpmLabel.setText(wpm + " WPM"); }

    /**
     * Sets the overall campaign progress.
     *
     * @param pct the completion ratio from 0.0 to 1.0
     */
    public void setOverallProgress(double pct)     {
        double clamped = Math.max(0.0, Math.min(1.0, pct));
        overallProgress.setProgress(clamped);
        overallPctLabel.setText((int) Math.round(clamped * 100) + "%");
    }

    /**
     * Sets the best session WPM summary value.
     *
     * @param wpm the best session WPM value
     */
    public void setBestSession(int wpm)            { bestSessionLabel.setText(wpm + " WPM"); }

    /**
     * Sets the average WPM summary value.
     *
     * @param wpm the average WPM value
     */
    public void setAvgWpm(int wpm)                 { avgWpmLabel.setText(wpm + " WPM"); }

    /**
     * Sets the average accuracy summary value.
     *
     * @param pct the accuracy percentage
     */
    public void setAccuracy(double pct)            { accuracyLabel.setText((int)pct + "%"); }

    /**
     * Sets the total time summary value.
     *
     * @param hrs the total time in hours
     */
    public void setTotalTime(double hrs)           { totalTimeLabel.setText(String.format("%.1f hrs", hrs)); }

    /**
     * Sets the label used by the start mission button.
     *
     * @param s the button label text
     */
    public void setStartMissionLabel(String s)     { startMissionButton.setText("▶  " + s.toUpperCase()); }

    /**
     * Updates the featured mission briefing and start button label for the selected mode.
     *
     * @param mode the selected mission mode
     * @param heroTitle the featured title text
     * @param heading the briefing heading
     * @param description the mission description
     * @param meta the metadata line
     * @param buttonLabel the button label text
     */
    public void updateModeSpotlight(
        MissionMode mode,
        String heroTitle,
        String heading,
        String description,
        String meta,
        String buttonLabel
    ) {
        String safeTitle = heroTitle == null ? "" : heroTitle;
        setMissionTitle(safeTitle);
        missionDescLabel.setText(description == null ? "" : description);
        String safeHeading = heading == null ? "" : heading.trim();
        String safeMeta = meta == null ? "" : meta.trim();
        if (!safeHeading.isEmpty() && !safeMeta.isEmpty()) {
            setSpotlightMeta(safeHeading + "\n" + safeMeta);
        } else if (!safeHeading.isEmpty()) {
            setSpotlightMeta(safeHeading);
        } else {
            setSpotlightMeta(safeMeta);
        }
        setStartMissionLabel(buttonLabel == null ? "PRIMARY: START MISSION" : buttonLabel);
    }

    /**
     * Returns the start mission button.
     *
     * @return the start mission button
     */
    public Button getStartMissionButton()    { return startMissionButton; }

    /**
     * Returns the mission mode combo box.
     *
     * @return the mission mode combo box
     */
    public ComboBox<MissionMode> getMissionModeCombo() {
        return missionModeCombo;
    }

    /**
     * Returns the selected mission mode, falling back to story ops.
     *
     * @return the selected mission mode
     */
    public MissionMode getSelectedMissionMode() {
        MissionMode m = missionModeCombo.getValue();
        return m != null ? m : MissionMode.STORY_OPS;
    }

    /**
     * Returns the tutorial button.
     *
     * @return the tutorial button
     */
    public Button getTutorialButton()        { return tutorialButton; }

    /**
     * Returns the help button.
     *
     * @return the help button
     */
    public Button getHelpButton()            { return helpButton; }

    /**
     * Returns the credits button.
     *
     * @return the credits button
     */
    public Button getCreditsButton()         { return creditsButton; }

    /**
     * Returns the logout button.
     *
     * @return the logout button
     */
    public Button getLogoutButton()          { return logoutButton; }

    /**
     * Returns the settings button.
     *
     * @return the settings button
     */
    public Button getSettingsButton()        { return settingsButton; }

    /**
     * Returns the profile button.
     *
     * @return the profile button
     */
    public Button getProfileButton()         { return profileButton; }

    /**
     * Returns the menu music mute button.
     *
     * @return the mute button
     */
    public Button getMuteMenuMusicButton()   { return muteMenuMusicButton; }

    /**
     * Returns the achievement slot at the given index.
     *
     * @param i the slot index
     * @return the achievement slot pane
     */
    public Pane   getAchievementSlot(int i)  { return achievementIconCells[i]; }

    /**
     * Shows up to the first three unlocked achievements (same order as the player dashboard). Empty slots show locked.
     */
    public void refreshAchievementPreview(PlayerSession session) {
        Set<String> unlocked = (session != null)
            ? new HashSet<>(session.getUnlockedAchievementIds())
            : Set.of();

        List<Achievement> all = Achievement.allInDisplayOrder();
        int unlockedTotal = unlocked.size();

        if (achievementSummaryLabel != null) {
            achievementSummaryLabel.setText(unlockedTotal + " / " + all.size());
        }

        for (int i = 0; i < ACHIEVEMENT_COUNT && i < all.size(); i++) {
            Achievement a = all.get(i);
            boolean isUnlocked = unlocked.contains(a.id());
            renderAchievementSlotContent(achievementIconCells[i], isUnlocked ? a : null);
            Label cap = achievementCaptionLabels[i];
            if (cap != null) {
                if (isUnlocked) {
                    cap.setText(a.title().toUpperCase(Locale.ROOT));
                    cap.setStyle(achievementCaptionUnlockedStyle());
                    Tooltip tip = new Tooltip(a.title() + "\n" + a.description());
                    tip.setWrapText(true);
                    tip.setMaxWidth(260);
                    cap.setTooltip(tip);
                } else {
                    cap.setText("LOCKED");
                    cap.setStyle(achievementCaptionLockedStyle());
                    cap.setTooltip(new Tooltip(a.title() + " — " + a.description()));
                }
            }
        }
    }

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

    /**
     * Builds the top navigation row.
     *
     * @return the top nav container
     */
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
            muteMenuMusicButton, settingsButton, profileButton);
        return nav;
    }

    /**
     * Builds the main home screen body.
     *
     * @return the body container
     */
    private VBox buildBody() {
        VBox body = new VBox(10);
        body.setPadding(new Insets(12, 14, 10, 14));
        body.setStyle("-fx-background-color: transparent;");

        HBox row1 = new HBox(12);
        row1.setAlignment(Pos.TOP_LEFT);
        row1.setFillHeight(true);

        VBox leftCol = new VBox(10);
        leftCol.setPrefWidth(195);
        leftCol.setMinWidth(195);
        leftCol.setMaxWidth(220);
        leftCol.setFillWidth(true);

        VBox achievementsCard = buildAchievementsCard();
        VBox.setVgrow(achievementsCard, Priority.ALWAYS);
        leftCol.getChildren().addAll(buildProfileCard(), achievementsCard);

        VBox rightCol = new VBox(10);
        HBox.setHgrow(rightCol, Priority.ALWAYS);
        rightCol.setFillWidth(true);
        rightCol.setMaxWidth(Double.MAX_VALUE);
        rightCol.getChildren().addAll(buildMissionCard(), buildMissionModeCard());

        row1.getChildren().addAll(leftCol, rightCol);

        VBox tracker = buildTrackerPanel();
        body.getChildren().addAll(row1, tracker);
        return body;
    }

    /**
     * Builds the player profile summary card.
     *
     * @return the profile card container
     */
    private VBox buildProfileCard() {
        VBox card = new VBox(8);
        card.setPadding(new Insets(10, 14, 10, 14));
        card.setStyle(panelStyle());
        card.setEffect(subtleGlow());

        HBox userBar = new HBox();
        userBar.setAlignment(Pos.CENTER);
        userBar.setPadding(new Insets(5, 10, 5, 10));
        userBar.setStyle(
            "-fx-background-color: rgba(0,255,209,0.08);" +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );
        userBar.getChildren().add(usernameLabel);

        card.getChildren().addAll(sectionHeader("PLAYER PROFILE"), userBar,
            statRow("Highest WPM:", highestWpmLabel),
            statRow("Missions:",    missionsLabel));
        return card;
    }

    /**
     * Builds the achievements preview card.
     *
     * @return the achievements card container
     */
    private VBox buildAchievementsCard() {
        VBox card = new VBox(6);
        card.setPadding(new Insets(10, 14, 10, 14));
        card.setStyle(panelStyle());
        card.setEffect(subtleGlow());

        HBox titleRow = new HBox(6);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Region titleSpacer = new Region();
        HBox.setHgrow(titleSpacer, Priority.ALWAYS);
        achievementSummaryLabel = new Label("0 / 8");
        achievementSummaryLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-font-weight: bold;"
                + "-fx-text-fill: " + CYAN + "; -fx-letter-spacing: 0.4;"
        );
        titleRow.getChildren().addAll(sectionHeader("ACHIEVEMENTS"), titleSpacer, achievementSummaryLabel);

        HBox row1 = new HBox(4);
        row1.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i < 4; i++) {
            VBox column = achievementPreviewColumn(i);
            HBox.setHgrow(column, Priority.ALWAYS);
            row1.getChildren().add(column);
        }

        HBox row2 = new HBox(4);
        row2.setAlignment(Pos.CENTER_LEFT);
        for (int i = 4; i < ACHIEVEMENT_COUNT; i++) {
            VBox column = achievementPreviewColumn(i);
            HBox.setHgrow(column, Priority.ALWAYS);
            row2.getChildren().add(column);
        }

        VBox grid = new VBox(6, row1, row2);
        VBox.setVgrow(grid, Priority.ALWAYS);

        card.getChildren().addAll(titleRow, grid);
        return card;
    }

    /**
     * Builds one achievement preview column.
     *
     * @param index the achievement slot index
     * @return the preview column
     */
    private VBox achievementPreviewColumn(int index) {
        VBox col = new VBox(3);
        col.setAlignment(Pos.TOP_CENTER);
        col.setMinWidth(0);
        col.setMaxWidth(Double.MAX_VALUE);
        col.setFillWidth(true);
        StackPane icon = achievementIconCells[index];
        Label caption = achievementCaptionLabels[index];
        col.getChildren().addAll(icon, caption);
        return col;
    }

    /**
     * Initialises one achievement preview slot.
     *
     * @param index the achievement slot index
     */
    private void buildAchievementPreviewColumn(int index) {
        StackPane icon = new StackPane();
        icon.setPrefSize(36, 36);
        icon.setMinSize(36, 36);
        icon.setMaxSize(36, 36);
        icon.setStyle(
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
                + "-fx-background-color: rgba(0,255,209,0.05);"
        );
        achievementIconCells[index] = icon;

        Label caption = new Label("LOCKED");
        caption.setWrapText(true);
        caption.setMaxWidth(48);
        caption.setAlignment(Pos.CENTER);
        caption.setTextAlignment(TextAlignment.CENTER);
        caption.setStyle(achievementCaptionLockedStyle());
        List<Achievement> all = Achievement.allInDisplayOrder();
        if (index < all.size()) {
            caption.setTooltip(new Tooltip(all.get(index).title() + " — " + all.get(index).description()));
        }
        achievementCaptionLabels[index] = caption;

        renderAchievementSlotContent(icon, null);
    }

    /**
     * Returns the locked caption style.
     *
     * @return the locked caption CSS style
     */
    private static String achievementCaptionLockedStyle() {
        return "-fx-font-family: 'Courier New'; -fx-font-size: 8px; -fx-font-weight: bold;"
            + "-fx-text-fill: " + TEXT_DIM + "; -fx-letter-spacing: 0.5;";
    }

    /**
     * Returns the unlocked caption style.
     *
     * @return the unlocked caption CSS style
     */
    private static String achievementCaptionUnlockedStyle() {
        return "-fx-font-family: 'Courier New'; -fx-font-size: 8px; -fx-font-weight: bold;"
            + "-fx-text-fill: " + CYAN + "; -fx-letter-spacing: 0.2;";
    }

    /**
     * Builds the featured mission card.
     *
     * @return the featured mission card container
     */
    private VBox buildMissionCard() {
        VBox card = new VBox(12);
        card.setPadding(new Insets(12, 16, 14, 16));
        card.setStyle(panelStyle());
        card.setEffect(subtleGlow());
        card.setMaxWidth(Double.MAX_VALUE);

        startMissionButton.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(startMissionButton, new Insets(4, 0, 0, 0));

        card.getChildren().addAll(
            sectionHeader("FEATURED MISSION"),
            missionTitleLabel,
            missionDescLabel,
            spotlightMetaLabel,
            startMissionButton);
        return card;
    }

    /**
     * Builds the mission mode selection card.
     *
     * @return the mission mode card container
     */
    private VBox buildMissionModeCard() {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12, 16, 14, 16));
        card.setStyle(panelStyle());
        card.setEffect(subtleGlow());
        card.setMaxWidth(Double.MAX_VALUE);

        Label hint = new Label("Story ops follow your campaign unlock order. Endless survival ramps difficulty over time.");
        hint.setWrapText(true);
        hint.setMaxWidth(520);
        hint.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-text-fill: " + TEXT_MID + ";"
                + "-fx-line-spacing: 2px;"
        );

        missionModeCombo.setMaxWidth(Double.MAX_VALUE);
        card.getChildren().addAll(sectionHeader("MISSION MODE"), hint, missionModeCombo);
        return card;
    }

    /**
     * Builds the mission mode combo box.
     *
     * @return the configured combo box
     */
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

    /**
     * Applies the selected mission mode briefing copy.
     *
     * @param mode the selected mission mode
     */
    private void applyMissionBriefing(MissionMode mode) {
        if (mode == null) {
            return;
        }
        String heading = mode == MissionMode.ENDLESS
            ? "SURVIVE UNTIL THE CORE FAILS"
            : "CAMPAIGN NODE READY";
        String meta = mode == MissionMode.ENDLESS
            ? "RAMP EVERY 60 SEC"
            : "FOLLOW YOUR UNLOCKED CAMPAIGN ROUTE";
        String button = mode == MissionMode.ENDLESS
            ? "PRIMARY: START ENDLESS"
            : "PRIMARY: START MISSION";
        updateModeSpotlight(mode, mode.getOperationName(), heading, mode.getBriefing(), meta, button);
    }

    /**
     * Applies the themed style to the mission mode combo box.
     *
     * @param combo the combo box to style
     */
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

    /**
     * Builds the mission tracker panel.
     *
     * @return the tracker panel container
     */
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

        HBox missionsRow = new HBox(8);
        missionsRow.setAlignment(Pos.CENTER_LEFT);
        missionsRow.setPadding(new Insets(2, 0, 2, 0));
        for (int i = 0; i < 10; i++) {
            missionsRow.getChildren().add(missionCards[i]);
            HBox.setHgrow(missionCards[i], Priority.ALWAYS);
        }
        missionsRow.setFillHeight(true);
        missionsRow.setMaxWidth(Double.MAX_VALUE);
        missionsRow.setMinHeight(108);
        missionsRow.setPrefHeight(108);

        HBox statsRow = new HBox(10);
        statsRow.setAlignment(Pos.CENTER_LEFT);
        statsRow.setFillHeight(true);
        statsRow.getChildren().addAll(
            statTile("Best Session", bestSessionLabel),
            statTile("Avg WPM",      avgWpmLabel),
            statTile("Accuracy",     accuracyLabel),
            statTile("Total Time",   totalTimeLabel)
        );

        panel.getChildren().addAll(headerRow, overallRow, missionsRow, statsRow);
        return panel;
    }

    /**
     * Builds the footer action row.
     *
     * @return the footer container
     */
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

    /**
     * Creates a section header label.
     *
     * @param text the header text
     * @return the styled label
     */
    private Label sectionHeader(String text) {
        Label l = new Label(text);
        l.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9.5px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + TEXT_DIM + "; -fx-letter-spacing: 2;"
        );
        return l;
    }

    /**
     * Creates a themed label with the given size and colour.
     *
     * @param text the label text
     * @param size the font size
     * @param color the text colour
     * @return the styled label
     */
    private Label cyberLabel(String text, int size, String color) {
        Label l = new Label(text);
        l.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: " + size + "px; -fx-text-fill: " + color + ";");
        return l;
    }

    /**
     * Creates a bold stat value label.
     *
     * @param text the label text
     * @return the styled label
     */
    private Label statValueLabel(String text) {
        Label l = new Label(text);
        l.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 18px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + CYAN + ";"
        );
        l.setEffect(new DropShadow(6, Color.web(CYAN, 0.5)));
        return l;
    }

    /**
     * Builds a compact two-column stat row.
     *
     * @param labelText the row label text
     * @param valueLabel the value label
     * @return the stat row container
     */
    private HBox statRow(String labelText, Label valueLabel) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 10px; -fx-text-fill: " + TEXT_DIM + ";");
        Region s = new Region(); HBox.setHgrow(s, Priority.ALWAYS);
        row.getChildren().addAll(lbl, s, valueLabel);
        return row;
    }

    /**
     * Builds a small stat tile for the tracker footer.
     *
     * @param heading the tile heading
     * @param valueLabel the value label
     * @return the stat tile container
     */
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

    /**
     * Renders the contents of a home-screen achievement slot.
     *
     * @param slot the slot to update
     * @param unlocked the unlocked achievement, or {@code null}
     */
    private static void renderAchievementSlotContent(StackPane slot, Achievement unlocked) {
        slot.getChildren().clear();
        Label label = new Label();
        label.setAlignment(Pos.CENTER);
        label.setTextAlignment(TextAlignment.CENTER);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setWrapText(true);
        StackPane.setAlignment(label, Pos.CENTER);
        if (unlocked == null) {
            label.setText("\u25CB");
            label.setStyle(
                "-fx-font-family: 'Courier New'; -fx-font-size: 14px; -fx-font-weight: bold;"
                    + "-fx-text-fill: " + TEXT_DIM + ";"
            );
            Tooltip.install(
                label,
                new Tooltip("Locked slot — earn the next achievements in roster order. Open your profile for the full grid."));
        } else {
            label.setText(homeAchievementIcon(unlocked.id()));
            label.setStyle("-fx-font-size: 20px;");
            Tooltip tip = new Tooltip(unlocked.title() + "\n" + unlocked.description());
            tip.setWrapText(true);
            tip.setMaxWidth(280);
            Tooltip.install(label, tip);
        }
        slot.getChildren().add(label);
    }

    /** Same glyph mapping as {@link com.group24.app.view.PlayerDashboardView} achievement icons. */
    /**
     * Maps an achievement id to its home-screen icon glyph.
     *
     * @param achievementId the achievement id
     * @return the glyph for the achievement
     */
    private static String homeAchievementIcon(String achievementId) {
        if (achievementId == null) {
            return "\u2605";
        }
        return switch (achievementId) {
            case "first_defense" -> "\uD83C\uDFC6";
            case "speed_demon" -> "\u26A1";
            case "sharpshooter" -> "\uD83C\uDFAF";
            case "master_typer" -> "\u2328";
            case "campaign_veteran" -> "\uD83D\uDEE1";
            case "endurance_run" -> "\u23F1";
            case "dedicated_operator" -> "\uD83D\uDCE1";
            case "word_hunter" -> "\u2726";
            default -> "\u2605";
        };
    }

    // ── Buttons ────────────────────────────────────────────────────────────────

    /**
     * Builds a primary action button.
     *
     * @param text the button text
     * @return the styled button
     */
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

    /**
     * Builds a secondary action button.
     *
     * @param text the button text
     * @return the styled button
     */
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

    /**
     * Builds a ghost-style button.
     *
     * @param text the button text
     * @return the styled button
     */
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

    /**
     * Builds a danger-style button.
     *
     * @param text the button text
     * @return the styled button
     */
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

    /**
     * Builds a small icon button.
     *
     * @param icon the icon text
     * @return the styled button
     */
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

    /**
     * Builds the themed progress bar used in the mission tracker.
     *
     * @param progress the initial progress value
     * @return the configured progress bar
     */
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

    /**
     * Returns the home screen panel style.
     *
     * @return the panel CSS style
     */
    private String panelStyle() {
        return "-fx-background-color: " + PANEL + ";" +
               "-fx-border-color: rgba(0,255,209,0.28); -fx-border-width: 1;";
    }

    /**
     * Returns the subtle glow used by home screen panels.
     *
     * @return the configured drop shadow
     */
    private DropShadow subtleGlow() {
        return new DropShadow(14, Color.web(CYAN, 0.18));
    }

    // ── Mini shield for nav ────────────────────────────────────────────────────
    /**
     * Builds the compact shield icon used in the nav bar.
     *
     * @return the shield pane
     */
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
    /**
     * Animates the home screen scanline background.
     *
     * @param canvas the canvas to draw on
     */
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



