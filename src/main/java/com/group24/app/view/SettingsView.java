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
import javafx.scene.layout.Region;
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
    private static final String PANEL     = "#0A1220";
    private static final String BORDER    = "rgba(0,255,209,0.25)";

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
    private final Button         cancelButton;
    private final Button         resetDefaultsButton;

    // Wireframe-specific controls
    private final ComboBox<String> difficultyComboBox;
    private final Slider           startingLivesSlider;
    private final Slider           wordSpeedSlider;
    private final CheckBox         powerUpsEnabledCheckBox;
    private final CheckBox         showAttackProgressCheckBox;
    private final CheckBox         tutorialModeCheckBox;
    private final ComboBox<String> screenModeComboBox;
    private final ComboBox<String> resolutionComboBox;
    private final ComboBox<String> colorThemeComboBox;
    private final CheckBox         showFpsCheckBox;
    private final CheckBox         screenShakeEffectsCheckBox;
    private final Slider           musicVolumeSlider;
    private final Slider           sfxVolumeSlider;
    private final ComboBox<String> sessionTimeLimitComboBox;
    private final CheckBox         restrictDifficultyCheckBox;
    private final CheckBox         requireBreaksCheckBox;
    private final CheckBox         progressReportsCheckBox;
    private final Button           viewActivityLogButton;
    private final Button           changePinButton;
    private final TextField        usePowerUp1Field;
    private final TextField        usePowerUp2Field;
    private final TextField        usePowerUp3Field;
    private final CheckBox         soundOnKeypressCheckBox;
    private final Button           changeUsernameButton;
    private final Button           resetProgressButton;
    private final Button           logoutButton;

    public SettingsView() {
        setStyle("-fx-background-color: " + BG + ";");
        setAlignment(Pos.TOP_CENTER);

        // Create background canvas with scan lines
        Canvas scanCanvas = new Canvas(980, 760);
        startScanlines(scanCanvas);
        getChildren().add(scanCanvas);

        // Initialize controls FIRST
        usernameField = new TextField();
        usernameField.setText("OPERATOR_7749");
        usernameField.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; " +
            "-fx-control-inner-background: #1A2F2A; -fx-text-fill: " + CYAN + ";"
        );

        volumeSlider = new Slider(0, 100, 75);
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

        saveButton = new Button("SAVE SETTINGS");
        saveButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; " +
            "-fx-text-fill: #00FFD1; -fx-background-color: #14243A; -fx-padding: 8 20 8 20; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );

        backHomeButton = new Button("BACK TO MENU");
        backHomeButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; " +
            "-fx-text-fill: #00B89A; -fx-background-color: transparent; -fx-padding: 8 14 8 14; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );

        cancelButton = new Button("CANCEL");
        cancelButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11; -fx-font-weight: bold; " +
            "-fx-text-fill: " + TEXT_MID + "; -fx-background-color: transparent; -fx-padding: 8 16 8 16; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );

        resetDefaultsButton = new Button("RESET TO DEFAULTS");
        resetDefaultsButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11; -fx-font-weight: bold; " +
            "-fx-text-fill: " + TEXT_MID + "; -fx-background-color: transparent; -fx-padding: 8 16 8 16; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );

        difficultyComboBox = new ComboBox<>();
        difficultyComboBox.getItems().addAll("Easy", "Normal", "Hard");
        difficultyComboBox.getSelectionModel().select("Normal");

        startingLivesSlider = new Slider(1, 5, 3);
        wordSpeedSlider = new Slider(1, 10, 5);

        powerUpsEnabledCheckBox = new CheckBox();
        powerUpsEnabledCheckBox.setSelected(true);
        showAttackProgressCheckBox = new CheckBox();
        showAttackProgressCheckBox.setSelected(false);
        tutorialModeCheckBox = new CheckBox();
        tutorialModeCheckBox.setSelected(false);

        screenModeComboBox = new ComboBox<>();
        screenModeComboBox.getItems().addAll("Fullscreen", "Windowed");
        screenModeComboBox.getSelectionModel().selectFirst();
        resolutionComboBox = new ComboBox<>();
        resolutionComboBox.getItems().addAll("1920 x 1080", "1600 x 900", "1366 x 768");
        resolutionComboBox.getSelectionModel().selectFirst();
        colorThemeComboBox = new ComboBox<>();
        colorThemeComboBox.getItems().addAll("Dark", "Light", "Matrix");
        colorThemeComboBox.getSelectionModel().selectFirst();
        showFpsCheckBox = new CheckBox();
        showFpsCheckBox.setSelected(false);
        screenShakeEffectsCheckBox = new CheckBox();
        screenShakeEffectsCheckBox.setSelected(true);

        musicVolumeSlider = new Slider(0, 100, 62);
        sfxVolumeSlider = new Slider(0, 100, 84);

        sessionTimeLimitComboBox = new ComboBox<>();
        sessionTimeLimitComboBox.getItems().addAll("30 minutes", "60 minutes", "90 minutes");
        sessionTimeLimitComboBox.getSelectionModel().selectFirst();
        restrictDifficultyCheckBox = new CheckBox();
        requireBreaksCheckBox = new CheckBox();
        progressReportsCheckBox = new CheckBox();
        progressReportsCheckBox.setSelected(true);

        viewActivityLogButton = smallActionButton("VIEW ACTIVITY LOG");
        changePinButton = smallActionButton("CHANGE PIN");

        usePowerUp1Field = keybindField("L1");
        usePowerUp2Field = keybindField("F2");
        usePowerUp3Field = keybindField("F3");
        soundOnKeypressCheckBox = new CheckBox();
        soundOnKeypressCheckBox.setSelected(true);

        changeUsernameButton = smallActionButton("CHANGE USERNAME");
        resetProgressButton = smallActionButton("RESET PROGRESS");
        logoutButton = new Button("LOGOUT");
        logoutButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11; -fx-font-weight: bold; " +
            "-fx-text-fill: #D7EEFF; -fx-background-color: #14243A; -fx-padding: 8 16 8 16;"
        );

        // Create main content pane
        BorderPane shell = new BorderPane();
        shell.setStyle("-fx-background-color: transparent;");
        shell.setMaxSize(980, 760);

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
        navBar.setStyle("-fx-background-color: " + PANEL + "; -fx-border-color: " + BORDER + "; -fx-border-width: 0 0 1 0;");
        navBar.setPrefHeight(50);
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setPadding(new Insets(8, 20, 8, 20));
        navBar.setSpacing(14);

        backHomeButton.setOnMouseEntered(e -> backHomeButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; " +
            "-fx-text-fill: #00FFD1; -fx-background-color: rgba(0,255,209,0.08); -fx-padding: 8 14 8 14; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        ));
        backHomeButton.setOnMouseExited(e -> backHomeButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; " +
            "-fx-text-fill: #00B89A; -fx-background-color: transparent; -fx-padding: 8 14 8 14; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        ));

        Label logo = new Label("LOGO");
        logo.setFont(new Font("Courier New", 8));
        logo.setTextFill(Color.web(TEXT_DIM));
        logo.setStyle("-fx-border-color: " + BORDER + "; -fx-border-width: 1; -fx-padding: 6 8 6 8;");

        Label title = new Label("BREACH DEFENSE  -  SETTINGS");
        title.setFont(new Font("Courier New", 11));
        title.setTextFill(Color.web(TEXT_MID));
        title.setStyle("-fx-border-color: " + BORDER + "; -fx-border-width: 1; -fx-padding: 6 12 6 12;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        navBar.getChildren().addAll(logo, title, spacer, backHomeButton);
        return navBar;
    }

    /**
     * Builds the main content area with settings cards.
     */
    private VBox buildContent() {
        VBox contentArea = new VBox(12);
        contentArea.setStyle("-fx-background-color: " + BG + ";");
        contentArea.setPadding(new Insets(14, 20, 12, 20));

        HBox row1 = new HBox(12);
        row1.getChildren().addAll(buildGameplayCard(), buildDisplayCard());
        HBox row2 = new HBox(12);
        row2.getChildren().addAll(buildAudioCard(), buildKeyboardCard());
        HBox row3 = new HBox(12);
        row3.getChildren().addAll(buildParentTeacherCard(), buildAccountCard());

        VBox.setVgrow(row1, Priority.ALWAYS);
        VBox.setVgrow(row2, Priority.ALWAYS);
        VBox.setVgrow(row3, Priority.ALWAYS);

        contentArea.getChildren().addAll(row1, row2, row3);
        return contentArea;
    }

    private VBox buildGameplayCard() {
        VBox card = buildCard("GAMEPLAY SETTINGS");
        card.getChildren().addAll(
            comboRow("Difficulty Level", difficultyComboBox),
            sliderRow("Starting Lives", startingLivesSlider, false),
            sliderRow("Word Speed", wordSpeedSlider, false),
            checkRow("Power-ups Enabled", powerUpsEnabledCheckBox),
            checkRow("Show Attack Progress", showAttackProgressCheckBox),
            checkRow("Tutorial Mode", tutorialModeCheckBox)
        );
        return card;
    }

    private VBox buildDisplayCard() {
        VBox card = buildCard("DISPLAY SETTINGS");
        card.getChildren().addAll(
            comboRow("Screen Mode", screenModeComboBox),
            comboRow("Resolution", resolutionComboBox),
            comboRow("Color Theme", colorThemeComboBox),
            checkRow("Show FPS Counter", showFpsCheckBox),
            checkRow("Screen Shake Effects", screenShakeEffectsCheckBox)
        );
        return card;
    }

    private VBox buildAudioCard() {
        VBox card = buildCard("AUDIO SETTINGS");
        card.getChildren().addAll(
            sliderRow("Master Volume", volumeSlider, true),
            sliderRow("Music Volume", musicVolumeSlider, true),
            sliderRow("SFX Volume", sfxVolumeSlider, true),
            checkRow("Mute All", muteAllCheckBox)
        );
        return card;
    }

    private VBox buildKeyboardCard() {
        VBox card = buildCard("KEYBOARD SETTINGS");
        card.getChildren().addAll(
            keybindRow("Pause Game", "Esc"),
            keybindFieldRow("Use Power-up 1", usePowerUp1Field),
            keybindFieldRow("Use Power-up 2", usePowerUp2Field),
            keybindFieldRow("Use Power-up 3", usePowerUp3Field),
            checkRow("Sound on Keypress", soundOnKeypressCheckBox)
        );
        return card;
    }

    private VBox buildParentTeacherCard() {
        VBox card = buildCard("PARENT/TEACHER CONTROLS");
        card.getChildren().addAll(
            comboRow("Session Time Limit", sessionTimeLimitComboBox),
            checkRow("Restrict Difficulty", restrictDifficultyCheckBox),
            checkRow("Require Breaks", requireBreaksCheckBox),
            checkRow("Progress Reports", progressReportsCheckBox),
            fullWidthButton(viewActivityLogButton),
            fullWidthButton(changePinButton)
        );
        return card;
    }

    private VBox buildAccountCard() {
        VBox card = buildCard("ACCOUNT");
        usernameField.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11; " +
            "-fx-control-inner-background: rgba(0,255,209,0.04); -fx-text-fill: " + CYAN + "; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );
        card.getChildren().addAll(
            textRow("Username", usernameField),
            fullWidthButton(changeUsernameButton),
            fullWidthButton(resetProgressButton),
            fullWidthButton(logoutButton)
        );
        return card;
    }

    private VBox buildCard(String title) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(10, 10, 10, 10));
        card.setStyle("-fx-background-color: " + PANEL + "; -fx-border-color: " + BORDER + "; -fx-border-width: 1;");
        card.setMinWidth(460);
        HBox.setHgrow(card, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);

        Label cardTitle = new Label(title);
        cardTitle.setFont(new Font("Courier New", 10));
        cardTitle.setTextFill(Color.web(TEXT_MID));

        Region line = new Region();
        line.setPrefHeight(1);
        line.setStyle("-fx-background-color: " + BORDER + ";");

        card.getChildren().addAll(cardTitle, line);
        return card;
    }

    private HBox comboRow(String label, ComboBox<String> comboBox) {
        comboBox.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11; " +
            "-fx-control-inner-background: rgba(0,255,209,0.04); -fx-text-fill: " + CYAN + "; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );
        HBox row = baseRow(label);
        HBox.setHgrow(comboBox, Priority.ALWAYS);
        row.getChildren().add(comboBox);
        return row;
    }

    private HBox sliderRow(String label, Slider slider, boolean percentLabel) {
        slider.setStyle("-fx-control-inner-background: #1A2F2A;");
        HBox row = baseRow(label);
        HBox.setHgrow(slider, Priority.ALWAYS);
        row.getChildren().add(slider);
        if (percentLabel) {
            Label val = valueLabel(String.format("%.0f%%", slider.getValue()));
            slider.valueProperty().addListener((obs, oldVal, newVal) ->
                val.setText(String.format("%.0f%%", newVal.doubleValue()))
            );
            row.getChildren().add(val);
        } else {
            Label low = valueLabel("1");
            Label high = valueLabel("5");
            if ("Word Speed".equals(label)) {
                low.setText("Slow");
                high.setText("Fast");
            }
            row.getChildren().addAll(low, high);
        }
        return row;
    }

    private HBox checkRow(String label, CheckBox checkBox) {
        checkBox.setStyle("-fx-text-fill: " + CYAN + ";");
        HBox row = baseRow(label);
        row.getChildren().add(checkBox);
        return row;
    }

    private HBox keybindRow(String label, String keyText) {
        TextField field = keybindField(keyText);
        return keybindFieldRow(label, field);
    }

    private HBox keybindFieldRow(String label, TextField field) {
        HBox row = baseRow(label);
        row.getChildren().add(field);
        return row;
    }

    private HBox textRow(String label, TextField field) {
        HBox row = baseRow(label);
        HBox.setHgrow(field, Priority.ALWAYS);
        row.getChildren().add(field);
        return row;
    }

    private HBox fullWidthButton(Button button) {
        HBox row = new HBox(button);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(button, Priority.ALWAYS);
        button.setMaxWidth(Double.MAX_VALUE);
        return row;
    }

    private HBox baseRow(String label) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        Label labelNode = new Label(label);
        labelNode.setFont(new Font("Courier New", 10));
        labelNode.setTextFill(Color.web(TEXT_MID));
        labelNode.setPrefWidth(130);
        row.getChildren().add(labelNode);
        return row;
    }

    private Label valueLabel(String value) {
        Label val = new Label(value);
        val.setFont(new Font("Courier New", 9));
        val.setTextFill(Color.web(TEXT_DIM));
        return val;
    }

    private Button smallActionButton(String text) {
        Button button = new Button(text);
        button.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 10; -fx-font-weight: bold; " +
            "-fx-text-fill: #D7EEFF; -fx-background-color: transparent; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1; -fx-padding: 8 12 8 12;"
        );
        return button;
    }

    private TextField keybindField(String value) {
        TextField field = new TextField(value);
        field.setPrefWidth(46);
        field.setMaxWidth(46);
        field.setAlignment(Pos.CENTER);
        field.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 10; " +
            "-fx-control-inner-background: rgba(0,255,209,0.04); -fx-text-fill: " + CYAN + "; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );
        return field;
    }

    /**
     * Builds the bottom action row.
     */
    private HBox buildBottomBar() {
        HBox bar = new HBox(8);
        bar.setStyle(
            "-fx-background-color: " + PANEL + "; -fx-border-color: " + BORDER + "; -fx-border-width: 1 0 0 0; " +
            "-fx-padding: 8 20 8 20;"
        );
        bar.setPrefHeight(52);
        bar.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        bar.getChildren().addAll(resetDefaultsButton, spacer, cancelButton, saveButton);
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
