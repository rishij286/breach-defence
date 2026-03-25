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
 * The Login view for the Breach Defense application.
 * <p>
 * Provides a cyberpunk-styled login interface with animated background effects (scanlines, hex grid, corner brackets).
 * Includes input fields for username/email and password, status display, and action buttons.
 * </p>
 * @version 1.0
 */
public class LoginView extends StackPane {

    // ── Colours ────────────────────────────────────────────────────────────────
    private static final String BG          = "#050A0F";
    private static final String PANEL       = "#0A1220";
    private static final String CYAN        = "#00FFD1";
    private static final String RED         = "#FF2D55";
    private static final String TEXT_DIM    = "#4A7A8A";
    private static final String TEXT_MID    = "#8AB8C8";

    // ── Instance variables ─────────────────────────────────────────────────
    private final TextField      usernameOrEmailField;
    private final PasswordField  passwordField;
    private final Label          statusLabel;
    private final Button         loginButton;
    private final Button         createAccountButton;

    public LoginView() {
        // ── Root background ────────────────────────────────────────────────────
        setStyle("-fx-background-color: " + BG + ";");
        setAlignment(Pos.CENTER);
        setPadding(new Insets(4, 8, 4, 8));

        // ── Animated scanline canvas ───────────────────────────────────────────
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

        // ── Login card (nearly full viewport height so bottom gap stays minimal) ─
        VBox card = new VBox(0);
        card.setAlignment(Pos.TOP_CENTER);
        card.setFillWidth(true);
        card.setMaxWidth(1200);
        card.prefWidthProperty().bind(Bindings.createDoubleBinding(
            () -> Math.min(Math.max(getWidth() * 0.78, 520), 1200),
            widthProperty()));
        card.setStyle(
            "-fx-background-color: " + PANEL + ";" +
            "-fx-border-color: " + CYAN + ";" +
            "-fx-border-width: 2;"
        );
        DropShadow cardGlow = new DropShadow(36, Color.web(CYAN, 0.6));
        cardGlow.setSpread(0.04);
        card.setEffect(cardGlow);

        // Header bar ────────────────────────────────────────────────────────────
        card.getChildren().add(buildHeaderBar());

        // Title block ───────────────────────────────────────────────────────────
        card.getChildren().add(buildTitleBlock());

        // Divider ───────────────────────────────────────────────────────────────
        card.getChildren().add(buildDivider());

        // Form ──────────────────────────────────────────────────────────────────
        usernameOrEmailField = styledTextField("Enter your call-sign...");
        passwordField        = styledPasswordField("Enter your encryption key...");
        statusLabel          = new Label();
        statusLabel.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13px;");
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(Double.MAX_VALUE);

        VBox form = new VBox(22);
        form.setPadding(new Insets(26, 40, 10, 40));
        form.getChildren().addAll(
            fieldGroup("OPERATOR ID",     usernameOrEmailField),
            fieldGroup("ENCRYPTION KEY",  passwordField),
            statusLabel
        );
        card.getChildren().add(form);

        // Button area ───────────────────────────────────────────────────────────
        loginButton         = cyberButton("▶  INITIATE BREACH DEFENSE", true);
        createAccountButton = cyberButton("NEW OPERATIVE?  REQUEST CLEARANCE →", false);

        VBox btnArea = new VBox(14);
        btnArea.setPadding(new Insets(20, 40, 14, 40));
        btnArea.getChildren().addAll(loginButton, createAccountButton);
        card.getChildren().add(btnArea);

        Region loginCardFill = new Region();
        VBox.setVgrow(loginCardFill, Priority.ALWAYS);
        loginCardFill.setStyle("-fx-background-color: rgba(0,255,209,0.04);");

        card.getChildren().add(loginCardFill);

        // Footer ────────────────────────────────────────────────────────────────
        card.getChildren().add(buildFooter());

        var cardHeight = Bindings.createDoubleBinding(
            () -> Math.max(520, getHeight() - 16),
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
        ParallelTransition pt = new ParallelTransition(fade, slide);
        pt.setDelay(Duration.millis(150));
        pt.play();

        StackPane.setAlignment(card, Pos.TOP_CENTER);
        getChildren().add(card);
    }

    // ── Public API ─────────────────────────────────────────────────────────────

    /**
     * Gets the username or email input field.
     *
     * @return the text from the username/email field
     */
    public String getUsernameOrEmail() { return usernameOrEmailField.getText(); }
    /**
     * Gets the password input field.
     *
     * @return the text from the password field
     */
    public String getPassword()        { return passwordField.getText(); }
    /**
     * Gets the login button.
     *
     * @return the login button
     */
    public Button getLoginButton()     { return loginButton; }
    /**
     * Gets the create account button.
     *
     * @return the button for navigating to registration
     */
    public Button getCreateAccountButton() { return createAccountButton; }

    /**
     * Displays an error message in the status label.
     *
     * @param message the error message to display
     */
    public void showError(String message) {
        statusLabel.setText("⚠  " + message);
        statusLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 13px;" +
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
            "-fx-font-family: 'Courier New'; -fx-font-size: 13px;" +
            "-fx-text-fill: " + CYAN + ";"
        );
    }

