package com.group24.app.view;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

/**
 * Shared cyber UI decorations (frame corners, etc.) so menus and gameplay match.
 */
public final class CyberDecor {

    private CyberDecor() {
    }

    /**
     * Filled L-shaped HUD corners at all four edges of a design-size rectangle.
     * Uses absolute coordinates only (no {@code setRotate}) so every bracket stays
     * aligned after layout and global scale transforms.
     *
     * @param width  design width (e.g. 1280)
     * @param height design height (e.g. 820)
     * @return a non-interactive overlay pane sized to {@code width} x {@code height}
     */
    public static Pane buildFrameCorners(double width, double height) {
        Pane pane = new Pane();
        pane.setPickOnBounds(false);
        pane.setMouseTransparent(true);
        pane.setMinSize(width, height);
        pane.setMaxSize(width, height);
        pane.setPrefSize(width, height);

        pane.getChildren().addAll(
            cornerBracket(38, 38, 34, 22),
            cornerBracket(width - 38, 38, -34, 22),
            cornerBracket(38, height - 38, 34, -22),
            cornerBracket(width - 38, height - 38, -34, -22)
        );
        return pane;
    }

    private static Polygon cornerBracket(double x, double y, double dx, double dy) {
        Polygon polygon = new Polygon(
            x, y,
            x + dx, y,
            x + dx, y + 4,
            x + 4, y + 4,
            x + 4, y + dy,
            x, y + dy
        );
        polygon.setFill(Color.web(CyberTheme.CYAN, 0.14));
        polygon.setStroke(Color.web(CyberTheme.CYAN, 0.35));
        return polygon;
    }
}
