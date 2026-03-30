package com.group24.app.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.group24.app.model.GameplayState;

/**
 * Self-contained practice simulation for the hands-on tutorial. Uses the same
 * strict left-to-right typing rules as endless mode (case-insensitive) but does not
 * modify {@link EndlessModeEngine}.
 * <p>
 * The active word advances toward the server (0 → 1). Additional words sit queued
 * on the left; after a clear, the next word becomes active and starts again from the left.
 * </p>
 */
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

    public void configureHealth(int max) {
        this.maxHealth = Math.max(1, max);
        this.healthUnits = maxHealth;
    }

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

    public void spawnWordFromLeft(double speed) {
        attackProgress = 0;
        attackSpeed = speed;
        typedIndex = 0;
        wrongKeyFeedbackRemainingSec = 0;
        breachJustHappened = false;
        clearJustHappened = false;
        fillWordQueue();
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    public boolean isFrozen() {
        return frozen;
    }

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

    public boolean pollBreachEvent() {
        if (!breachJustHappened) {
            return false;
        }
        breachJustHappened = false;
        return true;
    }

    public boolean pollClearEvent() {
        if (!clearJustHappened) {
            return false;
        }
        clearJustHappened = false;
        return true;
    }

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

    public boolean isGameOver() {
        return healthUnits <= 0;
    }

    public int getHealthUnits() {
        return healthUnits;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public double getSystemIntegrity() {
        return healthUnits / (double) maxHealth;
    }

    public String getCurrentWord() {
        return currentWord;
    }

    /**
     * Words for the lane: index 0 = active (typed), 1 = next, 2 = furthest queued (left on screen).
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
