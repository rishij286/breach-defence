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

    private static final int ENDLESS_FONT_SIZE = 15;

    public WordTargetView(String word, Integer typedPrefixLength, boolean wrongKeyFlash) {
        setAlignment(Pos.CENTER);
        boolean endless = typedPrefixLength != null;
        setPadding(endless ? new Insets(9, 18, 9, 18) : new Insets(7, 14, 7, 14));
        setMaxHeight(USE_PREF_SIZE);
        applyChipStyle(wrongKeyFlash, endless);

        wordLabel = CyberTheme.hudLabel(word, 12, CyberTheme.TEXT);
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

        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(140), this);
        scaleUp.setToX(1.04);
        scaleUp.setToY(1.04);

        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(140), this);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);

        setOnMouseEntered(event -> scaleUp.playFromStart());
        setOnMouseExited(event -> scaleDown.playFromStart());
    }

    private void applyChipStyle(boolean wrongKeyFlash, boolean endlessVivid) {
        if (wrongKeyFlash) {
            setStyle("-fx-background-color: rgba(255,77,109,0.22);"
                + "-fx-border-color: " + CyberTheme.RED + ";"
                + "-fx-border-radius: 18;"
                + "-fx-background-radius: 18;"
                + "-fx-border-width: 2.5;");
            setEffect(CyberTheme.strongGlow());
        } else if (endlessVivid) {
            setStyle("-fx-background-color: linear-gradient(to bottom, rgba(0,255,209,0.26), rgba(10,40,48,0.55));"
                + "-fx-border-color: " + CyberTheme.CYAN_SOFT + ";"
                + "-fx-border-radius: 18;"
                + "-fx-background-radius: 18;"
                + "-fx-border-width: 2;");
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

    private void buildLetterFlow(String word, int typedPrefixLength) {
        letterFlow.getChildren().clear();
        letterFlow.setLineSpacing(2);
        int n = word.length();
        DropShadow nextGlow = new DropShadow(10, Color.web(CyberTheme.AMBER, 0.85));
        nextGlow.setSpread(0.2);

        for (int i = 0; i < n; i++) {
            char ch = word.charAt(i);
            Text t = new Text(String.valueOf(ch));
            t.setFont(Font.font("Courier New", FontWeight.BOLD, ENDLESS_FONT_SIZE));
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