    /**
     * Clears the status label.
     */
    public void clearStatus() {
        statusLabel.setText("");
    }

    // ── Private builders ───────────────────────────────────────────────────────

    private HBox buildHeaderBar() {
        HBox bar = new HBox(8);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setMinHeight(48);
        bar.setPadding(new Insets(12, 22, 12, 22));
        bar.setStyle(
            "-fx-background-color: rgba(0,255,209,0.04);" +
            "-fx-border-color: transparent transparent " + CYAN + " transparent;" +
            "-fx-border-width: 0 0 1 0;"
        );

        bar.getChildren().addAll(dot(RED), dot("#FFD500"), dot(CYAN));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label status = new Label("● SECURE CHANNEL ACTIVE");
        status.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px;" +
            "-fx-text-fill: " + CYAN + "; -fx-letter-spacing: 1.5;"
        );
        Timeline blink = new Timeline(
            new KeyFrame(Duration.ZERO,        new KeyValue(status.opacityProperty(), 1)),
            new KeyFrame(Duration.millis(800),  new KeyValue(status.opacityProperty(), 0.2)),
            new KeyFrame(Duration.millis(1600), new KeyValue(status.opacityProperty(), 1))
        );
        blink.setCycleCount(Animation.INDEFINITE);
        blink.play();

