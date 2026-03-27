package com.group24.app.view;

import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.TextAlignment;

/**
 * Player dashboard scene showing stats, profile settings, and achievements.
 * Styled to match the cyber theme used across the app and structured to mirror
 * the provided mid-fidelity wireframe.
 */
public class PlayerDashboardView extends StackPane {

    private static final String BG = "#050A0F";
    private static final String PANEL = "#0A1220";
    private static final String CYAN = "#00FFD1";
    private static final String BORDER = "rgba(0,255,209,0.25)";
    private static final String TEXT_MID = "#8AB8C8";
    private static final String TEXT_DIM = "#4A7A8A";
    private static final String TOP_NAV_BUTTON_STYLE =
        "-fx-background-color: rgba(0,255,209,0.08);" +
        "-fx-border-color: " + BORDER + ";" +
        "-fx-border-width: 1;" +
        "-fx-text-fill: " + TEXT_MID + ";" +
        "-fx-font-family: 'Courier New';" +
        "-fx-font-size: 16px;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 9 14 9 14;";

    private final Button backToMenuButton;
    private final Button settingsButton;
    private final Button changeAvatarButton;
    private final Button logoutButton;
    private Button endlessModeButton;
    private StackPane achievementsModalOverlay;

    private final Label profileUsernameValue;
    private final Label profileEmailValue;

    public PlayerDashboardView() {
        setStyle("-fx-background-color: " + BG + ";");
        setPadding(new Insets(8));

        profileUsernameValue = profileValueLabel("—");
        profileEmailValue = profileValueLabel("—");

        BorderPane shell = new BorderPane();
        shell.setStyle("-fx-background-color: transparent;");
        shell.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        shell.prefWidthProperty().bind(widthProperty().subtract(16));
        shell.prefHeightProperty().bind(heightProperty().subtract(16));

        changeAvatarButton = secondaryButton("Change Avatar");
        logoutButton = dangerButton("LOGOUT");
        backToMenuButton = topNavButton("BACK TO MENU");
        settingsButton = topNavButton("SETTINGS");
        backToMenuButton.setPrefWidth(168);
        settingsButton.setPrefWidth(118);

        shell.setTop(buildTopNav());
        shell.setCenter(buildMainContent());

        StackPane.setAlignment(shell, Pos.TOP_LEFT);
        getChildren().add(shell);
    }

    private HBox buildTopNav() {
        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(8, 8, 12, 8));
        top.setMinHeight(56);

        StackPane logo = new StackPane();
        logo.setPrefSize(40, 34);
        logo.setStyle(
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-width: 1;" +
            "-fx-background-color: rgba(0,255,209,0.05);"
        );
        logo.getChildren().add(buildShieldMini());

