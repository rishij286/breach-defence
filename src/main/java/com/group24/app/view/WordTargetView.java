package com.group24.app.view;

import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * Styled word chip used inside an attack lane.
 */
public class WordTargetView extends StackPane {
    private final Label wordLabel;

    public WordTargetView(String word) {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(7, 14, 7, 14));
        setMaxHeight(USE_PREF_SIZE);
        setStyle("-fx-background-color: rgba(0,255,209,0.08);"
            + "-fx-border-color: rgba(0,255,209,0.45);"
            + "-fx-border-radius: 18;"
            + "-fx-background-radius: 18;"
            + "-fx-border-width: 1;");
        setEffect(CyberTheme.softGlow());

        wordLabel = CyberTheme.hudLabel(word, 12, CyberTheme.TEXT);
        wordLabel.setStyle(wordLabel.getStyle() + "-fx-font-weight: normal;");
        getChildren().add(wordLabel);

        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(140), this);
        scaleUp.setToX(1.04);
        scaleUp.setToY(1.04);

        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(140), this);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);

        setOnMouseEntered(event -> scaleUp.playFromStart());
        setOnMouseExited(event -> scaleDown.playFromStart());
    }

    public void setWord(String word) {
        wordLabel.setText(word);
    }
}
