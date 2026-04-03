/**
 * Mission card component used in the home screen tracker.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.view;

import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/**
 * Reusable mission card component for displaying individual mission status in the tracker.
 * Renders mission number, name, and state with appropriate styling.
 */
public class MissionCardComponent extends StackPane {

    private static final String CYAN = "#00FFD1";
    private static final String TEXT_DIM = "#4A7A8A";
    private static final String TEXT_MID = "#8AB8C8";
    private static final String PANEL = "#0A1220";
    private static final String BORDER = "rgba(0,255,209,0.25)";

    private final int missionNumber;
    private final String missionName;
    private Label stateLabel;
    private MissionCardState state;
    private EventHandler<MouseEvent> clickHandler;
    private boolean clickable;

    /**
     * Creates a new mission card component.
     *
     * @param missionNumber the mission number (1-10)
     * @param missionName   the mission operation name (e.g., "MAIL FILTER")
     */
    /**
     * Creates a mission card for the given mission number and name.
     *
     * @param missionNumber the mission number from 1 to 10
     * @param missionName the mission operation name
     */
    public MissionCardComponent(int missionNumber, String missionName) {
        this.missionNumber = missionNumber;
        this.missionName = missionName;
        this.state = MissionCardState.LOCKED;
        this.clickable = false;

        applyBaseStyle();
        buildContent();
        setFocusTraversable(false);
    }

    /**
     * Applies the base shell styling for the card.
     */
    private void applyBaseStyle() {
        setMinSize(76, 100);
        setPrefSize(108, 100);
        setMaxWidth(Double.MAX_VALUE);
        setMaxHeight(100);
        setStyle(
            "-fx-background-color: " + PANEL + ";" +
            "-fx-border-color: " + BORDER + "; -fx-border-width: 1;" +
            "-fx-padding: 0;"
        );
    }

    /**
     * Builds the card contents for mission number, name, and state.
     */
    private void buildContent() {
        VBox content = new VBox(6);
        content.setAlignment(Pos.CENTER);
        content.setFillWidth(true);
        content.setStyle("-fx-background-color: transparent;");

        Label numberLabel = new Label("M" + missionNumber);
        numberLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 14px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + TEXT_DIM + ";"
        );
        numberLabel.setMaxWidth(Double.MAX_VALUE);
        numberLabel.setAlignment(Pos.CENTER);
        numberLabel.setTextAlignment(TextAlignment.CENTER);

        Label nameLabel = new Label(missionName);
        nameLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px;" +
            "-fx-text-fill: " + TEXT_MID + ";" +
            "-fx-wrap-text: true;"
        );
        nameLabel.setMaxWidth(Double.MAX_VALUE);
        nameLabel.setAlignment(Pos.CENTER);
        nameLabel.setTextAlignment(TextAlignment.CENTER);
        nameLabel.setWrapText(true);

        stateLabel = new Label("LOCKED");
        stateLabel.setMaxWidth(Double.MAX_VALUE);
        stateLabel.setAlignment(Pos.CENTER);
        stateLabel.setTextAlignment(TextAlignment.CENTER);
        updateStateLabel();

        content.getChildren().addAll(numberLabel, nameLabel, stateLabel);
        getChildren().add(content);
    }

    /**
     * Sets the mission card state and updates styling accordingly.
     */
    /**
     * Updates the card state and refreshes its styling.
     *
     * @param newState the state to display
     */
    public void setState(MissionCardState newState) {
        this.state = newState;
        updateStateLabel();
        updateStyling();
    }

    /**
     * Returns the current state of this card.
     */
    /**
     * Returns the current card state.
     *
     * @return the current mission card state
     */
    public MissionCardState getState() {
        return state;
    }

    /**
     * Sets whether this card is clickable (for unlocked/completed missions).
     */
    /**
     * Sets whether the card can be clicked.
     *
     * @param clickable {@code true} when the card should respond to clicks
     */
    public void setClickable(boolean clickable) {
        this.clickable = clickable;
        updateCursorStyle();
    }

    /**
     * Registers a click handler that fires when the card is clicked (if clickable).
     */
    /**
     * Registers the click handler used when the card is clickable.
     *
     * @param handler the mouse click handler
     */
    public void setOnMissionCardClicked(EventHandler<MouseEvent> handler) {
        this.clickHandler = handler;
        if (clickable) {
            setOnMouseClicked(handler);
        }
    }

    /**
     * Internal: updates the state label and applies visual styling.
     */
    /**
     * Refreshes the visible state label.
     */
    private void updateStateLabel() {
        if (stateLabel != null) {
            stateLabel.setText(state.getDisplayName());
            stateLabel.setStyle(
                "-fx-font-family: 'Courier New'; -fx-font-size: 10.5px; -fx-font-weight: bold;" +
                "-fx-text-fill: " + state.getColor() + ";"
            );
        }
    }

    /**
     * Internal: updates card styling based on state and clickability.
     */
    /**
     * Updates the card styling based on the current state.
     */
    // This method was implemented with assistance from Claude Haiku 4.5
    private void updateStyling() {
        String borderColor;
        String backgroundColor;
        DropShadow glow = null;

        switch (state) {
            case LOCKED:
                borderColor = BORDER;
                backgroundColor = "rgba(0,255,209,0.02)";
                break;
            case UNLOCKED:
                borderColor = "rgba(0,255,209,0.6)";
                backgroundColor = "rgba(0,255,209,0.08)";
                glow = new DropShadow(10, Color.web(CYAN, 0.4));
                break;
            case COMPLETED:
                borderColor = "rgba(0,217,148,0.6)";
                backgroundColor = "rgba(0,217,148,0.08)";
                glow = new DropShadow(8, Color.web("#00D994", 0.3));
                break;
            case FEATURED:
                borderColor = "rgba(0,255,209,0.8)";
                backgroundColor = "rgba(0,255,209,0.12)";
                glow = new DropShadow(14, Color.web(CYAN, 0.5));
                break;
            default:
                borderColor = BORDER;
                backgroundColor = "rgba(0,255,209,0.04)";
        }

        setStyle(
            "-fx-background-color: " + backgroundColor + ";" +
            "-fx-border-color: " + borderColor + "; -fx-border-width: 1;" +
            "-fx-padding: 0;"
        );

        if (glow != null) {
            setEffect(glow);
        } else {
            setEffect(null);
        }
    }

    /**
     * Internal: updates cursor style based on clickability.
     */
    /**
     * Updates the cursor style and click handler based on clickability.
     */
    private void updateCursorStyle() {
        if (clickable) {
            setStyle(getStyle() + "-fx-cursor: hand;");
            if (clickHandler != null) {
                setOnMouseClicked(clickHandler);
            }
        } else {
            setStyle(getStyle() + "-fx-cursor: default;");
            setOnMouseClicked(null);
        }
    }

    /**
     * Returns the mission number.
     *
     * @return the mission number
     */
    public int getMissionNumber() {
        return missionNumber;
    }

    /**
     * Returns the mission name.
     *
     * @return the mission operation name
     */
    public String getMissionName() {
        return missionName;
    }
}
