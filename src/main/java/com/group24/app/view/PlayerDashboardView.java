/**
 * Player dashboard view for stats, profile settings, and achievements.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.view;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.group24.app.game.Achievement;
import com.group24.app.service.PlayerSession;
import com.group24.app.service.ProgressSaveService;

import javafx.application.Platform;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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
 * the dashboard wireframe layout.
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
    private final Button logoutButton;
    private Label achievementUnlockedSummaryLabel;
    private GridPane achievementGrid;

    private Label highestScoreValue;
    private Label averageWpmValue;
    private Label typingAccuracyValue;
    private Label wordsDestroyedValue;
    private Label totalPlayTimeValue;

    private Label profileUsernameValue;
    private Label profileEmailValue;
    private Label lastSaveValue;
    private Label quickStatAccuracyValue;
    private Label quickStatBestWpmValue;
    private Label quickStatWordsValue;
    private Label quickStatFavoriteModeValue;
    private Label progressChartFooter;

    private HBox wpmHistoryAxisRow;
    private Runnable wpmHistoryChartRedraw;
    private List<ProgressSaveService.WpmHistoryPoint> wpmChartSeries = List.of();

    /**
     * Builds the dashboard shell, summary cards, and profile panel.
     */
    public PlayerDashboardView() {
        setStyle("-fx-background-color: " + BG + ";");
        setPadding(new Insets(8));

        BorderPane shell = new BorderPane();
        shell.setStyle("-fx-background-color: transparent;");
        shell.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        shell.prefWidthProperty().bind(widthProperty().subtract(16));
        shell.prefHeightProperty().bind(heightProperty().subtract(16));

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

    /**
     * Builds the dashboard top navigation bar.
     *
     * @return the top navigation bar
     */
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

    /**
     * Builds the main dashboard content area.
     *
     * @return the main content container
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    private HBox buildMainContent() {
        HBox root = new HBox(8);
        root.setAlignment(Pos.TOP_LEFT);
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        VBox left = new VBox(6);
        left.setFillWidth(true);
        left.setMaxHeight(Double.MAX_VALUE);
        HBox.setHgrow(left, Priority.ALWAYS);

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

        highestScoreValue = new Label("---");
        highestScoreValue.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + CYAN + ";");
        averageWpmValue = new Label("---");
        averageWpmValue.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + CYAN + ";");
        typingAccuracyValue = new Label("---");
        typingAccuracyValue.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + CYAN + ";");
        wordsDestroyedValue = new Label("---");
        wordsDestroyedValue.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + CYAN + ";");

        stats.add(statCardWithLabel("HIGHEST SCORE", highestScoreValue, "max points"), 0, 0);
        stats.add(statCardWithLabel("AVERAGE WPM", averageWpmValue, "words/min"), 1, 0);
        stats.add(statCardWithLabel("TYPING ACCURACY", typingAccuracyValue, "avg accuracy"), 0, 1);
        stats.add(statCardWithLabel("WORDS DESTROYED", wordsDestroyedValue, "total words"), 1, 1);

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
        achievementUnlockedSummaryLabel = dimLabel("0 / 8 unlocked");
        achievementHeader.getChildren().addAll(achievementsTitle, achievementsSpacer, achievementUnlockedSummaryLabel);

        achievementGrid = new GridPane();
        achievementGrid.setHgap(6);
        achievementGrid.setVgap(6);
        achievementGrid.setMaxWidth(Double.MAX_VALUE);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            col.setHgrow(Priority.ALWAYS);
            achievementGrid.getColumnConstraints().add(col);
        }

        achievementsPanel.getChildren().addAll(achievementHeader, achievementGrid);

        left.getChildren().addAll(stats, progressPanel, achievementsPanel);

        VBox right = buildProfileSettingsPanel();
        right.setPrefWidth(320);
        right.setMinWidth(290);
        right.setMaxWidth(360);
        right.setMaxHeight(Double.MAX_VALUE);

        root.getChildren().addAll(left, right);
        return root;
    }

    /**
     * Builds the profile and quick-stats panel.
     *
     * @return the profile settings panel
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    private VBox buildProfileSettingsPanel() {
        VBox profilePanel = panel(10, 10);
        profilePanel.setPrefWidth(320);
        profilePanel.setMaxHeight(Double.MAX_VALUE);
        profilePanel.setFillWidth(true);

        profilePanel.getChildren().add(sectionTitle("PROFILE SETTINGS"));

        profileUsernameValue = new Label("—");
        styleProfilePrimaryValue(profileUsernameValue);
        profileEmailValue = new Label("—");
        styleProfilePrimaryValue(profileEmailValue);
        profilePanel.getChildren().add(profileReadOnlyField("Username", profileUsernameValue));
        profilePanel.getChildren().add(profileReadOnlyField("Email Address", profileEmailValue));

        profilePanel.getChildren().add(infoRow("Member Since:", "—"));
        lastSaveValue = new Label("Never");
        styleProfileMetaValue(lastSaveValue);
        profilePanel.getChildren().add(infoRowWithLabel("Last save:", lastSaveValue));
        totalPlayTimeValue = new Label("0h 0m");
        styleProfileMetaValue(totalPlayTimeValue);
        profilePanel.getChildren().add(infoRowWithLabel("Total Play Time:", totalPlayTimeValue));

        quickStatAccuracyValue = new Label("—");
        quickStatBestWpmValue = new Label("—");
        quickStatWordsValue = new Label("—");
        quickStatFavoriteModeValue = new Label("Story Ops");
        styleProfileMetaValue(quickStatAccuracyValue);
        styleProfileMetaValue(quickStatBestWpmValue);
        styleProfileMetaValue(quickStatWordsValue);
        styleProfileMetaValue(quickStatFavoriteModeValue);

        VBox quickStats = panel(8, 10);
        quickStats.getChildren().add(sectionTitle("QUICK STATS"));
        quickStats.getChildren().add(infoRowWithLabel("Accuracy:", quickStatAccuracyValue));
        quickStats.getChildren().add(infoRowWithLabel("Best WPM:", quickStatBestWpmValue));
        quickStats.getChildren().add(infoRowWithLabel("Words destroyed:", quickStatWordsValue));
        quickStats.getChildren().add(infoRowWithLabel("Favorite mode:", quickStatFavoriteModeValue));

        Region profileStretch = new Region();
        VBox.setVgrow(profileStretch, Priority.ALWAYS);

        logoutButton.setPrefHeight(44);
        profilePanel.getChildren().addAll(profileStretch, quickStats, logoutButton);
        return profilePanel;
    }

    /**
     * Builds a stat card from a raw string value.
     *
     * @param title the card title
     * @param value the displayed value
     * @param sub the supporting caption
     * @return the stat card
     */
    private VBox statCard(String title, String value, String sub) {
        return statCard(title, createStatValueLabel(value), sub);
    }

    /**
     * Builds a stat card from a prebuilt value label.
     *
     * @param title the card title
     * @param valueLabel the displayed value label
     * @param sub the supporting caption
     * @return the stat card
     */
    private VBox statCard(String title, Label valueLabel, String sub) {
        VBox card = panel(4, 7);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPrefHeight(94);

        Label titleLabel = statCaptionLabel(title);
        Label subLabel = statCaptionLabel(sub);

        card.getChildren().addAll(titleLabel, valueLabel, subLabel);
        return card;
    }

    /**
     * Creates the main stat value label.
     *
     * @param value the label text
     * @return the styled label
     */
    private Label createStatValueLabel(String value) {
        Label valueLabel = new Label(value);
        valueLabel.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + CYAN + ";"
        );
        return valueLabel;
    }

    /**
     * Builds a stat card using an existing value label.
     *
     * @param title the card title
     * @param valueLabel the displayed value label
     * @param sub the supporting caption
     * @return the stat card
     */
    private VBox statCardWithLabel(String title, Label valueLabel, String sub) {
        VBox card = panel(4, 7);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPrefHeight(94);
        card.getChildren().addAll(statCaptionLabel(title), valueLabel, statCaptionLabel(sub));
        return card;
    }

    /**
     * Builds a profile row that ends with a label value.
     *
     * @param left the row label
     * @param rightLabel the right-side value label
     * @return the row container
     */
    private HBox infoRowWithLabel(String left, Label rightLabel) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        Label leftLabel = profileCaptionLabel(left);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        row.getChildren().addAll(leftLabel, spacer, rightLabel);
        return row;
    }

    /**
     * Refreshes dashboard stats, profile fields (from session + {@code users.csv} email), and last-save time from progress.
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    public void refresh(PlayerSession session, ProgressSaveService.ProgressSnapshot progress) {
        if (session == null) {
            return;
        }
        highestScoreValue.setText(String.format("%,d", session.getLastHighScore()));
        averageWpmValue.setText(String.valueOf(session.getAverageWpm()));
        typingAccuracyValue.setText(String.format("%.0f%%", session.getAccuracy()));
        wordsDestroyedValue.setText(String.format("%,d", session.getLifetimeTotalWordsNeutralized()));
        double hrs = session.getTotalPlayTimeHours();
        int totalMinutes = (int) (hrs * 60);
        int h = totalMinutes / 60;
        int m = totalMinutes % 60;
        totalPlayTimeValue.setText(h + "h " + m + "m");

        String user = session.getLoggedInUser();
        profileUsernameValue.setText(user != null && !user.isBlank() ? user : "—");
        String mail = session.getLoggedInEmail();
        profileEmailValue.setText(mail != null && !mail.isBlank() ? mail : "—");

        long savedAt = progress != null ? progress.savedAtEpochMs() : 0L;
        lastSaveValue.setText(formatProgressTimestamp(savedAt));
        if (progressChartFooter != null) {
            progressChartFooter.setText(savedAt > 0
                ? "Progress last saved: " + formatProgressTimestamp(savedAt)
                : "Progress last saved: never");
        }

        quickStatAccuracyValue.setText(String.format("%.0f%%", session.getAccuracy()));
        quickStatBestWpmValue.setText(session.getLifetimeBestSessionWpm() + " WPM");
        quickStatWordsValue.setText(String.format("%,d", session.getLifetimeTotalWordsNeutralized()));
        quickStatFavoriteModeValue.setText("Story Ops");

        wpmChartSeries = new ArrayList<>(session.getWpmHistory());
        updateWpmHistoryAxisLabels(wpmChartSeries);
        if (wpmHistoryChartRedraw != null) {
            wpmHistoryChartRedraw.run();
        }

        refreshAchievementGrid(session);
    }

    /**
     * Refreshes the achievement grid from the current player session.
     *
     * @param session the player session to render
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    private void refreshAchievementGrid(PlayerSession session) {
        if (achievementGrid == null || achievementUnlockedSummaryLabel == null || session == null) {
            return;
        }
        achievementGrid.getChildren().clear();
        Set<String> unlockedIds = new HashSet<>(session.getUnlockedAchievementIds());
        List<Achievement> all = Achievement.allInDisplayOrder();
        int unlockedCount = 0;
        for (int i = 0; i < all.size(); i++) {
            Achievement a = all.get(i);
            boolean unlocked = unlockedIds.contains(a.id()) || a.isUnlocked(session);
            if (unlocked) {
                unlockedCount++;
            }
            VBox card = achievementCard(unlocked, a.id(), a.title(), a.description());
            achievementGrid.add(card, i % 4, i / 4);
        }
        achievementUnlockedSummaryLabel.setText(unlockedCount + " / 8 unlocked");
    }

    /**
     * Formats a progress timestamp for display.
     *
     * @param epochMs the timestamp in milliseconds
     * @return the formatted timestamp
     */
    private static String formatProgressTimestamp(long epochMs) {
        if (epochMs <= 0) {
            return "Never";
        }
        return DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)
            .format(Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()));
    }

    /**
     * Builds the WPM history chart panel.
     *
     * @return the chart wrapper
     */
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

        wpmHistoryChartRedraw = redraw;

        wpmHistoryAxisRow = new HBox();
        wpmHistoryAxisRow.setAlignment(Pos.CENTER_LEFT);
        wpmHistoryAxisRow.setMaxWidth(Double.MAX_VALUE);
        updateWpmHistoryAxisLabels(List.of());

        progressChartFooter = dimLabel("Progress last saved: —");
        wrapper.getChildren().addAll(chart, wpmHistoryAxisRow, progressChartFooter);
        return wrapper;
    }

    /**
     * Updates the chart axis labels from the supplied history points.
     *
     * @param points the WPM history points to label
     */
    private void updateWpmHistoryAxisLabels(List<ProgressSaveService.WpmHistoryPoint> points) {
        if (wpmHistoryAxisRow == null) {
            return;
        }
        wpmHistoryAxisRow.getChildren().clear();
        String[] labels = buildWpmHistoryAxisLabels(points);
        for (String lab : labels) {
            Label m = dimLabel(lab);
            m.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(m, Priority.ALWAYS);
            m.setAlignment(Pos.CENTER);
            wpmHistoryAxisRow.getChildren().add(m);
        }
    }

    /**
     * Builds the WPM history axis labels.
     *
     * @param points the WPM history points
     * @return the axis labels
     */
    private static String[] buildWpmHistoryAxisLabels(List<ProgressSaveService.WpmHistoryPoint> points) {
        String[] out = new String[7];
        Arrays.fill(out, "—");
        if (points == null || points.isEmpty()) {
            return out;
        }
        List<Long> times = new ArrayList<>();
        for (ProgressSaveService.WpmHistoryPoint p : points) {
            times.add(p.epochMs());
        }
        Collections.sort(times);
        long t0 = times.get(0);
        long t1 = times.get(times.size() - 1);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM d")
            .withZone(ZoneId.systemDefault());
        if (t1 <= t0) {
            out[3] = fmt.format(Instant.ofEpochMilli(t0));
            return out;
        }
        for (int i = 0; i < 7; i++) {
            double frac = i / 6.0;
            long t = (long) (t0 + (t1 - t0) * frac);
            out[i] = fmt.format(Instant.ofEpochMilli(t));
        }
        return out;
    }

    /**
     * Draws the WPM history chart.
     *
     * @param chart the chart pane
     */
    // This method was implemented with assistance from Claude Haiku 4.5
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

        List<ProgressSaveService.WpmHistoryPoint> series = wpmChartSeries == null
            ? List.of()
            : new ArrayList<>(wpmChartSeries);
        series.sort(Comparator.comparingLong(ProgressSaveService.WpmHistoryPoint::epochMs));

        if (series.isEmpty()) {
            Label hint = dimLabel("Complete missions to plot WPM over time");
            chart.getChildren().add(hint);
            Platform.runLater(() -> {
                hint.applyCss();
                double tw = hint.prefWidth(-1);
                hint.setLayoutX(left + Math.max(0, (plotW - tw) / 2));
                hint.setLayoutY(top + plotH / 2);
            });
            return;
        }

        long tMin = series.get(0).epochMs();
        long tMax = series.get(series.size() - 1).epochMs();
        if (tMax <= tMin) {
            tMax = tMin + 1;
        }

        int wMin = series.stream().mapToInt(ProgressSaveService.WpmHistoryPoint::wpm).min().orElse(0);
        int wMax = series.stream().mapToInt(ProgressSaveService.WpmHistoryPoint::wpm).max().orElse(0);
        double yLow = Math.max(0, wMin * 0.9);
        double yHigh = wMax <= wMin ? wMin + 10 : wMax * 1.1;
        if (yHigh - yLow < 5) {
            yHigh = yLow + 5;
        }

        for (int i = 0; i < series.size() - 1; i++) {
            ProgressSaveService.WpmHistoryPoint a = series.get(i);
            ProgressSaveService.WpmHistoryPoint b = series.get(i + 1);
            double x1 = left + ((a.epochMs() - tMin) / (double) (tMax - tMin)) * plotW;
            double x2 = left + ((b.epochMs() - tMin) / (double) (tMax - tMin)) * plotW;
            double yn1 = top + (1.0 - (a.wpm() - yLow) / (yHigh - yLow)) * plotH;
            double yn2 = top + (1.0 - (b.wpm() - yLow) / (yHigh - yLow)) * plotH;
            yn1 = clamp(yn1, top, top + plotH);
            yn2 = clamp(yn2, top, top + plotH);
            Line segment = new Line(x1, yn1, x2, yn2);
            segment.setStroke(Color.web(CYAN, 0.9));
            segment.setStrokeWidth(2.0);
            chart.getChildren().add(segment);
        }
        for (ProgressSaveService.WpmHistoryPoint p : series) {
            double x = left + ((p.epochMs() - tMin) / (double) (tMax - tMin)) * plotW;
            double yn = top + (1.0 - (p.wpm() - yLow) / (yHigh - yLow)) * plotH;
            yn = clamp(yn, top, top + plotH);
            chart.getChildren().add(new Circle(x, yn, 2.7, Color.web(CYAN)));
        }
    }

    /**
     * Clamps a value into the given range.
     *
     * @param v the value to clamp
     * @param lo the lower bound
     * @param hi the upper bound
     * @return the clamped value
     */
    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /**
     * Builds a single achievement card.
     *
     * @param unlocked {@code true} when the achievement is unlocked
     * @param achievementId the achievement id
     * @param title the achievement title
     * @param subtitle the achievement subtitle
     * @return the achievement card
     */
    private VBox achievementCard(boolean unlocked, String achievementId, String title, String subtitle) {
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

        Label icon = new Label(achievementIcon(achievementId, unlocked));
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

    /**
     * Returns the achievement icon for the dashboard.
     *
     * @param achievementId the achievement id
     * @param unlocked {@code true} when the achievement is unlocked
     * @return the icon glyph
     */
    private String achievementIcon(String achievementId, boolean unlocked) {
        if (!unlocked) {
            return "🔒";
        }
        if (achievementId == null) {
            return "⭐";
        }
        return switch (achievementId) {
            case "first_defense" -> "🏆";
            case "speed_demon" -> "⚡";
            case "sharpshooter" -> "🎯";
            case "master_typer" -> "⌨";
            case "campaign_veteran" -> "🛡";
            case "endurance_run" -> "⏱";
            case "dedicated_operator" -> "📡";
            case "word_hunter" -> "✦";
            default -> "⭐";
        };
    }

    /**
     * Builds a read-only profile field row.
     *
     * @param labelText the row label
     * @param valueLabel the value label
     * @return the field container
     */
    private VBox profileReadOnlyField(String labelText, Label valueLabel) {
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

    /**
     * Applies the primary value styling used in profile fields.
     *
     * @param valueLabel the label to style
     */
    private static void styleProfilePrimaryValue(Label valueLabel) {
        valueLabel.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 15px;" +
            "-fx-text-fill: " + CYAN + ";"
        );
    }

    /**
     * Applies the muted metadata styling used in profile fields.
     *
     * @param valueLabel the label to style
     */
    private static void styleProfileMetaValue(Label valueLabel) {
        valueLabel.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + TEXT_MID + ";"
        );
    }

    /**
     * Builds a plain profile info row.
     *
     * @param left the row label
     * @param right the row value
     * @return the info row container
     */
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

    /**
     * Builds a standard dashboard panel container.
     *
     * @param spacing the child spacing
     * @param padding the panel padding
     * @return the panel container
     */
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

    /**
     * Creates a section title label.
     *
     * @param text the title text
     * @return the styled label
     */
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

    /**
     * Creates a smaller stat caption label.
     *
     * @param text the caption text
     * @return the styled label
     */
    private Label statCaptionLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 14px;" +
            "-fx-text-fill: " + TEXT_DIM + ";"
        );
        return label;
    }

    /**
     * Creates a caption label for profile rows.
     *
     * @param text the caption text
     * @return the styled label
     */
    private Label profileCaptionLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 14px;" +
            "-fx-text-fill: " + TEXT_DIM + ";"
        );
        return label;
    }

    /**
     * Creates a dimmed label for secondary dashboard text.
     *
     * @param text the label text
     * @return the styled label
     */
    private Label dimLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 10px;" +
            "-fx-text-fill: " + TEXT_DIM + ";"
        );
        return label;
    }

    /**
     * Creates a top navigation button.
     *
     * @param text the button text
     * @return the styled button
     */
    private Button topNavButton(String text) {
        Button button = new Button(text);
        button.setStyle(TOP_NAV_BUTTON_STYLE);
        return button;
    }

    /**
     * Creates a danger button for logout.
     *
     * @param text the button text
     * @return the styled button
     */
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

    public Button getLogoutButton() {
        return logoutButton;
    }

    /**
     * Builds the compact shield icon used in the top nav.
     *
     * @return the shield pane
     */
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