        Label title = new Label("PLAYER DASHBOARD");
        title.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + CYAN + ";"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        top.getChildren().addAll(logo, title, spacer, backToMenuButton, settingsButton);
        return top;
    }

    private HBox buildMainContent() {
        HBox root = new HBox(8);
        root.setAlignment(Pos.TOP_LEFT);
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        VBox left = new VBox(6);
        left.setFillWidth(true);
        left.setMaxHeight(Double.MAX_VALUE);
        HBox.setHgrow(left, Priority.ALWAYS);

        VBox endlessEntry = buildEndlessModeEntry();
        left.getChildren().add(endlessEntry);

        GridPane stats = new GridPane();
        stats.setHgap(6);
        stats.setVgap(6);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        c1.setHgrow(Priority.ALWAYS);
        c1.setHalignment(HPos.LEFT);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        c2.setHgrow(Priority.ALWAYS);
        c2.setHalignment(HPos.LEFT);
        stats.getColumnConstraints().addAll(c1, c2);

        stats.add(statCard("HIGHEST SCORE", "9,850", "max points"), 0, 0);
        stats.add(statCard("AVERAGE WPM", "62", "words/min"), 1, 0);
        stats.add(statCard("TYPING ACCURACY", "94%", "avg accuracy"), 0, 1);
        stats.add(statCard("WORDS DESTROYED", "8,247", "total words"), 1, 1);

        VBox progressPanel = panel(6, 8);
        progressPanel.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(progressPanel, Priority.ALWAYS);
        progressPanel.getChildren().add(sectionTitle("WPM PROGRESS OVER TIME"));
        progressPanel.getChildren().add(progressChart());

        VBox achievementsPanel = panel(6, 8);
        achievementsPanel.setMaxWidth(Double.MAX_VALUE);
        HBox achievementHeader = new HBox();
        Label achievementsTitle = sectionTitle("ACHIEVEMENTS");
        Region achievementsSpacer = new Region();
        HBox.setHgrow(achievementsSpacer, Priority.ALWAYS);
        Label unlocked = dimLabel("12 / 28 unlocked");
        achievementHeader.getChildren().addAll(achievementsTitle, achievementsSpacer, unlocked);

        GridPane achievementGrid = new GridPane();
        achievementGrid.setHgap(6);
        achievementGrid.setVgap(6);
        achievementGrid.setMaxWidth(Double.MAX_VALUE);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            col.setHgrow(Priority.ALWAYS);
            achievementGrid.getColumnConstraints().add(col);
        }

        VBox a1 = achievementCard(true, "First Defense", "Complete 1 game");
        VBox a2 = achievementCard(true, "Speed Demon", "Reach 50 WPM");
        VBox a3 = achievementCard(true, "Sharpshooter", "95% accuracy");
        VBox a4 = achievementCard(false, "Master Typer", "Reach 100 WPM");

        achievementGrid.add(a1, 0, 0);
        achievementGrid.add(a2, 1, 0);
        achievementGrid.add(a3, 2, 0);
        achievementGrid.add(a4, 3, 0);

        Button viewAllAchievements = secondaryButton("VIEW ALL ACHIEVEMENTS");
        viewAllAchievements.setPrefWidth(228);
        viewAllAchievements.setOnAction(event -> showAllAchievementsModal());
        achievementsPanel.getChildren().addAll(achievementHeader, achievementGrid, viewAllAchievements);

        left.getChildren().addAll(stats, progressPanel, achievementsPanel);

        VBox right = buildProfileSettingsPanel();
        right.setPrefWidth(320);
        right.setMinWidth(290);
        right.setMaxWidth(360);
        right.setMaxHeight(Double.MAX_VALUE);

        root.getChildren().addAll(left, right);
        return root;
    }

    private VBox buildEndlessModeEntry() {
        VBox box = panel(6, 8);
        box.setMaxWidth(Double.MAX_VALUE);
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        Label title = sectionTitle("ENDLESS MODE");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        endlessModeButton = secondaryButton("PLAY ENDLESS");
        endlessModeButton.setPrefWidth(180);
        row.getChildren().addAll(title, spacer, endlessModeButton);
        Label hint = dimLabel("Low difficulty at start. Speed and word length increase every 60s. Survive until health reaches 0.");
        hint.setWrapText(true);
        box.getChildren().addAll(row, hint);
        return box;
    }

    private VBox buildProfileSettingsPanel() {
        VBox profilePanel = panel(10, 10);
        profilePanel.setPrefWidth(320);
        profilePanel.setMaxHeight(Double.MAX_VALUE);
        profilePanel.setFillWidth(true);

        profilePanel.getChildren().add(sectionTitle("PROFILE SETTINGS"));

        StackPane avatar = new StackPane();
        avatar.setPrefSize(94, 94);
        avatar.setMaxSize(94, 94);
        avatar.setStyle(
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-width: 1;" +
            "-fx-background-color: rgba(0,255,209,0.04);"
        );
        avatar.getChildren().add(dimLabel("AVATAR"));

        HBox avatarWrap = new HBox(avatar);
        avatarWrap.setAlignment(Pos.CENTER);
        HBox avatarBtnWrap = new HBox(changeAvatarButton);
        avatarBtnWrap.setAlignment(Pos.CENTER);

        profilePanel.getChildren().addAll(avatarWrap, avatarBtnWrap);
        profilePanel.getChildren().add(inputField("Username", profileUsernameValue));
        profilePanel.getChildren().add(inputField("Email Address", profileEmailValue));

        profilePanel.getChildren().add(infoRow("Member Since:", "Jan 15, 2026"));
        profilePanel.getChildren().add(infoRow("Last Login:", "Mar 7, 2026"));
        profilePanel.getChildren().add(infoRow("Total Play Time:", "184h 42m"));

        VBox quickStats = panel(8, 10);
        quickStats.getChildren().add(sectionTitle("QUICK STATS"));
        quickStats.getChildren().add(infoRow("Win Rate:", "78%"));
        quickStats.getChildren().add(infoRow("Best Streak:", "12 games"));
        quickStats.getChildren().add(infoRow("Favorite Mode:", "Classic"));
        quickStats.getChildren().add(infoRow("Rank:", "#1,247"));

        Region profileStretch = new Region();
        VBox.setVgrow(profileStretch, Priority.ALWAYS);

        logoutButton.setPrefHeight(44);
        profilePanel.getChildren().addAll(profileStretch, quickStats, logoutButton);
        return profilePanel;
    }

    private VBox statCard(String title, String value, String sub) {
        VBox card = panel(4, 7);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPrefHeight(94);

        Label titleLabel = statCaptionLabel(title);
        Label valueLabel = new Label(value);
        valueLabel.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + CYAN + ";"
        );
        Label subLabel = statCaptionLabel(sub);

        card.getChildren().addAll(titleLabel, valueLabel, subLabel);
        return card;
    }

    private VBox progressChart() {
        VBox wrapper = panel(4, 6);
        wrapper.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(wrapper, Priority.ALWAYS);

        Pane chart = new Pane();
        chart.setMinHeight(130);
        chart.setPrefHeight(170);
        chart.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(chart, Priority.ALWAYS);
        chart.setStyle(
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-width: 1;" +
            "-fx-background-color: rgba(0,255,209,0.02);"
        );
        Runnable redraw = () -> drawProgressChart(chart);
        chart.widthProperty().addListener((obs, oldV, newV) -> redraw.run());
        chart.heightProperty().addListener((obs, oldV, newV) -> redraw.run());

        HBox monthsRow = new HBox();
        monthsRow.setAlignment(Pos.CENTER_LEFT);
        monthsRow.setMaxWidth(Double.MAX_VALUE);
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul"};
        for (String month : months) {
            Label m = dimLabel(month);
            m.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(m, Priority.ALWAYS);
            m.setAlignment(Pos.CENTER);
            monthsRow.getChildren().add(m);
        }

        wrapper.getChildren().addAll(chart, monthsRow, dimLabel("Account created: January 15, 2026"));
        return wrapper;
    }

    private void drawProgressChart(Pane chart) {
        double w = chart.getWidth();
        double h = chart.getHeight();
        if (w <= 40 || h <= 40) {
            return;
        }
        chart.getChildren().clear();

        double left = 20;
        double right = 20;
        double top = 16;
        double bottom = 16;
        double plotW = Math.max(1, w - left - right);
        double plotH = Math.max(1, h - top - bottom);

        for (int i = 0; i < 4; i++) {
            double y = top + (plotH * i / 3.0);
            Line grid = new Line(left, y, left + plotW, y);
            grid.setStroke(Color.web("#4A7A8A", 0.45));
            grid.getStrokeDashArray().addAll(4.0, 4.0);
            chart.getChildren().add(grid);
        }

        // Performance trend points normalized to [0..1] within the plot area.
        double[] xN = {0.00, 0.12, 0.24, 0.36, 0.48, 0.62, 0.76, 0.88, 1.00};
        double[] yN = {0.72, 0.68, 0.62, 0.56, 0.50, 0.42, 0.35, 0.30, 0.25};
        for (int i = 0; i < xN.length - 1; i++) {
            double x1 = left + (xN[i] * plotW);
            double y1 = top + (yN[i] * plotH);
            double x2 = left + (xN[i + 1] * plotW);
            double y2 = top + (yN[i + 1] * plotH);
            Line segment = new Line(x1, y1, x2, y2);
            segment.setStroke(Color.web(CYAN, 0.9));
            segment.setStrokeWidth(2.0);
            chart.getChildren().add(segment);
        }
        for (int i = 0; i < xN.length; i++) {
            double x = left + (xN[i] * plotW);
            double y = top + (yN[i] * plotH);
            Circle dot = new Circle(x, y, 2.7, Color.web(CYAN));
            chart.getChildren().add(dot);
        }
    }

    private VBox achievementCard(boolean unlocked, String title, String subtitle) {
        VBox card = new VBox(4);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(5));
        card.setMinWidth(0);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinHeight(76);
        card.setPrefHeight(128);
        card.setMaxHeight(128);
        card.setStyle(
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-width: 1;" +
            "-fx-background-color: " + (unlocked ? "rgba(0,255,209,0.10);" : "rgba(74,122,138,0.20);")
        );

        Label icon = new Label(achievementIcon(title, unlocked));
        icon.setStyle("-fx-font-size: 20px; -fx-text-fill: " + (unlocked ? CYAN : TEXT_MID) + ";");

        Label t = new Label(title);
        t.setWrapText(true);
        t.setMaxWidth(Double.MAX_VALUE);
        t.setAlignment(Pos.CENTER);
        t.setTextAlignment(TextAlignment.CENTER);
        t.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + (unlocked ? CYAN : TEXT_MID) + ";"
        );

        Label s = new Label(subtitle);
        s.setWrapText(true);
        s.setMaxWidth(Double.MAX_VALUE);
        s.setAlignment(Pos.CENTER);
        s.setTextAlignment(TextAlignment.CENTER);
        s.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 14px;" +
            "-fx-text-fill: " + TEXT_DIM + ";"
        );

        card.getChildren().addAll(icon, t, s);
        return card;
    }

    private String achievementIcon(String title, boolean unlocked) {
        if (!unlocked) {
            return "🔒";
        }
        return switch (title) {
            case "First Defense" -> "🏆";
            case "Speed Demon" -> "⚡";
            case "Sharpshooter" -> "🎯";
            default -> "⭐";
        };
    }

    private static Label profileValueLabel(String text) {
        Label valueLabel = new Label(text);
        valueLabel.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 15px;" +
            "-fx-text-fill: " + CYAN + ";"
        );
        return valueLabel;
    }

    private VBox inputField(String labelText, Label valueLabel) {
        VBox box = new VBox(5);
        Label label = profileCaptionLabel(labelText);

        Rectangle field = new Rectangle(270, 34, Color.web("#122033"));
        field.setStroke(Color.web(BORDER));

        StackPane fieldWrap = new StackPane(field, valueLabel);
        fieldWrap.setAlignment(Pos.CENTER_LEFT);
        StackPane.setMargin(valueLabel, new Insets(0, 0, 0, 8));

        box.getChildren().addAll(label, fieldWrap);
        return box;
    }

    public void setProfileUsername(String text) {
        profileUsernameValue.setText(text == null || text.isBlank() ? "—" : text);
    }

    public void setProfileEmail(String text) {
        profileEmailValue.setText(text == null || text.isBlank() ? "—" : text);
    }

    private HBox infoRow(String left, String right) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        Label leftLabel = profileCaptionLabel(left);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label rightLabel = new Label(right);
        rightLabel.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + TEXT_MID + ";"
        );
        row.getChildren().addAll(leftLabel, spacer, rightLabel);
        return row;
    }

    private VBox panel(double spacing, double padding) {
        VBox box = new VBox(spacing);
        box.setPadding(new Insets(padding));
        box.setStyle(
            "-fx-background-color: " + PANEL + ";" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-width: 1;"
        );
        return box;
    }

    private Label sectionTitle(String text) {
        Label label = new Label(text);
        label.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + CYAN + ";"
        );
        return label;
    }

    private Label statCaptionLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 14px;" +
            "-fx-text-fill: " + TEXT_DIM + ";"
        );
        return label;
    }

    private Label profileCaptionLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 14px;" +
            "-fx-text-fill: " + TEXT_DIM + ";"
        );
        return label;
    }

    private Label dimLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 10px;" +
            "-fx-text-fill: " + TEXT_DIM + ";"
        );
        return label;
    }

    private Button secondaryButton(String text) {
        Button button = new Button(text);
        button.setStyle(
            "-fx-background-color: rgba(0,255,209,0.08);" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-width: 1;" +
            "-fx-text-fill: " + TEXT_MID + ";" +
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 9 14 9 14;"
        );
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private Button topNavButton(String text) {
        Button button = new Button(text);
        button.setStyle(TOP_NAV_BUTTON_STYLE);
        return button;
    }

    private Button dangerButton(String text) {
        Button button = new Button(text);
        button.setStyle(
            "-fx-background-color: rgba(255,45,85,0.15);" +
            "-fx-border-color: rgba(255,45,85,0.55);" +
            "-fx-border-width: 1;" +
            "-fx-text-fill: #FF8BA5;" +
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 14 10 14;"
        );
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    public Button getBackToMenuButton() {
        return backToMenuButton;
    }

    public Button getSettingsButton() {
        return settingsButton;
    }

    public Button getChangeAvatarButton() {
        return changeAvatarButton;
    }

    public Button getLogoutButton() {
        return logoutButton;
    }

    public Button getEndlessModeButton() {
        return endlessModeButton;
    }

    private void showAllAchievementsModal() {
        if (achievementsModalOverlay != null && getChildren().contains(achievementsModalOverlay)) {
            return;
        }

        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(5,10,15,0.82);");
        overlay.setPickOnBounds(true);

        VBox modal = panel(10, 14);
        modal.setMaxWidth(950);
        modal.prefWidthProperty().bind(widthProperty().multiply(0.84));
        modal.setMaxHeight(640);

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = sectionTitle("ALL ACHIEVEMENTS");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button close = secondaryButton("CLOSE");
        close.setPrefWidth(110);
        close.setOnAction(event -> hideAchievementsModal());
        header.getChildren().addAll(title, spacer, close);

        Label subtitle = profileCaptionLabel("Showing 16 placeholder achievements in a 4 x 4 grid.");

        GridPane allGrid = new GridPane();
        allGrid.setHgap(10);
        allGrid.setVgap(10);
        allGrid.setMaxWidth(Double.MAX_VALUE);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            col.setHgrow(Priority.ALWAYS);
            allGrid.getColumnConstraints().add(col);
        }

        String[][] placeholders = {
            {"First Defense", "Complete 1 game"},
            {"Speed Demon", "Reach 50 WPM"},
            {"Sharpshooter", "95% accuracy"},
            {"Master Typer", "Reach 100 WPM"},
            {"Defender", "Win 100 games"},
            {"Elite Guard", "Score 10,000"},
            {"Perfectionist", "100% accuracy"},
            {"Word Slayer", "50,000 words"},
            {"Firewall Novice", "Block 250 attacks"},
            {"Packet Hunter", "Catch 500 packets"},
            {"Night Shift", "Play after midnight"},
            {"Unbroken", "No misses in a wave"},
            {"Data Sentinel", "Survive 20 waves"},
            {"Cipher Ace", "Decode 300 words"},
            {"Relay Runner", "Finish 25 sessions"},
            {"Legend", "Complete all objectives"}
        };

        for (int i = 0; i < placeholders.length; i++) {
            boolean unlocked = i < 8;
            VBox card = achievementCard(unlocked, placeholders[i][0], placeholders[i][1]);
            int col = i % 4;
            int row = i / 4;
            allGrid.add(card, col, row);
        }

        ScrollPane scrollPane = new ScrollPane(allGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(
            "-fx-background: transparent;" +
            "-fx-background-color: transparent;" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-width: 1;"
        );

        modal.getChildren().addAll(header, subtitle, scrollPane);

        overlay.getChildren().add(modal);
        overlay.setOnMouseClicked(event -> {
            if (event.getTarget() == overlay) {
                hideAchievementsModal();
            }
        });

        achievementsModalOverlay = overlay;
        getChildren().add(overlay);
    }

    private void hideAchievementsModal() {
        if (achievementsModalOverlay != null) {
            getChildren().remove(achievementsModalOverlay);
            achievementsModalOverlay = null;
        }
    }

    private Pane buildShieldMini() {
        Pane p = new Pane();
        p.setPrefSize(26, 30);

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

}
