package com.group24.app.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

import com.group24.app.game.GameplayTuning;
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
    private static final String[] POWER_UP_LABELS = {"SHIELD", "PURGE", "SLOW"};
    private static final double POWER_UP_COOLDOWN_SEC = 25.0;
    private static final double SLOW_DURATION_SEC = 4.0;
    private static final double SLOW_MOVE_FACTOR = 0.42;
    private static final double SHIELD_INTEGRITY = 0.12;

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

    private final double[] powerUpCooldownRemaining = new double[3];
    private double slowTimeRemainingSec;
    private boolean powerUpsUiEnabled = true;

    private static final class Hostile {
        final long id;
        final String word;
        double x;

        Hostile(long id, String word, double x) {
            this.id = id;
            this.word = word;
            this.x = x;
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
        this.moveSpeedPerSecond = moveSpeedPerSecond;
        this.damagePerBreach = damagePerBreach;
        this.pointsPerLetter = pointsPerLetter;

        List<List<Hostile>> built = new ArrayList<>();
        int count = 0;
        for (List<LaneWordSpawn> spawns : laneSpawns) {
            List<Hostile> lane = new ArrayList<>();
            for (LaneWordSpawn s : spawns) {
                lane.add(new Hostile(nextHostileId++, s.word(), clamp01(s.startPosition())));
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
        double spawnIntervalScale
    ) {
        this.systemIntegrity = systemIntegrity;
        this.score = 0;
        this.highScore = 0;
        this.levelLabel = "MISSION";
        this.currentWave = 1;
        this.totalWaves = 1;
        this.threatLevel = "MISSION";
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

        double spawnScale = spawnIntervalScale > 0 ? spawnIntervalScale : 1.0;
        // Pre-calculate spawn intervals based on difficulty multipliers.
        for (int i = 0; i < laneDifficulties.size(); i++) {
            double multiplier = laneDifficulties.get(i).getSpeedMultiplierVsLow();
            this.laneSpawnIntervalMs[i] = (SPAWN_INTERVAL_BASE_MS / multiplier) * spawnScale;
        }
        // Stagger initial lane timers so multi-lane missions do not burst all lanes at once.
        for (int i = 0; i < laneDifficulties.size(); i++) {
            if (i == 0) {
                // Keep one lane immediate so the mission still starts instantly.
                this.laneSpawnTimersMs[i] = 0.0;
            } else {
                this.laneSpawnTimersMs[i] = initialStaggerOffsetMs(i, laneDifficulties.size()) * spawnScale;
            }
        }
        this.wrongKeyFlashRemainingSec = 0.0;
        this.missionNumber = null;
        this.missionCompleted = false;
    }

    /**
     * Factory: Create a mission-mode engine with continuous spawning per lane.
     *
     * @param mission the mission definition (lane count, difficulties, duration)
     * @param availableWords pool of words to draw from; must not be empty
     * @return engine ready for mission gameplay with continuous spawning
     */
    /**
     * Mission mode with optional player tuning from Settings (difficulty + word speed).
     */
    public static BreachGameplayEngine fromMissionDefinition(
        MissionDefinition mission,
        List<String> availableWords,
        GameplayTuning tuning
    ) {
        if (mission == null) {
            throw new IllegalArgumentException("mission cannot be null");
        }
        if (availableWords == null || availableWords.isEmpty()) {
            throw new IllegalArgumentException("availableWords must not be null or empty");
        }

        GameplayTuning t = tuning != null ? tuning : GameplayTuning.normal();

        // Initialize empty lanes for mission mode (words spawn continuously during tick)
        List<List<Hostile>> initialLanes = new ArrayList<>();
        for (int i = 0; i < mission.laneCount(); i++) {
            initialLanes.add(new ArrayList<>());
        }

        return new BreachGameplayEngine(
            1.00,
            initialLanes,
            mission.laneDifficulties(),
            0.10 * t.moveSpeedMultiplier(),
            0.10 * t.damageMultiplier(),
            50,
            mission.durationSeconds(),
            availableWords,
            t.spawnIntervalMultiplier()
        ).withMissionNumber(mission.missionNumber());
    }

    public static BreachGameplayEngine fromMissionDefinition(
        MissionDefinition mission,
        List<String> availableWords
    ) {
        return fromMissionDefinition(mission, availableWords, null);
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

    public void setPowerUpsUiEnabled(boolean enabled) {
        this.powerUpsUiEnabled = enabled;
    }

    /**
     * Uses a power-up slot (0 = shield integrity, 1 = purge leading threat, 2 = slow hostiles).
     *
     * @return true if the power-up fired
     */
    public boolean tryPowerUp(int slotIndex) {
        if (paused || gameOver || !powerUpsUiEnabled) {
            return false;
        }
        if (slotIndex < 0 || slotIndex > 2) {
            return false;
        }
        if (powerUpCooldownRemaining[slotIndex] > 1e-6) {
            return false;
        }
        boolean ok = switch (slotIndex) {
            case 0 -> tryShield();
            case 1 -> tryPurgeThreat();
            case 2 -> trySlowField();
            default -> false;
        };
        if (ok) {
            powerUpCooldownRemaining[slotIndex] = POWER_UP_COOLDOWN_SEC;
        }
        return ok;
    }

    private boolean tryShield() {
        if (systemIntegrity >= 1.0 - 1e-9) {
            return false;
        }
        systemIntegrity = Math.min(1.0, systemIntegrity + SHIELD_INTEGRITY);
        return true;
    }

    private boolean tryPurgeThreat() {
        Hostile worst = null;
        for (List<Hostile> lane : lanes) {
            for (Hostile h : lane) {
                if (h.x >= 1.0) {
                    continue;
                }
                if (worst == null || h.x > worst.x) {
                    worst = h;
                }
            }
        }
        if (worst == null) {
            return false;
        }
        neutralize(worst);
        return true;
    }

    private boolean trySlowField() {
        slowTimeRemainingSec = SLOW_DURATION_SEC;
        return true;
    }

    private List<String> buildPowerUpDisplay() {
        if (!powerUpsUiEnabled) {
            return List.of("—", "—", "—");
        }
        List<String> out = new ArrayList<>(3);
        for (int i = 0; i < 3; i++) {
            String label = POWER_UP_LABELS[i];
            if (i == 2 && slowTimeRemainingSec > 1e-6) {
                out.add(label + " · ACTIVE " + (int) Math.ceil(slowTimeRemainingSec) + "s");
                continue;
            }
            if (powerUpCooldownRemaining[i] > 1e-6) {
                out.add(label + " · " + (int) Math.ceil(powerUpCooldownRemaining[i]) + "s");
            } else {
                out.add(label + " · READY");
            }
        }
        return List.copyOf(out);
    }

    public boolean isPaused() {
        return paused;
    }

    /** For UI/SFX: true immediately after a mistyped character for the active target. */
    public boolean isWrongKeyFlashActive() {
        return wrongKeyFlashRemainingSec > 1e-9;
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
        for (int i = 0; i < powerUpCooldownRemaining.length; i++) {
            powerUpCooldownRemaining[i] = Math.max(0.0, powerUpCooldownRemaining[i] - deltaSeconds);
        }
        if (slowTimeRemainingSec > 0) {
            slowTimeRemainingSec = Math.max(0.0, slowTimeRemainingSec - deltaSeconds);
        }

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
        double slowMul = slowTimeRemainingSec > 1e-9 ? SLOW_MOVE_FACTOR : 1.0;
        double step = moveSpeedPerSecond * slowMul * deltaSeconds;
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
                    // Spawn at position 0.0 (far left, plenty of time to type)
                    lane.add(new Hostile(nextHostileId++, nextWord, 0.0));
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
        lane.remove(hostile);
        systemIntegrity = Math.max(0, systemIntegrity - damagePerBreach);
        Hostile target = currentTypingTarget();
        if (target != null && target.id == hostile.id) {
            typedBuffer = "";
            incorrectLettersBuffer = "";
            typingTargetId = null;
        }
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
            wrongKeyFlashRemainingSec = WRONG_KEY_FLASH_SECONDS;
        }
    }

    private void neutralize(Hostile hostile) {
        for (List<Hostile> lane : lanes) {
            if (lane.remove(hostile)) {
                break;
            }
        }
        typedBuffer = "";
        incorrectLettersBuffer = "";
        typingTargetId = null;
        score += hostile.word.length() * pointsPerLetter;
        highScore = Math.max(highScore, score);
        long now = System.currentTimeMillis();
        wordCompletionTimestampsMs.addLast(now);
        pruneWpmWindow(now);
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
                    incorrectChain
                ));
            }
            laneStates.add(new GameplayState.AttackLaneState(i + 1, maxX, active, List.copyOf(chips)));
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
            buildPowerUpDisplay(),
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
}
