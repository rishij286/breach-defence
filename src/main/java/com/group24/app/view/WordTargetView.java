/**
 * Word target chip used in gameplay and tutorial lanes.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Rishi Jogia
 */
package com.group24.app.view;

import com.group24.app.model.GameplayState;
import com.group24.app.model.PowerUpType;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

public class WordTargetView extends StackPane {

    private static final int ENDLESS_FONT_SIZE = 15;

    private final TextFlow simpleFlow;
    private final Text matched;
    private final Text wrong;
    private final Text rest;
    private final TextFlow letterFlow;

    /**
     * Creates a word chip for the supplied lane state.
     *
     * @param state the word target state to render
     */
    public WordTargetView(GameplayState.WordTargetState state) {
        setAlignment(Pos.CENTER_LEFT);
        setMaxHeight(USE_PREF_SIZE);
        // Ensure the chip can compute its preferred size from its TextFlow content.
        setPrefWidth(Region.USE_COMPUTED_SIZE);
        setPrefHeight(Region.USE_COMPUTED_SIZE);

        matched = new Text();
        wrong = new Text();
        rest = new Text();
        String fontCss = "-fx-font-family: 'Courier New'; -fx-font-size: 12px; -fx-font-weight: bold;";
        matched.setStyle(fontCss + "-fx-fill: " + CyberTheme.CYAN + ";");
        wrong.setStyle(fontCss + "-fx-fill: " + CyberTheme.RED + ";");
        rest.setStyle(fontCss + "-fx-fill: " + CyberTheme.TEXT + ";");
        simpleFlow = new TextFlow(matched, wrong, rest);
        simpleFlow.setTextAlignment(javafx.scene.text.TextAlignment.LEFT);

        letterFlow = new TextFlow();
        letterFlow.setLineSpacing(2);

        getChildren().addAll(simpleFlow, letterFlow);
        // TextFlow is a StackPane child; without explicit alignment constraints,
        // it can be centered within the capsule bounds even when the capsule moves.
        StackPane.setAlignment(simpleFlow, Pos.CENTER_LEFT);
        StackPane.setAlignment(letterFlow, Pos.CENTER_LEFT);
        applyState(state);
    }

    /**
     * Updates strict typing visuals without recreating the node (tutorial / endless lanes).
     */
    /**
     * Refreshes the chip for endless mode without recreating the node.
     *
     * @param word the word to render
     * @param typedPrefixLength the number of correctly typed characters
     * @param wrongKeyFlash whether the chip should show the error flash state
     */
    public void updateEndlessVisual(String word, int typedPrefixLength, boolean wrongKeyFlash) {
        applyState(new GameplayState.WordTargetState(word, 0, typedPrefixLength, wrongKeyFlash, true, ""));
    }

