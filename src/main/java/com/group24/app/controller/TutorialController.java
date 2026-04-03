/**
 * Runs the tutorial lesson flow, key input handling, and guide navigation.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Yuvraj Sharma
 */
package com.group24.app.controller;

import com.group24.app.game.TutorialPracticeEngine;
import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.view.TutorialView;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Window;

/**
 * The TutorialController class manages the tutorial flow for a scene navigation system in Java, with
 * defined phases and necessary components.
 */

public class TutorialController {

    private static final int SURVIVE_CLEARS_NEEDED = 2;

    private final TutorialView view;
    private final SceneNavigator navigator;
    private final TutorialPracticeEngine engine = new TutorialPracticeEngine();

    private final ChangeListener<Scene> stageSceneListener = this::onStageSceneChanged;

    private AnimationTimer loop;
    private long lastNanos;
    private Phase phase = Phase.WELCOME;
    private boolean acceptTyping;
    private int surviveClearsDone;
    private boolean openedReferenceFromPractice;
    private int pageIndex;

    private enum Phase {
        WELCOME,
        FIRST_CLEAR,
        DEBRIEF_CLEAR,
        BREACH_INTRO,
        BREACH_DEMO,
        DEBRIEF_BREACH,
        SURVIVE,
        COMPLETE
    }

    /**
     * Creates a tutorial controller and wires tutorial view events.
     *
     * @param view tutorial view containing lesson and reference panels
     * @param navigator scene navigator used for returning to Home
     */
    public TutorialController(TutorialView view, SceneNavigator navigator) {
        this.view = view;
        this.navigator = navigator;
        view.setFocusTraversable(true);
        view.addEventFilter(KeyEvent.KEY_PRESSED, this::onPracticeKeyPressed);
        navigator.getStage().sceneProperty().addListener(stageSceneListener);
        bindActions();
    }

    /**
     * Requests typing focus again when this tutorial view becomes the active root.
     *
     * @param obs observed scene property
     * @param oldS previous scene
     * @param newS current scene
     */
    private void onStageSceneChanged(javafx.beans.value.ObservableValue<? extends Scene> obs, Scene oldS, Scene newS) {
        if (newS != null && newS.getRoot() == view && typingContextActive()) {
            Platform.runLater(() -> {
                if (typingContextActive()) {
                    view.requestTypingFocus();
                }
            });
        }
    }

    /**
     * Checks if practice typing is currently visible and enabled.
     *
     * @return true when key input should be accepted
     */
    private boolean typingContextActive() {
        return view.isPracticeLayerVisible() && acceptTyping;
    }

    /**
     * Same idea as endless mode: prefer {@code getText()}, then derive a character from {@link KeyCode}.
     */
    private static Character keyPressedToChar(KeyEvent e) {
        String t = e.getText();
        if (t != null && !t.isEmpty()) {
            char c0 = t.charAt(0);
            if (!Character.isISOControl(c0)) {
                return c0;
            }
        }
        KeyCode code = e.getCode();
        if (code.isLetterKey()) {
            String n = code.getName();
            if (n.length() == 1) {
                char c = n.charAt(0);
                return e.isShiftDown() ? c : Character.toLowerCase(c);
            }
        }
        return switch (code) {
            case DIGIT0 -> '0';
            case DIGIT1 -> '1';
            case DIGIT2 -> '2';
            case DIGIT3 -> '3';
            case DIGIT4 -> '4';
            case DIGIT5 -> '5';
            case DIGIT6 -> '6';
            case DIGIT7 -> '7';
            case DIGIT8 -> '8';
            case DIGIT9 -> '9';
            case MINUS -> e.isShiftDown() ? '_' : '-';
            default -> null;
        };
    }

    /**
     * Handles key presses during practice phases.
     *
     * @param event key event received from the tutorial root
     */
    private void onPracticeKeyPressed(KeyEvent event) {
        if (!typingContextActive()) {
            return;
        }
        if (event.getCode() == KeyCode.BACK_SPACE) {
            engine.handleBackspace();
            refreshUi();
            event.consume();
            return;
        }
        Character ch = keyPressedToChar(event);
        if (ch == null) {
            return;
        }
        char c = ch;
        if (Character.isLetterOrDigit(c) || c == '_' || c == '-') {
            engine.handleTypedChar(c);
            refreshUi();
            event.consume();
        }
    }

