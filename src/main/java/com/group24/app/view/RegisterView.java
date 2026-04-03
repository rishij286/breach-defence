/**
 * Registration view for the Breach Defense application.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.view;

import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.util.Duration;

/**
 * The Registration view for the Breach Defense application.
 * <p>
 * Provides a cyberpunk-styled registration interface with animated background effects and input fields
 * for username, email, password, and password confirmation. Includes status display and action buttons.
 * </p>
 * @version 1.0
 */
public class RegisterView extends StackPane {

    // ── Colours ────────────────────────────────────────────────────────────────
    private static final String BG       = "#050A0F";
    private static final String PANEL    = "#0A1220";
    private static final String CYAN     = "#00FFD1";
    private static final String RED      = "#FF2D55";
    private static final String TEXT_DIM = "#4A7A8A";
    private static final String TEXT_MID = "#8AB8C8";

    // ── Public API (unchanged) ─────────────────────────────────────────────────
    private final TextField     usernameField;
    private final TextField     emailField;
    private final PasswordField passwordField;
    private final PasswordField confirmPasswordField;
    private final Label         statusLabel;
    private final Button        registerButton;
    private final Button        backToLoginButton;
    private final Button        muteMenuMusicButton;

    // This method was implemented with assistance from Claude Haiku 4.5
    public RegisterView() {
        // ── Root ───────────────────────────────────────────────────────────────
        setStyle("-fx-background-color: " + BG + ";");
        setAlignment(Pos.CENTER);



        // ── Background layers ──────────────────────────────────────────────────
        Canvas scanCanvas = new Canvas();
        scanCanvas.widthProperty().bind(widthProperty());
        scanCanvas.heightProperty().bind(heightProperty());
        StackPane.setAlignment(scanCanvas, Pos.TOP_LEFT);
        startScanlines(scanCanvas);
        getChildren().add(scanCanvas);

        Pane hexPane = new Pane();
        CyberDecor.bindHexBackdrop(this, hexPane, CYAN);
        getChildren().add(hexPane);

        Pane corners = CyberDecor.buildResizableFrameCorners();
        StackPane.setAlignment(corners, Pos.TOP_LEFT);
        corners.prefWidthProperty().bind(widthProperty());
        corners.prefHeightProperty().bind(heightProperty());
        corners.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        getChildren().add(corners);

        // ── Card ───────────────────────────────────────────────────────────────
        VBox card = new VBox(0);
        card.setAlignment(Pos.TOP_CENTER);
        card.setFillWidth(true);
        card.setMaxWidth(460);
        card.prefWidthProperty().bind(Bindings.createDoubleBinding(
            () -> Math.min(Math.max(getWidth() * 0.5, 360), 760),
            widthProperty()));
        card.setStyle(
            "-fx-background-color: " + PANEL + ";" +
            "-fx-border-color: " + CYAN + ";" +
            "-fx-border-width: 1;"
        );
        DropShadow cardGlow = new DropShadow(28, Color.web(CYAN, 0.55));
        cardGlow.setSpread(0.04);
        card.setEffect(cardGlow);

        card.getChildren().add(buildHeaderBar());
        card.getChildren().add(buildTitleBlock());
        card.getChildren().add(buildDivider());

        // ── Form fields ────────────────────────────────────────────────────────
        usernameField        = styledTextField("Enter your call-sign...");
        emailField           = styledTextField("operative@sector7.net");
        passwordField        = styledPasswordField("••••••••••••••");
        confirmPasswordField = styledPasswordField("••••••••••••••");
        statusLabel          = new Label();
        statusLabel.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 11px;");
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(Double.MAX_VALUE);

        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 28, 6, 28));
        form.getChildren().addAll(
            fieldGroup("OPERATIVE HANDLE",  usernameField),
            fieldGroup("SECURE COMM LINK",  emailField),
            fieldGroup("ENCRYPTION KEY",    passwordField),
            fieldGroup("CONFIRM KEY",        confirmPasswordField),
            statusLabel
        );
        card.getChildren().add(form);

        // ── Buttons ────────────────────────────────────────────────────────────
        registerButton    = cyberButton("▶  REGISTER OPERATIVE", true);
        backToLoginButton = cyberButton("← BACK TO LOGIN", false);
        registerButton.setDefaultButton(true);

        VBox btnArea = new VBox(10);
        btnArea.setPadding(new Insets(16, 28, 12, 28));
        btnArea.getChildren().addAll(registerButton, backToLoginButton);
        card.getChildren().add(btnArea);

        Region registerCardFill = new Region();
        VBox.setVgrow(registerCardFill, Priority.ALWAYS);
        registerCardFill.setStyle("-fx-background-color: " + PANEL + ";");
        card.getChildren().add(registerCardFill);

        card.getChildren().add(buildFooter());

        var cardHeight = Bindings.createDoubleBinding(
            () -> Math.max(520, getHeight() - 96),
            heightProperty());
        card.minHeightProperty().bind(cardHeight);
        card.prefHeightProperty().bind(cardHeight);
        card.setMaxHeight(Double.MAX_VALUE);

        // ── Entry animation ────────────────────────────────────────────────────
        card.setOpacity(0);
        card.setTranslateY(18);
        FadeTransition fade = new FadeTransition(Duration.millis(650), card);
        fade.setFromValue(0); fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(650), card);
        slide.setFromY(18); slide.setToY(0);
        slide.setInterpolator(Interpolator.EASE_OUT);
        ParallelTransition transition = new ParallelTransition(fade, slide);
        transition.setDelay(Duration.millis(150));
        transition.play();

        StackPane.setAlignment(card, Pos.CENTER);
        StackPane.setMargin(card, new Insets(46));
        getChildren().add(card);

        muteMenuMusicButton = new Button("MUTE");
        muteMenuMusicButton.setFocusTraversable(false);
        muteMenuMusicButton.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        muteMenuMusicButton.setCursor(Cursor.HAND);
        CyberTheme.applyMenuMusicMuteButtonStyle(muteMenuMusicButton);
        StackPane muteLayer = new StackPane();
        muteLayer.setPickOnBounds(false);
        muteLayer.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        muteLayer.getChildren().add(muteMenuMusicButton);
        StackPane.setAlignment(muteMenuMusicButton, Pos.TOP_RIGHT);
        StackPane.setMargin(muteMenuMusicButton, new Insets(32, 44, 0, 0));
        getChildren().add(muteLayer);
    }

    // ── Public API ─────────────────────────────────────────────────────────────

    /**
     * Gets the username input field.
     *
     * @return the text from the username field
     */
    public String getUsername()        { return usernameField.getText(); }
    /**
     * Gets the email input field.
     *
     * @return the text from the email field
     */
    public String getEmail()           { return emailField.getText(); }
    /**
     * Gets the password input field.
     *
     * @return the text from the password field
     */
    public String getPassword()        { return passwordField.getText(); }
    /**
     * Gets the confirm password input field.
     *
     * @return the text from the confirm password field
     */
    public String getConfirmPassword() { return confirmPasswordField.getText(); }
    /**
     * Gets the register button.
     *
     * @return the register button
     */
    public Button getRegisterButton()  { return registerButton; }
    /**
     * Gets the back to login button.
     *
     * @return the button for navigating back to login
     */
    public Button getBackToLoginButton() { return backToLoginButton; }

    /**
     * Returns the menu-music mute button.
     *
     * @return the mute button
     */
    public Button getMuteMenuMusicButton() {
        return muteMenuMusicButton;
    }

    /**
     * Displays an error message in the status label.
     *
     * @param message the error message to display
     */
    public void showError(String message) {
        statusLabel.setText("⚠  " + message);
        statusLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px;" +
            "-fx-text-fill: " + RED + ";"
        );
    }

    /**
     * Displays an informational message in the status label.
     *
     * @param message the information message to display
     */
    public void showInfo(String message) {
        statusLabel.setText("●  " + message);
        statusLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px;" +
            "-fx-text-fill: " + CYAN + ";"
        );
    }

    /**
     * Clears the status label.
     */
    public void clearStatus() { statusLabel.setText(""); }

    /**
     * Clears registration fields and status (e.g. when the register scene is shown).
     */
    public void clearForm() {
        usernameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        clearStatus();
    }

    // ── Private builders ───────────────────────────────────────────────────────

    /**
     * Builds the top status bar for the registration card.
     *
     * @return the header bar
     */
    private HBox buildHeaderBar() {
        HBox bar = new HBox(8);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 16, 10, 16));
        bar.setStyle(
            "-fx-background-color: rgba(0,255,209,0.04);" +
            "-fx-border-color: transparent transparent " + CYAN + " transparent;" +
            "-fx-border-width: 0 0 1 0;"
        );
        bar.getChildren().addAll(dot(RED), dot("#FFD500"), dot(CYAN));
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);

        Label status = new Label("● NEW OPERATIVE ENROLLMENT");
        status.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px;" +
            "-fx-text-fill: " + CYAN + "; -fx-letter-spacing: 1.5;"
        );
        Timeline blink = new Timeline(
            new KeyFrame(Duration.ZERO,        new KeyValue(status.opacityProperty(), 1.0)),
            new KeyFrame(Duration.millis(800),  new KeyValue(status.opacityProperty(), 0.2)),
            new KeyFrame(Duration.millis(1600), new KeyValue(status.opacityProperty(), 1.0))
        );
        blink.setCycleCount(Animation.INDEFINITE);
        blink.play();

        bar.getChildren().addAll(spacer, status);
        return bar;
    }

    /**
     * Builds the title block with the shield and registration heading.
     *
     * @return the title block container
     */
    private VBox buildTitleBlock() {
        VBox block = new VBox(10);
        block.setAlignment(Pos.CENTER);
        block.setPadding(new Insets(24, 24, 16, 24));

        block.getChildren().add(buildShield());

        Label title = new Label("BREACH DEFENSE");
        title.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 25px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + CYAN + "; -fx-letter-spacing: 5;"
        );
        title.setEffect(new DropShadow(14, Color.web(CYAN, 0.9)));

        Label sub = new Label("[ OPERATIVE REGISTRATION — SECTOR CLEARANCE ]");
        sub.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px;" +
            "-fx-text-fill: " + TEXT_DIM + "; -fx-letter-spacing: 1.5;"
        );
        block.getChildren().addAll(title, sub);
        return block;
    }

    /**
     * Builds the decorative divider between the title and form.
     *
     * @return the divider row
     */
    private HBox buildDivider() {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER);
        row.setPadding(new Insets(0, 28, 0, 28));
        Line l1 = new Line(0, 0, 120, 0); l1.setStroke(Color.web(CYAN, 0.25));
        Label hex = new Label("⬡");
        hex.setStyle("-fx-text-fill: " + CYAN + "; -fx-font-size: 13px;");
        Line l2 = new Line(0, 0, 120, 0); l2.setStroke(Color.web(CYAN, 0.25));
        row.getChildren().addAll(l1, hex, l2);
        return row;
    }

    /**
     * Builds the footer line that shows the app version and access warning.
     *
     * @return the footer row
     */
    private HBox buildFooter() {
        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(16, 20, 22, 20));
        footer.setMinHeight(52);
        footer.setStyle(
            "-fx-background-color: rgba(0,255,209,0.05);" +
            "-fx-border-color: " + CYAN + " transparent transparent transparent;" +
            "-fx-border-width: 1 0 0 0;"
        );
        Label lbl = new Label("BREACH DEFENSE™  v4.2.1  |  CLASSIFIED — AUTHORIZED ACCESS ONLY");
        lbl.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 8px; -fx-text-fill: " + TEXT_DIM + ";");
        footer.getChildren().add(lbl);
        return footer;
    }

    /**
     * Builds the shield icon used in the registration header.
     *
     * @return the shield pane
     */
    private Pane buildShield() {
        Pane pane = new Pane();
        pane.setPrefSize(56, 62);
        Polygon outer = new Polygon(28.0,0.0, 56.0,13.0, 56.0,35.0, 28.0,62.0, 0.0,35.0, 0.0,13.0);
        outer.setFill(Color.TRANSPARENT);
        outer.setStroke(Color.web(CYAN));
        outer.setStrokeWidth(1.5);
        outer.setEffect(new DropShadow(10, Color.web(CYAN, 0.8)));
        Polygon inner = new Polygon(28.0,10.0, 46.0,19.0, 46.0,34.0, 28.0,54.0, 10.0,34.0, 10.0,19.0);
        inner.setFill(Color.web(CYAN, 0.06));
        inner.setStroke(Color.web(CYAN, 0.35));
        inner.setStrokeWidth(1);
        Line v = new Line(28, 14, 28, 46); v.setStroke(Color.web(CYAN, 0.45));
        Line h = new Line(14, 30, 42, 30); h.setStroke(Color.web(CYAN, 0.45));
        Circle c = new Circle(28, 30, 4);  c.setFill(Color.TRANSPARENT); c.setStroke(Color.web(CYAN, 0.5));
        pane.getChildren().addAll(inner, outer, v, h, c);
        pane.setMaxSize(56, 62);
        return pane;
    }

    /**
     * Builds a labeled field group for the registration form.
     *
     * @param labelText the field label text
     * @param field the control to place under the label
     * @return the field group container
     */
    private VBox fieldGroup(String labelText, javafx.scene.control.Control field) {
        Label lbl = new Label("▸ " + labelText);
        lbl.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9.5px;" +
            "-fx-text-fill: " + CYAN + "; -fx-letter-spacing: 2;"
        );
        return new VBox(5, lbl, field);
    }

    /**
     * Builds a styled text field with the registration theme.
     *
     * @param prompt the prompt text
     * @return the styled text field
     */
    private TextField styledTextField(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setMaxWidth(Double.MAX_VALUE);
        applyFieldStyle(f);
        return f;
    }

    /**
     * Builds a styled password field with the registration theme.
     *
     * @param prompt the prompt text
     * @return the styled password field
     */
    private PasswordField styledPasswordField(String prompt) {
        PasswordField f = new PasswordField();
        f.setPromptText(prompt);
        f.setMaxWidth(Double.MAX_VALUE);
        applyFieldStyle(f);
        return f;
    }

    /**
     * Applies the shared field style for registration inputs.
     *
     * @param f the control to style
     */
    private void applyFieldStyle(javafx.scene.control.Control f) {
        String base =
            "-fx-background-color: " + BG + ";" +
            "-fx-border-color: rgba(0,255,209,0.3);" +
            "-fx-border-width: 1; -fx-border-radius: 0; -fx-background-radius: 0;" +
            "-fx-text-fill: " + CYAN + ";" +
            "-fx-font-family: 'Courier New'; -fx-font-size: 12.5px;" +
            "-fx-padding: 9 13;";
        String focused =
            "-fx-background-color: " + BG + ";" +
            "-fx-border-color: " + CYAN + ";" +
            "-fx-border-width: 1; -fx-border-radius: 0; -fx-background-radius: 0;" +
            "-fx-text-fill: " + CYAN + ";" +
            "-fx-font-family: 'Courier New'; -fx-font-size: 12.5px;" +
            "-fx-padding: 9 13;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,255,209,0.35), 12, 0.1, 0, 0);";
        f.setStyle(base);
        f.focusedProperty().addListener((obs, wasF, isF) -> f.setStyle(isF ? focused : base));
    }

    /**
     * Builds a registration action button.
     *
     * @param text the button text
     * @param primary {@code true} for the primary call to action
     * @return the styled button
     */
    private Button cyberButton(String text, boolean primary) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        if (primary) {
            String base =
                "-fx-background-color: " + CYAN + "; -fx-text-fill: " + BG + ";" +
                "-fx-font-family: 'Courier New'; -fx-font-size: 12px; -fx-font-weight: bold;" +
                "-fx-background-radius: 0; -fx-padding: 13 0; -fx-cursor: hand;";
            String hover =
                "-fx-background-color: rgba(0,255,209,0.82); -fx-text-fill: " + BG + ";" +
                "-fx-font-family: 'Courier New'; -fx-font-size: 12px; -fx-font-weight: bold;" +
                "-fx-background-radius: 0; -fx-padding: 13 0; -fx-cursor: hand;";
            btn.setStyle(base);
            btn.setEffect(new DropShadow(20, Color.web(CYAN, 0.65)));
            btn.setOnMouseEntered(e -> btn.setStyle(hover));
            btn.setOnMouseExited(e  -> btn.setStyle(base));
        } else {
            String base =
                "-fx-background-color: transparent; -fx-text-fill: " + TEXT_MID + ";" +
                "-fx-font-family: 'Courier New'; -fx-font-size: 9.5px;" +
                "-fx-background-radius: 0; -fx-border-width: 0; -fx-padding: 6 0; -fx-cursor: hand;";
            String hover =
                "-fx-background-color: transparent; -fx-text-fill: " + CYAN + ";" +
                "-fx-font-family: 'Courier New'; -fx-font-size: 9.5px;" +
                "-fx-background-radius: 0; -fx-border-width: 0; -fx-padding: 6 0; -fx-cursor: hand;";
            btn.setStyle(base);
            btn.setOnMouseEntered(e -> btn.setStyle(hover));
            btn.setOnMouseExited(e  -> btn.setStyle(base));
        }
        return btn;
    }

    /**
     * Builds a small status dot label.
     *
     * @param color the dot colour
     * @return the dot label
     */
    private Label dot(String color) {
        Label d = new Label("●");
        d.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 10px;");
        return d;
    }

    // ── Scanline animation ─────────────────────────────────────────────────────

    /**
     * Animates the registration scanline background.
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
                gc.setStroke(Color.web(CYAN, 0.022));
                gc.setLineWidth(1);
                for (double y = 0; y < h; y += 3) {
                    gc.strokeLine(0, y, w, y);
                }
                double by = (offset[0] % (h + 60)) - 30;
                gc.setFill(new LinearGradient(0, by, 0, by + 60, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.TRANSPARENT),
                    new Stop(0.5, Color.web(CYAN, 0.04)),
                    new Stop(1, Color.TRANSPARENT)));
                gc.fillRect(0, by, w, 60);
                offset[0] += 1.2;
            }
        }.start();
    }
}