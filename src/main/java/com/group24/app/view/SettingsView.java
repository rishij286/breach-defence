package com.group24.app.view;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;

/**
 * Settings view for the Breach Defense application.
 * <p>
 * Displays and manages audio settings (volume, background music, mute all),
 * typing settings (mode, language, punctuation, numbers), and player username.
 * Provides a cyberpunk-themed interface with blue/teal accent colors.
 * </p>
 *
 * @version 1.0
 */
public class SettingsView extends StackPane {

    // ── Colours ────────────────────────────────────────────────────────────────
    private static final String BG        = "#050A0F";
    private static final String CYAN      = "#00FFD1";
    private static final String TEXT_DIM  = "#4A7A8A";
    private static final String TEXT_MID  = "#8AB8C8";

    // ── Public controls ────────────────────────────────────────────────────────
    private final TextField      usernameField;
    private final Slider         volumeSlider;
    private final CheckBox       backgroundMusicCheckBox;
    private final CheckBox       muteAllCheckBox;
    private final ComboBox<String> modeComboBox;
    private final ComboBox<String> languageComboBox;
    private final CheckBox       punctuationCheckBox;
    private final CheckBox       numbersCheckBox;
    private final Button         saveButton;
    private final Button         backHomeButton;

    public SettingsView() {
        setStyle("-fx-background-color: " + BG + ";");
        setAlignment(Pos.TOP_CENTER);

        // Create background canvas with scan lines
        Canvas scanCanvas = new Canvas(900, 600);
        startScanlines(scanCanvas);
        getChildren().add(scanCanvas);

        // Initialize controls FIRST
        usernameField = new TextField();
        usernameField.setText("OPERATOR_7749");
        usernameField.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; " +
            "-fx-control-inner-background: #1A2F2A; -fx-text-fill: " + CYAN + ";"
        );

        volumeSlider = new Slider(0, 100, 70);
        volumeSlider.setStyle("-fx-control-inner-background: #007A66;");

        backgroundMusicCheckBox = new CheckBox();
        backgroundMusicCheckBox.setSelected(true);

        muteAllCheckBox = new CheckBox();
        muteAllCheckBox.setSelected(false);

