/**
 * Defended system panel shown beside the gameplay lanes.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Rishi Jogia
 */
package com.group24.app.view;

import com.group24.app.model.GameplayState;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

/**
 * Right-side defended system panel for the gameplay view — industrial rack aesthetic aligned with Breach Defense HUD.
 */
public class SystemCoreView extends VBox {
    private final Label integrityValueLabel;

    /**
     * Builds the system core panel and its decorative server rack.
     */
    public SystemCoreView() {
        setSpacing(10);
        setPadding(new Insets(14, 14, 14, 14));
        setPrefWidth(220);
        setMinWidth(220);
        setMaxWidth(220);
        setStyle(CyberTheme.panelStyle());
        setEffect(CyberTheme.softGlow());

        Label header = CyberTheme.metaLabel("DEFENDED SYSTEM");
        header.setStyle(header.getStyle() + "-fx-letter-spacing: 2.2;");
        getChildren().add(header);
        integrityValueLabel = CyberTheme.metaLabel("INTEGRITY —");
        integrityValueLabel.setStyle(integrityValueLabel.getStyle() + "-fx-font-size: 9px;");
        getChildren().add(integrityValueLabel);
        getChildren().add(buildServerRack());
    }

    /**
     * Updates the integrity readout from the current gameplay state.
     *
     * @param state the gameplay state to display
     */
    public void applyState(GameplayState state) {
        if (state == null) {
            return;
        }
        int pct = (int) Math.round(state.systemIntegrity() * 100.0);
        integrityValueLabel.setText("INTEGRITY " + pct + "%");
    }

    /**
     * Builds the decorative rack stack shown inside the system panel.
     *
     * @return the rack stack pane
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    private StackPane buildServerRack() {
        StackPane stack = new StackPane();
        stack.setAlignment(Pos.CENTER);
        stack.setMinHeight(360);
        stack.setPrefHeight(360);
        stack.setStyle(
            "-fx-background-color: linear-gradient(to bottom, rgba(4,10,18,0.98), rgba(8,16,26,0.92));"
                + "-fx-border-color: rgba(0,255,209,0.38);"
                + "-fx-border-width: 1;");

        Pane rack = new Pane();
        final double rw = 158;
        final double rh = 312;
        rack.setPrefSize(rw, rh);
        rack.setMaxSize(rw, rh);

        double ox = 0;
        double oy = 0;

        Rectangle chassis = roundedRect(ox + 8, oy + 6, rw - 16, rh - 12, 14);
        chassis.setFill(
            new LinearGradient(
                0,
                0,
                0,
                1,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#1c2836")),
                new Stop(0.45, Color.web("#121c28")),
                new Stop(1, Color.web("#0a1018"))));
        chassis.setStroke(Color.web(CyberTheme.CYAN, 0.22));
        chassis.setStrokeWidth(1);
        chassis.setEffect(new DropShadow(16, Color.web(CyberTheme.CYAN, 0.18)));

        Rectangle innerBezel = roundedRect(ox + 14, oy + 12, rw - 28, rh - 24, 10);
        innerBezel.setFill(Color.web("#070d14"));
        innerBezel.setStroke(Color.web(CyberTheme.CYAN, 0.12));
        innerBezel.setStrokeWidth(1);

        double innerLeft = ox + 18;
        double innerTop = oy + 18;
        double innerW = rw - 36;
        double railW = 22;

        Rectangle leftRail = roundedRect(innerLeft, innerTop, railW, rh - 36, 6);
        leftRail.setFill(
            new LinearGradient(
                0,
                0,
                1,
                0,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#0d141c")),
                new Stop(1, Color.web("#1a2532"))));
        leftRail.setStroke(Color.web("#2a3848"));
        leftRail.setStrokeWidth(1);

        rack.getChildren().addAll(chassis, innerBezel, leftRail);

        addFingerNotches(rack, innerLeft + railW * 0.5, innerTop + 28, 52);

        double bayLeft = innerLeft + railW + 8;
        double bayW = innerW - railW - 8;
        double bayTop = innerTop;

        int gap = 4;
        double y0 = bayTop;
        addRackUnit(rack, bayLeft, y0, bayW, 52, "A");
        y0 += 52 + gap;
        addRackUnit(rack, bayLeft, y0, bayW, 52, "B");
        y0 += 52 + gap;
        addRackUnit(rack, bayLeft, y0, bayW, 64, "C");
        y0 += 64 + gap;
        addRackUnit(rack, bayLeft, y0, bayW, 64, "D");
        y0 += 64 + 6;
        addIoPanel(rack, bayLeft, y0, bayW, 36);

        addCornerTicks(rack, ox + 10, oy + 8, rw - 20, rh - 16);

        stack.getChildren().add(rack);
        return stack;
    }

    /**
     * Adds corner tick marks to the rack frame.
     *
     * @param pane the target pane
     * @param x the frame x coordinate
     * @param y the frame y coordinate
     * @param w the frame width
     * @param h the frame height
     */
    private static void addCornerTicks(Pane pane, double x, double y, double w, double h) {
        double len = 14;
        double t = 1;
        Color c = Color.web(CyberTheme.CYAN, 0.55);
        // TL
        pane.getChildren().addAll(line(x, y, x + len, y, t, c), line(x, y, x, y + len, t, c));
        // TR
        pane.getChildren().addAll(line(x + w, y, x + w - len, y, t, c), line(x + w, y, x + w, y + len, t, c));
        // BL
        pane.getChildren().addAll(line(x, y + h, x + len, y + h, t, c), line(x, y + h, x, y + h - len, t, c));
        // BR
        pane.getChildren().addAll(
            line(x + w, y + h, x + w - len, y + h, t, c), line(x + w, y + h, x + w, y + h - len, t, c));
    }

