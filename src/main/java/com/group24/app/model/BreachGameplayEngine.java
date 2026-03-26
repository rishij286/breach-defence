package com.group24.app.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Core typing-defense logic: hostiles drift toward the core, correct typing neutralizes them,
 * breaches reduce system integrity. Pure Java (no JavaFX) for unit testing.
 */
public final class BreachGameplayEngine {

    private static final long WPM_WINDOW_MS = 60_000L;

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

    private boolean gameOver;
    private boolean paused;

    private final ArrayDeque<Long> wordCompletionTimestampsMs = new ArrayDeque<>();
    private final int initialHostileCount;

    private long nextHostileId = 1L;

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
                lane.add(new Hostile(nextHostileId++, s.word(), clamp01(s.startPosition())));
                count++;
            }
            built.add(lane);
        }
        this.lanes = built;
        this.initialHostileCount = Math.max(1, count);
        this.activeLaneIndex = 0;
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

    public static BreachGameplayEngine twoLaneDefaults() {
        return new BreachGameplayEngine(
            0.74,
            6240,
            12450,
            "ROUND 2",
            2,
            3,
            "MEDIUM",
            List.of("EMP", "PATCH", "FREEZE"),
            0.10,
            0.07,
            55,
            List.of(
                List.of(
                    new LaneWordSpawn("firewall", 0.05),
                    new LaneWordSpawn("database", 0.22)
                ),
                List.of(
                    new LaneWordSpawn("authentication", 0.0),
                    new LaneWordSpawn("malware", 0.12),
                    new LaneWordSpawn("exploit", 0.26)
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
        pruneWpmWindow(nowMillis);
        double step = moveSpeedPerSecond * deltaSeconds;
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

    private void applyBreach(Hostile hostile, List<Hostile> lane) {
        lane.remove(hostile);
        systemIntegrity = Math.max(0, systemIntegrity - damagePerBreach);
        Hostile target = currentTypingTarget();
        if (target != null && target.id == hostile.id) {
            typedBuffer = "";
        }
    }

    public void onBackspace() {
        if (paused || gameOver || typedBuffer.isEmpty()) {
            return;
        }
        typedBuffer = typedBuffer.substring(0, typedBuffer.length() - 1);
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
        Hostile target = currentTypingTarget();
        if (target == null) {
            return;
        }
        String word = target.word;
        String wLower = word.toLowerCase(Locale.ROOT);
        String nextPrefix = (typedBuffer + c).toLowerCase(Locale.ROOT);
        if (wLower.startsWith(nextPrefix)) {
            typedBuffer = typedBuffer + c;
            if (typedBuffer.equalsIgnoreCase(word)) {
                neutralize(target);
            }
        } else {
            typedBuffer = "";
        }
    }

    private void neutralize(Hostile hostile) {
        for (List<Hostile> lane : lanes) {
            if (lane.remove(hostile)) {
                break;
            }
        }
        typedBuffer = "";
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
        if (activeLaneIndex < 0 || activeLaneIndex >= lanes.size()) {
            return null;
        }
        List<Hostile> lane = lanes.get(activeLaneIndex);
        return lane.stream()
            .filter(h -> h.x < 1.0)
            .max(Comparator.comparingDouble(h -> h.x))
            .orElse(null);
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
                if (active && typingTarget != null && h.id == typingTarget.id) {
                    highlight = Math.min(typedBuffer.length(), h.word.length());
                }
                chips.add(new GameplayState.WordTargetState(h.word, h.x, highlight));
            }
            laneStates.add(new GameplayState.AttackLaneState(i + 1, maxX, active, List.copyOf(chips)));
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
            List.copyOf(laneStates),
            null,
            null,
            null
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
}