    /**
     * Binds all guide and practice buttons to their handlers.
     */
    private void bindActions() {
        view.getBackButton().setOnAction(event -> handleGuideBack());
        view.getPrevButton().setOnAction(event -> {
            if (pageIndex > 0) {
                pageIndex--;
                view.showPage(pageIndex);
            }
        });
        view.getNextButton().setOnAction(event -> {
            if (pageIndex < view.getPageCount() - 1) {
                pageIndex++;
                view.showPage(pageIndex);
            }
        });
        view.getPracticeBackButton().setOnAction(event -> goHome());
        view.getReferenceFromPracticeButton().setOnAction(event -> openReferenceFromPractice());
        Runnable onContinueLesson = () -> {
            advanceFromContinue();
            Platform.runLater(() -> {
                if (typingContextActive()) {
                    view.requestTypingFocus();
                }
            });
        };
        view.getContinueLessonButton().setOnAction(event -> onContinueLesson.run());
    }

    /**
     * Opens the guided hands-on tutorial sequence from the beginning.
     */
    public void openHandsOnTutorial() {
        openedReferenceFromPractice = false;
        stopLoop();
        view.showPracticeLayer(true);
        engine.configureHealth(3);
        surviveClearsDone = 0;
        setPhase(Phase.WELCOME);
        Platform.runLater(() -> {
            Window w = view.getScene() != null ? view.getScene().getWindow() : null;
            if (w != null) {
                w.requestFocus();
            }
            view.requestTypingFocus();
        });
    }

    /**
     * Opens the static HUD reference guide without entering practice mode.
     */
    public void openReferenceGuideOnly() {
        openedReferenceFromPractice = false;
        stopLoop();
        view.showPracticeLayer(false);
        view.setPracticeTypingGateHintVisible(false);
        pageIndex = 0;
        view.showPage(0);
    }

    /**
     * Handles back navigation from the guide and returns to practice when needed.
     */
    private void handleGuideBack() {
        if (openedReferenceFromPractice) {
            openedReferenceFromPractice = false;
            view.showPracticeLayer(true);
            refreshUi();
            resumeLoopIfNeeded();
            if (acceptTyping) {
                view.requestTypingFocus();
            }
            return;
        }
        goHome();
    }

    /**
     * Restarts the animation loop when the active phase requires ticking.
     */
    private void resumeLoopIfNeeded() {
        if (phase == Phase.FIRST_CLEAR || phase == Phase.BREACH_DEMO || phase == Phase.SURVIVE) {
            if (!engine.isFrozen()) {
                startLoop();
            }
        }
    }

    /**
     * Stops lesson updates and returns to the Home scene.
     */
    private void goHome() {
        stopLoop();
        navigator.goTo(SceneType.HOME);
    }

    /**
     * Opens the reference guide from practice and pauses practice updates.
     */
    private void openReferenceFromPractice() {
        openedReferenceFromPractice = true;
        stopLoop();
        view.showPracticeLayer(false);
        view.setPracticeTypingGateHintVisible(false);
        pageIndex = 0;
        view.showPage(0);
    }

    /**
     * Advances to the next tutorial phase after pressing Continue.
     */
    private void advanceFromContinue() {
        switch (phase) {
            case WELCOME -> setPhase(Phase.FIRST_CLEAR);
            case DEBRIEF_CLEAR -> setPhase(Phase.BREACH_INTRO);
            case BREACH_INTRO -> setPhase(Phase.BREACH_DEMO);
            case DEBRIEF_BREACH -> setPhase(Phase.SURVIVE);
            case COMPLETE -> goHome();
            default -> { /* play phases */ }
        }
    }

