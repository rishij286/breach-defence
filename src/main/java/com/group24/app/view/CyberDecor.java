/**
 * Shared cyber-themed layout decorations for the Breach Defense UI.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Rishi Jogia
 */
package com.group24.app.view;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;

/**
 * Shared cyber UI decorations (frame corners, etc.) so menus and gameplay match.
 */
public final class CyberDecor {

    /**
     * Prevents instantiation.
     */
    private CyberDecor() {
    }

    /**
     * Builds fixed-size frame corner brackets for a design surface.
     *
     * @param width the design width
     * @param height the design height
     * @return a non-interactive overlay pane sized to the requested bounds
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

    /**
     * Builds frame corners that resize with their parent container.
     *
     * @return a transparent overlay pane with resizable corner brackets
     */
    public static Pane buildResizableFrameCorners() {
        Pane pane = new ResizableFrameCornersPane();
        pane.setPickOnBounds(false);
        pane.setMouseTransparent(true);
        pane.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        return pane;
    }

    /**
     * Fills the given pane with a staggered hex grid.
     *
     * @param pane the target pane
     * @param w the available width
     * @param h the available height
     * @param cyanWebColor the stroke colour used for the hex grid
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    public static void fillHexGrid(Pane pane, double w, double h, String cyanWebColor) {
        pane.getChildren().clear();
        if (w < 10 || h < 10) {
            return;
        }
        double size = 28;
        double hexW = size * 2;
        double hexH = Math.sqrt(3) * size;
        java.util.Random rng = new java.util.Random(42);
        for (double x = -hexW; x < w + hexW; x += hexW * 0.75) {
            int col = (int) Math.round(x / (hexW * 0.75));
            for (double y = -hexH; y < h + hexH; y += hexH) {
                double oy = col % 2 == 0 ? 0 : hexH / 2;
                double alpha = rng.nextDouble() * 0.055 + 0.015;
                Polygon hex = hexagon(x + hexW / 2, y + oy + hexH / 2, size);
                hex.setFill(Color.TRANSPARENT);
                hex.setStroke(Color.web(cyanWebColor, alpha));
                hex.setStrokeWidth(0.7);
                pane.getChildren().add(hex);
            }
        }
    }

    /**
     * Fills the given pane with the gameplay line grid.
     *
     * @param pane the target pane
     * @param width the available width
     * @param height the available height
     */
    public static void fillLineGrid(Pane pane, double width, double height) {
        pane.getChildren().clear();
        if (width <= 0 || height <= 0) {
            return;
        }
        for (double x = 80; x < width; x += 80) {
            Line line = new Line(x, 0, x, height);
            line.setStroke(Color.web(CyberTheme.CYAN, 0.05));
            pane.getChildren().add(line);
        }
        for (double y = 70; y < height; y += 70) {
            Line line = new Line(0, y, width, y);
            line.setStroke(Color.web(CyberTheme.CYAN, 0.04));
            pane.getChildren().add(line);
        }
    }