    /**
     * Creates a line with the supplied stroke settings.
     *
     * @param x1 the start x coordinate
     * @param y1 the start y coordinate
     * @param x2 the end x coordinate
     * @param y2 the end y coordinate
     * @param w the stroke width
     * @param stroke the stroke colour
     * @return the configured line
     */
    private static Line line(double x1, double y1, double x2, double y2, double w, Color stroke) {
        Line l = new Line(x1, y1, x2, y2);
        l.setStroke(stroke);
        l.setStrokeWidth(w);
        return l;
    }

    /**
     * Adds the decorative finger notches down the side rail.
     *
     * @param pane the target pane
     * @param centerX the notch center x coordinate
     * @param startY the first notch y coordinate
     * @param totalSpan the vertical space covered by the notches
     */
    private static void addFingerNotches(Pane pane, double centerX, double startY, double totalSpan) {
        double step = totalSpan / 3.5;
        for (int i = 0; i < 3; i++) {
            double cy = startY + i * step;
            Arc bite = new Arc(centerX, cy, 7, 7, 90, 180);
            bite.setType(ArcType.ROUND);
            bite.setFill(Color.web("#070d14"));
            bite.setStroke(Color.web("#2a3848"));
            bite.setStrokeWidth(0.75);
            pane.getChildren().add(bite);
        }
    }