    /**
     * Configures tutorial UI and engine state for a specific phase.
     *
      * "This method was implemented with assistance from Claude Haiku 4.5."
     *
     * @param p target tutorial phase
     */
    private void setPhase(Phase p) {
        this.phase = p;
        stopLoop();
        engine.setFrozen(true);
        acceptTyping = false;
        view.setContinueLessonVisible(false);
        view.setPracticeTypingGateHintVisible(false);

        switch (p) {
            case WELCOME -> {
                view.setPracticeInstruction(
                    "Welcome.\n\n"
                        + "You'll see a lane: queue on the left, SERVER on the right. "
                        + "Only the bright word accepts your keys. When the red bar fills, that's a breach — "
                        + "so type it in time.\n\n"
                        + "We'll walk through one clear, one breach, then a short final drill."
                );
                engine.resetLesson(0.11);
                engine.setFrozen(true);
                refreshUi();
                view.setContinueLessonVisible(true);
                view.setPracticeTypingGateHintVisible(true);
            }
            case FIRST_CLEAR -> {
                view.setPracticeTypingGateHintVisible(false);
                view.setPracticeInstruction(
                    "Type the bright word. Mistakes flash red — Backspace fixes your line."
                );
                engine.resetLesson(0.135);
                engine.setFrozen(false);
                acceptTyping = true;
                refreshUi();
                startLoop();
                Platform.runLater(() -> {
                    Window win = view.getScene() != null ? view.getScene().getWindow() : null;
                    if (win != null) {
                        win.requestFocus();
                    }
                    view.requestTypingFocus();
                });
            }
            case DEBRIEF_CLEAR -> {
                view.setPracticeInstruction(
                    "Nice. The next word becomes active and starts from the left again."
                );
                engine.setFrozen(true);
                refreshUi();
                view.setContinueLessonVisible(true);
            }
            case BREACH_INTRO -> {
                view.setPracticeInstruction(
                    "Next step: hands off the keyboard. Watch one word hit the server — that's a breach."
                );
                view.setContinueLessonVisible(true);
            }
            case BREACH_DEMO -> {
                view.setPracticeInstruction("Watch only — no typing.");
                engine.spawnWordFromLeft(0.2);
                engine.setFrozen(false);
                acceptTyping = false;
                refreshUi();
                startLoop();
            }
            case DEBRIEF_BREACH -> {
                view.setPracticeInstruction(
                    "That cost a life. You have "
                        + engine.getHealthUnits()
                        + " / "
                        + engine.getMaxHealth()
                        + " left.\n\n"
                        + "In the real game, same idea: don't let words through."
                );
                engine.setFrozen(true);
                refreshUi();
                view.setContinueLessonVisible(true);
            }
            case SURVIVE -> {
                surviveClearsDone = 0;
                view.setPracticeInstruction(
                    "Last step: clear "
                        + SURVIVE_CLEARS_NEEDED
                        + " words in a row. You keep your current lives."
                );
                engine.spawnWordFromLeft(0.135);
                engine.setFrozen(false);
                acceptTyping = true;
                refreshUi();
                startLoop();
                Platform.runLater(() -> {
                    Window win = view.getScene() != null ? view.getScene().getWindow() : null;
                    if (win != null) {
                        win.requestFocus();
                    }
                    view.requestTypingFocus();
                });
            }
            case COMPLETE -> {
                view.setPracticeInstruction(
                    "You're set.\n\n"
                        + "Home → TUTORIAL to replay this drill. HUD REFERENCE is there for a quick refresher anytime."
                );
                engine.setFrozen(true);
                refreshUi();
                view.setContinueLessonVisible(true);
            }
            default -> {
            }
        }
    }

    /**
     * Starts the animation timer loop that updates lesson simulation.
     */
    private void startLoop() {
        stopLoop();
        lastNanos = System.nanoTime();
        loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double dt = (now - lastNanos) / 1_000_000_000.0;
                lastNanos = now;
                if (dt > 0.25) {
                    dt = 0.25;
                }
                tickEngine(dt);
            }
        };
        loop.start();
    }

    /**
     * Stops and clears the animation timer loop.
     */
    private void stopLoop() {
        if (loop != null) {
            loop.stop();
            loop = null;
        }
    }

    /**
     * Ticks tutorial simulation and transitions phases when key events occur.
     *
     * @param dt elapsed time in seconds since the previous tick
     */
    private void tickEngine(double dt) {
        engine.tick(dt);
        refreshUi();

        if (phase == Phase.FIRST_CLEAR && engine.pollClearEvent()) {
            setPhase(Phase.DEBRIEF_CLEAR);
            return;
        }
        if (phase == Phase.BREACH_DEMO && engine.pollBreachEvent()) {
            setPhase(Phase.DEBRIEF_BREACH);
            return;
        }
        if (phase == Phase.SURVIVE) {
            if (engine.pollClearEvent()) {
                surviveClearsDone++;
                if (surviveClearsDone >= SURVIVE_CLEARS_NEEDED) {
                    setPhase(Phase.COMPLETE);
                }
            } else if (engine.isGameOver()) {
                engine.configureHealth(2);
                engine.resetLesson(0.135);
                surviveClearsDone = 0;
                view.setPracticeInstruction(
                    "Out of lives — try again. Clear "
                        + SURVIVE_CLEARS_NEEDED
                        + " words; steady beats fast."
                );
                engine.setFrozen(false);
                acceptTyping = true;
                refreshUi();
                Platform.runLater(() -> {
                    Window win = view.getScene() != null ? view.getScene().getWindow() : null;
                    if (win != null) {
                        win.requestFocus();
                    }
                    view.requestTypingFocus();
                });
            }
        }
    }

    /**
     * Refreshes lane, integrity, and life indicators from engine state.
     */
    private void refreshUi() {
        view.applyPracticeLane(engine.toLaneState());
        view.setPracticeIntegrity(engine.getSystemIntegrity());
        view.setPracticeLives(engine.getHealthUnits(), engine.getMaxHealth());
    }
}
