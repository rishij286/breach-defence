package com.group24.app.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

/**
 * Right-side defended system panel for the gameplay view.
 */
public class SystemCoreView extends VBox {
    public SystemCoreView() {
        setSpacing(10);
        setPadding(new Insets(14, 14, 14, 14));
        setPrefWidth(220);
        setMinWidth(220);
        setMaxWidth(220);
        setStyle(CyberTheme.panelStyle());
        setEffect(CyberTheme.softGlow());

        getChildren().add(CyberTheme.metaLabel("DEFENDED SYSTEM"));
        getChildren().add(buildServerPlaceholder());
    }

    public void applyState(GameplayState state) {
        // Placeholder view intentionally ignores live state for now.
    }

    private StackPane buildServerPlaceholder() {
        StackPane stack = new StackPane();
        stack.setMinHeight(360);
        stack.setPrefHeight(360);
        stack.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(3,8,14,0.96), rgba(9,18,28,0.88));"
            + "-fx-border-color: rgba(0,255,209,0.42);"
            + "-fx-border-width: 1;");

        Pane graphic = new Pane();
        graphic.setPrefSize(170, 320);
        graphic.setMaxSize(170, 320);

        Rectangle body = roundedRect(18, 10, 134, 300, "#464F52", 12);
        Rectangle leftRail = roundedRect(6, 10, 34, 300, "#353C45", 10);
        Rectangle topCap = roundedRect(6, 10, 146, 28, "#353C45", 8);
        Rectangle bottomCap = roundedRect(6, 278, 146, 32, "#353C45", 8);

        Rectangle bay1 = roundedRect(28, 48, 118, 42, "#464F52", 8);
        Rectangle bay2 = roundedRect(28, 102, 118, 42, "#464F52", 8);
        Rectangle bay3 = roundedRect(28, 156, 118, 42, "#464F52", 8);
        Rectangle bay4 = roundedRect(28, 210, 118, 42, "#464F52", 8);

        Rectangle light1 = roundedRect(40, 56, 72, 18, "#7EC4F4", 5);
        Rectangle light2 = roundedRect(40, 110, 72, 18, "#7EC4F4", 5);
        Rectangle sideLight1 = roundedRect(118, 172, 28, 16, "#7EC4F4", 5);
        Rectangle sideLight2 = roundedRect(118, 226, 28, 16, "#7EC4F4", 5);

        Circle alertRed = new Circle(88, 169, 9, Color.web("#E03D43"));
        Circle statusWhite1 = new Circle(118, 169, 9, Color.web("#E8EAEC"));
        Circle statusWhite2 = new Circle(144, 169, 9, Color.web("#E8EAEC"));

        graphic.getChildren().addAll(
            body,
            leftRail,
            topCap,
            bottomCap,
            bay1,
            bay2,
            bay3,
            bay4,
            light1,
            light2,
            sideLight1,
            sideLight2,
            alertRed,
            statusWhite1,
            statusWhite2
        );

        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 8; col++) {
                Rectangle slot = roundedRect(22 + (col * 20), 232 + (row * 24), 12, 14, "#ECEDEF", 3);
                graphic.getChildren().add(slot);
            }
        }

        stack.getChildren().add(graphic);
        return stack;
    }

    private Rectangle roundedRect(double x, double y, double width, double height, String color, double radius) {
        Rectangle rectangle = new Rectangle(x, y, width, height);
        rectangle.setArcWidth(radius);
        rectangle.setArcHeight(radius);
        rectangle.setFill(Color.web(color));
        return rectangle;
    }
}
