/**
 * Core gameplay engine for typing-defense mechanics.
 *
 * <p>
 * Manages hostiles drifting toward the core, correct typing to neutralize them,
 * system integrity loss on breaches, and power-up mechanics. Supports both demo mode
 * with static spawns and mission mode with continuous spawning based on difficulty.
 * Pure Java implementation (no JavaFX) enables unit testing.
 *
 * <p>
 * This method was implemented with assistance from Claude Haiku 4.5.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

import com.group24.app.game.MissionCatalog;
import com.group24.app.game.MissionDefinition;
import com.group24.app.game.MissionDifficulty;
public final class BreachGameplayEngine {

    private static final long WPM_WINDOW_MS = 60_000L;
    private static final double SPAWN_INTERVAL_BASE_MS = 2500.0; // base interval for EASY difficulty
    private static final double WRONG_KEY_FLASH_SECONDS = 0.18;
    private static final double FREEZE_DURATION_SECONDS = 5.0;
    private static final double FREEZE_MAX_DURATION_SECONDS = 8.0;
    private static final double FREEZE_SPEED_MULTIPLIER = 0.50;
    private static final double INTEGRITY_PATCH_HEAL_AMOUNT = 0.40;
    private static final double MISSION_POWER_UP_CHANCE_MIN = 0.15;
    private static final double MISSION_POWER_UP_CHANCE_MAX = 0.23;
    private static final int MAX_ACTIVE_POWERED_WORDS = 2;
    private static final double HUD_EVENT_FLASH_SECONDS = 1.1;

    private final double moveSpeedPerSecond;
    private final double damagePerBreach;
    private final int pointsPerLetter;

    private double systemIntegrity;
    private int score;
    private int highScore;
    private final String levelLabel;
    private final int currentWave;
    private final int totalWaves;
    private final String threatLevel;
    private final List<String> powerUps;

    private final List<List<Hostile>> lanes;
    private int activeLaneIndex;
    private String typedBuffer = "";
    private String incorrectLettersBuffer = "";
    private Long typingTargetId;

    private boolean gameOver;
    private boolean paused;

    private final ArrayDeque<Long> wordCompletionTimestampsMs = new ArrayDeque<>();
    private final int initialHostileCount;

    private long nextHostileId = 1L;

    // Mission-mode fields (null in demo mode)
    private Double missionElapsedSeconds;
    private Double missionDurationSeconds;
    private double[] laneSpawnTimersMs; // countdown timer per lane, in milliseconds
    private double[] laneSpawnIntervalMs; // base spawn interval per lane, based on difficulty
    private Set<String> usedWords; // words already spawned in this mission
    private List<String> availableWords; // word pool for continuous spawning
    private List<MissionDifficulty> missionLaneDifficulties;
    private int maxHostilesOnScreen;
    private double wrongKeyFlashRemainingSec;
    private Integer missionNumber;
    private boolean missionCompleted;

    // Power-up runtime state.
    private final Random powerUpRandom = new Random();
    private double activeFreezeSeconds;
    private double powerSpawnCooldownSeconds;
    private int activePoweredWordCount;
    private GameplayState.PowerUpHudEvent lastPowerUpHudEvent;
    private double powerUpHudEventRemainingSeconds;
    private PowerUpType lastSpawnedPowerUpType;

    // Typing statistics counters
    private int totalCharactersTyped;
    private int totalMistakes;
    private int totalWordsNeutralized;

    private static final class Hostile {
        final long id;
        final String word;
        final PowerUpType powerUpType;
        double x;

        Hostile(long id, String word, double x, PowerUpType powerUpType) {
            this.id = id;
            this.word = word;
            this.x = x;
            this.powerUpType = powerUpType;
        }
    }

    /**
     * Creates a new gameplay engine in demo mode with static word spawns.
     *
     * <p>
     * Initializes all game state including lanes, hostiles, and scoring. All parameters
     * must be validated; invalid values throw IllegalArgumentException. Mission-mode fields
     * are left null in this constructor.
     *
     * <p>
     * This method was implemented with assistance from Claude Haiku 4.5.
     *
     * @param systemIntegrity starting integrity value (0.0 to 1.0)
     * @param score current score
     * @param highScore highest score achieved
     * @param levelLabel descriptive label for the level
     * @param currentWave current wave number
     * @param totalWaves total number of waves
     * @param threatLevel threat classification (LOW, MEDIUM, HIGH)
     * @param powerUps list of available power-up types
     * @param moveSpeedPerSecond how fast hostiles move per lane (0.0 to 1.0 span per second)
     * @param damagePerBreach system integrity loss when hostile reaches core
     * @param pointsPerLetter points awarded per letter typed correctly
     * @param laneSpawns initial word placement in each lane
     * @throws IllegalArgumentException if systemIntegrity is outside [0, 1] or speeds are not positive
     */
    public BreachGameplayEngine(
        double systemIntegrity,
        int score,
        int highScore,
        String levelLabel,
        int currentWave,
        int totalWaves,
        String threatLevel,
        List<String> powerUps,
        double moveSpeedPerSecond,
        double damagePerBreach,
        int pointsPerLetter,
        List<List<LaneWordSpawn>> laneSpawns
    ) {
        if (systemIntegrity < 0 || systemIntegrity > 1) {
            throw new IllegalArgumentException("systemIntegrity must be in [0,1]");
        }
        if (moveSpeedPerSecond <= 0) {
            throw new IllegalArgumentException("moveSpeedPerSecond must be positive");
        }
        if (damagePerBreach <= 0) {
            throw new IllegalArgumentException("damagePerBreach must be positive");
        }
        this.systemIntegrity = systemIntegrity;
        this.score = score;
        this.highScore = Math.max(highScore, score);
        this.levelLabel = Objects.requireNonNull(levelLabel);
        this.currentWave = currentWave;
        this.totalWaves = totalWaves;
        this.threatLevel = Objects.requireNonNull(threatLevel);
        this.powerUps = List.copyOf(powerUps);
        this.moveSpeedPerSecond = moveSpeedPerSecond;
        this.damagePerBreach = damagePerBreach;
        this.pointsPerLetter = pointsPerLetter;

        List<List<Hostile>> built = new ArrayList<>();
        int count = 0;
        for (List<LaneWordSpawn> spawns : laneSpawns) {
            List<Hostile> lane = new ArrayList<>();
            for (LaneWordSpawn s : spawns) {
                lane.add(new Hostile(nextHostileId++, s.word(), clamp01(s.startPosition()), null));
                count++;
            }
            built.add(lane);
        }
        this.lanes = built;
        this.initialHostileCount = Math.max(1, count);
        this.activeLaneIndex = 0;
        this.typingTargetId = null;

        // Mission fields remain null for demo mode
        this.missionElapsedSeconds = null;
        this.missionDurationSeconds = null;
        this.laneSpawnTimersMs = null;
        this.laneSpawnIntervalMs = null;
        this.usedWords = null;
        this.availableWords = null;
        this.missionLaneDifficulties = null;
        this.maxHostilesOnScreen = Integer.MAX_VALUE;
        this.wrongKeyFlashRemainingSec = 0.0;
        this.missionNumber = null;
        this.missionCompleted = false;
        this.activeFreezeSeconds = 0.0;
        this.powerSpawnCooldownSeconds = 0.0;
        this.activePoweredWordCount = 0;
        this.lastPowerUpHudEvent = null;
        this.powerUpHudEventRemainingSeconds = 0.0;
        this.lastSpawnedPowerUpType = null;
    }

    /**
     * Creates gameplay engine in mission mode with continuous spawning per lane.
     *
     * <p>
     * Initializes mission-specific state including spawn timers, word pools, and lane
     * difficulties. Spawn intervals are pre-calculated based on difficulty multipliers.
     * This constructor is private; use fromMissionDefinition() factory instead.
     *
     * <p>
     * This method was implemented with assistance from Claude Haiku 4.5.
     *
     * @param systemIntegrity starting integrity (typically 1.0 for missions)
     * @param initialLanes empty lanes ready for continuous spawning
     * @param laneDifficulties difficulty settings per lane
     * @param moveSpeedPerSecond hostile movement speed
     * @param damagePerBreach integrity loss on breach
     * @param pointsPerLetter score per letter typed
     * @param missionDuration duration in seconds
     * @param availableWords complete word pool for mission
     * @param missionOperationTitle display name for the mission
     */
    private BreachGameplayEngine(
        double systemIntegrity,
        List<List<Hostile>> initialLanes,
        List<MissionDifficulty> laneDifficulties,
        double moveSpeedPerSecond,
        double damagePerBreach,
        int pointsPerLetter,
        int missionDuration,
        List<String> availableWords,
        String missionOperationTitle
    ) {
        this.systemIntegrity = systemIntegrity;
        this.score = 0;
        this.highScore = 0;
        this.levelLabel = Objects.requireNonNull(missionOperationTitle);
        this.currentWave = 1;
        this.totalWaves = 1;
        this.threatLevel = "MISSION";
        this.powerUps = List.of();
        this.moveSpeedPerSecond = moveSpeedPerSecond;
        this.damagePerBreach = damagePerBreach;
        this.pointsPerLetter = pointsPerLetter;
        this.lanes = initialLanes;
        this.initialHostileCount = 1;
        this.activeLaneIndex = 0;
        this.typingTargetId = null;

        // Mission-specific initialization
        this.missionElapsedSeconds = 0.0;
        this.missionDurationSeconds = (double) missionDuration;
        this.laneSpawnTimersMs = new double[laneDifficulties.size()];
        this.laneSpawnIntervalMs = new double[laneDifficulties.size()];
        this.usedWords = new HashSet<>();
        this.availableWords = new ArrayList<>(availableWords);
        this.missionLaneDifficulties = List.copyOf(laneDifficulties);
        this.maxHostilesOnScreen = calculateMaxHostilesForLaneCount(laneDifficulties.size());
        Collections.shuffle(this.availableWords);

        // Pre-calculate spawn intervals based on difficulty multipliers.
        for (int i = 0; i < laneDifficulties.size(); i++) {
            double multiplier = laneDifficulties.get(i).getSpeedMultiplierVsLow();
            this.laneSpawnIntervalMs[i] = SPAWN_INTERVAL_BASE_MS / multiplier;
        }
        // Stagger initial lane timers so multi-lane missions do not burst all lanes at once.
        for (int i = 0; i < laneDifficulties.size(); i++) {
            if (i == 0) {
                // Keep one lane immediate so the mission still starts instantly.
                this.laneSpawnTimersMs[i] = 0.0;
            } else {
                this.laneSpawnTimersMs[i] = initialStaggerOffsetMs(i, laneDifficulties.size());
            }
        }
        this.wrongKeyFlashRemainingSec = 0.0;
        this.missionNumber = null;
        this.missionCompleted = false;
        this.activeFreezeSeconds = 0.0;
        this.powerSpawnCooldownSeconds = 0.0;
        this.activePoweredWordCount = 0;
        this.lastPowerUpHudEvent = null;
        this.powerUpHudEventRemainingSeconds = 0.0;
        this.lastSpawnedPowerUpType = null;
    }

    /**
     * Factory method to create a mission-mode engine with continuous spawning.
     *
     * <p>
     * Prepares a gameplay engine for mission-based play with per-lane spawning
     * according to difficulty settings. Empty lanes are initialized and populated
     * continuously during tick() calls.
     *
     * <p>
     * This method was implemented with assistance from Claude Haiku 4.5.
     *
     * @param mission mission definition containing lane count, difficulties, and duration
     * @param availableWords complete word pool to draw from (must not be empty)
     * @return engine ready for mission gameplay
     * @throws IllegalArgumentException if mission is null or availableWords is empty
     */
    public static BreachGameplayEngine fromMissionDefinition(
        MissionDefinition mission,
        List<String> availableWords
    ) {
        if (mission == null) {
            throw new IllegalArgumentException("mission cannot be null");
        }
        if (availableWords == null || availableWords.isEmpty()) {
            throw new IllegalArgumentException("availableWords must not be null or empty");
        }

        // Initialize empty lanes for mission mode (words spawn continuously during tick)
        List<List<Hostile>> initialLanes = new ArrayList<>();
        for (int i = 0; i < mission.laneCount(); i++) {
            initialLanes.add(new ArrayList<>());
        }

        return new BreachGameplayEngine(
            1.00,        // start with high integrity for mission
            initialLanes,
            mission.laneDifficulties(),
            0.10,        // moderate move speed
            0.10,        // modest breach damage
            50,          // points per letter
            mission.durationSeconds(),
            availableWords,
            mission.operationName()
        ).withMissionNumber(mission.missionNumber());
    }

    private BreachGameplayEngine withMissionNumber(int missionNumber) {
        this.missionNumber = missionNumber;
        return this;
    }

    /**
     * Record for initial word placement in a lane.
     *
     * @param word the word to place
     * @param startPosition starting horizontal position (0.0 to 1.0)
     */
    public record LaneWordSpawn(String word, double startPosition) {
        public LaneWordSpawn {
            word = Objects.requireNonNull(word);
        }
    }

    /**
     * Factory method for preset Round 1 difficulty.
     *
     * <p>
     * Creates a demo-mode engine with Round 1 parameters including one lane,
     * moderate difficulty, and standard word list.
     *
     * @return new BreachGameplayEngine configured for Round 1
     */
    public static BreachGameplayEngine roundOneDefaults() {
        return new BreachGameplayEngine(
            0.92,
            1850,
            8420,
            "ROUND 1",
            1,
            3,
            "LOW",
            List.of("SHIELD", "BOOST"),
            0.09,
            0.06,
            50,
            List.of(
                List.of(
                    new LaneWordSpawn("encryption", 0.0),
                    new LaneWordSpawn("password", 0.14),
                    new LaneWordSpawn("protocol", 0.28)
                )
            )
        );
    }

    /**
     * Factory method for preset Round 3 difficulty.
     *
     * <p>
     * Creates a demo-mode engine with Round 3 parameters including three lanes,
     * high difficulty, and multiple words per lane.
     *
     * @return new BreachGameplayEngine configured for Round 3
     */
    public static BreachGameplayEngine threeLaneDefaults() {
        return new BreachGameplayEngine(
            0.48,
            12940,
            18760,
            "ROUND 3",
            3,
            3,
            "HIGH",
            List.of("PURGE", "SCRAMBLE", "OVERCLOCK"),
            0.11,
            0.08,
            60,
            List.of(
                List.of(
                    new LaneWordSpawn("encryption", 0.06),
                    new LaneWordSpawn("phishing", 0.20)
                ),
                List.of(
                    new LaneWordSpawn("database", 0.0),
                    new LaneWordSpawn("malware", 0.11),
                    new LaneWordSpawn("exploit", 0.24)
                ),
                List.of(
                    new LaneWordSpawn("authentication", 0.08),
                    new LaneWordSpawn("firewall", 0.22)
                )
            )
        );
    }

    /**
     * Sets the paused state of the game.
     *
     * <p>
     * When paused, tick() calls are ignored and no game progression occurs.
     *
     * @param paused true to pause, false to resume
     */
    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    /**
     * Gets the current paused state.
     *
     * @return true if game is paused
     */
    public boolean isPaused() {
        return paused;
    }

    /**
     * Checks if the game has ended.
     *
     * @return true if game over condition reached
     */
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Gets the current system integrity level.
     *
     * @return integrity value from 0.0 to 1.0
     */
    public double getSystemIntegrity() {
        return systemIntegrity;
    }

    /**
     * Gets the zero-based index of the active input lane.
     *
     * @return active lane index
     */
    public int getActiveLaneIndex() {
        return activeLaneIndex;
    }

    /**
     * Cycles input focus to the next lane.
     *
     * <p>
     * Wraps around from the last lane to the first. Clears typing buffer and target.
     */
    public void cycleActiveLane() {
        if (lanes.isEmpty()) {
            return;
        }
        activeLaneIndex = (activeLaneIndex + 1) % lanes.size();
        typedBuffer = "";
        typingTargetId = null;
    }

    /**
     * Advances the game simulation by the given time interval.
     *
     * <p>
     * Updates hostile positions, spawns new words (mission mode), applies power-up effects,
     * and detects game-over conditions. Respects paused and gameOver flags. This method
     * was implemented with assistance from Claude Haiku 4.5.
     *
     * @param deltaSeconds elapsed time since last call (seconds)
     * @param nowMillis current system time in milliseconds for WPM calculations
     */
    public void tick(double deltaSeconds, long nowMillis) {
        if (paused || gameOver || deltaSeconds <= 0) {
            return;
        }

        wrongKeyFlashRemainingSec = Math.max(0.0, wrongKeyFlashRemainingSec - deltaSeconds);
        updatePowerUpTimers(deltaSeconds);

        // Track mission elapsed time if in mission mode
        if (missionElapsedSeconds != null) {
            missionElapsedSeconds += deltaSeconds;

            // Check mission expiration
            if (missionElapsedSeconds >= missionDurationSeconds) {
                missionElapsedSeconds = missionDurationSeconds;
                missionCompleted = systemIntegrity > 0;
                gameOver = true;
                return;
            }

            // Continuous spawn logic for each lane
            spawnWordsForMission(deltaSeconds);
        }

        pruneWpmWindow(nowMillis);
        double speedMultiplier = activeFreezeSeconds > 1e-9 ? FREEZE_SPEED_MULTIPLIER : 1.0;
        double step = moveSpeedPerSecond * speedMultiplier * deltaSeconds;
        for (List<Hostile> lane : lanes) {
            List<Hostile> breached = new ArrayList<>();
            for (Hostile h : lane) {
                h.x = Math.min(1.0, h.x + step);
                if (h.x >= 1.0) {
                    breached.add(h);
                }
            }
            for (Hostile h : breached) {
                applyBreach(h, lane);
            }
        }
        if (systemIntegrity <= 0) {
            systemIntegrity = 0;
            gameOver = true;
        }
    }

    /**
     * Spawns new words for each lane in mission mode based on spawn timers.
     *
     * <p>
     * Enforces maximum hostile limits, selects words matching lane difficulty,
     * and avoids duplicate starting letters. Applies power-up randomly. This method
     * was implemented with assistance from Claude Haiku 4.5.
     *
     * @param deltaSeconds elapsed time since last call (seconds)
     */
    private void spawnWordsForMission(double deltaSeconds) {
        if (laneSpawnTimersMs == null || usedWords == null || availableWords == null) {
            return;
        }

        double deltaMsec = deltaSeconds * 1000.0;

        for (int laneIndex = 0; laneIndex < laneSpawnTimersMs.length; laneIndex++) {
            laneSpawnTimersMs[laneIndex] -= deltaMsec;

            while (laneSpawnTimersMs[laneIndex] <= 0) {
                // Check if we've hit the max hostiles limit before spawning.
                int currentHostileCount = countHostiles();
                if (currentHostileCount >= maxHostilesOnScreen) {
                    // At capacity; skip spawn for now and reset timer.
                    laneSpawnTimersMs[laneIndex] += laneSpawnIntervalMs[laneIndex];
                    break;
                }
                
                // Pick a word that matches lane difficulty word-length bounds when possible.
                MissionDifficulty laneDifficulty = missionLaneDifficulties != null
                    ? missionLaneDifficulties.get(laneIndex)
                    : MissionDifficulty.EASY;
                
                // Get all initial letters of words currently on screen across all lanes.
                Set<Character> blockedInitials = activeInitialLettersOnScreen();
                String nextWord = findUnusedWordForDifficulty(laneDifficulty, blockedInitials);
                if (nextWord != null) {
                    List<Hostile> lane = lanes.get(laneIndex);
                    PowerUpType powerUpType = rollMissionPowerUpType();
                    // Spawn at position 0.0 (far left, plenty of time to type)
                    lane.add(new Hostile(nextHostileId++, nextWord, 0.0, powerUpType));
                    if (powerUpType != null) {
                        activePoweredWordCount++;
                    }
                    usedWords.add(nextWord);
                    // Reset timer for next spawn
                    laneSpawnTimersMs[laneIndex] += laneSpawnIntervalMs[laneIndex];
                } else {
                    // No more words available; pause this lane's spawning
                    laneSpawnTimersMs[laneIndex] = laneSpawnIntervalMs[laneIndex];
                    break;
                }
            }
        }
    }

    /**
     * Calculates initial spawn delay for a lane to prevent synchronized bursts.
     *
     * <p>
     * Spreads first spawns across 70% of the base spawn interval.
     *
     * @param laneIndex zero-based lane number
     * @param laneCount total number of lanes
     * @return stagger delay in milliseconds
     */
    private double initialStaggerOffsetMs(int laneIndex, int laneCount) {
        if (laneIndex <= 0 || laneCount <= 1) {
            return 0.0;
        }
        // Spread offsets over roughly the first 70% of the base interval to avoid synchronized bursts.
        double spreadFraction = 0.70;
        double normalized = laneIndex / (double) laneCount;
        return SPAWN_INTERVAL_BASE_MS * spreadFraction * normalized;
    }

    /**
     * Finds an unused word matching lane difficulty word-length bounds.
     *
     * <p>
     * Avoids words starting with letters already on screen. Falls back to closest
     * unused length if no exact-range word available. This method was implemented
     * with assistance from Claude Haiku 4.5.
     *
     * @param difficulty lane difficulty setting
     * @param blockedInitials starting letters already in use on screen
     * @return next word to spawn, or null if none available
     */
    private String findUnusedWordForDifficulty(MissionDifficulty difficulty, Set<Character> blockedInitials) {
        int minLen = difficulty.getMinWordLength();
        int maxLen = difficulty.getMaxWordLength();

        for (String word : availableWords) {
            if (usedWords.contains(word)) {
                continue;
            }
            // Skip words whose first letter is already on screen.
            if (!word.isEmpty() && blockedInitials.contains(Character.toLowerCase(word.charAt(0)))) {
                continue;
            }
            int len = word.length();
            if (len >= minLen && len <= maxLen) {
                return word;
            }
        }

        String closest = null;
        int closestDistance = Integer.MAX_VALUE;
        for (String word : availableWords) {
            if (usedWords.contains(word)) {
                continue;
            }
            // Skip words whose first letter is already on screen.
            if (!word.isEmpty() && blockedInitials.contains(Character.toLowerCase(word.charAt(0)))) {
                continue;
            }
            int distance = wordLengthDistanceFromRange(word.length(), minLen, maxLen);
            if (distance < closestDistance) {
                closestDistance = distance;
                closest = word;
            }
        }
        return closest;
    }

    /**
     * Calculates the distance between word length and target range.
     *
     * @param length checked word length
     * @param minLen minimum range length
     * @param maxLen maximum range length
     * @return distance from range (0 if within range)
     */
    private int wordLengthDistanceFromRange(int length, int minLen, int maxLen) {
        if (length < minLen) {
            return minLen - length;
        }
        if (length > maxLen) {
            return length - maxLen;
        }
        return 0;
    }

    /**
     * Applies damage when a hostile reaches the core.
     *
     * @param hostile the breaching hostile
     * @param lane the lane containing the hostile
     */
    private void applyBreach(Hostile hostile, List<Hostile> lane) {
        removeHostileFromLane(lane, hostile);
        systemIntegrity = Math.max(0, systemIntegrity - damagePerBreach);
    }

    /**
     * Handles backspace key input.
     *
     * <p>
     * Removes the last typed character from the buffer, prioritizing incorrect
     * characters. Clears typing target when all buffers empty.
     */
    public void onBackspace() {
        if (paused || gameOver) {
            return;
        }
        if (!incorrectLettersBuffer.isEmpty()) {
            incorrectLettersBuffer = incorrectLettersBuffer.substring(0, incorrectLettersBuffer.length() - 1);
            return;
        }
        if (typedBuffer.isEmpty()) {
            return;
        }
        typedBuffer = typedBuffer.substring(0, typedBuffer.length() - 1);
        if (typedBuffer.isEmpty() && incorrectLettersBuffer.isEmpty()) {
            typingTargetId = null;
        }
    }

    /**
     * Handles a typed Unicode character for typing-based word neutralization.
     *
     * <p>
     * Processes letters and digits. Finds or switches targets based on prefix matches,
     * tracks mistakes, and triggers word neutralization on completion. This method
     * was implemented with assistance from Claude Haiku 4.5.
     *
     * @param ch single character typed (control characters are ignored)
     */
    public void onCharacterTyped(String ch) {
        if (paused || gameOver || ch == null || ch.isEmpty()) {
            return;
        }
        if (ch.length() != 1) {
            return;
        }
        char c = ch.charAt(0);
        if (Character.isISOControl(c)) {
            return;
        }
        char lowerTyped = Character.toLowerCase(c);
        String nextPrefix = (typedBuffer + lowerTyped).toLowerCase(Locale.ROOT);
        totalCharactersTyped++;

        if (!incorrectLettersBuffer.isEmpty()) {
            incorrectLettersBuffer += c;
            totalMistakes++;
            wrongKeyFlashRemainingSec = WRONG_KEY_FLASH_SECONDS;
            return;
        }

        Hostile target = currentTypingTarget();
        if (typedBuffer.isEmpty()) {
            target = findBestTargetForPrefix(nextPrefix);
            if (target != null) {
                typingTargetId = target.id;
                int targetLane = findLaneIndexByHostileId(target.id);
                if (targetLane >= 0) {
                    activeLaneIndex = targetLane;
                }
                typedBuffer = nextPrefix;
                incorrectLettersBuffer = "";
                wrongKeyFlashRemainingSec = 0.0;
                if (typedBuffer.equalsIgnoreCase(target.word)) {
                    neutralize(target);
                }
                return;
            }
            incorrectLettersBuffer += c;
            totalMistakes++;
            wrongKeyFlashRemainingSec = WRONG_KEY_FLASH_SECONDS;
            return;
        } else if (target != null && target.word.toLowerCase(Locale.ROOT).startsWith(nextPrefix)) {
            typedBuffer = nextPrefix;
            incorrectLettersBuffer = "";
            wrongKeyFlashRemainingSec = 0.0;
            if (typedBuffer.equalsIgnoreCase(target.word)) {
                neutralize(target);
            }
        } else {
            incorrectLettersBuffer += c;
            totalMistakes++;
            wrongKeyFlashRemainingSec = WRONG_KEY_FLASH_SECONDS;
        }
    }

    /**
     * Neutralizes a word and applies its effects.
     *
     * <p>
     * Removes hostile from lane, updates score, clears typing state, records completion
     * time for WPM calculation, and applies power-up if present. This method was
     * implemented with assistance from Claude Haiku 4.5.
     *
     * @param hostile the word to neutralize
     */
    private void neutralize(Hostile hostile) {
        boolean removed = false;
        for (List<Hostile> lane : lanes) {
            if (removeHostileFromLane(lane, hostile)) {
                removed = true;
                break;
            }
        }
        if (!removed) {
            return;
        }
        typedBuffer = "";
        incorrectLettersBuffer = "";
        typingTargetId = null;
        score += hostile.word.length() * pointsPerLetter;
        highScore = Math.max(highScore, score);
        totalWordsNeutralized++;
        long now = System.currentTimeMillis();
        wordCompletionTimestampsMs.addLast(now);
        pruneWpmWindow(now);

        if (hostile.powerUpType != null) {
            applyPowerUpEffect(hostile.powerUpType);
        }
    }

    /**
     * Updates active power-up timer counters.
     *
     * @param deltaSeconds elapsed time since last call (seconds)
     */
    private void updatePowerUpTimers(double deltaSeconds) {
        activeFreezeSeconds = Math.max(0.0, activeFreezeSeconds - deltaSeconds);
        powerSpawnCooldownSeconds = Math.max(0.0, powerSpawnCooldownSeconds - deltaSeconds);
        if (lastPowerUpHudEvent != null) {
            powerUpHudEventRemainingSeconds = Math.max(0.0, powerUpHudEventRemainingSeconds - deltaSeconds);
            if (powerUpHudEventRemainingSeconds <= 1e-9) {
                lastPowerUpHudEvent = null;
            }
        }
    }

    /**
     * Removes a hostile from its lane and clears typing state if it was targeted.
     *
     * @param lane the lane to remove from
     * @param hostile the hostile to remove
     * @return true if removal succeeded
     */
    private boolean removeHostileFromLane(List<Hostile> lane, Hostile hostile) {
        if (!lane.remove(hostile)) {
            return false;
        }
        if (hostile.powerUpType != null) {
            activePoweredWordCount = Math.max(0, activePoweredWordCount - 1);
        }
        if (typingTargetId != null && typingTargetId == hostile.id) {
            typedBuffer = "";
            incorrectLettersBuffer = "";
            typingTargetId = null;
        }
        return true;
    }

    /**
     * Generates a power-up type for mission spawning based on difficulty and limits.
     *
     * <p>
     * Checks mission mode, active limits, cooldown, and spawn chance. Uses weighted
     * distribution with prevention of consecutive identical types. This method was
     * implemented with assistance from Claude Haiku 4.5.
     *
     * @return power-up type or null if none should spawn
     */
    private PowerUpType rollMissionPowerUpType() {
        if (!isMissionMode()) {
            return null;
        }
        if (activePoweredWordCount >= MAX_ACTIVE_POWERED_WORDS) {
            return null;
        }
        if (powerSpawnCooldownSeconds > 1e-9) {
            return null;
        }
        double chance = missionPowerUpSpawnChance();
        if (powerUpRandom.nextDouble() >= chance) {
            return null;
        }

        // Weighted distribution: Freeze appears most often, Firewall least often.
        PowerUpType selected = weightedPowerUpRoll(powerUpRandom.nextDouble());

        // Prevent consecutive identical power-up assignments.
        if (lastSpawnedPowerUpType != null && selected == lastSpawnedPowerUpType) {
            selected = weightedPowerUpRollExcluding(lastSpawnedPowerUpType, powerUpRandom.nextDouble());
        }

        lastSpawnedPowerUpType = selected;
        return selected;
    }

    /**
     * Rolls power-up type using weighted distribution.
     *
     * @param roll random value 0.0 to 1.0
     * @return selected power-up type
     */
    private PowerUpType weightedPowerUpRoll(double roll) {
        if (roll < 0.45) {
            return PowerUpType.FREEZE;
        }
        if (roll < 0.65) {
            return PowerUpType.FIREWALL_BURST;
        }
        return PowerUpType.INTEGRITY_PATCH;
    }

    /**
     * Rolls power-up type excluding one option with re-normalized weights.
     *
     * @param excluded power-up type to exclude
     * @param roll random value 0.0 to 1.0
     * @return selected power-up type (not excluded)
     */
    private PowerUpType weightedPowerUpRollExcluding(PowerUpType excluded, double roll) {
        if (excluded == PowerUpType.FREEZE) {
            // Re-normalized from FIREWALL_BURST (0.20) and INTEGRITY_PATCH (0.35)
            return roll < (0.20 / 0.55) ? PowerUpType.FIREWALL_BURST : PowerUpType.INTEGRITY_PATCH;
        }
        if (excluded == PowerUpType.FIREWALL_BURST) {
            // Re-normalized from FREEZE (0.45) and INTEGRITY_PATCH (0.35)
            return roll < (0.45 / 0.80) ? PowerUpType.FREEZE : PowerUpType.INTEGRITY_PATCH;
        }
        // Re-normalized from FREEZE (0.45) and FIREWALL_BURST (0.20)
        return roll < (0.45 / 0.65) ? PowerUpType.FREEZE : PowerUpType.FIREWALL_BURST;
    }

    /**
     * Calculates power-up spawn probability based on mission number.
     *
     * @return spawn chance between MIN and MAX constants
     */
    private double missionPowerUpSpawnChance() {
        int missionIdx = missionNumber == null ? 1 : missionNumber;
        int clampedMission = Math.max(1, Math.min(10, missionIdx));
        double t = (clampedMission - 1) / 9.0;
        return MISSION_POWER_UP_CHANCE_MIN + t * (MISSION_POWER_UP_CHANCE_MAX - MISSION_POWER_UP_CHANCE_MIN);
    }

    /**
     * Applies the specified power-up effect to gameplay.
     *
     * @param type the power-up type effect to apply
     */
    private void applyPowerUpEffect(PowerUpType type) {
        switch (type) {
            case FREEZE -> applyFreezeEffect();
            case FIREWALL_BURST -> applyFirewallBurstEffect();
            case INTEGRITY_PATCH -> applyIntegrityPatchEffect();
            default -> {
            }
        }
    }

    /**
     * Applies freeze power-up effect to slow all hostiles.
     */
    private void applyFreezeEffect() {
        activeFreezeSeconds = Math.min(
            FREEZE_MAX_DURATION_SECONDS,
            Math.max(activeFreezeSeconds, FREEZE_DURATION_SECONDS)
        );
        publishHudEvent(PowerUpType.FREEZE, "FREEZE ACTIVE", activeFreezeSeconds);
    }

    /**
     * Applies firewall burst power-up to eliminate the frontmost hostile per lane.
     */
    private void applyFirewallBurstEffect() {
        List<Hostile> frontMostPerLane = new ArrayList<>();
        List<List<Hostile>> ownerLanes = new ArrayList<>();

        for (List<Hostile> lane : lanes) {
            Hostile frontMost = lane.stream()
                .filter(h -> h.x < 1.0)
                .max(Comparator.comparingDouble(h -> h.x))
                .orElse(null);
            if (frontMost != null) {
                frontMostPerLane.add(frontMost);
                ownerLanes.add(lane);
            }
        }

        for (int i = 0; i < frontMostPerLane.size(); i++) {
            removeHostileFromLane(ownerLanes.get(i), frontMostPerLane.get(i));
        }

        // Burst can invalidate active typing context across lanes in one frame.
        typedBuffer = "";
        incorrectLettersBuffer = "";
        typingTargetId = null;

        publishHudEvent(PowerUpType.FIREWALL_BURST, "FIREWALL BURST", HUD_EVENT_FLASH_SECONDS);
    }

    /**
     * Applies integrity patch power-up to restore system health.
     */
    private void applyIntegrityPatchEffect() {
        systemIntegrity = Math.min(1.0, systemIntegrity + INTEGRITY_PATCH_HEAL_AMOUNT);
        publishHudEvent(PowerUpType.INTEGRITY_PATCH, "INTEGRITY PATCH", HUD_EVENT_FLASH_SECONDS);
    }

    /**
     * Publishes a power-up event for HUD display.
     *
     * @param type power-up type
     * @param message display message
     * @param secondsRemaining duration to display in seconds
     */
    private void publishHudEvent(PowerUpType type, String message, double secondsRemaining) {
        double normalizedDuration = Math.max(0.0, secondsRemaining);
        lastPowerUpHudEvent = new GameplayState.PowerUpHudEvent(type, message, normalizedDuration);
        powerUpHudEventRemainingSeconds = normalizedDuration;
    }

    /**
     * Removes word completion timestamps outside the WPM calculation window.
     *
     * @param nowMillis current time in milliseconds
     */
    private void pruneWpmWindow(long nowMillis) {
        while (!wordCompletionTimestampsMs.isEmpty()
            && nowMillis - wordCompletionTimestampsMs.peekFirst() > WPM_WINDOW_MS) {
            wordCompletionTimestampsMs.removeFirst();
        }
    }

    /**
     * Computes current words-per-minute based on recent completions.
     *
     * @param nowMillis current time in milliseconds
     * @return WPM value
     */
    private int computeWpm(long nowMillis) {
        pruneWpmWindow(nowMillis);
        return wordCompletionTimestampsMs.size();
    }

    /**
     * Gets the hostile currently being typed at.
     *
     * <p>
     * Returns the tracked target if valid, otherwise returns the frontmost non-breached
     * hostile in the active lane.
     *
     * @return the target hostile or null if none available
     */
    private Hostile currentTypingTarget() {
        if (typingTargetId != null) {
            Hostile byId = findHostileById(typingTargetId);
            if (byId != null) {
                return byId;
            }
            typingTargetId = null;
            typedBuffer = "";
            incorrectLettersBuffer = "";
        }
        if (activeLaneIndex < 0 || activeLaneIndex >= lanes.size()) {
            return null;
        }
        List<Hostile> lane = lanes.get(activeLaneIndex);
        return lane.stream()
            .filter(h -> h.x < 1.0)
            .max(Comparator.comparingDouble(h -> h.x))
            .orElse(null);
    }

    /**
     * Finds a hostile by ID in all lanes (non-breached only).
     *
     * @param hostileId unique hostile identifier
     * @return the hostile or null if not found or already breached
     */
    private Hostile findHostileById(long hostileId) {
        for (List<Hostile> lane : lanes) {
            for (Hostile hostile : lane) {
                if (hostile.id == hostileId && hostile.x < 1.0) {
                    return hostile;
                }
            }
        }
        return null;
    }

    /**
     * Finds the zero-based lane index containing a specific hostile.
     *
     * @param hostileId unique hostile identifier
     * @return lane index or -1 if not found
     */
    private int findLaneIndexByHostileId(long hostileId) {
        for (int laneIdx = 0; laneIdx < lanes.size(); laneIdx++) {
            for (Hostile hostile : lanes.get(laneIdx)) {
                if (hostile.id == hostileId) {
                    return laneIdx;
                }
            }
        }
        return -1;
    }

    /**
     * Finds the best hostile matching a typed prefix.
     *
     * <p>
     * Prioritizes hostiles closest to the core (highest x value), breaking ties
     * by lowest lane index. Returns null if no match found.
     *
     * @param prefixLower typed prefix in lowercase
     * @return best matching hostile or null
     */
    private Hostile findBestTargetForPrefix(String prefixLower) {
        Hostile best = null;
        int bestLane = Integer.MAX_VALUE;
        for (int laneIdx = 0; laneIdx < lanes.size(); laneIdx++) {
            for (Hostile hostile : lanes.get(laneIdx)) {
                if (hostile.x >= 1.0) {
                    continue;
                }
                if (!hostile.word.toLowerCase(Locale.ROOT).startsWith(prefixLower)) {
                    continue;
                }
                if (best == null || hostile.x > best.x || (hostile.x == best.x && laneIdx < bestLane)) {
                    best = hostile;
                    bestLane = laneIdx;
                }
            }
        }
        return best;
    }

    /**
     * Creates an immutable gameplay state snapshot for HUD and view rendering.
     *
     * <p>
     * Generates lane states, word positions, highlight ranges, power-up effects,
     * and mission progress. This method was implemented with assistance from
     * Claude Haiku 4.5.
     *
     * @param nowMillis current time in milliseconds
     * @return snapshot of current gameplay state
     */
    public GameplayState toGameplayState(long nowMillis) {
        pruneWpmWindow(nowMillis);
        int remaining = countHostiles();
        double waveProgress = 1.0 - (remaining / (double) initialHostileCount);
        waveProgress = Math.max(0, Math.min(1, waveProgress));

        List<GameplayState.AttackLaneState> laneStates = new ArrayList<>();
        Hostile typingTarget = currentTypingTarget();
        for (int i = 0; i < lanes.size(); i++) {
            List<Hostile> lane = lanes.get(i);
            double maxX = lane.stream().mapToDouble(h -> h.x).max().orElse(0);
            boolean active = i == activeLaneIndex;
            List<GameplayState.WordTargetState> chips = new ArrayList<>();
            for (Hostile h : lane) {
                int highlight = 0;
                boolean wrongFlash = false;
                boolean strictHighlight = missionElapsedSeconds != null;
                if (active && typingTarget != null && h.id == typingTarget.id) {
                    highlight = Math.min(typedBuffer.length(), h.word.length());
                    wrongFlash = wrongKeyFlashRemainingSec > 1e-9;
                }
                String incorrectChain = active && typingTarget != null && h.id == typingTarget.id
                    ? incorrectLettersBuffer
                    : "";
                chips.add(new GameplayState.WordTargetState(
                    h.word,
                    h.x,
                    highlight,
                    wrongFlash,
                    strictHighlight,
                    incorrectChain,
                    h.powerUpType
                ));
            }
            String attackFamilyLabel = null;
            if (missionLaneDifficulties != null && missionNumber != null && i < missionLaneDifficulties.size()) {
                attackFamilyLabel = MissionCatalog.attackLaneDisplayName(
                    missionNumber, i, missionLaneDifficulties.get(i));
            }
            boolean hideLaneBar = missionElapsedSeconds != null;
            laneStates.add(new GameplayState.AttackLaneState(
                i + 1, maxX, active, List.copyOf(chips), attackFamilyLabel, hideLaneBar));
        }

        // Calculate mission progress if in mission mode
        Integer missionElapsedInt = null;
        Integer missionDurationInt = null;
        Double missionProgress = null;
        if (missionElapsedSeconds != null && missionDurationSeconds != null) {
            missionElapsedInt = (int) Math.round(missionElapsedSeconds);
            missionDurationInt = (int) Math.round(missionDurationSeconds);
            missionProgress = missionElapsedSeconds / missionDurationSeconds;
            missionProgress = Math.max(0, Math.min(1, missionProgress));
        }

        List<GameplayState.ActivePowerEffectState> activeEffects = new ArrayList<>();
        if (activeFreezeSeconds > 1e-9) {
            activeEffects.add(new GameplayState.ActivePowerEffectState(PowerUpType.FREEZE, activeFreezeSeconds));
        }

        return new GameplayState(
            systemIntegrity,
            score,
            highScore,
            levelLabel,
            currentWave,
            totalWaves,
            waveProgress,
            remaining,
            threatLevel,
            computeWpm(nowMillis),
            powerUps,
            List.copyOf(activeEffects),
            lastPowerUpHudEvent,
            List.copyOf(laneStates),
            null,
            null,
            null,
            missionElapsedInt,
            missionDurationInt,
            missionProgress
        );
    }

    /**
     * Counts total hostiles across all lanes.
     *
     * @return total hostile count
     */
    private int countHostiles() {
        int n = 0;
        for (List<Hostile> lane : lanes) {
            n += lane.size();
        }
        return n;
    }

    /**
     * Clamps a value to the range [0.0, 1.0].
     *
     * @param v value to clamp
     * @return clamped value
     */
    private static double clamp01(double v) {
        return Math.max(0, Math.min(1, v));
    }

    /**
     * Checks if the engine is in mission mode.
     *
     * @return true if running a mission with time constraints
     */
    public boolean isMissionMode() {
        return missionElapsedSeconds != null && missionDurationSeconds != null;
    }

    /**
     * Checks if the current mission was successfully completed.
     *
     * @return true if mission ended with integrity remaining
     */
    public boolean isMissionCompleted() {
        return isMissionMode() && gameOver && missionCompleted;
    }

    /**
     * Checks if the current mission failed.
     *
     * @return true if mission ended with zero integrity
     */
    public boolean isMissionFailed() {
        return isMissionMode() && gameOver && !missionCompleted;
    }

    /**
     * Gets the mission number if in mission mode.
     *
     * @return mission number or null if not in mission mode
     */
    public Integer getMissionNumber() {
        return missionNumber;
    }

    /**
     * Gets initial letters of all words currently on screen across all lanes.
     *
     * <p>
     * Used to prevent spawning words with duplicate starting letters.
     *
     * @return set of initial letter characters in use
     */
    private Set<Character> activeInitialLettersOnScreen() {
        Set<Character> initials = new HashSet<>();
        for (List<Hostile> lane : lanes) {
            for (Hostile hostile : lane) {
                if (!hostile.word.isEmpty()) {
                    initials.add(Character.toLowerCase(hostile.word.charAt(0)));
                }
            }
        }
        return initials;
    }

    /**
     * Calculates maximum concurrent hostiles based on lane count.
     *
     * <p>
     * Tune these values to adjust on-screen word density.
     *
     * @param laneCount number of active lanes
     * @return maximum hostile limit
     */
    private int calculateMaxHostilesForLaneCount(int laneCount) {
        return laneCount * 2;
    }

    /**
     * Gets total characters typed during gameplay.
     *
     * @return character count
     */
    public int getTotalCharactersTyped() {
        return totalCharactersTyped;
    }

    /**
     * Gets total typing mistakes made during gameplay.
     *
     * @return mistake count
     */
    public int getTotalMistakes() {
        return totalMistakes;
    }

    /**
     * Gets total words successfully neutralized during gameplay.
     *
     * @return word count
     */
    public int getTotalWordsNeutralized() {
        return totalWordsNeutralized;
    }

    /**
     * Gets elapsed time for the current mission.
     *
     * @return elapsed seconds (0.0 if not in mission mode)
     */
    public double getMissionElapsedSeconds() {
        return missionElapsedSeconds != null ? missionElapsedSeconds : 0.0;
    }
}
