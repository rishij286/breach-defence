package com.group24.app.view;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;

/**
 * Shared styling helpers for Breach Defense's cyber-defense UI.
 */
public final class CyberTheme {
    public static final String BG = "#050A0F";
    public static final String PANEL = "#0A1220";
    public static final String PANEL_ALT = "#0F1A2B";
    public static final String CYAN = "#00FFD1";
    public static final String CYAN_SOFT = "#46E6FF";
    public static final String RED = "#FF4D6D";
    public static final String AMBER = "#FFD166";
    public static final String TEXT = "#D8F9FF";
    public static final String TEXT_MID = "#8AB8C8";
    public static final String TEXT_DIM = "#4A7A8A";
    public static final String BORDER = "rgba(0,255,209,0.28)";
    public static final String BORDER_BRIGHT = "rgba(0,255,209,0.65)";

    private CyberTheme() {
    }

    public static String panelStyle() {
        return "-fx-background-color: linear-gradient(to bottom, rgba(10,18,32,0.95), rgba(5,10,15,0.92));"
            + "-fx-border-color: " + BORDER + ";"
            + "-fx-border-width: 1;"
            + "-fx-background-insets: 0;"
            + "-fx-border-insets: 0;";
    }

    public static String insetPanelStyle() {
        return "-fx-background-color: rgba(6,16,27,0.88);"
            + "-fx-border-color: rgba(0,255,209,0.2);"
            + "-fx-border-width: 1;";
    }

    public static DropShadow softGlow() {
        DropShadow glow = new DropShadow(18, Color.web(CYAN, 0.25));
        glow.setSpread(0.06);
        return glow;
    }

    public static DropShadow strongGlow() {
        DropShadow glow = new DropShadow(24, Color.web(CYAN, 0.55));
        glow.setSpread(0.08);
        return glow;
    }

    public static Label hudLabel(String text, int size, String color) {
        Label label = new Label(text);
        label.setStyle("-fx-font-family: 'Courier New';"
            + "-fx-font-size: " + size + "px;"
            + "-fx-font-weight: bold;"
            + "-fx-text-fill: " + color + ";");
        return label;
    }

