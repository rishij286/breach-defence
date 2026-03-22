package com.group24.app.view;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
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
 * Notifications feed for the Breach Defense application.
 * <p>
 * Lists recent system alerts in the same terminal style as {@link ProfileView}.
 * </p>
 *
 * @version 1.0
 */
public class NotificationsView extends StackPane {

    private static final String BG       = "#050A0F";
    private static final String CYAN     = "#00FFD1";
    private static final String TEXT_DIM = "#4A7A8A";
    private static final String TEXT_MID = "#8AB8C8";

    private final Button backHomeButton;
    private final Button markAllReadButton;

    public NotificationsView() {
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

        markAllReadButton = new Button("MARK ALL READ");
        markAllReadButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; "
                + "-fx-text-fill: #00FFD1; -fx-background-color: transparent; -fx-padding: 8 16 8 16;"
        );

        BorderPane shell = new BorderPane();
        shell.setStyle("-fx-background-color: transparent;");
        shell.setMaxSize(900, 600);

        shell.setTop(buildTopNav());
        shell.setCenter(buildContent());
        shell.setBottom(buildBottomBar());

        getChildren().add(shell);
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

        markAllReadButton.setOnMouseEntered(e -> markAllReadButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; "
                + "-fx-text-fill: #00FFD1; -fx-background-color: #1A3D35; -fx-padding: 8 16 8 16;"
        ));
        markAllReadButton.setOnMouseExited(e -> markAllReadButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; "
                + "-fx-text-fill: #00FFD1; -fx-background-color: transparent; -fx-padding: 8 16 8 16;"
        ));

        Label title = new Label("BREACH DEFENSE  //  NOTIFICATIONS");
        title.setFont(new Font("Courier New", 13));
        title.setTextFill(Color.web("#00B89A"));
        HBox.setHgrow(title, Priority.ALWAYS);
        title.setAlignment(Pos.CENTER);

        navBar.getChildren().addAll(backHomeButton, title, markAllReadButton);
        return navBar;
    }

    private ScrollPane buildContent() {
        VBox list = new VBox(12);
        list.setStyle("-fx-background-color: " + BG + ";");
        list.setPadding(new Insets(24, 40, 24, 40));

        Label header = new Label("// INCOMING TRANSMISSIONS");
        header.setFont(new Font("Courier New", 11));
        header.setTextFill(Color.web(CYAN));
        list.getChildren().add(header);

        list.getChildren().addAll(
            notificationRow("T-00:14:22", "WPM RECORD", "New personal best: 142 WPM. Neural link calibration updated."),
            notificationRow("T-01:02:08", "MISSION COMPLETE", "Sector 7 breach contained. Reward credits pending."),
            notificationRow("T-02:41:55", "SYSTEM", "Maintenance window scheduled — off-peak hours only."),
            notificationRow("T-04:09:11", "SQUAD", "Operator ysharm9 shared a challenge. [View disabled in demo]")
        );

        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: " + BG + "; -fx-background-color: transparent;");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return scroll;
    }

    private VBox notificationRow(String timestamp, String headline, String body) {
        VBox row = new VBox(6);
        row.setPadding(new Insets(12, 14, 12, 14));
        row.setStyle(
            "-fx-background-color: #0B1A16; -fx-border-color: #007A66; -fx-border-width: 1;"
        );

        Label time = new Label(timestamp);
        time.setFont(new Font("Courier New", 9));
        time.setTextFill(Color.web(TEXT_DIM));

        Label head = new Label(headline);
        head.setFont(new Font("Courier New", 12));
        head.setTextFill(Color.web(CYAN));
        head.setWrapText(true);

        Label text = new Label(body);
        text.setFont(new Font("Courier New", 11));
        text.setTextFill(Color.web(TEXT_MID));
        text.setWrapText(true);
        text.setMaxWidth(760);

        Region line = new Region();
        line.setPrefHeight(1);
        line.setStyle("-fx-background-color: rgba(0,255,209,0.12);");

        row.getChildren().addAll(time, head, text, line);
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
            "▶  COMMS CHANNEL OPEN  |  ENCRYPTED  |  BREACH DEFENSE v1.1"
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

    public Button getBackHomeButton() {
        return backHomeButton;
    }

    public Button getMarkAllReadButton() {
        return markAllReadButton;
    }

    /**
     * Shows a short confirmation dialog.
     */
    public void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Notifications");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
