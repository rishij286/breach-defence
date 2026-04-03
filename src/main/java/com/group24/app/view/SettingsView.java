/**
 * Settings view for the Breach Defense application.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Meet Bramhbatt
 */
package com.group24.app.view;

import java.util.ArrayList;
import java.util.List;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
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

    /**
     * Commit handler for the in-app parent PIN panel. Return {@code null} on success (panel closes).
     */
    @FunctionalInterface
    public interface PinCommitHandler {
        /**
         * @return {@code null} if the PIN was applied; otherwise an error message shown in the panel.
         */
        String validateAndApply(String oldPin, String newPin, String confirmPin);
    }

    /**
     * Single-field PIN check (e.g. authorizing session time limit change).
     */
    @FunctionalInterface
    public interface PinVerifyHandler {
        /**
         * @return {@code null} if the PIN is valid; otherwise an error message.
         */
        String verify(String pinEntered);
    }

    // ── Colours ────────────────────────────────────────────────────────────────
    private static final String BG        = "#050A0F";
    private static final String CYAN      = "#00FFD1";
    private static final String TEXT_DIM  = "#4A7A8A";
    private static final String TEXT_MID  = "#8AB8C8";
    private static final String PANEL     = "#0A1220";
    private static final String RED       = "#FF2D55";
    private static final String BORDER    = "rgba(0,255,209,0.25)";
    private static final String TOP_NAV_BUTTON_STYLE =
        "-fx-background-color: rgba(0,255,209,0.08); " +
        "-fx-border-color: " + BORDER + "; -fx-border-width: 1; " +
        "-fx-text-fill: " + TEXT_MID + "; " +
        "-fx-font-family: 'Courier New'; -fx-font-size: 16; -fx-font-weight: bold; " +
        "-fx-padding: 9 14 9 14;";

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
        "    -fx-pref-width: 23;" +
        "    -fx-pref-height: 23;" +
        "    -fx-effect: dropshadow(gaussian, rgba(0,255,209,0.55), 6, 0.4, 0, 0);" +
        "}" +
        ".slider .thumb:hover {" +
        "    -fx-background-color: #80FFE8;" +
        "}" +
        ".slider .track {" +
        "    -fx-background-color: #0D3530;" +        // dark teal track
        "    -fx-background-insets: 0;" +
        "    -fx-background-radius: 2em;" +
        "    -fx-pref-height: 10;" +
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
        "    -fx-pref-width: 18;" +
        "    -fx-pref-height: 18;" +
        "    -fx-min-width: 18;" +
        "    -fx-min-height: 18;" +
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
        "    -fx-font-size: 14;" +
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
    private final CheckBox       muteAllCheckBox;
    private final Button         saveButton;
    private final Button         backHomeButton;
    private final Button         cancelButton;
    private final Button         resetDefaultsButton;
    private final List<Button>   tabButtons = new ArrayList<>();

    // Wireframe-specific controls
    private final Slider           musicVolumeSlider;
    private final Slider           sfxVolumeSlider;
    private final ComboBox<String> sessionTimeLimitComboBox;
    private final Button           changePinButton;
    private final Button           changeUsernameButton;
    private final Button           logoutButton;
    private final StackPane        noticeOverlay;
    private final Label            noticeTitleLabel;
    private final Label            noticeMessageLabel;
    private final Button           noticePrimaryButton;
    private final Button           noticeSecondaryButton;
    private Runnable               noticePrimaryAction;

    private final StackPane        pinOverlay;
    private final PasswordField    pinOldField;
    private final PasswordField    pinNewField;
    private final PasswordField    pinConfirmField;
    private final Label            pinStatusLabel;
    private final Label            pinHeadline;
    private final VBox             pinOldBlock;
    private PinCommitHandler       pinCommitHandler;

    private final StackPane        pinVerifyOverlay;
    private final PasswordField    pinVerifyField;
    private final Label            pinVerifyStatusLabel;
    private final Label            pinVerifyHeadline;
    private PinVerifyHandler       pinVerifyHandler;
    private Runnable               pinVerifyOnSuccess;
    private Runnable               pinVerifyOnAbort;

    /**
     * Builds the settings shell, tabs, overlays, and form controls.
     */
    public SettingsView() {
        setStyle("-fx-background-color: " + BG + ";");
        setAlignment(Pos.TOP_CENTER);

        // Inject theme CSS once this node has a Scene
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.getStylesheets().remove("data:text/css," + THEME_CSS);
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

        muteAllCheckBox = new CheckBox();
        muteAllCheckBox.setSelected(false);
        applyCheckBoxStyle(muteAllCheckBox);

        saveButton = new Button("SAVE SETTINGS");
        saveButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 18; -fx-font-weight: bold; " +
            "-fx-text-fill: #00FFD1; -fx-background-color: #14243A; -fx-padding: 12 26 12 26; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );

        backHomeButton = new Button("BACK TO MENU");
        backHomeButton.setStyle(TOP_NAV_BUTTON_STYLE);
        backHomeButton.setPrefWidth(168);

        cancelButton = new Button("CANCEL");
        cancelButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 18; -fx-font-weight: bold; " +
            "-fx-text-fill: " + TEXT_MID + "; -fx-background-color: transparent; -fx-padding: 12 20 12 20; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );

        resetDefaultsButton = new Button("RESET TO DEFAULTS");
        resetDefaultsButton.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 18; -fx-font-weight: bold; " +
            "-fx-text-fill: " + TEXT_MID + "; -fx-background-color: transparent; -fx-padding: 12 20 12 20; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );

        musicVolumeSlider = new Slider(0, 100, 100);
        applySliderStyle(musicVolumeSlider);
        sfxVolumeSlider = new Slider(0, 100, 100);
        applySliderStyle(sfxVolumeSlider);

        sessionTimeLimitComboBox = new ComboBox<>();
        sessionTimeLimitComboBox.getItems().addAll("30 minutes", "60 minutes", "90 minutes");
        sessionTimeLimitComboBox.getSelectionModel().selectFirst();
        applyComboBoxStyle(sessionTimeLimitComboBox);

        changePinButton = smallActionButton("CHANGE PIN");

        changeUsernameButton = smallActionButton("CHANGE USERNAME");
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

        noticeTitleLabel = new Label();
        noticeMessageLabel = new Label();
        noticePrimaryButton = new Button();
        noticeSecondaryButton = new Button();
        noticeOverlay = buildNoticeOverlay(
            noticeTitleLabel,
            noticeMessageLabel,
            noticePrimaryButton,
            noticeSecondaryButton
        );
        noticeOverlay.setVisible(false);
        noticeOverlay.setManaged(false);
        getChildren().add(noticeOverlay);

        pinOldField = new PasswordField();
        pinNewField = new PasswordField();
        pinConfirmField = new PasswordField();
        pinHeadline = new Label();
        pinStatusLabel = new Label();
        pinOldBlock = new VBox(6);
        pinOverlay = buildPinOverlay();
        pinOverlay.setVisible(false);
        pinOverlay.setManaged(false);
        getChildren().add(pinOverlay);

        pinVerifyField = new PasswordField();
        pinVerifyStatusLabel = new Label();
        pinVerifyHeadline = new Label();
        pinVerifyOverlay = buildPinVerifyOverlay();
        pinVerifyOverlay.setVisible(false);
        pinVerifyOverlay.setManaged(false);
        getChildren().add(pinVerifyOverlay);
    }

    /**
     * Builds the top navigation bar with title and action buttons.
     */
    /**
     * Builds the top navigation bar with title and action buttons.
     *
     * @return the top navigation bar
     */
    private HBox buildTopNav() {
        HBox navBar = new HBox();
        navBar.setStyle("-fx-background-color: " + PANEL + ";");
        navBar.setPrefHeight(56);
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setPadding(new Insets(8, 8, 12, 8));
        navBar.setSpacing(12);

        StackPane logo = new StackPane();
        logo.setPrefSize(40, 34);
        logo.setStyle(
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-width: 1;" +
            "-fx-background-color: rgba(0,255,209,0.05);"
        );
        logo.getChildren().add(buildShieldMini());

        Label title = new Label("SETTINGS");
        title.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + CYAN + ";"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        navBar.getChildren().addAll(logo, title, spacer, backHomeButton);
        return navBar;
    }

    /**
     * Builds the main content area with settings cards.
     */
    /**
     * Builds the main content area with settings cards.
     *
     * @return the main content container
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

        addTab(tabBar, tabContent, "AUDIO", buildAudioCard());
        addTab(tabBar, tabContent, "PARENT/TEACHER", buildParentTeacherCard());
        addTab(tabBar, tabContent, "ACCOUNT", buildAccountCard());

        if (!tabButtons.isEmpty() && !tabContent.getChildren().isEmpty()) {
            selectTab(tabButtons.get(0), tabContent.getChildren().get(0), tabContent);
        }

        contentArea.getChildren().addAll(tabBar, tabContent);
        return contentArea;
    }

    /**
     * Adds a settings tab and its panel to the tab strip.
     *
     * @param tabBar the tab bar container
     * @param tabContent the tab content stack
     * @param title the tab title
     * @param panel the content panel for the tab
     */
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
     * Selects the visible tab panel and updates the tab styles.
     *
     * @param selectedTab the active tab button
     * @param selectedPanel the panel to show
     * @param tabContent the tab content stack
     */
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

    /**
     * Returns the style string for a settings tab.
     *
     * @param active {@code true} when the tab is selected
     * @return the CSS style string
     */
    private String tabStyle(boolean active) {
        if (active) {
            return "-fx-font-family: 'Courier New'; -fx-font-size: 17; -fx-font-weight: bold; " +
                "-fx-text-fill: #031519; -fx-background-color: " + CYAN + "; " +
                "-fx-border-color: " + BORDER + "; -fx-border-width: 1; -fx-padding: 14 20 14 20;";
        }
        return "-fx-font-family: 'Courier New'; -fx-font-size: 17; -fx-font-weight: bold; " +
            "-fx-text-fill: " + TEXT_MID + "; -fx-background-color: transparent; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1; -fx-padding: 14 20 14 20;";
    }

    /**
     * Builds the audio settings card.
     *
     * @return the audio card container
     */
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

    /**
     * Builds the parent and teacher controls card.
     *
     * @return the parent-teacher card container
     */
    private VBox buildParentTeacherCard() {
        VBox card = buildCard("PARENT/TEACHER CONTROLS");
        card.setSpacing(12);
        card.setMaxWidth(Double.MAX_VALUE);
        card.getChildren().addAll(
            comboRow("Session Time Limit", sessionTimeLimitComboBox),
            fullWidthButton(changePinButton)
        );
        return card;
    }

    /**
     * Builds the account settings card.
     *
     * @return the account card container
     */
    private VBox buildAccountCard() {
        VBox card = buildCard("ACCOUNT");
        card.setSpacing(12);
        card.setMaxWidth(Double.MAX_VALUE);

        usernameField.setAlignment(Pos.CENTER);
        usernameField.setPrefWidth(380);
        usernameField.setMinWidth(300);
        usernameField.setMaxWidth(420);
        usernameField.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 19; " +
            "-fx-control-inner-background: #0A1F1C; " +
            "-fx-background-color: #0A1F1C; " +
            "-fx-text-fill: " + CYAN + "; " +
            "-fx-highlight-fill: rgba(0,255,209,0.20); " +
            "-fx-highlight-text-fill: " + CYAN + "; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;" +
            "-fx-alignment: center;"
        );

        VBox form = new VBox(10);
        form.setAlignment(Pos.TOP_CENTER);
        form.setMaxWidth(Double.MAX_VALUE);
        form.setFillWidth(true);
        form.getChildren().addAll(
            textRow("Username", usernameField),
            fullWidthButton(changeUsernameButton),
            fullWidthButton(logoutButton)
        );

        card.getChildren().add(form);
        return card;
    }

    /**
     * Builds a reusable settings card shell.
     *
     * @param title the card title
     * @return the card container
     */
    private VBox buildCard(String title) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(10, 10, 10, 10));
        card.setStyle("-fx-background-color: transparent;");
        card.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(card, Priority.ALWAYS);

        Label cardTitle = new Label(title);
        cardTitle.setFont(new Font("Courier New", 17));
        cardTitle.setTextFill(Color.web(TEXT_MID));

        Region line = new Region();
        line.setPrefHeight(1);
        line.setStyle("-fx-background-color: " + BORDER + ";");

        card.getChildren().addAll(cardTitle, line);
        return card;
    }

    /**
     * Builds a row containing a label and combo box.
     *
     * @param label the row label
     * @param comboBox the combo box control
     * @return the row container
     */
    private HBox comboRow(String label, ComboBox<String> comboBox) {
        HBox row = baseRow(label);
        HBox.setHgrow(comboBox, Priority.ALWAYS);
        row.getChildren().add(comboBox);
        return row;
    }

    // ── Layout constants shared across sliderRow and checkRow ─────────────────
    //
    // RIGHT_W = width of the right value column ("75%", ...).
    //           All rows reserve this same width so controls end at the same X.
    // SLIDER_EDGE_INSET reserves horizontal space for the slider thumb/glow so
    // the thumb at 0/100% does not visually collide with adjacent labels.
    private static final double RIGHT_W = 52;   // value/spacer column width
    private static final double SLIDER_EDGE_INSET = 8;

    /** Returns a fixed-size transparent spacer region. */
    /**
     * Returns a fixed-size transparent spacer.
     *
     * @param width the spacer width
     * @return the spacer region
     */
    private Region fixedSpacer(double width) {
        Region r = new Region();
        r.setPrefWidth(width);
        r.setMinWidth(width);
        r.setMaxWidth(width);
        return r;
    }

    /**
     * Builds a row containing a label and slider.
     *
     * @param label the row label
     * @param slider the slider control
     * @param percentLabel unused layout hint kept for call-site compatibility
     * @return the row container
     */
    private HBox sliderRow(String label, Slider slider, boolean percentLabel) {
        HBox row = baseRow(label);
        slider.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(slider, Priority.ALWAYS);

        // Structure: [slider GROWS] [RIGHT_W label]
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
        return row;
    }

    /**
     * Builds a row containing a label and checkbox.
     *
     * @param label the row label
     * @param checkBox the checkbox control
     * @return the row container
     */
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

    /**
     * Builds a row containing a label and text field.
     *
     * @param label the row label
     * @param field the text field control
     * @return the row container
     */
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

    /**
     * Wraps a button so it can stretch to the available width.
     *
     * @param button the button to wrap
     * @return the button row container
     */
    private HBox fullWidthButton(Button button) {
        HBox row = new HBox(button);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(button, Priority.ALWAYS);
        button.setMaxWidth(Double.MAX_VALUE);
        return row;
    }

    /**
     * Builds the shared row shell used by settings form rows.
     *
     * @param label the row label
     * @return the base row container
     */
    private HBox baseRow(String label) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        Label labelNode = new Label(label);
        labelNode.setFont(new Font("Courier New", 17));
        labelNode.setTextFill(Color.web(TEXT_MID));
        labelNode.setPrefWidth(210);
        labelNode.setMinWidth(210);
        row.getChildren().add(labelNode);
        return row;
    }

    /**
     * Creates a value label for the settings form.
     *
     * @param value the label text
     * @return the styled value label
     */
    private Label valueLabel(String value) {
        Label val = new Label(value);
        val.setFont(new Font("Courier New", 17));
        val.setTextFill(Color.web(TEXT_DIM));
        return val;
    }

    /**
     * Creates a small action button for the parent-teacher section.
     *
     * @param text the button text
     * @return the styled button
     */
    private Button smallActionButton(String text) {
        Button button = new Button(text);
        button.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 17; -fx-font-weight: bold; " +
            "-fx-text-fill: #D7EEFF; -fx-background-color: transparent; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1; -fx-padding: 14 18 14 18;"
        );
        return button;
    }

    /**
     * Creates a danger-styled button for destructive actions.
     *
     * @param text the button text
     * @return the styled button
     */
    private Button dangerButton(String text) {
        Button button = new Button(text);
        String base =
            "-fx-background-color: transparent; -fx-text-fill: " + RED + "; " +
            "-fx-font-family: 'Courier New'; -fx-font-size: 17; -fx-font-weight: bold; " +
            "-fx-border-color: rgba(255,45,85,0.4); -fx-border-width: 1; " +
            "-fx-background-radius: 0; -fx-padding: 14 18 14 18; -fx-cursor: hand;";
        String hover =
            "-fx-background-color: rgba(255,45,85,0.1); -fx-text-fill: " + RED + "; " +
            "-fx-font-family: 'Courier New'; -fx-font-size: 17; -fx-font-weight: bold; " +
            "-fx-border-color: " + RED + "; -fx-border-width: 1; " +
            "-fx-background-radius: 0; -fx-padding: 14 18 14 18; -fx-cursor: hand;";
        button.setStyle(base);
        button.setOnMouseEntered(e -> button.setStyle(hover));
        button.setOnMouseExited(e -> button.setStyle(base));
        return button;
    }

    /**
     * Applies the themed checkbox style.
     *
     * @param checkBox the checkbox to style
     */
    private void applyCheckBoxStyle(CheckBox checkBox) {
        checkBox.setStyle(
            "-fx-text-fill: " + TEXT_MID + "; " +
            "-fx-font-family: 'Courier New'; -fx-font-size: 18;"
        );
    }

    /**
     * Applies the themed slider style and direct track-click handling.
     *
     * @param slider the slider to style
     */
    private void applySliderStyle(Slider slider) {
        // Track/thumb colours are controlled by THEME_CSS.
        // Only set properties that don't conflict with sub-structure selectors.
        slider.setStyle("-fx-font-family: 'Courier New';");
        slider.setPrefHeight(32);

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

    /**
     * Applies the themed combo box style.
     *
     * @param comboBox the combo box to style
     */
    private void applyComboBoxStyle(ComboBox<String> comboBox) {
        comboBox.setStyle(
            "-fx-font-family: 'Courier New'; " +
            "-fx-font-size: 19; " +
            "-fx-text-fill: " + CYAN + "; " +
            "-fx-background-color: #1A2F2A; " +
            "-fx-border-color: " + BORDER + "; " +
            "-fx-border-width: 1; " +
            "-fx-padding: 12 14 12 14; " +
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
                    setStyle("-fx-text-fill: " + CYAN + "; -fx-background-color: transparent; -fx-font-family: 'Courier New'; -fx-font-size: 19;");
                }
            }
        });
    }

    /**
     * Applies the themed text field style.
     * The "themed-field" CSS class is picked up by THEME_CSS injected into the Scene,
     * which sets the dark background, cyan text, caret colour, and selection colour.
     */
    /**
     * Applies the themed text field style.
     *
     * @param field the field to style
     */
    private void applyTextFieldStyle(TextField field) {
        field.getStyleClass().add("themed-field");
        field.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 19; " +
            "-fx-control-inner-background: #0A1F1C; " +
            "-fx-background-color: #0A1F1C; " +
            "-fx-text-fill: " + CYAN + "; " +
            "-fx-highlight-fill: rgba(0,255,209,0.20); " +
            "-fx-highlight-text-fill: " + CYAN + "; " +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;"
        );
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

    /**
     * Builds the bottom action row.
     */
    /**
     * Builds the bottom action bar.
     *
     * @return the bottom bar container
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
     * Builds the reusable notice overlay.
     *
     * @param titleLabel the overlay title label
     * @param messageLabel the overlay message label
     * @param primaryButton the primary action button
     * @param secondaryButton the secondary action button
     * @return the notice overlay
     */
    private StackPane buildNoticeOverlay(
        Label titleLabel,
        Label messageLabel,
        Button primaryButton,
        Button secondaryButton
    ) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(5,10,15,0.78);");
        overlay.setPickOnBounds(true);

        VBox modal = new VBox(12);
        modal.setAlignment(Pos.CENTER);
        modal.setPrefWidth(560);
        modal.setMaxWidth(560);
        modal.setMinHeight(Region.USE_PREF_SIZE);
        modal.setPrefHeight(Region.USE_COMPUTED_SIZE);
        modal.setMaxHeight(Region.USE_PREF_SIZE);
        modal.setPadding(new Insets(18, 20, 18, 20));
        modal.setStyle(
            "-fx-background-color: " + PANEL + ";" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-width: 1;"
        );

        titleLabel.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 22;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + CYAN + ";"
        );

        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(Double.MAX_VALUE);
        messageLabel.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 16;" +
            "-fx-text-fill: " + TEXT_MID + ";"
        );

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER);

        secondaryButton.setStyle(TOP_NAV_BUTTON_STYLE);
        secondaryButton.setPrefWidth(180);
        secondaryButton.setMinWidth(180);
        secondaryButton.setOnAction(event -> hideNoticeOverlay());
        secondaryButton.setVisible(false);
        secondaryButton.setManaged(false);

        primaryButton.setStyle(TOP_NAV_BUTTON_STYLE);
        primaryButton.setPrefWidth(180);
        primaryButton.setMinWidth(180);
        primaryButton.setDefaultButton(true);
        primaryButton.setOnAction(event -> {
            Runnable action = noticePrimaryAction;
            hideNoticeOverlay();
            if (action != null) {
                action.run();
            }
        });

        actions.getChildren().addAll(secondaryButton, primaryButton);

        modal.getChildren().addAll(titleLabel, messageLabel, actions);
        overlay.getChildren().add(modal);
        StackPane.setAlignment(modal, Pos.CENTER);
        return overlay;
    }

    /**
     * Hides the notice overlay.
     */
    private void hideNoticeOverlay() {
        noticeOverlay.setVisible(false);
        noticeOverlay.setManaged(false);
    }

    /**
     * Shows a simple notice dialog.
     *
     * @param title the dialog title
     * @param message the dialog message
     */
    private void showNoticeOverlay(String title, String message) {
        showModalOverlay(title, message, "OK", null, null);
    }

    /**
     * Shows the modal overlay with optional secondary action text.
     *
     * @param title the dialog title
     * @param message the dialog message
     * @param primaryText the primary button text
     * @param secondaryText the secondary button text, or blank
     * @param onPrimary the primary action to run after confirmation
     */
    private void showModalOverlay(
        String title,
        String message,
        String primaryText,
        String secondaryText,
        Runnable onPrimary
    ) {
        noticeTitleLabel.setText(title != null && !title.isBlank() ? title : "Settings");
        noticeMessageLabel.setText(message != null ? message : "");
        noticePrimaryButton.setText(primaryText != null && !primaryText.isBlank() ? primaryText : "OK");
        noticePrimaryAction = onPrimary;

        if (secondaryText != null && !secondaryText.isBlank()) {
            noticeSecondaryButton.setText(secondaryText);
            noticeSecondaryButton.setManaged(true);
            noticeSecondaryButton.setVisible(true);
        } else {
            noticeSecondaryButton.setManaged(false);
            noticeSecondaryButton.setVisible(false);
        }

        noticeOverlay.setVisible(true);
        noticeOverlay.setManaged(true);
    }

    /**
     * Animates scanlines effect on the canvas.
     */
    /**
     * Animates the settings screen scanline background.
     *
     * @param canvas the canvas to draw on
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
    /**
     * Returns the save button.
     *
     * @return the save button
     */
    public Button getSaveButton() { return saveButton; }

    /** Gets the back home button for action binding. */
    /**
     * Returns the back-home button.
     *
     * @return the back-home button
     */
    public Button getBackHomeButton() { return backHomeButton; }

    /** Gets the username text field. */
    /**
     * Returns the username field.
     *
     * @return the username field
     */
    public TextField getUsernameField() { return usernameField; }

    /** Gets the volume slider. */
    /**
     * Returns the master volume slider.
     *
     * @return the volume slider
     */
    public Slider getVolumeSlider() { return volumeSlider; }

    /** Gets the mute all checkbox. */
    /**
     * Returns the mute-all checkbox.
     *
     * @return the mute-all checkbox
     */
    public CheckBox getMuteAllCheckBox() { return muteAllCheckBox; }

    /** Gets the account-tab logout button for action binding. */
    /**
     * Returns the logout button.
     *
     * @return the logout button
     */
    public Button getLogoutButton() { return logoutButton; }

    /** Gets the cancel button for action binding. */
    /**
     * Returns the cancel button.
     *
     * @return the cancel button
     */
    public Button getCancelButton() { return cancelButton; }


    /** Shows an info dialog with the given message. */
    /**
     * Shows a simple informational notice.
     *
     * @param message the message to show
     */
    public void showInfo(String message) {
        showNoticeOverlay("Settings", message);
    }

    /** Shows a notice dialog (e.g. feature not available). */
    /**
     * Shows a custom notice dialog.
     *
     * @param title the dialog title
     * @param message the dialog message
     */
    public void showNotice(String title, String message) {
        showNoticeOverlay(title, message);
    }

    /**
     * Shows an in-app confirmation modal with two buttons.
     */
    public void showConfirm(String title, String message, String confirmText, Runnable onConfirm) {
        showModalOverlay(title, message, confirmText, "Cancel", onConfirm);
    }

    /**
     * Resets audio and parent/teacher controls to defaults.
     * The username field is set to {@code usernameForField} (typically the logged-in id).
     */
    /**
     * Resets the controls to their default values.
     *
     * @param usernameForField the username to place in the account field
     */
    public void resetControlsToDefaults(String usernameForField) {
        usernameField.setText(usernameForField != null && !usernameForField.isBlank() ? usernameForField : "");

        volumeSlider.setValue(100);
        musicVolumeSlider.setValue(100);
        sfxVolumeSlider.setValue(100);
        muteAllCheckBox.setSelected(false);

        sessionTimeLimitComboBox.getSelectionModel().selectFirst();
    }

    /**
     * Returns the reset-defaults button.
     *
     * @return the reset-defaults button
     */
    public Button getResetDefaultsButton() {
        return resetDefaultsButton;
    }

    /**
     * Returns the change-username button.
     *
     * @return the change-username button
     */
    public Button getChangeUsernameButton() {
        return changeUsernameButton;
    }

    /**
     * Returns the change-pin button.
     *
     * @return the change-pin button
     */
    public Button getChangePinButton() {
        return changePinButton;
    }

    /**
     * Returns the music volume slider.
     *
     * @return the music volume slider
     */
    public Slider getMusicVolumeSlider() {
        return musicVolumeSlider;
    }

    /**
     * Returns the SFX volume slider.
     *
     * @return the SFX volume slider
     */
    public Slider getSfxVolumeSlider() {
        return sfxVolumeSlider;
    }

    /**
     * Returns the session time limit combo box.
     *
     * @return the session time limit combo box
     */
    public ComboBox<String> getSessionTimeLimitComboBox() {
        return sessionTimeLimitComboBox;
    }

    /**
     * In-app PIN prompt matching the Change PIN aesthetic. On success runs {@code onSuccess}; on abort runs
     * {@code onAbort} (e.g. revert UI).
     */
    /**
     * Shows the PIN verification panel.
     *
     * @param headline the panel headline
     * @param verify the verification callback
     * @param onSuccess the success action
     * @param onAbort the abort action
     */
    public void showPinVerifyPanel(String headline, PinVerifyHandler verify, Runnable onSuccess, Runnable onAbort) {
        this.pinVerifyHandler = verify;
        this.pinVerifyOnSuccess = onSuccess;
        this.pinVerifyOnAbort = onAbort;
        pinVerifyHeadline.setText(headline != null && !headline.isBlank() ? headline : "AUTHORIZE");
        pinVerifyField.clear();
        pinVerifyStatusLabel.setText("");
        pinVerifyOverlay.setVisible(true);
        pinVerifyOverlay.setManaged(true);
        Platform.runLater(() -> pinVerifyField.requestFocus());
    }

    /**
     * Hides the PIN verification overlay.
     */
    private void hidePinVerifyOverlay() {
        pinVerifyOverlay.setVisible(false);
        pinVerifyOverlay.setManaged(false);
        pinVerifyHandler = null;
        pinVerifyOnSuccess = null;
        pinVerifyOnAbort = null;
        pinVerifyField.clear();
        pinVerifyStatusLabel.setText("");
    }

    /**
     * Shows the custom parent-PIN panel (set or change). Invokes {@code handler} on commit.
     */
    /**
     * Shows the parent PIN commit panel.
     *
     * @param existingPinSet {@code true} when an existing PIN must be verified first
     * @param handler the commit callback
     */
    public void showPinCommitPanel(boolean existingPinSet, PinCommitHandler handler) {
        this.pinCommitHandler = handler;
        pinHeadline.setText(existingPinSet ? "ROTATE ACCESS KEY" : "INITIALIZE ACCESS KEY");
        pinOldField.clear();
        pinNewField.clear();
        pinConfirmField.clear();
        pinStatusLabel.setText("");
        pinOldBlock.setVisible(existingPinSet);
        pinOldBlock.setManaged(existingPinSet);
        pinOverlay.setVisible(true);
        pinOverlay.setManaged(true);
        Platform.runLater(() -> {
            if (existingPinSet) {
                pinOldField.requestFocus();
            } else {
                pinNewField.requestFocus();
            }
        });
    }

    /**
     * Hides the PIN commit overlay.
     */
    private void hidePinOverlay() {
        pinOverlay.setVisible(false);
        pinOverlay.setManaged(false);
        pinCommitHandler = null;
        pinOldField.clear();
        pinNewField.clear();
        pinConfirmField.clear();
        pinStatusLabel.setText("");
    }

    /**
     * Builds the PIN commit overlay.
     *
     * @return the PIN overlay
     */
    private StackPane buildPinOverlay() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: rgba(2,6,14,0.90);");
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        VBox card = new VBox(14);
        card.setPadding(new Insets(28, 34, 26, 34));
        card.setMaxWidth(440);
        card.setSpacing(12);
        card.setStyle(
            "-fx-background-color: linear-gradient(to bottom, rgba(14,26,44,0.98), rgba(6,12,22,0.99));"
                + "-fx-border-color: " + CYAN + "; -fx-border-width: 2;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,255,209,0.42), 22, 0.22, 0, 0);");

        Label band = new Label("◆  SECURE CHANNEL  //  PARENT LOCK  ◆");
        band.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 10px; -fx-font-weight: bold;"
                + "-fx-text-fill: " + TEXT_DIM + "; -fx-letter-spacing: 0.8;");

        pinHeadline.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 20px; -fx-font-weight: bold;"
                + "-fx-text-fill: " + CYAN + ";");

        pinOldField.getStyleClass().add("themed-field");
        pinOldField.setPromptText("········");
        pinNewField.getStyleClass().add("themed-field");
        pinNewField.setPromptText("········");
        pinConfirmField.getStyleClass().add("themed-field");
        pinConfirmField.setPromptText("········");

        String fieldSizing = "-fx-pref-height: 44; -fx-min-height: 40; -fx-font-size: 16px;";
        pinOldField.setStyle((pinOldField.getStyle() != null ? pinOldField.getStyle() : "") + fieldSizing);
        pinNewField.setStyle((pinNewField.getStyle() != null ? pinNewField.getStyle() : "") + fieldSizing);
        pinConfirmField.setStyle((pinConfirmField.getStyle() != null ? pinConfirmField.getStyle() : "") + fieldSizing);

        Label oldLbl = pinFieldLabel("CURRENT KEY");
        pinOldBlock.getChildren().addAll(oldLbl, pinOldField);
        pinOldBlock.setVisible(false);
        pinOldBlock.setManaged(false);

        VBox newBlock = new VBox(6, pinFieldLabel("NEW KEY"), pinNewField);
        VBox confBlock = new VBox(6, pinFieldLabel("CONFIRM NEW KEY"), pinConfirmField);

        pinStatusLabel.setWrapText(true);
        pinStatusLabel.setMinHeight(36);
        pinStatusLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12px; -fx-text-fill: " + RED + ";");

        Button abort = new Button("ABORT");
        abort.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 15px; -fx-font-weight: bold;"
                + "-fx-text-fill: " + TEXT_MID + "; -fx-background-color: transparent;"
                + "-fx-border-color: " + BORDER + "; -fx-border-width: 1; -fx-padding: 12 22 12 22;");
        abort.setOnAction(e -> hidePinOverlay());

        Button commit = new Button("COMMIT");
        commit.setDefaultButton(true);
        commit.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 15px; -fx-font-weight: bold;"
                + "-fx-text-fill: #031519; -fx-background-color: " + CYAN + ";"
                + "-fx-border-color: " + CYAN + "; -fx-border-width: 1; -fx-padding: 12 28 12 28;");
        commit.setOnAction(e -> {
            if (pinCommitHandler == null) {
                return;
            }
            String msg = pinCommitHandler.validateAndApply(
                pinOldField.getText(), pinNewField.getText(), pinConfirmField.getText());
            if (msg == null) {
                hidePinOverlay();
            } else {
                pinStatusLabel.setText(msg);
            }
        });

        HBox actions = new HBox(14);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setPadding(new Insets(8, 0, 0, 0));
        actions.getChildren().addAll(abort, commit);

        Region rule = new Region();
        rule.setPrefHeight(1);
        rule.setStyle("-fx-background-color: " + BORDER + ";");

        card.getChildren().addAll(
            band,
            pinHeadline,
            rule,
            pinOldBlock,
            newBlock,
            confBlock,
            pinStatusLabel,
            actions);

        root.getChildren().add(card);
        StackPane.setAlignment(card, Pos.CENTER);
        return root;
    }

    /**
     * Creates a label for a PIN field.
     *
     * @param text the label text
     * @return the styled label
     */
    private static Label pinFieldLabel(String text) {
        Label l = new Label(text);
        l.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px; -fx-font-weight: bold;"
                + "-fx-text-fill: " + TEXT_MID + "; -fx-letter-spacing: 1.1;");
        return l;
    }

    /**
     * Builds the PIN verification overlay.
     *
     * @return the PIN verification overlay
     */
    private StackPane buildPinVerifyOverlay() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: rgba(2,6,14,0.90);");
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        VBox card = new VBox(14);
        card.setPadding(new Insets(28, 34, 26, 34));
        card.setMaxWidth(420);
        card.setSpacing(12);
        card.setStyle(
            "-fx-background-color: linear-gradient(to bottom, rgba(14,26,44,0.98), rgba(6,12,22,0.99));"
                + "-fx-border-color: " + CYAN + "; -fx-border-width: 2;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,255,209,0.42), 22, 0.22, 0, 0);");

        Label band = new Label("◆  SECURE CHANNEL  //  VERIFY  ◆");
        band.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 10px; -fx-font-weight: bold;"
                + "-fx-text-fill: " + TEXT_DIM + "; -fx-letter-spacing: 0.8;");

        pinVerifyHeadline.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 18px; -fx-font-weight: bold;"
                + "-fx-text-fill: " + CYAN + ";");

        pinVerifyField.getStyleClass().add("themed-field");
        pinVerifyField.setPromptText("········");
        String fieldSizing = "-fx-pref-height: 44; -fx-min-height: 40; -fx-font-size: 16px;";
        pinVerifyField.setStyle((pinVerifyField.getStyle() != null ? pinVerifyField.getStyle() : "") + fieldSizing);

        VBox fieldBlock = new VBox(6, pinFieldLabel("PARENT PIN"), pinVerifyField);

        pinVerifyStatusLabel.setWrapText(true);
        pinVerifyStatusLabel.setMinHeight(32);
        pinVerifyStatusLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12px; -fx-text-fill: " + RED + ";");

        Button abort = new Button("ABORT");
        abort.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 15px; -fx-font-weight: bold;"
                + "-fx-text-fill: " + TEXT_MID + "; -fx-background-color: transparent;"
                + "-fx-border-color: " + BORDER + "; -fx-border-width: 1; -fx-padding: 12 22 12 22;");
        abort.setOnAction(e -> {
            Runnable a = pinVerifyOnAbort;
            hidePinVerifyOverlay();
            if (a != null) {
                a.run();
            }
        });

        Button commit = new Button("COMMIT");
        commit.setDefaultButton(true);
        commit.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 15px; -fx-font-weight: bold;"
                + "-fx-text-fill: #031519; -fx-background-color: " + CYAN + ";"
                + "-fx-border-color: " + CYAN + "; -fx-border-width: 1; -fx-padding: 12 28 12 28;");
        commit.setOnAction(e -> {
            if (pinVerifyHandler == null) {
                return;
            }
            String msg = pinVerifyHandler.verify(pinVerifyField.getText());
            if (msg != null) {
                pinVerifyStatusLabel.setText(msg);
                return;
            }
            Runnable ok = pinVerifyOnSuccess;
            hidePinVerifyOverlay();
            if (ok != null) {
                ok.run();
            }
        });

        HBox actions = new HBox(14);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setPadding(new Insets(8, 0, 0, 0));
        actions.getChildren().addAll(abort, commit);

        Region rule = new Region();
        rule.setPrefHeight(1);
        rule.setStyle("-fx-background-color: " + BORDER + ";");

        card.getChildren().addAll(band, pinVerifyHeadline, rule, fieldBlock, pinVerifyStatusLabel, actions);
        root.getChildren().add(card);
        StackPane.setAlignment(card, Pos.CENTER);
        return root;
    }
}
