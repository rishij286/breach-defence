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
}