    /**
     * Applies a new lane state to the chip.
     *
     * @param state the word target state to display
     */
    public void applyState(GameplayState.WordTargetState state) {
        boolean strict = state.strictPerLetterHighlight();
        simpleFlow.setVisible(!strict);
        simpleFlow.setManaged(!strict);
        letterFlow.setVisible(strict);
        letterFlow.setManaged(strict);

        applyChipStyle(state.wrongKeyFlash(), strict, state.powerUpType());

        if (strict) {
            setPadding(new Insets(9, 18, 9, 18));
            buildLetterFlow(state.text(), state.highlightPrefixLength(), state.incorrectLettersChain());
        } else {
            setPadding(new Insets(7, 14, 7, 14));
            String word = state.text();
            int typedCorrect = Math.min(state.highlightPrefixLength(), word.length());
            String incorrectChain = state.incorrectLettersChain();
            int replaced = Math.min(incorrectChain.length(), Math.max(0, word.length() - typedCorrect));

            matched.setText(word.substring(0, typedCorrect));
            wrong.setText(incorrectChain);
            rest.setText(word.substring(Math.min(word.length(), typedCorrect + replaced)));
        }
    }
    /**
     * Lays out the text flows within the chip bounds.
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    @Override
    protected void layoutChildren() {
        double w = getWidth();
        double h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        // Respect the chip padding so the text starts where the capsule expects it.
        // Previously we laid children at (0,0,w,h), which ignored padding and shifted alignment.
        Insets pad = getInsets();
        double x = pad.getLeft();
        double y = pad.getTop();
        double cw = Math.max(0, w - pad.getLeft() - pad.getRight());
        double ch = Math.max(0, h - pad.getTop() - pad.getBottom());

        // Ensure TextFlow gets sufficient width so it won't wrap into a vertical stack.
        simpleFlow.resizeRelocate(x, y, cw, ch);
        letterFlow.resizeRelocate(x, y, cw, ch);
        simpleFlow.setPrefWidth(cw);
        letterFlow.setPrefWidth(cw);
    }

    /**
     * Applies the visual style for the current chip state.
     *
     * @param wrongKeyFlash whether the chip is flashing for an error
     * @param endlessVivid whether the chip is in the vivid endless style
     * @param powerUpType the active power-up type, or {@code null}
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    private void applyChipStyle(boolean wrongKeyFlash, boolean endlessVivid, PowerUpType powerUpType) {
        if (wrongKeyFlash) {
            setStyle("-fx-background-color: rgba(255,77,109,0.22);"
                + "-fx-border-color: " + CyberTheme.RED + ";"
                + "-fx-border-radius: 18;"
                + "-fx-background-radius: 18;"
                + "-fx-border-width: 2.5;");
            setEffect(CyberTheme.strongGlow());
        } else if (powerUpType != null) {
            String border = powerUpType.colorHex();
            String background = switch (powerUpType) {
                case FREEZE -> "rgba(42, 0, 250, 0.24)";
                case FIREWALL_BURST -> "rgba(255, 115, 0, 0.24)";
                case INTEGRITY_PATCH -> "rgba(2, 84, 26, 0.88)";
            };
            setStyle("-fx-background-color: linear-gradient(to bottom, " + background + ", rgba(8,16,24,0.58));"
                + "-fx-border-color: " + border + ";"
                + "-fx-border-radius: 18;"
                + "-fx-background-radius: 18;"
                + "-fx-border-width: 2.5;");
            setEffect(CyberTheme.strongGlow());
        } else if (endlessVivid) {
            // Same border width as wrongKeyFlash so inner TextFlow width does not shrink on error.
            setStyle("-fx-background-color: linear-gradient(to bottom, rgba(0,255,209,0.26), rgba(10,40,48,0.55));"
                + "-fx-border-color: " + CyberTheme.CYAN_SOFT + ";"
                + "-fx-border-radius: 18;"
                + "-fx-background-radius: 18;"
                + "-fx-border-width: 2.5;");
            setEffect(CyberTheme.strongGlow());
        } else {
            setStyle("-fx-background-color: rgba(0,255,209,0.08);"
                + "-fx-border-color: rgba(0,255,209,0.45);"
                + "-fx-border-radius: 18;"
                + "-fx-background-radius: 18;"
                + "-fx-border-width: 1;");
            setEffect(CyberTheme.softGlow());
        }
    }

    /**
     * Builds the per-letter endless mode text flow.
     *
     * @param word the word to render
     * @param typedPrefixLength the number of correctly typed characters
     * @param incorrectLettersChain the incorrect letters currently shown
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    private void buildLetterFlow(String word, int typedPrefixLength, String incorrectLettersChain) {
        letterFlow.getChildren().clear();
        int n = word.length();
        int correctPrefix = Math.min(typedPrefixLength, n);
        String wrongChain = incorrectLettersChain == null ? "" : incorrectLettersChain;
        int replacedCount = Math.min(wrongChain.length(), Math.max(0, n - correctPrefix));

        DropShadow nextGlow = new DropShadow(10, Color.web(CyberTheme.AMBER, 0.85));
        nextGlow.setSpread(0.2);

        for (int i = 0; i < correctPrefix; i++) {
            char ch = word.charAt(i);
            Text t = new Text(String.valueOf(ch));
            t.setFont(Font.font("Courier New", FontWeight.BOLD, ENDLESS_FONT_SIZE));
            t.setFill(Color.web(CyberTheme.CYAN_SOFT));
            letterFlow.getChildren().add(t);
        }

        if (wrongChain.isEmpty() && correctPrefix < n) {
            Text next = new Text(String.valueOf(word.charAt(correctPrefix)));
            next.setFont(Font.font("Courier New", FontWeight.BOLD, ENDLESS_FONT_SIZE));
            next.setFill(Color.web("#FFF4CC"));
            next.setUnderline(true);
            next.setEffect(nextGlow);
            letterFlow.getChildren().add(next);

            for (int i = correctPrefix + 1; i < n; i++) {
                Text future = new Text(String.valueOf(word.charAt(i)));
                future.setFont(Font.font("Courier New", FontWeight.BOLD, ENDLESS_FONT_SIZE));
                future.setFill(Color.web(CyberTheme.TEXT));
                letterFlow.getChildren().add(future);
            }
            return;
        }

        for (int i = 0; i < wrongChain.length(); i++) {
            Text wrongLetter = new Text(String.valueOf(wrongChain.charAt(i)));
            wrongLetter.setFont(Font.font("Courier New", FontWeight.BOLD, ENDLESS_FONT_SIZE));
            wrongLetter.setFill(Color.web(CyberTheme.RED));
            letterFlow.getChildren().add(wrongLetter);
        }

        for (int i = correctPrefix + replacedCount; i < n; i++) {
            Text future = new Text(String.valueOf(word.charAt(i)));
            future.setFont(Font.font("Courier New", FontWeight.BOLD, ENDLESS_FONT_SIZE));
            future.setFill(Color.web(CyberTheme.TEXT));
            letterFlow.getChildren().add(future);
        }
    }
}
