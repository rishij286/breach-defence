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

    /**
     * Frame corners that resize with their parent so backdrops can fill the window.
     */
    public static Pane buildResizableFrameCorners() {
        Pane pane = new ResizableFrameCornersPane();
        pane.setPickOnBounds(false);
        pane.setMouseTransparent(true);
        pane.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        return pane;
    }

    /**
     * Fills a pane with the standard hex grid for the given dimensions.
     */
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
     * Rebuilds a gameplay-style line grid inside {@code pane}.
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
     * Binds a hex backdrop pane to a root stack and rebuilds the grid on resize (throttled).
     */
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
     * Binds a line-grid overlay (gameplay) to the root and rebuilds on resize.
     */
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

        ResizableFrameCornersPane() {
            for (int i = 0; i < 4; i++) {
                corners[i] = new Polygon();
                corners[i].setFill(Color.web(CyberTheme.CYAN, 0.14));
                corners[i].setStroke(Color.web(CyberTheme.CYAN, 0.35));
                getChildren().add(corners[i]);
            }
        }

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