        modeComboBox = new ComboBox<>();
        modeComboBox.getItems().addAll("Words", "Time", "Quote");
        modeComboBox.getSelectionModel().selectFirst();
        modeComboBox.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; " +
            "-fx-control-inner-background: #1A2F2A; -fx-text-fill: " + CYAN + ";"
        );

        languageComboBox = new ComboBox<>();
        languageComboBox.getItems().addAll("English", "English 1k", "Code");
        languageComboBox.getSelectionModel().selectFirst();
        languageComboBox.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; " +
            "-fx-control-inner-background: #1A2F2A; -fx-text-fill: " + CYAN + ";"
        );

        punctuationCheckBox = new CheckBox();
        punctuationCheckBox.setSelected(false);

        numbersCheckBox = new CheckBox();
        numbersCheckBox.setSelected(false);

        saveButton = new Button("SAVE  ✓");
        saveButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; " +
            "-fx-text-fill: #00FFD1; -fx-background-color: transparent; -fx-padding: 8 20 8 20;"
        );

        backHomeButton = new Button("← BACK");
        backHomeButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; " +
            "-fx-text-fill: #00B89A; -fx-background-color: transparent; -fx-padding: 8 20 8 20;"
        );

        // Create main content pane
        BorderPane shell = new BorderPane();
        shell.setStyle("-fx-background-color: transparent;");
        shell.setMaxSize(900, 600);

        // Top navigation bar
        shell.setTop(buildTopNav());

        // Content area with settings
        shell.setCenter(buildContent());

        // Bottom status bar
        shell.setBottom(buildBottomBar());

        getChildren().add(shell);
    }

    /**
     * Builds the top navigation bar with title and action buttons.
     */
    private HBox buildTopNav() {
        HBox navBar = new HBox();
        navBar.setStyle("-fx-background-color: #0A1220; -fx-border-color: #007A66; -fx-border-width: 0 0 1 0;");
        navBar.setPrefHeight(50);
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setPadding(new Insets(10, 20, 10, 20));
        navBar.setSpacing(20);

        backHomeButton.setOnMouseEntered(e -> backHomeButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; " +
            "-fx-text-fill: #00FFD1; -fx-background-color: transparent; -fx-padding: 8 20 8 20;"
        ));
        backHomeButton.setOnMouseExited(e -> backHomeButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; " +
            "-fx-text-fill: #00B89A; -fx-background-color: transparent; -fx-padding: 8 20 8 20;"
        ));

        Label title = new Label("BREACH DEFENSE  //  SETTINGS");
        title.setFont(new Font("Courier New", 13));
        title.setTextFill(Color.web("#00B89A"));
        HBox.setHgrow(title, Priority.ALWAYS);
        title.setAlignment(Pos.CENTER);

        saveButton.setOnMouseEntered(e -> saveButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; " +
            "-fx-text-fill: #00FFD1; -fx-background-color: #1A3D35; -fx-padding: 8 20 8 20;"
        ));
        saveButton.setOnMouseExited(e -> saveButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; " +
            "-fx-text-fill: #00FFD1; -fx-background-color: transparent; -fx-padding: 8 20 8 20;"
        ));

        navBar.getChildren().addAll(backHomeButton, title, saveButton);
        return navBar;
    }

    /**
     * Builds the main content area with settings cards.
     */
    private VBox buildContent() {
        VBox contentArea = new VBox();
        contentArea.setStyle("-fx-background-color: " + BG + ";");
        contentArea.setPadding(new Insets(30, 40, 30, 40));
        contentArea.setSpacing(20);

        // Audio settings card
        VBox audioCard = buildSettingsCard("// AUDIO");
        audioCard.getChildren().addAll(
            buildSliderSetting("Volume", volumeSlider),
            buildCheckBoxSetting("Background Music", backgroundMusicCheckBox),
            buildCheckBoxSetting("Mute All", muteAllCheckBox)
        );

        // Typing settings card
        VBox typingCard = buildSettingsCard("// TYPING");
        typingCard.getChildren().addAll(
            buildComboBoxSetting("Mode", modeComboBox),
            buildComboBoxSetting("Language", languageComboBox),
            buildCheckBoxSetting("Punctuation", punctuationCheckBox),
            buildCheckBoxSetting("Numbers", numbersCheckBox)
        );

        // Player info card
        VBox playerCard = buildSettingsCard("// PLAYER");
        playerCard.getChildren().addAll(
            buildTextFieldSetting("Username", usernameField)
        );

        contentArea.getChildren().addAll(audioCard, typingCard, playerCard);
        return contentArea;
    }

    /**
     * Builds a settings card with a title.
     */
    private VBox buildSettingsCard(String title) {
        VBox card = new VBox();
        card.setStyle(
            "-fx-background-color: #0B1A16; -fx-border-color: #007A66; -fx-border-width: 1; " +
            "-fx-padding: 20; -fx-border-radius: 0;"
        );
        card.setSpacing(15);

        Label cardTitle = new Label(title);
        cardTitle.setFont(new Font("Courier New", 11));
        cardTitle.setTextFill(Color.web("#00FFD1"));

        card.getChildren().add(cardTitle);
        return card;
    }

    /**
     * Builds a slider setting row.
     */
    private HBox buildSliderSetting(String label, Slider slider) {
        HBox setting = new HBox();
        setting.setSpacing(15);
        setting.setAlignment(Pos.CENTER_LEFT);

        Label labelNode = new Label(label);
        labelNode.setFont(new Font("Courier New", 12));
        labelNode.setTextFill(Color.web(TEXT_MID));
        labelNode.setPrefWidth(100);

        slider.setStyle("-fx-control-inner-background: #007A66;");
        HBox.setHgrow(slider, Priority.ALWAYS);

        Label valueLabel = new Label(String.format("%.0f%%", slider.getValue()));
        valueLabel.setFont(new Font("Courier New", 12));
        valueLabel.setTextFill(Color.web(CYAN));
        valueLabel.setPrefWidth(40);

        slider.valueProperty().addListener((obs, oldVal, newVal) ->
            valueLabel.setText(String.format("%.0f%%", newVal.doubleValue()))
        );

        setting.getChildren().addAll(labelNode, slider, valueLabel);
        return setting;
    }

    /**
     * Builds a checkbox setting row.
     */
    private HBox buildCheckBoxSetting(String label, CheckBox checkBox) {
        HBox setting = new HBox();
        setting.setSpacing(15);
        setting.setAlignment(Pos.CENTER_LEFT);

        Label labelNode = new Label(label);
        labelNode.setFont(new Font("Courier New", 12));
        labelNode.setTextFill(Color.web(TEXT_MID));
        HBox.setHgrow(labelNode, Priority.ALWAYS);

        checkBox.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; " +
            "-fx-text-fill: " + CYAN + ";"
        );

        setting.getChildren().addAll(labelNode, checkBox);
        return setting;
    }

    /**
     * Builds a combo box setting row.
     */
    private HBox buildComboBoxSetting(String label, ComboBox<String> comboBox) {
        HBox setting = new HBox();
        setting.setSpacing(15);
        setting.setAlignment(Pos.CENTER_LEFT);

        Label labelNode = new Label(label);
        labelNode.setFont(new Font("Courier New", 12));
        labelNode.setTextFill(Color.web(TEXT_MID));
        labelNode.setPrefWidth(100);

        comboBox.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; " +
            "-fx-control-inner-background: #1A2F2A; -fx-text-fill: " + CYAN + ";"
        );
        HBox.setHgrow(comboBox, Priority.ALWAYS);

        setting.getChildren().addAll(labelNode, comboBox);
        return setting;
    }

    /**
     * Builds a text field setting row.
     */
    private HBox buildTextFieldSetting(String label, TextField textField) {
        HBox setting = new HBox();
        setting.setSpacing(15);
        setting.setAlignment(Pos.CENTER_LEFT);

        Label labelNode = new Label(label);
        labelNode.setFont(new Font("Courier New", 12));
        labelNode.setTextFill(Color.web(TEXT_MID));
        labelNode.setPrefWidth(100);

        textField.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; " +
            "-fx-control-inner-background: #1A2F2A; -fx-text-fill: " + CYAN + ";"
        );
        HBox.setHgrow(textField, Priority.ALWAYS);

        setting.getChildren().addAll(labelNode, textField);
        return setting;
    }

    /**
     * Builds the bottom status bar.
     */
    private HBox buildBottomBar() {
        HBox bar = new HBox();
        bar.setStyle(
            "-fx-background-color: #0A1220; -fx-border-color: #007A66; -fx-border-width: 1 0 0 0; " +
            "-fx-padding: 10 20 10 20;"
        );
        bar.setPrefHeight(40);
        bar.setAlignment(Pos.CENTER_LEFT);

        Label ticker = new Label("▶  WPM RECORD: 142  |  ACCURACY: 98.4%  |  TESTS: 317  |  STREAK: 12 DAYS");
        ticker.setFont(new Font("Courier New", 9));
        ticker.setTextFill(Color.web(TEXT_DIM));
        HBox.setHgrow(ticker, Priority.ALWAYS);

        bar.getChildren().add(ticker);
        return bar;
    }

    /**
     * Animates scanlines effect on the canvas.
     */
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

    // ── Public accessors for controller ────────────────────────────────────────

    /**
     * Gets the save button for action binding.
     */
    public Button getSaveButton() {
        return saveButton;
    }

    /**
     * Gets the back home button for action binding.
     */
    public Button getBackHomeButton() {
        return backHomeButton;
    }

    /**
     * Gets the username text field.
     */
    public TextField getUsernameField() {
        return usernameField;
    }

    /**
     * Gets the volume slider.
     */
    public Slider getVolumeSlider() {
        return volumeSlider;
    }

    /**
     * Gets the background music checkbox.
     */
    public CheckBox getBackgroundMusicCheckBox() {
        return backgroundMusicCheckBox;
    }

    /**
     * Gets the mute all checkbox.
     */
    public CheckBox getMuteAllCheckBox() {
        return muteAllCheckBox;
    }

    /**
     * Gets the mode combo box.
     */
    public ComboBox<String> getModeComboBox() {
        return modeComboBox;
    }

    /**
     * Gets the language combo box.
     */
    public ComboBox<String> getLanguageComboBox() {
        return languageComboBox;
    }

    /**
     * Gets the punctuation checkbox.
     */
    public CheckBox getPunctuationCheckBox() {
        return punctuationCheckBox;
    }

    /**
     * Gets the numbers checkbox.
     */
    public CheckBox getNumbersCheckBox() {
        return numbersCheckBox;
    }

    /**
     * Shows an info dialog with the given message.
     */
    public void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Settings");
        alert.setHeaderText("Success");
        alert.setContentText(message);
        alert.showAndWait();
    }
}