    public static Label metaLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-family: 'Courier New';"
            + "-fx-font-size: 9px;"
            + "-fx-text-fill: " + TEXT_DIM + ";"
            + "-fx-letter-spacing: 1.6;");
        return label;
    }

    /** Short HUD ticks — slightly larger than {@link #metaLabel} for status rows. */
    public static Label statTickLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-family: 'Courier New';"
            + "-fx-font-size: 10px;"
            + "-fx-font-weight: bold;"
            + "-fx-text-fill: " + TEXT_MID + ";"
            + "-fx-letter-spacing: 0.9;");
        return label;
    }

    /** Multiline tutorial / onboarding copy (readable, not micro-print). */
    public static Label tutorialBodyLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-font-family: 'Courier New';"
            + "-fx-font-size: 12px;"
            + "-fx-text-fill: " + TEXT + ";"
            + "-fx-line-spacing: 4px;");
        return label;
    }

    /**
     * Primary step text for the hands-on drill — high contrast, scaled for first-time players.
     */
    public static Label tutorialMissionLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-font-family: 'Courier New';"
            + "-fx-font-size: 14px;"
            + "-fx-font-weight: bold;"
            + "-fx-text-fill: " + TEXT + ";"
            + "-fx-line-spacing: 4px;");
        label.setEffect(new DropShadow(10, Color.web(CYAN, 0.22)));
        return label;
    }

    /** One-line helpers under the drill (queue / typing hint). */
    public static Label tutorialHelperLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-font-family: 'Courier New';"
            + "-fx-font-size: 12px;"
            + "-fx-text-fill: " + TEXT_MID + ";"
            + "-fx-line-spacing: 4px;"
            + "-fx-letter-spacing: 0.25;");
        return label;
    }

    /** Amber call-to-action (e.g. press CONTINUE). */
    public static Label tutorialCalloutLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-font-family: 'Courier New';"
            + "-fx-font-size: 11.5px;"
            + "-fx-font-weight: bold;"
            + "-fx-text-fill: " + AMBER + ";"
            + "-fx-line-spacing: 3px;"
            + "-fx-letter-spacing: 0.3;");
        label.setEffect(new DropShadow(8, Color.web(AMBER, 0.28)));
        return label;
    }

    /** Status row inside the drill (integrity / lives) — readable at a glance. */
    public static Label drillStatLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-family: 'Courier New';"
            + "-fx-font-size: 10px;"
            + "-fx-font-weight: bold;"
            + "-fx-text-fill: " + TEXT_MID + ";"
            + "-fx-letter-spacing: 0.55;");
        return label;
    }

    public static Button accentButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: rgba(0,255,209,0.12);"
            + "-fx-border-color: " + BORDER_BRIGHT + ";"
            + "-fx-border-width: 1;"
            + "-fx-text-fill: " + CYAN + ";"
            + "-fx-font-family: 'Courier New';"
            + "-fx-font-weight: bold;"
            + "-fx-font-size: 11px;"
            + "-fx-padding: 8 14 8 14;");
        button.setEffect(softGlow());
        button.setOnMouseEntered(event -> button.setStyle("-fx-background-color: rgba(0,255,209,0.2);"
            + "-fx-border-color: " + CYAN + ";"
            + "-fx-border-width: 1;"
            + "-fx-text-fill: " + CYAN + ";"
            + "-fx-font-family: 'Courier New';"
            + "-fx-font-weight: bold;"
            + "-fx-font-size: 11px;"
            + "-fx-padding: 8 14 8 14;"));
        button.setOnMouseExited(event -> button.setStyle("-fx-background-color: rgba(0,255,209,0.12);"
            + "-fx-border-color: " + BORDER_BRIGHT + ";"
            + "-fx-border-width: 1;"
            + "-fx-text-fill: " + CYAN + ";"
            + "-fx-font-family: 'Courier New';"
            + "-fx-font-weight: bold;"
            + "-fx-font-size: 11px;"
            + "-fx-padding: 8 14 8 14;"));
        return button;
    }

    /**
     * Styles the login/register menu-music toggle: monospace, single cyan border, no emoji (avoids font fallback),
     * and transparent focus rings so Modena does not draw a second “corner” outline.
     */
    public static void applyMenuMusicMuteButtonStyle(Button button) {
        String normal =
            "-fx-background-color: rgba(6,22,32,0.94);"
                + "-fx-border-color: " + BORDER_BRIGHT + ";"
                + "-fx-border-width: 1;"
                + "-fx-background-radius: 0;"
                + "-fx-border-radius: 0;"
                + "-fx-background-insets: 0;"
                + "-fx-border-insets: 0;"
                + "-fx-text-fill: " + CYAN + ";"
                + "-fx-font-family: 'Courier New';"
                + "-fx-font-size: 10px;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 10 20 10 20;"
                + "-fx-letter-spacing: 1.8;"
                + "-fx-focus-color: transparent;"
                + "-fx-faint-focus-color: transparent;";
        String hover =
            "-fx-background-color: rgba(0,255,209,0.14);"
                + "-fx-border-color: " + CYAN + ";"
                + "-fx-border-width: 1;"
                + "-fx-background-radius: 0;"
                + "-fx-border-radius: 0;"
                + "-fx-background-insets: 0;"
                + "-fx-border-insets: 0;"
                + "-fx-text-fill: " + TEXT + ";"
                + "-fx-font-family: 'Courier New';"
                + "-fx-font-size: 10px;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 10 20 10 20;"
                + "-fx-letter-spacing: 1.8;"
                + "-fx-focus-color: transparent;"
                + "-fx-faint-focus-color: transparent;";
        button.setStyle(normal);
        button.setOnMouseEntered(event -> button.setStyle(hover));
        button.setOnMouseExited(event -> button.setStyle(normal));
    }
}
