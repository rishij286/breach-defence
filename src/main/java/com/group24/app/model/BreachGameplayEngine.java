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

/**
 * Core typing-defense logic: hostiles drift toward the core, correct typing neutralizes them,
 * breaches reduce system integrity. Pure Java (no JavaFX) for unit testing.
 * Supports both demo mode (static spawns) and mission mode (continuous spawning).
 */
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
     * @param moveSpeedPerSecond how fast hostiles move along a lane (0.0-1.0 span per second)
     * @param damagePerBreach integrity subtracted when a hostile reaches the core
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
     * Private constructor for mission mode with continuous spawning.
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
     * Factory: Create a mission-mode engine with continuous spawning per lane.
     *
     * @param mission the mission definition (lane count, difficulties, duration)
     * @param availableWords pool of words to draw from; must not be empty
     * @return engine ready for mission gameplay with continuous spawning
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
     * Initial word placement in a lane.
     */
    public record LaneWordSpawn(String word, double startPosition) {
        public LaneWordSpawn {
            word = Objects.requireNonNull(word);
        }
    }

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

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public double getSystemIntegrity() {
        return systemIntegrity;
    }

    public int getActiveLaneIndex() {
        return activeLaneIndex;
    }

    public void cycleActiveLane() {
        if (lanes.isEmpty()) {
            return;
        }
        activeLaneIndex = (activeLaneIndex + 1) % lanes.size();
        typedBuffer = "";
        typingTargetId = null;
    }

    /**
     * Advances simulation time.
     *
     * @param deltaSeconds elapsed time since last tick
     * @param nowMillis    current time (epoch ms) for WPM windowing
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
     * Mission-mode: spawn new words for each lane based on spawn timers and available words.
     * Respects max hostile count to prevent screen overwhelm.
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
     * Computes a lane-specific initial spawn delay to stagger first spawns across lanes.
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
     * Find an unused word matching lane difficulty word-length bounds.
     * Falls back to the closest unused length if no exact-range word remains.
     */
    private String findUnusedWordForDifficulty(MissionDifficulty difficulty) {
        return findUnusedWordForDifficulty(difficulty, new HashSet<>());
    }

    /**
     * Find an unused word matching lane difficulty word-length bounds,
     * excluding words that start with any letter in blockedInitials.
     * Falls back to the closest unused length if no exact-range word remains.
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

    private int wordLengthDistanceFromRange(int length, int minLen, int maxLen) {
        if (length < minLen) {
            return minLen - length;
        }
        if (length > maxLen) {
            return length - maxLen;
        }
        return 0;
    }

    private void applyBreach(Hostile hostile, List<Hostile> lane) {
        removeHostileFromLane(lane, hostile);
        systemIntegrity = Math.max(0, systemIntegrity - damagePerBreach);
    }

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
     * Handles a typed Unicode character (letters, digits). Ignores control chars.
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

        // While user is in an error chain, keep collecting wrong letters unless they retarget another word.
        if (!incorrectLettersBuffer.isEmpty()) {
            Hostile recovered = findBestTargetForPrefix(String.valueOf(lowerTyped));
            if (recovered != null) {
                typingTargetId = recovered.id;
                int targetLane = findLaneIndexByHostileId(recovered.id);
                if (targetLane >= 0) {
                    activeLaneIndex = targetLane;
                }
                typedBuffer = String.valueOf(lowerTyped);
                incorrectLettersBuffer = "";
                wrongKeyFlashRemainingSec = 0.0;
                if (typedBuffer.equalsIgnoreCase(recovered.word)) {
                    neutralize(recovered);
                }
                return;
            }
            incorrectLettersBuffer += c;
            totalMistakes++;
            wrongKeyFlashRemainingSec = WRONG_KEY_FLASH_SECONDS;
            return;
        }

        // If no target lock yet (or lock got invalid), acquire one from any lane.
        Hostile target = currentTypingTarget();
        if (target == null || !target.word.toLowerCase(Locale.ROOT).startsWith(typedBuffer.toLowerCase(Locale.ROOT))) {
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
        }

        String wLower = target.word.toLowerCase(Locale.ROOT);
        if (wLower.startsWith(nextPrefix)) {
            typedBuffer = nextPrefix;
            incorrectLettersBuffer = "";
            wrongKeyFlashRemainingSec = 0.0;
            if (typedBuffer.equalsIgnoreCase(target.word)) {
                neutralize(target);
            }
        } else {
            // Wrong key for current lock: try to recover to another target first, else store wrong letter.
            Hostile recovered = findBestTargetForPrefix(String.valueOf(lowerTyped));
            if (recovered != null) {
                typingTargetId = recovered.id;
                int targetLane = findLaneIndexByHostileId(recovered.id);
                if (targetLane >= 0) {
                    activeLaneIndex = targetLane;
                }
                typedBuffer = String.valueOf(lowerTyped);
                incorrectLettersBuffer = "";
                wrongKeyFlashRemainingSec = 0.0;
                if (typedBuffer.equalsIgnoreCase(recovered.word)) {
                    neutralize(recovered);
                }
                return;
            }
            incorrectLettersBuffer += c;
            totalMistakes++;
            wrongKeyFlashRemainingSec = WRONG_KEY_FLASH_SECONDS;
        }
    }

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

    private PowerUpType weightedPowerUpRoll(double roll) {
        if (roll < 0.45) {
            return PowerUpType.FREEZE;
        }
        if (roll < 0.65) {
            return PowerUpType.FIREWALL_BURST;
        }
        return PowerUpType.INTEGRITY_PATCH;
    }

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

    private double missionPowerUpSpawnChance() {
        int missionIdx = missionNumber == null ? 1 : missionNumber;
        int clampedMission = Math.max(1, Math.min(10, missionIdx));
        double t = (clampedMission - 1) / 9.0;
        return MISSION_POWER_UP_CHANCE_MIN + t * (MISSION_POWER_UP_CHANCE_MAX - MISSION_POWER_UP_CHANCE_MIN);
    }

    private void applyPowerUpEffect(PowerUpType type) {
        switch (type) {
            case FREEZE -> applyFreezeEffect();
            case FIREWALL_BURST -> applyFirewallBurstEffect();
            case INTEGRITY_PATCH -> applyIntegrityPatchEffect();
            default -> {
            }
        }
    }

    private void applyFreezeEffect() {
        activeFreezeSeconds = Math.min(
            FREEZE_MAX_DURATION_SECONDS,
            Math.max(activeFreezeSeconds, FREEZE_DURATION_SECONDS)
        );
        publishHudEvent(PowerUpType.FREEZE, "FREEZE ACTIVE", activeFreezeSeconds);
    }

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

    private void applyIntegrityPatchEffect() {
        systemIntegrity = Math.min(1.0, systemIntegrity + INTEGRITY_PATCH_HEAL_AMOUNT);
        publishHudEvent(PowerUpType.INTEGRITY_PATCH, "INTEGRITY PATCH", HUD_EVENT_FLASH_SECONDS);
    }

    private void publishHudEvent(PowerUpType type, String message, double secondsRemaining) {
        double normalizedDuration = Math.max(0.0, secondsRemaining);
        lastPowerUpHudEvent = new GameplayState.PowerUpHudEvent(type, message, normalizedDuration);
        powerUpHudEventRemainingSeconds = normalizedDuration;
    }

    private void pruneWpmWindow(long nowMillis) {
        while (!wordCompletionTimestampsMs.isEmpty()
            && nowMillis - wordCompletionTimestampsMs.peekFirst() > WPM_WINDOW_MS) {
            wordCompletionTimestampsMs.removeFirst();
        }
    }

    private int computeWpm(long nowMillis) {
        pruneWpmWindow(nowMillis);
        return wordCompletionTimestampsMs.size();
    }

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

    private int countHostiles() {
        int n = 0;
        for (List<Hostile> lane : lanes) {
            n += lane.size();
        }
        return n;
    }

    private static double clamp01(double v) {
        return Math.max(0, Math.min(1, v));
    }

    public boolean isMissionMode() {
        return missionElapsedSeconds != null && missionDurationSeconds != null;
    }

    public boolean isMissionCompleted() {
        return isMissionMode() && gameOver && missionCompleted;
    }

    public boolean isMissionFailed() {
        return isMissionMode() && gameOver && !missionCompleted;
    }

    public Integer getMissionNumber() {
        return missionNumber;
    }

    /**
     * Get the set of initial letters of all words currently on screen across all lanes.
     * Used to prevent spawning words with the same starting letter.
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
     * Max concurrent mission hostiles by lane count.
     * Update these values to tune on-screen word density.
     */
    private int calculateMaxHostilesForLaneCount(int laneCount) {
        return laneCount * 2;
    }

    public int getTotalCharactersTyped() {
        return totalCharactersTyped;
    }

    public int getTotalMistakes() {
        return totalMistakes;
    }

    public int getTotalWordsNeutralized() {
        return totalWordsNeutralized;
    }

    public double getMissionElapsedSeconds() {
        return missionElapsedSeconds != null ? missionElapsedSeconds : 0.0;
    }
}
