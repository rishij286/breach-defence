package com.group24.app.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;

import com.group24.app.service.UiSettingsService;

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
    private static final String RED       = "#FF2D55";
    private static final String BORDER    = "rgba(0,255,209,0.25)";

    // ── Inline CSS injected into the scene graph ───────────────────────────────
    /**
     * Stylesheet applied once this view is added to a Scene.
     * Targets JavaFX sub-structure selectors that cannot be reached via
     * setStyle() on the parent control, specifically:
     *   - .slider .thumb          → the draggable knob
     *   - .slider .track          → the filled bar
     *   - .check-box .box         → the checkbox border/background
     *   - .check-box:selected .mark → the tick mark
     *   - .text-field             → input field background + caret
     */
    private static final String THEME_CSS =
        // ── Slider ──────────────────────────────────────────────────────────
        ".slider .thumb {" +
        "    -fx-background-color: #00FFD1;" +        // cyan knob fill
        "    -fx-background-insets: 0;" +
        "    -fx-background-radius: 100em;" +
        "    -fx-effect: dropshadow(gaussian, rgba(0,255,209,0.55), 6, 0.4, 0, 0);" +
        "}" +
        ".slider .thumb:hover {" +
        "    -fx-background-color: #80FFE8;" +
        "}" +
        ".slider .track {" +
        "    -fx-background-color: #0D3530;" +        // dark teal track
        "    -fx-background-insets: 0;" +
        "    -fx-background-radius: 2em;" +
        "}" +
        ".slider .axis {" +
        "    -fx-tick-label-fill: transparent;" +
        "}" +
        // ── CheckBox ─────────────────────────────────────────────────────────
        ".check-box .box {" +
        "    -fx-background-color: #0A1F1C;" +        // dark teal box background
        "    -fx-border-color: rgba(0,255,209,0.40);" +
        "    -fx-border-width: 1;" +
        "    -fx-border-radius: 2;" +
        "    -fx-background-radius: 2;" +
        "}" +
        ".check-box:hover .box {" +
        "    -fx-border-color: rgba(0,255,209,0.80);" +
        "    -fx-background-color: #122924;" +
        "}" +
        ".check-box:selected .box {" +
        "    -fx-background-color: #0A1F1C;" +
        "    -fx-border-color: #00FFD1;" +
        "}" +
        ".check-box:selected .mark {" +
        "    -fx-background-color: #00FFD1;" +        // cyan tick
        "    -fx-shape: 'M-0.25,6.083c0,0-1.658-1.991-2.234-2.657C-3.1,2.606-3.322,2.3-3.322,2.3l0.995-0.799" +
        "        c0,0,0.289,0.37,1.154,1.42C-0.501,3.678,0.25,4.57,0.25,4.57c0,0,2.496-3.119,4.327-4.896" +
        "        C6.209-1.879,7.464-2.752,7.464-2.752l0.703,0.93c0,0-0.726,0.558-2.109,1.876" +
        "        C4.612,1.464,2.261,4.351,0.25,6.083z';" +
        "}" +
        // ── TextField ────────────────────────────────────────────────────────
        ".themed-field {" +
        "    -fx-font-family: 'Courier New';" +
        "    -fx-font-size: 10;" +
        "    -fx-text-fill: #00FFD1;" +
        "    -fx-alignment: center-left;" +
        "    -fx-control-inner-background: #0A1F1C;" +  // dark teal, matches combo
        "    -fx-background-color: #0A1F1C;" +
        "    -fx-border-color: rgba(0,255,209,0.40);" +
        "    -fx-border-width: 1;" +
        "    -fx-highlight-fill: rgba(0,255,209,0.20);" +  // subtle selection highlight
        "    -fx-highlight-text-fill: #00FFD1;" +
        "    -fx-prompt-text-fill: rgba(0,255,209,0.35);" +
        "}" +
        ".themed-field:focused {" +
        "    -fx-border-color: rgba(0,255,209,0.75);" +
        "    -fx-control-inner-background: #0D2620;" +
        "    -fx-background-color: #0D2620;" +
        "}";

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
    private final List<Button>   tabButtons = new ArrayList<>();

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
    private final Button           resetAccountButton;
    private final Button           logoutButton;

    private Runnable escapeAction;

    public SettingsView() {
        setStyle("-fx-background-color: " + BG + ";");
        setAlignment(Pos.TOP_CENTER);

        // Inject theme CSS once this node has a Scene
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.getStylesheets().remove("data:text/css," + THEME_CSS);
                // Use a data URI so no external file is needed
                String dataUri = "data:text/css," + java.net.URLEncoder.encode(THEME_CSS, java.nio.charset.StandardCharsets.UTF_8)
                        .replace("+", "%20");
                // Fallback: apply via user-agent stylesheet injection via StyleManager is not
                // public API, so we write the CSS to a temp file instead.
                try {
                    java.io.File tmp = java.io.File.createTempFile("breach-theme-", ".css");
                    tmp.deleteOnExit();
                    try (java.io.FileWriter fw = new java.io.FileWriter(tmp)) {
                        fw.write(THEME_CSS);
                    }
                    String url = tmp.toURI().toURL().toExternalForm();
                    if (!newScene.getStylesheets().contains(url)) {
                        newScene.getStylesheets().add(url);
                    }
                } catch (Exception ignored) {
                    // If temp file fails, styling falls back to inline setStyle() values
                }
            }
        });

        // Create background canvas with scan lines
        Canvas scanCanvas = new Canvas();
        scanCanvas.widthProperty().bind(widthProperty());
        scanCanvas.heightProperty().bind(heightProperty());
        scanCanvas.setMouseTransparent(true);
        StackPane.setAlignment(scanCanvas, Pos.TOP_LEFT);
        startScanlines(scanCanvas);
        getChildren().add(scanCanvas);

        // Initialize controls FIRST
        usernameField = new TextField();
        usernameField.setText("OPERATOR_7749");
        applyTextFieldStyle(usernameField);
        // Prevent text from being selected when the Account tab gains focus.
        // We deselect on focus-gain so clicking the tab doesn't highlight everything.
        usernameField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (isNowFocused) {
                // Defer deselection to after JavaFX's own focus handler runs
                javafx.application.Platform.runLater(() -> {
                    usernameField.deselect();
                    usernameField.end(); // place caret at end, not start
                });
            }
        });

        volumeSlider = new Slider(0, 100, 100);
        applySliderStyle(volumeSlider);

        backgroundMusicCheckBox = new CheckBox();
        backgroundMusicCheckBox.setSelected(true);
        applyCheckBoxStyle(backgroundMusicCheckBox);

        muteAllCheckBox = new CheckBox();
        muteAllCheckBox.setSelected(false);
        applyCheckBoxStyle(muteAllCheckBox);

        modeComboBox = new ComboBox<>();
        modeComboBox.getItems().addAll("Words", "Time", "Quote");
        modeComboBox.getSelectionModel().selectFirst();
        applyComboBoxStyle(modeComboBox);

        languageComboBox = new ComboBox<>();
        languageComboBox.getItems().addAll("English", "English 1k", "Code");
        languageComboBox.getSelectionModel().selectFirst();
        applyComboBoxStyle(languageComboBox);

        punctuationCheckBox = new CheckBox();
        punctuationCheckBox.setSelected(false);
        applyCheckBoxStyle(punctuationCheckBox);

        numbersCheckBox = new CheckBox();
        numbersCheckBox.setSelected(false);
        applyCheckBoxStyle(numbersCheckBox);

        saveButton = new Button("SAVE SETTINGS");
        saveButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 13; -fx-font-weight: bold; " +
            "-fx-text-fill: #00FFD1; -fx-background-color: #14243A; -fx-padding: 10 24 10 24; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );

        backHomeButton = new Button("BACK TO MENU");
        backHomeButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 13; -fx-font-weight: bold; " +
            "-fx-text-fill: #00B89A; -fx-background-color: transparent; -fx-padding: 10 16 10 16; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );

        cancelButton = new Button("CANCEL");
        cancelButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 13; -fx-font-weight: bold; " +
            "-fx-text-fill: " + TEXT_MID + "; -fx-background-color: transparent; -fx-padding: 10 18 10 18; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );

        resetDefaultsButton = new Button("RESET TO DEFAULTS");
        resetDefaultsButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 13; -fx-font-weight: bold; " +
            "-fx-text-fill: " + TEXT_MID + "; -fx-background-color: transparent; -fx-padding: 10 18 10 18; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );

        difficultyComboBox = new ComboBox<>();
        difficultyComboBox.getItems().addAll("Easy", "Normal", "Hard");
        difficultyComboBox.getSelectionModel().select("Normal");
        applyComboBoxStyle(difficultyComboBox);

        startingLivesSlider = new Slider(1, 5, 3);
        applySliderStyle(startingLivesSlider);
        wordSpeedSlider = new Slider(1, 10, 5.5);
        applySliderStyle(wordSpeedSlider);

        powerUpsEnabledCheckBox = new CheckBox();
        powerUpsEnabledCheckBox.setSelected(true);
        applyCheckBoxStyle(powerUpsEnabledCheckBox);
        showAttackProgressCheckBox = new CheckBox();
        showAttackProgressCheckBox.setSelected(false);
        applyCheckBoxStyle(showAttackProgressCheckBox);
        tutorialModeCheckBox = new CheckBox();
        tutorialModeCheckBox.setSelected(false);
        applyCheckBoxStyle(tutorialModeCheckBox);

        screenModeComboBox = new ComboBox<>();
        screenModeComboBox.getItems().addAll("Fullscreen", "Windowed");
        screenModeComboBox.getSelectionModel().selectFirst();
        applyComboBoxStyle(screenModeComboBox);
        resolutionComboBox = new ComboBox<>();
        resolutionComboBox.getItems().addAll("1920 x 1080", "1600 x 900", "1366 x 768");
        resolutionComboBox.getSelectionModel().selectFirst();
        applyComboBoxStyle(resolutionComboBox);
        colorThemeComboBox = new ComboBox<>();
        colorThemeComboBox.getItems().addAll("Dark", "Light", "Matrix");
        colorThemeComboBox.getSelectionModel().selectFirst();
        applyComboBoxStyle(colorThemeComboBox);
        showFpsCheckBox = new CheckBox();
        showFpsCheckBox.setSelected(false);
        applyCheckBoxStyle(showFpsCheckBox);
        screenShakeEffectsCheckBox = new CheckBox();
        screenShakeEffectsCheckBox.setSelected(true);
        applyCheckBoxStyle(screenShakeEffectsCheckBox);

        musicVolumeSlider = new Slider(0, 100, 100);
        applySliderStyle(musicVolumeSlider);
        sfxVolumeSlider = new Slider(0, 100, 100);
        applySliderStyle(sfxVolumeSlider);

        sessionTimeLimitComboBox = new ComboBox<>();
        sessionTimeLimitComboBox.getItems().addAll("30 minutes", "60 minutes", "90 minutes");
        sessionTimeLimitComboBox.getSelectionModel().selectFirst();
        applyComboBoxStyle(sessionTimeLimitComboBox);
        restrictDifficultyCheckBox = new CheckBox();
        applyCheckBoxStyle(restrictDifficultyCheckBox);
        requireBreaksCheckBox = new CheckBox();
        applyCheckBoxStyle(requireBreaksCheckBox);
        progressReportsCheckBox = new CheckBox();
        progressReportsCheckBox.setSelected(true);
        applyCheckBoxStyle(progressReportsCheckBox);

        viewActivityLogButton = smallActionButton("VIEW ACTIVITY LOG");
        changePinButton = smallActionButton("CHANGE PIN");

        usePowerUp1Field = keybindField("F1");
        usePowerUp2Field = keybindField("F2");
        usePowerUp3Field = keybindField("F3");
        soundOnKeypressCheckBox = new CheckBox();
        soundOnKeypressCheckBox.setSelected(true);
        applyCheckBoxStyle(soundOnKeypressCheckBox);

        changeUsernameButton = smallActionButton("CHANGE USERNAME");
        resetAccountButton = smallActionButton("RESET ACCOUNT");
        logoutButton = dangerButton("LOGOUT");

        // Create main content pane
        BorderPane shell = new BorderPane();
        shell.setStyle("-fx-background-color: transparent;");
        shell.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        shell.prefWidthProperty().bind(widthProperty());
        shell.prefHeightProperty().bind(heightProperty());

        // Top navigation bar
        shell.setTop(buildTopNav());

        // Content area with settings
        shell.setCenter(buildContent());

        // Bottom status bar
        shell.setBottom(buildBottomBar());

        StackPane.setAlignment(shell, Pos.TOP_LEFT);
        getChildren().add(shell);

        addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE && escapeAction != null) {
                e.consume();
                escapeAction.run();
            }
        });
    }

    /** Back / cancel without saving; bound by {@link com.group24.app.controller.SettingsController}. */
    public void setEscapeAction(Runnable action) {
        this.escapeAction = action;
    }

    /**
     * Applies persisted UI settings (audio sliders, gameplay toggles, display combos).
     */
    public void applyUiSettings(UiSettingsService.UiSettings s) {
        if (s == null) {
            return;
        }
        selectComboValue(difficultyComboBox, s.difficulty());
        wordSpeedSlider.setValue(Math.max(1, Math.min(10, s.wordSpeed())));
        powerUpsEnabledCheckBox.setSelected(s.powerUpsEnabled());
        showAttackProgressCheckBox.setSelected(s.showAttackProgress());
        selectComboValue(screenModeComboBox, s.screenMode());
        selectComboValue(resolutionComboBox, s.resolution());
        volumeSlider.setValue(s.volume());
        musicVolumeSlider.setValue(s.musicVolume());
        sfxVolumeSlider.setValue(s.sfxVolume());
        muteAllCheckBox.setSelected(s.muteAll());
        selectComboValue(sessionTimeLimitComboBox, s.sessionTimeLimit());
        requireBreaksCheckBox.setSelected(s.requireBreaks());
        progressReportsCheckBox.setSelected(s.progressReports());
        soundOnKeypressCheckBox.setSelected(s.soundOnKeypress());
        if (s.powerUpKey1() != null && !s.powerUpKey1().isBlank()) {
            usePowerUp1Field.setText(s.powerUpKey1());
        }
        if (s.powerUpKey2() != null && !s.powerUpKey2().isBlank()) {
            usePowerUp2Field.setText(s.powerUpKey2());
        }
        if (s.powerUpKey3() != null && !s.powerUpKey3().isBlank()) {
            usePowerUp3Field.setText(s.powerUpKey3());
        }
    }

    private static void selectComboValue(ComboBox<String> combo, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        if (!combo.getItems().contains(value)) {
            combo.getItems().add(0, value);
        }
        combo.getSelectionModel().select(value);
    }

    /**
     * Builds the top navigation bar with title and action buttons.
     */
    private HBox buildTopNav() {
        HBox navBar = new HBox();
        navBar.setStyle("-fx-background-color: " + PANEL + "; -fx-border-color: " + BORDER + "; -fx-border-width: 0 0 1 0;");
        navBar.setPrefHeight(60);
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setPadding(new Insets(10, 24, 10, 24));
        navBar.setSpacing(16);

        backHomeButton.setOnMouseEntered(e -> backHomeButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 13; -fx-font-weight: bold; " +
            "-fx-text-fill: #00FFD1; -fx-background-color: rgba(0,255,209,0.08); -fx-padding: 10 16 10 16; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        ));
        backHomeButton.setOnMouseExited(e -> backHomeButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 13; -fx-font-weight: bold; " +
            "-fx-text-fill: #00B89A; -fx-background-color: transparent; -fx-padding: 10 16 10 16; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        ));

        Label logo = new Label("LOGO");
        logo.setFont(new Font("Courier New", 10));
        logo.setTextFill(Color.web(TEXT_DIM));
        logo.setStyle("-fx-border-color: " + BORDER + "; -fx-border-width: 1; -fx-padding: 7 10 7 10;");

        Label title = new Label("BREACH DEFENSE  -  SETTINGS");
        title.setFont(new Font("Courier New", 13));
        title.setTextFill(Color.web(TEXT_MID));
        title.setStyle("-fx-border-color: " + BORDER + "; -fx-border-width: 1; -fx-padding: 7 14 7 14;");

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
        contentArea.setPadding(new Insets(14, 20, 14, 20));

        HBox tabBar = new HBox(8);
        tabBar.setAlignment(Pos.CENTER_LEFT);
        tabBar.setPadding(new Insets(0, 0, 6, 0));

        StackPane tabContent = new StackPane();
        tabContent.setStyle(
            "-fx-background-color: " + PANEL + ";" +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );
        VBox.setVgrow(tabContent, Priority.ALWAYS);

        addTab(tabBar, tabContent, "GAMEPLAY", buildGameplayCard());
        addTab(tabBar, tabContent, "DISPLAY", buildDisplayCard());
        addTab(tabBar, tabContent, "AUDIO", buildAudioCard());
        addTab(tabBar, tabContent, "PARENT/TEACHER", wrapTabVerticallyCentered(buildParentTeacherCard()));
        addTab(tabBar, tabContent, "ACCOUNT", wrapTabVerticallyCentered(buildAccountCard()));

        if (!tabButtons.isEmpty() && !tabContent.getChildren().isEmpty()) {
            selectTab(tabButtons.get(0), tabContent.getChildren().get(0), tabContent);
        }

        contentArea.getChildren().addAll(tabBar, tabContent);
        return contentArea;
    }

    private void addTab(HBox tabBar, StackPane tabContent, String title, Node panel) {
        if (panel instanceof VBox vbox) {
            vbox.setPadding(new Insets(14, 16, 14, 16));
            vbox.setStyle("-fx-background-color: transparent;");
            vbox.setMaxWidth(Double.MAX_VALUE);
        } else {
            panel.setStyle("-fx-background-color: transparent;");
            if (panel instanceof Region region) {
                region.setMaxWidth(Double.MAX_VALUE);
            }
        }

        Button tab = new Button(title);
        tab.setStyle(tabStyle(false));
        tab.setFocusTraversable(false);
        tabButtons.add(tab);

        panel.setVisible(false);
        panel.setManaged(false);
        tabContent.getChildren().add(panel);

        tab.setOnAction(event -> selectTab(tab, panel, tabContent));
        tabBar.getChildren().add(tab);
    }

    /**
     * Centers sparse tab content vertically (and horizontally) inside the tab pane.
     */
    private StackPane wrapTabVerticallyCentered(VBox inner) {
        VBox.setVgrow(inner, Priority.NEVER);
        inner.setMaxHeight(Region.USE_PREF_SIZE);
        inner.setPadding(new Insets(14, 16, 14, 16));
        inner.setStyle("-fx-background-color: transparent;");
        inner.setMaxWidth(560);
        inner.setSpacing(8);

        StackPane wrap = new StackPane(inner);
        wrap.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        StackPane.setAlignment(inner, Pos.CENTER);
        return wrap;
    }

    private void selectTab(Button selectedTab, Node selectedPanel, StackPane tabContent) {
        for (Node child : tabContent.getChildren()) {
            boolean active = child == selectedPanel;
            child.setVisible(active);
            child.setManaged(active);
        }

        for (Button button : tabButtons) {
            button.setStyle(tabStyle(button == selectedTab));
        }
    }

    private String tabStyle(boolean active) {
        if (active) {
            return "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; " +
                "-fx-text-fill: #031519; -fx-background-color: " + CYAN + "; " +
                "-fx-border-color: " + BORDER + "; -fx-border-width: 1; -fx-padding: 10 16 10 16;";
        }
        return "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; " +
            "-fx-text-fill: " + TEXT_MID + "; -fx-background-color: transparent; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1; -fx-padding: 10 16 10 16;";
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
        card.setSpacing(8);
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
        card.setSpacing(8);

        VBox form = new VBox(10);
        form.setAlignment(Pos.CENTER_LEFT);
        form.setMaxWidth(480);
        form.setFillWidth(true);
        form.getChildren().addAll(
            textRow("Username", usernameField),
            fullWidthButton(changeUsernameButton),
            fullWidthButton(resetAccountButton),
            fullWidthButton(logoutButton)
        );

        card.getChildren().add(form);
        return card;
    }

    private VBox buildCard(String title) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(10, 10, 10, 10));
        card.setStyle("-fx-background-color: transparent;");
        card.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(card, Priority.ALWAYS);

        Label cardTitle = new Label(title);
        cardTitle.setFont(new Font("Courier New", 12));
        cardTitle.setTextFill(Color.web(TEXT_MID));

        Region line = new Region();
        line.setPrefHeight(1);
        line.setStyle("-fx-background-color: " + BORDER + ";");

        card.getChildren().addAll(cardTitle, line);
        return card;
    }

    private HBox comboRow(String label, ComboBox<String> comboBox) {
        HBox row = baseRow(label);
        HBox.setHgrow(comboBox, Priority.ALWAYS);
        row.getChildren().add(comboBox);
        return row;
    }

    // ── Layout constants shared across sliderRow and checkRow ─────────────────
    //
    // Every row is structured as:
    //   [row-label 210px] [LEFT_W px] [slider/checkbox grows] [RIGHT_W px]
    //
    // LEFT_W  = width of the left range label column ("1", "Slow", …).
    //           Percent rows and checkbox rows set this to 0 (no left label).
    // RIGHT_W = width of the right value column ("75%", "5", "Fast", …).
    //           All rows reserve this same width so controls end at the same X.
    //
    // The slider is placed inside a StackPane that has setMaxWidth(Double.MAX_VALUE)
    // and HGrow=ALWAYS. The fixed-width labels are placed OUTSIDE that StackPane so
    // they can never be overlapped by the growing slider.
    // SLIDER_EDGE_INSET reserves horizontal space for the slider thumb/glow so
    // the thumb at 0/100% does not visually collide with adjacent labels.
    private static final double LEFT_W  = 44;   // range-label column width
    private static final double RIGHT_W = 52;   // value/spacer column width
    private static final double SLIDER_EDGE_INSET = 8;

    /** Returns a fixed-size transparent spacer region. */
    private Region fixedSpacer(double width) {
        Region r = new Region();
        r.setPrefWidth(width);
        r.setMinWidth(width);
        r.setMaxWidth(width);
        return r;
    }

    private HBox sliderRow(String label, Slider slider, boolean percentLabel) {
        HBox row = baseRow(label);
        slider.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(slider, Priority.ALWAYS);

        if (percentLabel) {
            // Structure: [slider GROWS] [RIGHT_W label]
            // The label is a sibling of the slider in the row — NOT a child of
            // a shared HBox that the slider also grows inside — so the slider
            // cannot bleed under it.
            Label val = valueLabel(String.format("%.0f%%", slider.getValue()));
            val.setPrefWidth(RIGHT_W);
            val.setMinWidth(RIGHT_W);
            val.setMaxWidth(RIGHT_W);
            val.setAlignment(Pos.CENTER_RIGHT);
            slider.valueProperty().addListener((obs, oldVal, newVal) ->
                val.setText(String.format("%.0f%%", newVal.doubleValue()))
            );
            row.getChildren().addAll(
                fixedSpacer(SLIDER_EDGE_INSET),
                slider,
                fixedSpacer(SLIDER_EDGE_INSET),
                val
            );

        } else {
            // Structure: [LEFT_W label] [slider GROWS] [RIGHT_W label]
            // All three are siblings in the row HBox. The left and right labels
            // have locked min/max widths so the slider cannot grow into them.
            Label low  = valueLabel("1");
            Label high = valueLabel("5");
            low.setPrefWidth(LEFT_W);
            low.setMinWidth(LEFT_W);
            low.setMaxWidth(LEFT_W);
            high.setPrefWidth(RIGHT_W);
            high.setMinWidth(RIGHT_W);
            high.setMaxWidth(RIGHT_W);
            // Keep right-side labels away from the slider edge/knob glow.
            high.setAlignment(Pos.CENTER_RIGHT);
            if ("Word Speed".equals(label)) {
                low.setText("Slow");
                high.setText("Fast");
            }
            row.getChildren().addAll(
                low,
                fixedSpacer(SLIDER_EDGE_INSET),
                slider,
                fixedSpacer(SLIDER_EDGE_INSET),
                high
            );
        }
        return row;
    }

    private HBox checkRow(String label, CheckBox checkBox) {
        checkBox.setStyle(
            "-fx-text-fill: " + TEXT_MID + "; " +
            "-fx-font-family: 'Courier New'; -fx-font-size: 13;"
        );
        HBox row = baseRow(label);

        // Match the structure of a percent sliderRow exactly:
        //   [checkbox] [grow spacer] [RIGHT_W spacer]
        // The grow spacer fills the space the slider would occupy, keeping the
        // checkbox left-edge flush with the slider track start in percent rows.
        // The RIGHT_W spacer mirrors the value-label column so row widths match.
        Region leftInset = fixedSpacer(SLIDER_EDGE_INSET);
        Region growSpacer  = new Region();
        HBox.setHgrow(growSpacer, Priority.ALWAYS);

        row.getChildren().addAll(leftInset, checkBox, growSpacer, fixedSpacer(RIGHT_W));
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
        field.setPrefWidth(280);
        field.setMinWidth(200);
        field.setMaxWidth(320);
        HBox.setHgrow(field, Priority.NEVER);

        Region tail = new Region();
        HBox.setHgrow(tail, Priority.ALWAYS);
        row.getChildren().addAll(field, tail);
        return row;
    }

    private HBox fullWidthButton(Button button) {
        HBox row = new HBox(button);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(button, Priority.ALWAYS);
        button.setMaxWidth(Double.MAX_VALUE);
        return row;
    }

    private HBox baseRow(String label) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        Label labelNode = new Label(label);
        labelNode.setFont(new Font("Courier New", 13));
        labelNode.setTextFill(Color.web(TEXT_MID));
        labelNode.setPrefWidth(210);
        labelNode.setMinWidth(210);
        row.getChildren().add(labelNode);
        return row;
    }

    private Label valueLabel(String value) {
        Label val = new Label(value);
        val.setFont(new Font("Courier New", 12));
        val.setTextFill(Color.web(TEXT_DIM));
        return val;
    }

    private Button smallActionButton(String text) {
        Button button = new Button(text);
        button.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; " +
            "-fx-text-fill: #D7EEFF; -fx-background-color: transparent; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1; -fx-padding: 10 14 10 14;"
        );
        return button;
    }

    private Button dangerButton(String text) {
        Button button = new Button(text);
        String base =
            "-fx-background-color: transparent; -fx-text-fill: " + RED + "; " +
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; " +
            "-fx-border-color: rgba(255,45,85,0.4); -fx-border-width: 1; " +
            "-fx-background-radius: 0; -fx-padding: 10 14 10 14; -fx-cursor: hand;";
        String hover =
            "-fx-background-color: rgba(255,45,85,0.1); -fx-text-fill: " + RED + "; " +
            "-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-font-weight: bold; " +
            "-fx-border-color: " + RED + "; -fx-border-width: 1; " +
            "-fx-background-radius: 0; -fx-padding: 10 14 10 14; -fx-cursor: hand;";
        button.setStyle(base);
        button.setOnMouseEntered(e -> button.setStyle(hover));
        button.setOnMouseExited(e -> button.setStyle(base));
        return button;
    }

    private TextField keybindField(String value) {
        TextField field = new TextField(value);
        field.setPrefWidth(46);
        field.setMaxWidth(46);
        field.setAlignment(Pos.CENTER);
        applyTextFieldStyle(field);
        return field;
    }

    private void applyCheckBoxStyle(CheckBox checkBox) {
        checkBox.setStyle(
            "-fx-text-fill: " + TEXT_MID + "; " +
            "-fx-font-family: 'Courier New'; -fx-font-size: 13;"
        );
    }

    private void applySliderStyle(Slider slider) {
        // Track/thumb colours are controlled by THEME_CSS.
        // Only set properties that don't conflict with sub-structure selectors.
        slider.setStyle("-fx-font-family: 'Courier New';");

        // JavaFX default track clicks change by block increment and can feel offset.
        // This maps track clicks directly to slider value at the exact X position.
        slider.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (!(event.getTarget() instanceof Node target)
                || !target.getStyleClass().contains("track")) {
                return;
            }

            double width = slider.getWidth();
            if (width <= 0) {
                return;
            }

            double fraction = event.getX() / width;
            if (fraction < 0) {
                fraction = 0;
            } else if (fraction > 1) {
                fraction = 1;
            }

            double value = slider.getMin() + fraction * (slider.getMax() - slider.getMin());
            slider.setValue(value);
            event.consume();
        });
    }

    private void applyComboBoxStyle(ComboBox<String> comboBox) {
        comboBox.setStyle(
            "-fx-font-family: 'Courier New'; " +
            "-fx-font-size: 13; " +
            "-fx-text-fill: " + CYAN + "; " +
            "-fx-background-color: #1A2F2A; " +
            "-fx-border-color: " + BORDER + "; " +
            "-fx-border-width: 1; " +
            "-fx-padding: 8 10 8 10; " +
            "-fx-control-inner-background: #1A2F2A;"
        );
        comboBox.setButtonCell(new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-text-fill: " + TEXT_DIM + "; -fx-background-color: transparent;");
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: " + CYAN + "; -fx-background-color: transparent; -fx-font-family: 'Courier New'; -fx-font-size: 13;");
                }
            }
        });
    }

    /**
     * Applies the themed text field style.
     * The "themed-field" CSS class is picked up by THEME_CSS injected into the Scene,
     * which sets the dark background, cyan text, caret colour, and selection colour.
     */
    private void applyTextFieldStyle(TextField field) {
        field.getStyleClass().add("themed-field");
        field.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 13; " +
            "-fx-control-inner-background: #0A1F1C; " +
            "-fx-background-color: #0A1F1C; " +
            "-fx-text-fill: " + CYAN + "; " +
            "-fx-highlight-fill: rgba(0,255,209,0.20); " +
            "-fx-highlight-text-fill: " + CYAN + "; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );
    }

    /**
     * Builds the bottom action row.
     */
    private HBox buildBottomBar() {
        HBox bar = new HBox(10);
        bar.setStyle(
            "-fx-background-color: " + PANEL + "; -fx-border-color: " + BORDER + "; -fx-border-width: 1 0 0 0; " +
            "-fx-padding: 10 24 10 24;"
        );
        bar.setPrefHeight(62);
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

    // ── Public accessors for controller ────────────────────────────────────────

    /** Gets the save button for action binding. */
    public Button getSaveButton() { return saveButton; }

    /** Gets the back home button for action binding. */
    public Button getBackHomeButton() { return backHomeButton; }

    /** Gets the username text field. */
    public TextField getUsernameField() { return usernameField; }

    /** Gets the volume slider. */
    public Slider getVolumeSlider() { return volumeSlider; }

    /** Gets the background music checkbox. */
    public CheckBox getBackgroundMusicCheckBox() { return backgroundMusicCheckBox; }

    /** Gets the mute all checkbox. */
    public CheckBox getMuteAllCheckBox() { return muteAllCheckBox; }

    /** Gets the mode combo box. */
    public ComboBox<String> getModeComboBox() { return modeComboBox; }

    /** Gets the language combo box. */
    public ComboBox<String> getLanguageComboBox() { return languageComboBox; }

    /** Gets the account-tab logout button for action binding. */
    public Button getLogoutButton() { return logoutButton; }

    /** Gets the cancel button for action binding. */
    public Button getCancelButton() { return cancelButton; }

    /** Gets the punctuation checkbox. */
    public CheckBox getPunctuationCheckBox() { return punctuationCheckBox; }

    /** Gets the numbers checkbox. */
    public CheckBox getNumbersCheckBox() { return numbersCheckBox; }

    /** Shows an info dialog with the given message. */
    public void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Settings");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.setResizable(true);
        alert.getDialogPane().setPrefWidth(480);
        alert.showAndWait();
    }

    /** Shows a notice dialog (e.g. feature not available). */
    public void showNotice(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.setResizable(true);
        alert.getDialogPane().setPrefWidth(460);
        alert.showAndWait();
    }

    /**
     * Confirmation dialog with custom confirm label; runs {@code onConfirm} if the user accepts.
     */
    public void showConfirm(String title, String message, String confirmButtonText, Runnable onConfirm) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.setResizable(true);
        alert.getDialogPane().setPrefWidth(480);
        ButtonType confirmButtonType = new ButtonType(confirmButtonText, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(confirmButtonType, cancelButtonType);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == confirmButtonType && onConfirm != null) {
            onConfirm.run();
        }
    }

    /**
     * Resets gameplay, display, audio, parent/teacher, and typing controls to defaults.
     * The username field is set to {@code usernameForField} (typically the logged-in id).
     */
    public void resetControlsToDefaults(String usernameForField) {
        usernameField.setText(usernameForField != null && !usernameForField.isBlank() ? usernameForField : "");

        difficultyComboBox.getSelectionModel().select("Normal");
        startingLivesSlider.setValue(3);
        wordSpeedSlider.setValue(5.5);
        powerUpsEnabledCheckBox.setSelected(true);
        showAttackProgressCheckBox.setSelected(false);
        tutorialModeCheckBox.setSelected(false);

        screenModeComboBox.getSelectionModel().selectFirst();
        resolutionComboBox.getSelectionModel().selectFirst();
        colorThemeComboBox.getSelectionModel().selectFirst();
        showFpsCheckBox.setSelected(false);
        screenShakeEffectsCheckBox.setSelected(true);

        volumeSlider.setValue(100);
        musicVolumeSlider.setValue(100);
        sfxVolumeSlider.setValue(100);
        muteAllCheckBox.setSelected(false);
        backgroundMusicCheckBox.setSelected(true);

        modeComboBox.getSelectionModel().selectFirst();
        languageComboBox.getSelectionModel().selectFirst();
        punctuationCheckBox.setSelected(false);
        numbersCheckBox.setSelected(false);

        sessionTimeLimitComboBox.getSelectionModel().selectFirst();
        restrictDifficultyCheckBox.setSelected(false);
        requireBreaksCheckBox.setSelected(false);
        progressReportsCheckBox.setSelected(true);

        usePowerUp1Field.setText("F1");
        usePowerUp2Field.setText("F2");
        usePowerUp3Field.setText("F3");
        soundOnKeypressCheckBox.setSelected(true);
    }

    public Button getResetDefaultsButton() {
        return resetDefaultsButton;
    }

    public Button getChangeUsernameButton() {
        return changeUsernameButton;
    }

    public Button getChangePinButton() {
        return changePinButton;
    }

    public Button getViewActivityLogButton() {
        return viewActivityLogButton;
    }

    public ComboBox<String> getScreenModeComboBox() {
        return screenModeComboBox;
    }

    public ComboBox<String> getResolutionComboBox() {
        return resolutionComboBox;
    }

    public Slider getMusicVolumeSlider() {
        return musicVolumeSlider;
    }

    public Slider getSfxVolumeSlider() {
        return sfxVolumeSlider;
    }

    public ComboBox<String> getDifficultyComboBox() {
        return difficultyComboBox;
    }

    public Slider getWordSpeedSlider() {
        return wordSpeedSlider;
    }

    public CheckBox getPowerUpsEnabledCheckBox() {
        return powerUpsEnabledCheckBox;
    }

    public CheckBox getShowAttackProgressCheckBox() {
        return showAttackProgressCheckBox;
    }

    public ComboBox<String> getSessionTimeLimitComboBox() {
        return sessionTimeLimitComboBox;
    }

    public CheckBox getRequireBreaksCheckBox() {
        return requireBreaksCheckBox;
    }

    public CheckBox getProgressReportsCheckBox() {
        return progressReportsCheckBox;
    }

    public CheckBox getSoundOnKeypressCheckBox() {
        return soundOnKeypressCheckBox;
    }

    public TextField getUsePowerUp1Field() {
        return usePowerUp1Field;
    }

    public TextField getUsePowerUp2Field() {
        return usePowerUp2Field;
    }

    public TextField getUsePowerUp3Field() {
        return usePowerUp3Field;
    }

    public Button getResetAccountButton() {
        return resetAccountButton;
    }
}