    /**
     * Binds a hex backdrop to the root stack and refreshes it on resize.
     *
     * @param root the root stack pane
     * @param hexPane the pane that renders the grid
     * @param cyanWebColor the stroke colour used for the grid
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    public static void bindHexBackdrop(StackPane root, Pane hexPane, String cyanWebColor) {
        hexPane.setPickOnBounds(false);
        hexPane.setMouseTransparent(true);
        hexPane.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        StackPane.setAlignment(hexPane, Pos.TOP_LEFT);
        hexPane.prefWidthProperty().bind(root.widthProperty());
        hexPane.prefHeightProperty().bind(root.heightProperty());

        final double[] last = {-1, -1};
        Runnable rebuild = () -> {
            double w = root.getWidth();
            double h = root.getHeight();
            if (w < 8 || h < 8) {
                return;
            }
            if (Math.abs(w - last[0]) < 20 && Math.abs(h - last[1]) < 20) {
                return;
            }
            last[0] = w;
            last[1] = h;
            fillHexGrid(hexPane, w, h, cyanWebColor);
        };
        root.widthProperty().addListener((o, a, b) -> rebuild.run());
        root.heightProperty().addListener((o, a, b) -> rebuild.run());
        root.sceneProperty().addListener((o, oldS, newS) -> {
            if (newS != null) {
                Platform.runLater(rebuild);
            }
        });
        Platform.runLater(rebuild);
    }

    /**
     * Binds the gameplay grid overlay to the root stack and refreshes it on resize.
     *
     * @param root the root stack pane
     * @param gridPane the pane that renders the line grid
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    public static void bindGameplayGrid(StackPane root, Pane gridPane) {
        gridPane.setPickOnBounds(false);
        gridPane.setMouseTransparent(true);
        gridPane.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        StackPane.setAlignment(gridPane, Pos.TOP_LEFT);
        gridPane.prefWidthProperty().bind(root.widthProperty());
        gridPane.prefHeightProperty().bind(root.heightProperty());

        final double[] last = {-1, -1};
        Runnable rebuild = () -> {
            double w = root.getWidth();
            double h = root.getHeight();
            if (w < 8 || h < 8) {
                return;
            }
            if (Math.abs(w - last[0]) < 16 && Math.abs(h - last[1]) < 16) {
                return;
            }
            last[0] = w;
            last[1] = h;
            fillLineGrid(gridPane, w, h);
        };
        root.widthProperty().addListener((o, a, b) -> rebuild.run());
        root.heightProperty().addListener((o, a, b) -> rebuild.run());
        root.sceneProperty().addListener((o, oldS, newS) -> {
            if (newS != null) {
                Platform.runLater(rebuild);
            }
        });
        Platform.runLater(rebuild);
    }

    /**
     * Creates a single corner bracket polygon.
     *
     * @param x the anchor x coordinate
     * @param y the anchor y coordinate
     * @param dx the horizontal extent
     * @param dy the vertical extent
     * @return a stylized bracket polygon
     */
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

    /**
     * Creates a hexagon centered at the given point.
     *
     * @param cx the center x coordinate
     * @param cy the center y coordinate
     * @param r the hexagon radius
     * @return the generated hexagon polygon
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    private static Polygon hexagon(double cx, double cy, double r) {
        Polygon p = new Polygon();
        for (int i = 0; i < 6; i++) {
            double a = Math.PI / 180.0 * (60 * i - 30);
            p.getPoints().addAll(cx + r * Math.cos(a), cy + r * Math.sin(a));
        }
        return p;
    }

    private static final class ResizableFrameCornersPane extends Pane {
        private final Polygon[] corners = new Polygon[4];

        /**
         * Creates the resizable frame corner nodes.
         */
        ResizableFrameCornersPane() {
            for (int i = 0; i < 4; i++) {
                corners[i] = new Polygon();
                corners[i].setFill(Color.web(CyberTheme.CYAN, 0.14));
                corners[i].setStroke(Color.web(CyberTheme.CYAN, 0.35));
                getChildren().add(corners[i]);
            }
        }
        /**
         * Repositions the bracket polygons when the pane is resized.
         */
        // This method was implemented with assistance from Claude Haiku 4.5
        @Override
        protected void layoutChildren() {
            double width = getWidth();
            double height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }
            setBracketPoints(corners[0], 38, 38, 34, 22);
            setBracketPoints(corners[1], width - 38, 38, -34, 22);
            setBracketPoints(corners[2], 38, height - 38, 34, -22);
            setBracketPoints(corners[3], width - 38, height - 38, -34, -22);
        }

        /**
         * Sets the polygon points for a single bracket shape.
         *
         * @param p the polygon to update
         * @param x the anchor x coordinate
         * @param y the anchor y coordinate
         * @param dx the horizontal extent
         * @param dy the vertical extent
         */
        private static void setBracketPoints(Polygon p, double x, double y, double dx, double dy) {
            p.getPoints().setAll(
                x, y,
                x + dx, y,
                x + dx, y + 4,
                x + 4, y + 4,
                x + 4, y + dy,
                x, y + dy
            );
        }
    }
}