    /**
     * Adds one rack unit with vents and indicator lights.
     *
     * @param pane the target pane
     * @param x the unit x coordinate
     * @param y the unit y coordinate
     * @param w the unit width
     * @param h the unit height
     * @param tier the rack tier label
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    private static void addRackUnit(Pane pane, double x, double y, double w, double h, String tier) {
        Rectangle shell = roundedRect(x, y, w, h, 8);
        shell.setFill(
            new LinearGradient(
                0,
                0,
                0,
                1,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#1e2a38")),
                new Stop(1, Color.web("#141c26"))));
        shell.setStroke(Color.web(CyberTheme.CYAN, 0.14));
        shell.setStrokeWidth(1);

        Rectangle inset = roundedRect(x + 5, y + 6, w - 10, h - 14, 5);
        inset.setFill(Color.web("#0a1018", 0.92));
        inset.setStroke(Color.web("#253040"));
        inset.setStrokeWidth(1);

        pane.getChildren().addAll(shell, inset);

        int ventCount = Math.max(4, (int) (h / 14));
        double vTop = y + 10;
        double vW = w - 28;
        for (int i = 0; i < ventCount; i++) {
            double vy = vTop + i * ((h - 28.0) / ventCount);
            Rectangle slit = new Rectangle(x + 9, vy, vW, 2);
            slit.setArcWidth(2);
            slit.setArcHeight(2);
            slit.setFill(Color.web("#050a10"));
            pane.getChildren().add(slit);
        }

        boolean coreBand = "C".equals(tier);
        if (coreBand) {
            Rectangle band = roundedRect(x + 8, y + h * 0.38, w - 16, 22, 4);
            band.setFill(Color.web("#0d1520"));
            band.setStroke(Color.web(CyberTheme.CYAN, 0.35));
            band.setStrokeWidth(1);
            pane.getChildren().add(band);

            Rectangle pdu = roundedRect(x + 14, y + h * 0.38 + 5, (w - 28) * 0.45, 12, 3);
            pdu.setFill(Color.web(CyberTheme.CYAN_SOFT, 0.25));
            pdu.setStroke(Color.web(CyberTheme.CYAN, 0.4));
            pdu.setStrokeWidth(0.75);
            pane.getChildren().add(pdu);

            addLed(pane, x + w - 22, y + h * 0.38 + 11, Color.web(CyberTheme.RED), 0.75);
            addLed(pane, x + w - 36, y + h * 0.38 + 11, Color.web(CyberTheme.CYAN), 0.55);
            addLed(pane, x + w - 50, y + h * 0.38 + 11, Color.web(CyberTheme.AMBER), 0.45);
        } else {
            Color ledColor =
                "A".equals(tier)
                    ? Color.web(CyberTheme.CYAN)
                    : "B".equals(tier) ? Color.web(CyberTheme.CYAN_SOFT) : Color.web("#6B8FA3");
            addLed(pane, x + w - 16, y + h * 0.5, ledColor, "A".equals(tier) ? 0.6 : 0.35);
        }
    }

    /**
     * Adds a glowing indicator LED.
     *
     * @param pane the target pane
     * @param cx the center x coordinate
     * @param cy the center y coordinate
     * @param fill the LED colour
     * @param opacity the LED opacity
     */
    private static void addLed(Pane pane, double cx, double cy, Color fill, double opacity) {
        Color core = fill.deriveColor(0, 1, 1, opacity);
        Circle bulb = new Circle(cx, cy, 4.2, core);
        DropShadow glow = new DropShadow(12, core);
        glow.setSpread(0.2);
        bulb.setEffect(glow);
        pane.getChildren().add(bulb);
    }

    /**
     * Adds the I/O panel near the base of the rack.
     *
     * @param pane the target pane
     * @param x the panel x coordinate
     * @param y the panel y coordinate
     * @param w the panel width
     * @param h the panel height
     */
    private static void addIoPanel(Pane pane, double x, double y, double w, double h) {
        Rectangle back = roundedRect(x, y, w, h, 6);
        back.setFill(Color.web("#0c131c"));
        back.setStroke(Color.web(CyberTheme.CYAN, 0.2));
        back.setStrokeWidth(1);
        pane.getChildren().add(back);

        int cols = 9;
        int rows = 2;
        double padX = 10;
        double padY = 8;
        double cellW = (w - padX * 2) / cols;
        double cellH = (h - padY * 2) / rows;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                double px = x + padX + col * cellW + cellW * 0.15;
                double py = y + padY + row * cellH + cellH * 0.12;
                Rectangle port = new Rectangle(px, py, cellW * 0.7, cellH * 0.65);
                port.setArcWidth(3);
                port.setArcHeight(3);
                port.setFill(Color.web("#151d28"));
                port.setStroke(Color.web(CyberTheme.CYAN, col % 3 == 0 ? 0.42 : 0.15));
                port.setStrokeWidth(0.75);
                pane.getChildren().add(port);
            }
        }
    }

    /**
     * Creates a rounded rectangle with the supplied dimensions.
     *
     * @param x the x coordinate
     * @param y the y coordinate
     * @param width the rectangle width
     * @param height the rectangle height
     * @param radius the corner radius
     * @return the configured rectangle
     */
    private static Rectangle roundedRect(double x, double y, double width, double height, double radius) {
        Rectangle r = new Rectangle(x, y, width, height);
        r.setArcWidth(radius * 2);
        r.setArcHeight(radius * 2);
        return r;
    }
}
