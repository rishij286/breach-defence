package com.group24.app.view;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;

/**
 * Profile view for the Breach Defense application.
 * <p>
 * Displays operator identity and performance statistics in the same cyberpunk
 * terminal style as {@link SettingsView} and the home dashboard.
 * </p>
 *
 * @version 1.0
 */
public class ProfileView extends StackPane {

    // ── Colours (aligned with SettingsView / HomeView) ───────────────────────
    private static final String BG       = "#050A0F";
    private static final String CYAN     = "#00FFD1";
    private static final String TEXT_DIM = "#4A7A8A";
    private static final String TEXT_MID = "#8AB8C8";

    private final Button backHomeButton;
    private final Label    operatorNameLabel;
    private final Label    rankLabel;
    private final Label    wpmLabel;
    private final Label    accuracyLabel;
    private final Label    missionsLabel;
    private final Label    testsLabel;

    public ProfileView() {
        setStyle("-fx-background-color: " + BG + ";");
        setAlignment(Pos.TOP_CENTER);

        Canvas scanCanvas = new Canvas(900, 600);
        startScanlines(scanCanvas);
        getChildren().add(scanCanvas);

        backHomeButton = new Button("← BACK");
        backHomeButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; "
                + "-fx-text-fill: #00B89A; -fx-background-color: transparent; -fx-padding: 8 20 8 20;"
        );

        operatorNameLabel = styledValueLabel("OPERATOR_7749");
        rankLabel         = styledValueLabel("CLEARANCE: CLASS B");
        wpmLabel          = styledValueLabel("142");
        accuracyLabel     = styledValueLabel("98.4%");
        missionsLabel     = styledValueLabel("317");
        testsLabel        = styledValueLabel("1,204");

        BorderPane shell = new BorderPane();
        shell.setStyle("-fx-background-color: transparent;");
        shell.setMaxSize(900, 600);

        shell.setTop(buildTopNav());
        shell.setCenter(buildContent());
        shell.setBottom(buildBottomBar());

        getChildren().add(shell);
    }

    private Label styledValueLabel(String text) {
        Label l = new Label(text);
        l.setFont(new Font("Courier New", 12));
        l.setTextFill(Color.web(CYAN));
        return l;
    }

    private HBox buildTopNav() {
        HBox navBar = new HBox();
        navBar.setStyle("-fx-background-color: #0A1220; -fx-border-color: #007A66; -fx-border-width: 0 0 1 0;");
        navBar.setPrefHeight(50);
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setPadding(new Insets(10, 20, 10, 20));
        navBar.setSpacing(20);

        backHomeButton.setOnMouseEntered(e -> backHomeButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; "
                + "-fx-text-fill: #00FFD1; -fx-background-color: transparent; -fx-padding: 8 20 8 20;"
        ));
        backHomeButton.setOnMouseExited(e -> backHomeButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; "
                + "-fx-text-fill: #00B89A; -fx-background-color: transparent; -fx-padding: 8 20 8 20;"
        ));

        Label title = new Label("BREACH DEFENSE  //  PROFILE");
        title.setFont(new Font("Courier New", 13));
        title.setTextFill(Color.web("#00B89A"));
        HBox.setHgrow(title, Priority.ALWAYS);
        title.setAlignment(Pos.CENTER);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        navBar.getChildren().addAll(backHomeButton, title, spacer);
        return navBar;
    }

    private VBox buildContent() {
        VBox contentArea = new VBox();
        contentArea.setStyle("-fx-background-color: " + BG + ";");
        contentArea.setPadding(new Insets(30, 40, 30, 40));
        contentArea.setSpacing(20);

        VBox operatorCard = buildCard("// OPERATOR");
        operatorCard.getChildren().addAll(
            statRow("Callsign", operatorNameLabel),
            statRow("Status", rankLabel)
        );

        VBox statsCard = buildCard("// PERFORMANCE");
        statsCard.getChildren().addAll(
            statRow("Highest WPM", wpmLabel),
            statRow("Best accuracy", accuracyLabel),
            statRow("Missions cleared", missionsLabel),
            statRow("Tests completed", testsLabel)
        );

        contentArea.getChildren().addAll(operatorCard, statsCard);
        return contentArea;
    }

    private VBox buildCard(String title) {
        VBox card = new VBox();
        card.setStyle(
            "-fx-background-color: #0B1A16; -fx-border-color: #007A66; -fx-border-width: 1; "
                + "-fx-padding: 20; -fx-border-radius: 0;"
        );
        card.setSpacing(15);

        Label cardTitle = new Label(title);
        cardTitle.setFont(new Font("Courier New", 11));
        cardTitle.setTextFill(Color.web("#00FFD1"));

        card.getChildren().add(cardTitle);
        return card;
    }

    private HBox statRow(String label, Label value) {
        HBox row = new HBox();
        row.setSpacing(15);
        row.setAlignment(Pos.CENTER_LEFT);

        Label labelNode = new Label(label);
        labelNode.setFont(new Font("Courier New", 12));
        labelNode.setTextFill(Color.web(TEXT_MID));
        labelNode.setPrefWidth(160);

        HBox.setHgrow(value, Priority.ALWAYS);
        row.getChildren().addAll(labelNode, value);
        return row;
    }

    private HBox buildBottomBar() {
        HBox bar = new HBox();
        bar.setStyle(
            "-fx-background-color: #0A1220; -fx-border-color: #007A66; -fx-border-width: 1 0 0 0; "
                + "-fx-padding: 10 20 10 20;"
        );
        bar.setPrefHeight(40);
        bar.setAlignment(Pos.CENTER_LEFT);

        Label ticker = new Label(
            "▶  PROFILE NODE  |  SYNCED WITH HOME DASHBOARD  |  BREACH DEFENSE v1.1"
        );
        ticker.setFont(new Font("Courier New", 9));
        ticker.setTextFill(Color.web(TEXT_DIM));
        HBox.setHgrow(ticker, Priority.ALWAYS);

        bar.getChildren().add(ticker);
        return bar;
    }

    private void startScanlines(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        Timeline scanlineAnimation = new Timeline(new KeyFrame(Duration.millis(50), event -> {
            gc.setFill(Color.web(BG));
            gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
            gc.setStroke(Color.web("rgba(0, 255, 209, 0.02)"));
            gc.setLineWidth(1);
            for (int y = 0; y < canvas.getHeight(); y += 3) {
                gc.strokeLine(0, y, canvas.getWidth(), y);
            }
        }));
        scanlineAnimation.setCycleCount(Timeline.INDEFINITE);
        scanlineAnimation.play();
    }

    /**
     * Button to return to the home scene.
     */
    public Button getBackHomeButton() {
        return backHomeButton;
    }

    public Label getOperatorNameLabel() {
        return operatorNameLabel;
    }

    public Label getRankLabel() {
        return rankLabel;
    }

    public Label getWpmLabel() {
        return wpmLabel;
    }

    public Label getAccuracyLabel() {
        return accuracyLabel;
    }

    public Label getMissionsLabel() {
        return missionsLabel;
    }

    public Label getTestsLabel() {
        return testsLabel;
    }
}
