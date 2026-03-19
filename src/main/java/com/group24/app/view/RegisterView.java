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
 * The Registration view for the Breach Defense application.
 * <p>
 * Provides a cyberpunk-styled registration interface with animated background effects and input fields
 * for username, email, password, and password confirmation. Includes status display and action buttons.
 * </p>
 * @version 1.0
 */
public class RegisterView extends StackPane {

    /** Background color for the view. */
    private static final String BG       = "#050A0F";
    /** Panel/card background color. */
    private static final String PANEL    = "#0A1220";
    /** Accent color (cyan). */
    private static final String CYAN     = "#00FFD1";
    /** Error/highlight color (red). */
    private static final String RED      = "#FF2D55";
    /** Dimmed text color. */
    private static final String TEXT_DIM = "#4A7A8A";
    /** Mid-tone text color. */
    private static final String TEXT_MID = "#8AB8C8";

    /** Username input field. */
    private final TextField     usernameField;
    /** Email input field. */
    private final TextField     emailField;
    /** Password input field. */
    private final PasswordField passwordField;
    /** Password confirmation input field. */
    private final PasswordField confirmPasswordField;
    /** Status/error message label. */
    private final Label         statusLabel;
    /** Register action button. */
    private final Button        registerButton;
    /** Button to navigate back to login. */
    private final Button        backToLoginButton;

    /**
     * Creates a new RegisterView with cyberpunk-styled layout and animated effects.
     */
    public RegisterView() {
        // ── Root ───────────────────────────────────────────────────────────────
        setStyle("-fx-background-color: " + BG + ";");
        setAlignment(Pos.CENTER);

        // ── Background layers ──────────────────────────────────────────────────
        Canvas scanCanvas = new Canvas(900, 700);
        startScanlines(scanCanvas);
        getChildren().add(scanCanvas);
        getChildren().add(buildHexGrid(900, 700));
        getChildren().add(buildCorners(900, 700));

        // ── Card ───────────────────────────────────────────────────────────────
        VBox card = new VBox(0);
        card.setAlignment(Pos.TOP_CENTER);
        card.setMaxWidth(420);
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
        statusLabel.setMaxWidth(364);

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

        VBox btnArea = new VBox(10);
        btnArea.setPadding(new Insets(16, 28, 12, 28));
        btnArea.getChildren().addAll(registerButton, backToLoginButton);
        card.getChildren().add(btnArea);

        card.getChildren().add(buildFooter());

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
        getChildren().add(card);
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

    // ── Private builders ───────────────────────────────────────────────────────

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

    /** Builds the title block with shield icon and branding. */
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

    /** Builds the footer with version and branding text. */
    private HBox buildFooter() {
        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(8, 16, 8, 16));
        footer.setStyle(
            "-fx-background-color: rgba(0,255,209,0.03);" +
            "-fx-border-color: " + CYAN + " transparent transparent transparent;" +
            "-fx-border-width: 1 0 0 0;"
        );
        Label lbl = new Label("BREACH DEFENSE™  v4.2.1  |  CLASSIFIED — AUTHORIZED ACCESS ONLY");
        lbl.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 8px; -fx-text-fill: " + TEXT_DIM + ";");
        footer.getChildren().add(lbl);
        return footer;
    }

    /** Builds the shield icon graphic. */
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

    private VBox fieldGroup(String labelText, javafx.scene.control.Control field) {
        Label lbl = new Label("▸ " + labelText);
        lbl.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9.5px;" +
            "-fx-text-fill: " + CYAN + "; -fx-letter-spacing: 2;"
        );
        return new VBox(5, lbl, field);
    }

    /** Creates a styled text field with the given prompt. */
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

    /** Applies cyberpunk styling to a control, including focus effects. */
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

    /** Creates a small colored dot label. */
    private Label dot(String color) {
        Label d = new Label("●");
        d.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 10px;");
        return d;
    }

    // ── Hex-grid background ────────────────────────────────────────────────────

    /** Builds the hex grid overlay for the background. */
    private Pane buildHexGrid(double w, double h) {
        Pane pane = new Pane();
        pane.setMouseTransparent(true);
        pane.setPrefSize(w, h);
        double size = 28, hexW = size * 2, hexH = Math.sqrt(3) * size;
        java.util.Random rng = new java.util.Random(42);
        for (double x = -hexW; x < w + hexW; x += hexW * 0.75) {
            int col = (int) Math.round(x / (hexW * 0.75));
            for (double y = -hexH; y < h + hexH; y += hexH) {
                double oy = col % 2 == 0 ? 0 : hexH / 2;
                double alpha = rng.nextDouble() * 0.07 + 0.02;
                Polygon hex = hexagon(x + hexW / 2, y + oy + hexH / 2, size);
                hex.setFill(Color.TRANSPARENT);
                hex.setStroke(Color.web(CYAN, alpha));
                hex.setStrokeWidth(0.8);
                pane.getChildren().add(hex);
            }
        }
        return pane;
    }

    private Polygon hexagon(double cx, double cy, double r) {
        double[] pts = new double[12];
        for (int i = 0; i < 6; i++) {
            double a = Math.PI / 180 * (60 * i - 30);
            pts[i * 2]     = cx + r * Math.cos(a);
            pts[i * 2 + 1] = cy + r * Math.sin(a);
        }
        return new Polygon(pts);
    }

    // ── Corner brackets ────────────────────────────────────────────────────────

    /** Builds corner bracket decorations for the view. */
    private Pane buildCorners(double w, double h) {
        Pane pane = new Pane();
        pane.setMouseTransparent(true);
        pane.setPrefSize(w, h);
        Color c = Color.web(CYAN, 0.45);
        addCorner(pane, 18, 18, 30, 1.5, c, 0);
        addCorner(pane, w - 18, 18, 30, 1.5, c, 90);
        addCorner(pane, w - 18, h - 18, 30, 1.5, c, 180);
        addCorner(pane, 18, h - 18, 30, 1.5, c, 270);
        return pane;
    }

    /** Adds a corner bracket at the given position with rotation. */
    private void addCorner(Pane p, double x, double y, double len, double sw, Color c, double rot) {
        Line h = new Line(0, 0, len, 0); h.setStroke(c); h.setStrokeWidth(sw);
        Line v = new Line(0, 0, 0, len); v.setStroke(c); v.setStrokeWidth(sw);
        Pane g = new Pane(h, v);
        g.setLayoutX(x); g.setLayoutY(y);
        g.setRotate(rot);
        p.getChildren().add(g);
    }

    // ── Scanline animation ─────────────────────────────────────────────────────

    /** Starts the animated scanline effect on the given canvas. */
    private void startScanlines(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double w = canvas.getWidth(), h = canvas.getHeight();
        double[] offset = {0};
        new AnimationTimer() {
            @Override public void handle(long now) {
                gc.clearRect(0, 0, w, h);
                gc.setStroke(Color.web(CYAN, 0.022));
                gc.setLineWidth(1);
                for (double y = 0; y < h; y += 3) gc.strokeLine(0, y, w, y);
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