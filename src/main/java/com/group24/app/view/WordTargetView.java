package com.group24.app.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;
import javafx.animation.ScaleTransition;

/**
 * Styled word chip used inside an attack lane.
 * In Endless mode, {@code typedPrefixLength} shows strict left-to-right progress (next key highlighted).
 */
public class WordTargetView extends StackPane {

    private final Label wordLabel;
    private final TextFlow letterFlow;
    private final int endlessFontSize;
    private final int chipArc;

    public WordTargetView(String word, Integer typedPrefixLength, boolean wrongKeyFlash) {
        this(word, typedPrefixLength, wrongKeyFlash, true, false);
    }

    /**
     * @param hoverScaleEffects when false, disables pointer hover scale (tutorial lane: avoids stray motion while typing).
     * @param tutorialProminent larger type and padding for the hands-on tutorial only
     */
    public WordTargetView(String word, Integer typedPrefixLength, boolean wrongKeyFlash, boolean hoverScaleEffects,
                          boolean tutorialProminent) {
        setAlignment(Pos.CENTER);
        boolean endless = typedPrefixLength != null;
        int ghostLabelPx = tutorialProminent ? 13 : 12;
        endlessFontSize = tutorialProminent ? 16 : 15;
        chipArc = tutorialProminent ? 20 : 18;

        if (endless) {
            setPadding(tutorialProminent ? new Insets(10, 20, 10, 20) : new Insets(9, 18, 9, 18));
        } else {
            setPadding(tutorialProminent ? new Insets(8, 16, 8, 16) : new Insets(7, 14, 7, 14));
        }
        setMaxHeight(USE_PREF_SIZE);
        applyChipStyle(wrongKeyFlash, endless);

        wordLabel = CyberTheme.hudLabel(word, ghostLabelPx, CyberTheme.TEXT);
        wordLabel.setStyle(wordLabel.getStyle() + "-fx-font-weight: normal;");
        wordLabel.setVisible(typedPrefixLength == null);
        wordLabel.setManaged(typedPrefixLength == null);

        letterFlow = new TextFlow();
        letterFlow.setVisible(typedPrefixLength != null);
        letterFlow.setManaged(typedPrefixLength != null);
        if (typedPrefixLength != null) {
            buildLetterFlow(word, typedPrefixLength);
        }

        getChildren().addAll(wordLabel, letterFlow);

        if (hoverScaleEffects) {
            ScaleTransition scaleUp = new ScaleTransition(Duration.millis(140), this);
            scaleUp.setToX(1.04);
            scaleUp.setToY(1.04);

            ScaleTransition scaleDown = new ScaleTransition(Duration.millis(140), this);
            scaleDown.setToX(1.0);
            scaleDown.setToY(1.0);

            setOnMouseEntered(event -> scaleUp.playFromStart());
            setOnMouseExited(event -> scaleDown.playFromStart());
        } else {
            setMouseTransparent(true);
        }
    }

    /**
     * Updates strict typing visuals without recreating the node (avoids lane flicker / layout thrash each keypress).
     */
    public void updateEndlessVisual(String word, int typedPrefixLength, boolean wrongKeyFlash) {
        applyChipStyle(wrongKeyFlash, true);
        wordLabel.setVisible(false);
        wordLabel.setManaged(false);
        letterFlow.setVisible(true);
        letterFlow.setManaged(true);
        buildLetterFlow(word, typedPrefixLength);
    }

    private void applyChipStyle(boolean wrongKeyFlash, boolean endlessVivid) {
        String r = String.valueOf(chipArc);
        if (wrongKeyFlash) {
            setStyle("-fx-background-color: rgba(255,77,109,0.22);"
                + "-fx-border-color: " + CyberTheme.RED + ";"
                + "-fx-border-radius: " + r + ";"
                + "-fx-background-radius: " + r + ";"
                + "-fx-border-width: 2.5;");
            setEffect(CyberTheme.strongGlow());
        } else if (endlessVivid) {
            setStyle("-fx-background-color: linear-gradient(to bottom, rgba(0,255,209,0.32), rgba(10,40,48,0.62));"
                + "-fx-border-color: " + CyberTheme.CYAN_SOFT + ";"
                + "-fx-border-radius: " + r + ";"
                + "-fx-background-radius: " + r + ";"
                + "-fx-border-width: 2.5;");
            setEffect(CyberTheme.strongGlow());
        } else {
            setStyle("-fx-background-color: rgba(0,255,209,0.1);"
                + "-fx-border-color: rgba(0,255,209,0.5);"
                + "-fx-border-radius: " + r + ";"
                + "-fx-background-radius: " + r + ";"
                + "-fx-border-width: 1.2;");
            setEffect(CyberTheme.softGlow());
        }
    }

    private void buildLetterFlow(String word, int typedPrefixLength) {
        letterFlow.getChildren().clear();
        letterFlow.setLineSpacing(2);
        int n = word.length();
        DropShadow nextGlow = new DropShadow(12, Color.web(CyberTheme.AMBER, 0.9));
        nextGlow.setSpread(0.22);

        for (int i = 0; i < n; i++) {
            char ch = word.charAt(i);
            Text t = new Text(String.valueOf(ch));
            t.setFont(Font.font("Courier New", FontWeight.BOLD, endlessFontSize));
            if (i < typedPrefixLength) {
                t.setFill(Color.web(CyberTheme.CYAN_SOFT));
            } else if (i == typedPrefixLength) {
                t.setFill(Color.web("#FFF4CC"));
                t.setUnderline(true);
                t.setEffect(nextGlow);
            } else {
                t.setFill(Color.web(CyberTheme.TEXT));
            }
            letterFlow.getChildren().add(t);
        }
    }

    public void setWord(String word) {
        wordLabel.setText(word);
    }
}