        bar.getChildren().addAll(spacer, status);
        return bar;
    }

    private VBox buildTitleBlock() {
        VBox block = new VBox(14);
        block.setAlignment(Pos.CENTER);
        block.setPadding(new Insets(36, 32, 24, 32));

        block.getChildren().add(buildShield());

        Label title = new Label("BREACH DEFENSE");
        title.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 34px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + CYAN + "; -fx-letter-spacing: 6;"
        );
        DropShadow glow = new DropShadow(18, Color.web(CYAN, 0.9));
        title.setEffect(glow);

        Label sub = new Label("[ OPERATOR AUTHENTICATION REQUIRED ]");
        sub.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px;" +
            "-fx-text-fill: " + TEXT_DIM + "; -fx-letter-spacing: 2;"
        );
        block.getChildren().addAll(title, sub);
        return block;
    }

    private HBox buildDivider() {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER);
        row.setPadding(new Insets(4, 40, 4, 40));

        Line l1 = new Line(0, 0, 200, 0);
        l1.setStroke(Color.web(CYAN, 0.25));
        Label hex = new Label("⬡");
        hex.setStyle("-fx-text-fill: " + CYAN + "; -fx-font-size: 16px;");
        Line l2 = new Line(0, 0, 200, 0);
        l2.setStroke(Color.web(CYAN, 0.25));

        row.getChildren().addAll(l1, hex, l2);
        return row;
    }

    private HBox buildFooter() {
        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(18, 28, 28, 28));
        footer.setMinHeight(64);
        footer.setStyle(
            "-fx-background-color: rgba(0,255,209,0.06);" +
            "-fx-border-color: " + CYAN + " transparent transparent transparent;" +
            "-fx-border-width: 1 0 0 0;"
        );
        Label lbl = new Label("BREACH DEFENSE™  v4.2.1  |  CLASSIFIED — AUTHORIZED ACCESS ONLY");
        lbl.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 10px; -fx-text-fill: " + TEXT_DIM + ";");
        footer.getChildren().add(lbl);
        return footer;
    }

    private Pane buildShield() {
        Pane pane = new Pane();
        pane.setPrefSize(68, 76);

        Polygon outer = new Polygon(34.0,0.0, 68.0,16.0, 68.0,43.0, 34.0,76.0, 0.0,43.0, 0.0,16.0);
        outer.setFill(Color.TRANSPARENT);
        outer.setStroke(Color.web(CYAN));
        outer.setStrokeWidth(1.5);
        outer.setEffect(new DropShadow(10, Color.web(CYAN, 0.8)));

        Polygon inner = new Polygon(34.0,12.0, 56.0,23.0, 56.0,42.0, 34.0,66.0, 12.0,42.0, 12.0,23.0);
        inner.setFill(Color.web(CYAN, 0.06));
        inner.setStroke(Color.web(CYAN, 0.35));
        inner.setStrokeWidth(1);

        Line v = new Line(34, 17, 34, 56); v.setStroke(Color.web(CYAN, 0.45));
        Line h = new Line(17, 37, 51, 37); h.setStroke(Color.web(CYAN, 0.45));
        Circle c = new Circle(34, 37, 5);  c.setFill(Color.TRANSPARENT); c.setStroke(Color.web(CYAN, 0.5));

        pane.getChildren().addAll(inner, outer, v, h, c);
        pane.setMaxSize(68, 76);
        return pane;
    }

    private VBox fieldGroup(String labelText, javafx.scene.control.Control field) {
        Label lbl = new Label("▸ " + labelText);
        lbl.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px;" +
            "-fx-text-fill: " + CYAN + "; -fx-letter-spacing: 2;"
        );
        VBox group = new VBox(8, lbl, field);
        return group;
    }

    private TextField styledTextField(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setMaxWidth(Double.MAX_VALUE);
        applyFieldStyle(f);
        return f;
    }

    private PasswordField styledPasswordField(String prompt) {
        PasswordField f = new PasswordField();
        f.setPromptText(prompt);
        f.setMaxWidth(Double.MAX_VALUE);
        applyFieldStyle(f);
        return f;
    }

    private void applyFieldStyle(javafx.scene.control.Control f) {
        String base =
            "-fx-background-color: " + BG + ";" +
            "-fx-border-color: rgba(0,255,209,0.3);" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 0; -fx-background-radius: 0;" +
            "-fx-text-fill: " + CYAN + ";" +
            "-fx-font-family: 'Courier New'; -fx-font-size: 15px;" +
            "-fx-padding: 14 16;";
        String focused =
            "-fx-background-color: " + BG + ";" +
            "-fx-border-color: " + CYAN + ";" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 0; -fx-background-radius: 0;" +
            "-fx-text-fill: " + CYAN + ";" +
            "-fx-font-family: 'Courier New'; -fx-font-size: 15px;" +
            "-fx-padding: 14 16;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,255,209,0.35), 12, 0.1, 0, 0);";

        f.setStyle(base);
        f.focusedProperty().addListener((obs, wasF, isF) -> f.setStyle(isF ? focused : base));
    }

    private Button cyberButton(String text, boolean primary) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);

        if (primary) {
            String base =
                "-fx-background-color: " + CYAN + ";" +
                "-fx-text-fill: " + BG + ";" +
                "-fx-font-family: 'Courier New'; -fx-font-size: 15px; -fx-font-weight: bold;" +
                "-fx-background-radius: 0; -fx-padding: 18 0; -fx-cursor: hand;";
            String hover =
                "-fx-background-color: rgba(0,255,209,0.82);" +
                "-fx-text-fill: " + BG + ";" +
                "-fx-font-family: 'Courier New'; -fx-font-size: 15px; -fx-font-weight: bold;" +
                "-fx-background-radius: 0; -fx-padding: 18 0; -fx-cursor: hand;";
            btn.setStyle(base);
            DropShadow g = new DropShadow(20, Color.web(CYAN, 0.65));
            btn.setEffect(g);
            btn.setOnMouseEntered(e -> btn.setStyle(hover));
            btn.setOnMouseExited(e  -> btn.setStyle(base));
        } else {
            String base =
                "-fx-background-color: transparent;" +
                "-fx-text-fill: " + TEXT_MID + ";" +
                "-fx-font-family: 'Courier New'; -fx-font-size: 11px;" +
                "-fx-background-radius: 0; -fx-border-width: 0;" +
                "-fx-padding: 8 0; -fx-cursor: hand;";
            String hover =
                "-fx-background-color: transparent;" +
                "-fx-text-fill: " + CYAN + ";" +
                "-fx-font-family: 'Courier New'; -fx-font-size: 11px;" +
                "-fx-background-radius: 0; -fx-border-width: 0;" +
                "-fx-padding: 8 0; -fx-cursor: hand;";
            btn.setStyle(base);
            btn.setOnMouseEntered(e -> btn.setStyle(hover));
            btn.setOnMouseExited(e  -> btn.setStyle(base));
        }
        return btn;
    }

    private Label dot(String color) {
        Label d = new Label("●");
        d.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 10px;");
        return d;
    }

    // ── Scanline animation ─────────────────────────────────────────────────────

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