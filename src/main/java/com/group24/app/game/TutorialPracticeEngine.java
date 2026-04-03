/**
 * Self-contained practice simulation for the hands-on tutorial. Uses strict left-to-right
 * typing rules like endless mode but does not modify EndlessModeEngine.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Yuvraj Sharma
 */
package com.group24.app.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.group24.app.model.GameplayState;
public final class TutorialPracticeEngine {

    private static final int DEFAULT_MAX_HEALTH = 3;
    private static final int QUEUE_LEN = 3;

    private final Random random = new Random();

    private int maxHealth = DEFAULT_MAX_HEALTH;
    private int healthUnits = DEFAULT_MAX_HEALTH;
    private double attackProgress;
    private double attackSpeed;
    private int typedIndex;
    private String currentWord;
    private String wordNext;
    private String wordAfter;
    private double wrongKeyFeedbackRemainingSec;
    private boolean frozen;
    private boolean breachJustHappened;
    private boolean clearJustHappened;

    private static final String[] WORD_BANK = {
        "scan", "type", "core", "lock", "data", "safe", "byte", "node", "ping", "gate",
        "link", "sync", "raid", "mesh", "leak", "trap", "void", "wave"
    };

    /**
     * Configures the maximum health units for this practice session.
     *
     * @param max maximum health (clamped to minimum 1)
     */
    public void configureHealth(int max) {
        this.maxHealth = Math.max(1, max);
        this.healthUnits = maxHealth;
    }

    /**
     * Resets the tutorial practice engine and starts a new lesson.
     *
     * @param speed attack bar fill rate (0.1-0.15 typical)
     */
    public void resetLesson(double speed) {
        healthUnits = maxHealth;
        attackProgress = 0;
        attackSpeed = speed;
        typedIndex = 0;
        wrongKeyFeedbackRemainingSec = 0;
        frozen = false;
        breachJustHappened = false;
        clearJustHappened = false;
        fillWordQueue();
    }

    /**
     * Spawns a new word from the left side of the screen.
     *
     * @param speed attack bar fill rate
     */
    public void spawnWordFromLeft(double speed) {
        attackProgress = 0;
        attackSpeed = speed;
        typedIndex = 0;
        wrongKeyFeedbackRemainingSec = 0;
        breachJustHappened = false;
        clearJustHappened = false;
        fillWordQueue();
    }

    /**
     * Pauses or resumes the practice engine simulation.
     *
     * @param frozen true to pause, false to resume
     */
    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    /**
     * Checks if the practice engine is currently frozen (paused).
     *
     * @return true when frozen
     */
    public boolean isFrozen() {
        return frozen;
    }

    /**
     * Updates the practice simulation by the given time delta.
     *
     * @param deltaSec elapsed seconds since the last tick
     */
    public void tick(double deltaSec) {
        if (frozen || isGameOver()) {
            return;
        }
        if (wrongKeyFeedbackRemainingSec > 0) {
            wrongKeyFeedbackRemainingSec = Math.max(0, wrongKeyFeedbackRemainingSec - deltaSec);
        }
        attackProgress = Math.min(1.0, attackProgress + attackSpeed * deltaSec);
        if (attackProgress >= 1.0 - 1e-9) {
            onBreach();
        }
    }

    private void onBreach() {
        attackProgress = 0;
        healthUnits = Math.max(0, healthUnits - 1);
        typedIndex = 0;
        wrongKeyFeedbackRemainingSec = 0;
        breachJustHappened = true;
        fillWordQueue();
    }

    /**
     * Polls whether a breach event has occurred (read-once).
     *
     * @return true once per breach
     */
    public boolean pollBreachEvent() {
        if (!breachJustHappened) {
            return false;
        }
        breachJustHappened = false;
        return true;
    }

    /**
     * Polls whether a word was successfully cleared (read-once).
     *
     * @return true once per successful word neutralization
     */
    public boolean pollClearEvent() {
        if (!clearJustHappened) {
            return false;
        }
        clearJustHappened = false;
        return true;
    }

    /**
     * Processes a typed character during practice.
     *
     * @param c character typed by the player
     * @return true when the character matched the expected letter
     */
    public boolean handleTypedChar(char c) {
        if (frozen || currentWord == null || currentWord.isEmpty() || isGameOver()) {
            return false;
        }
        char expect = currentWord.charAt(typedIndex);
        if (Character.toLowerCase(c) == Character.toLowerCase(expect)) {
            wrongKeyFeedbackRemainingSec = 0;
            typedIndex++;
            if (typedIndex >= currentWord.length()) {
                neutralizeThreat();
            }
            return true;
        }
        wrongKeyFeedbackRemainingSec = 0.45;
        return false;
    }

    /**
     * Processes a backspace input during practice.
     */
    public void handleBackspace() {
        wrongKeyFeedbackRemainingSec = 0;
        if (typedIndex > 0) {
            typedIndex--;
        }
    }

    private void neutralizeThreat() {
        attackProgress = 0;
        typedIndex = 0;
        wrongKeyFeedbackRemainingSec = 0;
        clearJustHappened = true;
        shiftQueueAfterClear();
    }

    private void fillWordQueue() {
        currentWord = randomWord();
        wordNext = randomWord();
        wordAfter = randomWord();
    }

    private void shiftQueueAfterClear() {
        currentWord = wordNext;
        wordNext = wordAfter;
        wordAfter = randomWord();
    }

    private String randomWord() {
        return WORD_BANK[random.nextInt(WORD_BANK.length)];
    }

    /**
     * Checks if the practice session has ended (health depleted to 0).
     *
     * @return true when game is over
     */
    public boolean isGameOver() {
        return healthUnits <= 0;
    }

    /**
     * Returns the current health units remaining in this practice session.
     *
     * @return health unit count
     */
    public int getHealthUnits() {
        return healthUnits;
    }

    /**
     * Returns the maximum health units for this practice session.
     *
     * @return maximum health
     */
    public int getMaxHealth() {
        return maxHealth;
    }

    /**
     * Returns the system integrity as a normalized value (0.0-1.0).
     *
     * @return health units divided by maximum health
     */
    public double getSystemIntegrity() {
        return healthUnits / (double) maxHealth;
    }

    /**
     * Returns the word currently active and being typed.
     *
     * @return the current active word
     */
    public String getCurrentWord() {
        return currentWord;
    }

    /**
     * Converts the current practice state to a gameplay state for rendering.
     *
     * @return AttackLaneState representing the current word queue
     */
    public GameplayState.AttackLaneState toLaneState() {
        List<GameplayState.WordTargetState> chips = new ArrayList<>();
        if (currentWord != null) {
            chips.add(new GameplayState.WordTargetState(
                currentWord,
                attackProgress,
                typedIndex,
                wrongKeyFeedbackRemainingSec > 1e-9,
                true,
                ""));
        }
        if (wordNext != null) {
            chips.add(new GameplayState.WordTargetState(wordNext, 0.0, 0, false, false, ""));
        }
        if (wordAfter != null) {
            chips.add(new GameplayState.WordTargetState(wordAfter, 0.0, 0, false, false, ""));
        }
        return new GameplayState.AttackLaneState(1, attackProgress, true, chips, null, false);
    }
}
