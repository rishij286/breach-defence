/**
 * Endless Mode simulation: starts at low difficulty, scales every 60 seconds.
 * Attack bar fills over time, health drains on breach, survival tracked until defeat.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Meet Brahmbatt
 */
package com.group24.app.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.group24.app.model.GameplayState;
import com.group24.app.model.PowerUpType;

public final class EndlessModeEngine {

    private static final int MAX_HEALTH_UNITS = 3;
    private static final double DIFFICULTY_INTERVAL_SEC = 60.0;
    private static final double FREEZE_DURATION_SECONDS = 5.0;
    private static final double FREEZE_MAX_DURATION_SECONDS = 8.0;
    private static final double FREEZE_SPEED_MULTIPLIER = 0.50;
    private static final double INTEGRITY_PATCH_HEAL_AMOUNT = 0.40;
    private static final double ENDLESS_POWER_UP_CHANCE_MIN = 0.09;
    private static final double ENDLESS_POWER_UP_CHANCE_MAX = 0.15;
    private static final int MAX_ACTIVE_POWERED_WORDS = 2;
    private static final double HUD_EVENT_FLASH_SECONDS = 1.1;

    private static final String[] WORD_BANK = {
        "byte", "code", "data", "disk", "file", "fire", "gate", "hack", "host", "http",
        "java", "json", "jump", "keys", "link", "load", "lock", "login", "mail", "mesh",
        "node", "null", "open", "pack", "ping", "port", "push", "raid", "read", "root",
        "safe", "scan", "send", "sync", "task", "test", "text", "trap", "unix", "user",
        "void", "wait", "wave", "wide", "wifi", "wire", "work", "zero", "zone",
        "admin", "agent", "alarm", "alert", "array", "asset", "audit", "batch", "block",
        "board", "cache", "chain", "check", "chunk", "class", "clean", "click", "clock",
        "clone", "close", "cloud", "codec", "color", "combo", "cover", "crash", "crypt",
        "curve", "cycle", "debug", "delta", "depth", "draft", "drive", "eject", "email",
        "empty", "enter", "entry", "error", "event", "exact", "extra", "fault", "field",
        "flash", "float", "flush", "focus", "force", "frame", "fresh", "front", "gamma",
        "ghost", "globe", "graph", "group", "guard", "guide", "hello", "human", "hyper",
        "image", "index", "inner", "input", "intel", "issue", "joint", "judge", "kernel",
        "label", "layer", "learn", "level", "light", "limit", "linear", "local", "logic",
        "macro", "magic", "major", "match", "media", "merge", "metal", "meter", "micro",
        "modal", "model", "modem", "money", "monitor", "mouse", "multi", "nexus", "night",
        "noise", "north", "notch", "novel", "ocean", "offer", "omega", "onion", "opera",
        "optic", "orbit", "order", "organ", "outer", "panel", "paper", "parse", "patch",
        "pause", "phase", "phone", "photo", "pixel", "place", "plane", "plant", "plasma",
        "point", "polar", "popup", "power", "press", "prime", "print", "probe", "proof",
        "proxy", "pulse", "quake", "query", "queue", "quick", "quiet", "quota", "radar",
        "radio", "raise", "rally", "range", "rapid", "ratio", "reach", "react", "ready",
        "realm", "reboot", "relay", "remix", "renew", "reply", "reset", "resin", "retro",
        "retry", "rhythm", "rider", "ridge", "right", "rigid", "risky", "rival", "robot",
        "rocket", "roman", "rough", "round", "route", "royal", "ruler", "runner", "rural",
        "safety", "salary", "sample", "saving", "scalar", "scheme", "school", "screen",
        "script", "search", "second", "secret", "sector", "select", "sensor", "serial",
        "server", "shader", "shadow", "shared", "shield", "signal", "silent", "silver",
        "simple", "single", "sister", "sketch", "sleepy", "slider", "smooth", "socket",
        "sodium", "softly", "solver", "source", "speech", "sphere", "spider", "spirit",
        "splash", "spread", "spring", "square", "stable", "static", "status", "steady",
        "stream", "street", "stress", "stride", "strike", "string", "strong", "studio",
        "submit", "subset", "subtle", "suffix", "summer", "supply", "switch", "symbol",
        "syntax", "system", "tablet", "tactic", "target", "temple", "tenant", "tensor",
        "thanks", "theory", "thread", "threat", "thrown", "ticket", "timber", "tissue",
        "toggle", "token", "tomato", "tongue", "topics", "toward", "travel", "treaty",
        "trendy", "triple", "trough", "trusty", "tunnel", "turkey", "twelve", "twenty",
        "typing", "unable", "unfair", "unique", "unlock", "update", "uphill", "uphold",
        "upload", "upside", "uptime", "upward", "urgent", "useful", "vacuum", "valley",
        "vector", "vendor", "verify", "versus", "vessel", "viable", "victor", "viewer",
        "violet", "virtual", "vision", "visual", "volume", "voyage", "waiter", "waking",
        "wallet", "wanted", "warmth", "weapon", "weekly", "weight", "wholly", "widget",
        "window", "winner", "winter", "wiring", "wisdom", "within", "wizard", "wonder",
        "wooden", "worker", "worthy", "writer", "yellow", "zipper", "zoning",
        "abstract", "adaptive", "advanced", "aircraft", "alphabet", "anaconda", "artifact",
        "assembly", "asteroid", "baseline", "binary", "blueprint", "boundary", "breach",
        "buffer", "building", "bulletin", "business", "calendar", "callback", "capacity",
        "category", "cellular", "ceremony", "champion", "checksum", "chemical", "cipher",
        "circular", "civilian", "cluster", "collapse", "colonial", "colorful", "commerce",
        "compiler", "complete", "computer", "concrete", "conflict", "congress", "constant",
        "consumer", "context", "contract", "contrary", "contrast", "controls", "convince",
        "corridor", "council", "coverage", "creative", "criminal", "critical", "crossing",
        "cultural", "customer", "database", "deadline", "decision", "defender", "delicate",
        "delivery", "democrat", "describe", "designer", "detailed", "dialogue", "diameter",
        "directly", "director", "disaster", "disclose", "discount", "disorder", "dispatch",
        "disposal", "distance", "distinct", "district", "division", "document", "domestic",
        "dominant", "download", "dramatic", "duration", "economic", "educator", "election",
        "electric", "electron", "elevator", "emerald", "emission", "emotional", "emphasis",
        "employee", "endeavor", "endpoint", "engineer", "enormous", "entirely", "equality",
        "equation", "estimate", "evaluate", "eventual", "everyday", "evidence", "exchange",
        "exciting", "exercise", "existing", "explicit", "exposure", "extended", "external",
        "facility", "familiar", "favorite", "featured", "festival", "flexible", "floating",
        "football", "forecast", "formally", "fountain", "fraction", "fragment", "freedom",
        "friendly", "function", "generate", "generous", "goodwill", "governor", "graduate",
        "greatest", "guidance", "hardware", "heritage", "highland", "historic", "hospital",
        "humidity", "identify", "identity", "incident", "increase", "indicate", "industry",
        "informal", "inherent", "initiate", "innocent", "instance", "integral", "interact",
        "interest", "interior", "internal", "interval", "invasion", "inventor", "investor",
        "isolated", "junction", "keyboard", "landlord", "language", "laughter", "learning",
        "lifetime", "lighting", "likewise", "listener", "location", "magazine", "magnetic",
        "maintain", "majority", "managing", "marriage", "material", "maturity", "maximize",
        "mechanic", "medieval", "membrane", "merchant", "midnight", "military", "minimize",
        "minister", "miracle", "misplace", "mobility", "moderate", "modular", "molecule",
        "montage", "moreover", "mortgage", "mountain", "movement", "multiple", "musician",
        "national", "negative", "neighbor", "network", "neutron", "nominate", "notebook",
        "numerous", "objector", "observer", "offering", "official", "operator", "opponent",
        "opposite", "optional", "ordinary", "organism", "original", "outbreak", "outdoors",
        "outreach", "overcome", "overhead", "overlook", "overtime", "painting", "parallel",
        "particle", "passport", "password", "patience", "peaceful", "pendulum", "perceive",
        "personal", "persuade", "petition", "physical", "pipeline", "platform", "pleasant",
        "politics", "portable", "position", "positive", "possible", "powerful", "practice",
        "precious", "pregnant", "presence", "preserve", "pressure", "previous", "princess",
        "priority", "probable", "proceeds", "producer", "profile", "progress", "promised",
        "property", "proposal", "prospect", "protocol", "provided", "provider", "province",
        "publicly", "purchase", "quantity", "question", "railroad", "reaction", "receiver",
        "recovery", "regional", "register", "regulate", "relation", "relative", "relevant",
        "reliable", "religion", "remember", "reminder", "renowned", "reporter", "research",
        "resident", "resource", "response", "restless", "restrain", "restrict", "retailer",
        "retirement", "reversal", "reviewer", "revision", "rotation", "sanction", "scenario",
        "schedule", "scrutiny", "seasonal", "secondly", "security", "sensible", "sentence",
        "separate", "sequence", "servant", "shipping", "shoulder", "simplify", "slightly",
        "software", "solution", "somewhat", "southern", "speakers", "specific", "spending",
        "spillway", "spiritual", "splendid", "spreader", "standard", "standing", "stanford",
        "starting", "station", "stimulus", "straight", "strategy", "strength", "struggle",
        "stunning", "subjects", "suburban", "suddenly", "suitable", "superior", "supplied",
        "surfaces", "survival", "sweeping", "swimming", "sympathy", "syndrome", "tactical",
        "taxpayer", "teaching", "template", "terminal", "terrible", "thinking", "thousand",
        "threaten", "together", "tomorrow", "touching", "tracking", "traction", "training",
        "transfer", "traveled", "treasury", "triangle", "tropical", "troubles", "turnover",
        "twilight", "ultimate", "umbrella", "universe", "unlikely", "upcoming", "updating",
        "upstairs", "utilized", "vacation", "valuable", "variable", "vertical", "victoria",
        "village", "violence", "virginia", "viscount", "visiting", "vitalize", "vocabulary",
        "volcanic", "vomiting", "vouchers", "voyaging", "warranty", "weakness", "whatever",
        "whenever", "wildlife", "windmill", "wireless", "withdraw", "workbook", "workshop",
        "wrapping", "wreckage", "writeoff", "yearbook", "yourself", "zimbabwe",
        "encryption", "authentication", "vulnerability", "infrastructure", "cryptography",
        "malware", "phishing", "firewall", "exploit", "database", "protocol", "repository"
    };

    private final Random random = new Random();

    private double systemIntegrity = 1.0;
    private double attackProgress;
    private double survivalSeconds;
    private double timeSinceDifficultyStep;
    private int difficultyTier;
    private double attackSpeed;
    private int minWordLen;
    private int maxWordLen;
    private int typedIndex;
    private String incorrectLettersBuffer = "";
    private String currentWord;
    private PowerUpType currentWordPowerUpType;
    private int wordsNeutralized;
    private int totalCharactersTyped;
    private int totalMistakes;
    /** Seconds left to show wrong-key feedback in the UI (strict sequential typing). */
    private double wrongKeyFeedbackRemainingSec;

    /** From Settings (Easy/Hard + word speed); scales attack bar fill rate. */
    private double playerAttackSpeedScale = 1.0;

    // Power-up runtime state.
    private double activeFreezeSeconds;
    private double powerSpawnCooldownSeconds;
    private int activePoweredWordCount;
    private GameplayState.PowerUpHudEvent lastPowerUpHudEvent;
    private double powerUpHudEventRemainingSec;
    private PowerUpType lastSpawnedPowerUpType;

    /**
     * Sets the player attack speed multiplier for difficulty scaling.
     * This method was implemented with assistance from Claude Haiku 4.5
     *
     * @param scale multiplier for attack bar fill rate (0.55-1.5); clamped for stability
     */
    public void setPlayerAttackSpeedScale(double scale) {
        if (Double.isNaN(scale) || Double.isInfinite(scale)) {
            this.playerAttackSpeedScale = 1.0;
            return;
        }
        this.playerAttackSpeedScale = Math.max(0.55, Math.min(1.5, scale));
    }

    /**
     * Resets all endless mode state for a new run.
     */
    public void reset() {
        systemIntegrity = 1.0;
        attackProgress = 0;
        survivalSeconds = 0;
        timeSinceDifficultyStep = 0;
        difficultyTier = 0;
        typedIndex = 0;
        incorrectLettersBuffer = "";
        wordsNeutralized = 0;
        totalCharactersTyped = 0;
        totalMistakes = 0;
        wrongKeyFeedbackRemainingSec = 0;
        currentWordPowerUpType = null;
        activeFreezeSeconds = 0;
        powerSpawnCooldownSeconds = 0;
        activePoweredWordCount = 0;
        lastPowerUpHudEvent = null;
        powerUpHudEventRemainingSec = 0;
        lastSpawnedPowerUpType = null;
        applyDifficultyTier();
        pickNewWord();
    }

    /**
     * Applies the current difficulty tier to update player word constraints and attack speed.
     * This method was implemented with assistance from Claude Haiku 4.5
     */
    public void applyDifficultyTier() {
        attackSpeed = (0.10 + difficultyTier * 0.028) * playerAttackSpeedScale;
        minWordLen = Math.min(4 + difficultyTier / 2, 11);
        maxWordLen = Math.min(6 + difficultyTier, 16);
        if (maxWordLen < minWordLen) {
            maxWordLen = minWordLen;
        }
    }

    /**
     * Returns the effective attack speed accounting for active freeze effects.
     *
     * @return scaled attack speed for this frame
     */
    private double effectiveAttackSpeed() {
        double mult = activeFreezeSeconds > 1e-9 ? FREEZE_SPEED_MULTIPLIER : 1.0;
        return attackSpeed * mult;
    }

    /**
     * Advances simulation by {@code deltaSec} seconds.
     *
     * @return true if difficulty tier increased (every 60s of survival)
     */
    public boolean tick(double deltaSec) {
        survivalSeconds += deltaSec;
        timeSinceDifficultyStep += deltaSec;
        updatePowerUpTimers(deltaSec);
        if (wrongKeyFeedbackRemainingSec > 0) {
            wrongKeyFeedbackRemainingSec = Math.max(0, wrongKeyFeedbackRemainingSec - deltaSec);
        }
        attackProgress = Math.min(1.0, attackProgress + effectiveAttackSpeed() * deltaSec);
        if (attackProgress >= 1.0 - 1e-9) {
            onBreach();
        }
        if (timeSinceDifficultyStep >= DIFFICULTY_INTERVAL_SEC) {
            timeSinceDifficultyStep -= DIFFICULTY_INTERVAL_SEC;
            difficultyTier++;
            applyDifficultyTier();
            return true;
        }
        return false;
    }

    private void onBreach() {
        attackProgress = 0;
        systemIntegrity = Math.max(0, systemIntegrity - (1.0 / MAX_HEALTH_UNITS));
        typedIndex = 0;
        incorrectLettersBuffer = "";
        wrongKeyFeedbackRemainingSec = 0;
        if (currentWordPowerUpType != null) {
            activePoweredWordCount = Math.max(0, activePoweredWordCount - 1);
            currentWordPowerUpType = null;
        }
        pickNewWord();
    }

    public boolean isGameOver() {
        return systemIntegrity <= 1e-9;
    }

    /** For SFX: true while wrong-key feedback is shown on the current word. */
    public boolean isWrongKeyFeedbackActive() {
        return wrongKeyFeedbackRemainingSec > 1e-9;
    }

    /**
     * Returns the survival time in seconds as an integer.
     *
     * @return clamped integer seconds
     */
    public int getSurvivalSecondsInt() {
        return (int) survivalSeconds;
    }

    /**
     * Returns the exact survival time in seconds.
     *
     * @return survival duration
     */
    public double getSurvivalSeconds() {
        return survivalSeconds;
    }

    /**
     * Returns the number of words successfully neutralized.
     *
     * @return word count
     */
    public int getWordsNeutralized() {
        return wordsNeutralized;
    }

    /**
     * Returns the total characters typed during this run.
     *
     * @return character count
     */
    public int getTotalCharactersTyped() {
        return totalCharactersTyped;
    }

    /**
     * Returns the total typing mistakes during this run.
     *
     * @return mistake count
     */
    public int getTotalMistakes() {
        return totalMistakes;
    }

    /**
     * Computes average words per minute for this endless run.
     *
     * @return WPM estimate
     */
    public int computeRunAverageWpm() {
        int sec = getSurvivalSecondsInt();
        return sec > 0 ? (int) Math.round(wordsNeutralized * 60.0 / sec) : 0;
    }

    /**
     * Returns the current difficulty tier (increases every 60 seconds).
     *
     * @return difficulty tier number
     */
    public int getDifficultyTier() {
        return difficultyTier;
    }

    /**
     * Returns the seconds until the next difficulty tier increase.
     *
     * @return seconds remaining
     */
    public double getSecondsUntilNextDifficulty() {
        return Math.max(0, DIFFICULTY_INTERVAL_SEC - timeSinceDifficultyStep);
    }

    /**
     * Returns progress toward the next difficulty tier as a normalized value (0.0-1.0).
     *
     * @return wave progress for UI display
     */
    public double getWaveProgressForUi() {
        return timeSinceDifficultyStep / DIFFICULTY_INTERVAL_SEC;
    }

    /**
     * Estimates the seconds until the current word breaches the firewall.
     *
     * @return estimated time in seconds
     */
    public double getSecondsUntilWordBreach() {
        double eff = effectiveAttackSpeed();
        if (isGameOver() || eff <= 1e-9) {
            return 0;
        }
        double remaining = 1.0 - attackProgress;
        return Math.max(0, remaining / eff);
    }

    /**
     * Processes a typed character and updates threat state.
     * Matching characters advance the typed index; mismatches trigger incorrect buffer and feedback.
     *
     * @param c character to process
     * @return true if character was correct
     */
    public boolean handleTypedChar(char c) {
        if (currentWord == null || currentWord.isEmpty() || isGameOver()) {
            return false;
        }
        if (!incorrectLettersBuffer.isEmpty()) {
            incorrectLettersBuffer += c;
            totalMistakes++;
            wrongKeyFeedbackRemainingSec = 0.45;
            return false;
        }
        char expect = currentWord.charAt(typedIndex);
        if (Character.toLowerCase(c) == Character.toLowerCase(expect)) {
            wrongKeyFeedbackRemainingSec = 0;
            totalCharactersTyped++;
            typedIndex++;
            if (typedIndex >= currentWord.length()) {
                neutralizeThreat();
            }
            return true;
        }
        incorrectLettersBuffer += c;
        totalMistakes++;
        wrongKeyFeedbackRemainingSec = 0.45;
        return false;
    }

    /**
     * Handles backspace input to undo incorrect letters or revert typed progress.
     */
    public void handleBackspace() {
        wrongKeyFeedbackRemainingSec = 0;
        if (!incorrectLettersBuffer.isEmpty()) {
            incorrectLettersBuffer = incorrectLettersBuffer.substring(0, incorrectLettersBuffer.length() - 1);
            return;
        }
        if (typedIndex > 0) {
            typedIndex--;
        }
    }

    private void neutralizeThreat() {
        PowerUpType completedPowerUp = currentWordPowerUpType;
        if (completedPowerUp != null) {
            activePoweredWordCount = Math.max(0, activePoweredWordCount - 1);
            currentWordPowerUpType = null;
        }
        attackProgress = 0;
        wordsNeutralized++;
        typedIndex = 0;
        incorrectLettersBuffer = "";
        wrongKeyFeedbackRemainingSec = 0;
        pickNewWord();
        if (completedPowerUp != null) {
            applyPowerUpEffect(completedPowerUp);
        }
    }

    private void pickNewWord() {
        List<String> candidates = new ArrayList<>();
        for (String w : WORD_BANK) {
            int len = w.length();
            if (len >= minWordLen && len <= maxWordLen) {
                candidates.add(w);
            }
        }
        if (candidates.isEmpty()) {
            for (String w : WORD_BANK) {
                candidates.add(w);
            }
        }
        currentWord = candidates.get(random.nextInt(candidates.size()));
        currentWordPowerUpType = rollEndlessPowerUpType();
        if (currentWordPowerUpType != null) {
            activePoweredWordCount++;
        }
    }

    private void updatePowerUpTimers(double deltaSec) {
        activeFreezeSeconds = Math.max(0, activeFreezeSeconds - deltaSec);
        powerSpawnCooldownSeconds = Math.max(0, powerSpawnCooldownSeconds - deltaSec);
        if (lastPowerUpHudEvent != null) {
            powerUpHudEventRemainingSec = Math.max(0, powerUpHudEventRemainingSec - deltaSec);
            if (powerUpHudEventRemainingSec <= 1e-9) {
                lastPowerUpHudEvent = null;
            }
        }
    }

    private PowerUpType rollEndlessPowerUpType() {
        if (activePoweredWordCount >= MAX_ACTIVE_POWERED_WORDS) {
            return null;
        }
        if (powerSpawnCooldownSeconds > 1e-9) {
            return null;
        }
        double chance = endlessPowerUpSpawnChance();
        if (random.nextDouble() >= chance) {
            return null;
        }

        PowerUpType selected = weightedPowerUpRoll(random.nextDouble());
        if (lastSpawnedPowerUpType != null && selected == lastSpawnedPowerUpType) {
            selected = weightedPowerUpRollExcluding(lastSpawnedPowerUpType, random.nextDouble());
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
            return roll < (0.20 / 0.55) ? PowerUpType.FIREWALL_BURST : PowerUpType.INTEGRITY_PATCH;
        }
        if (excluded == PowerUpType.FIREWALL_BURST) {
            return roll < (0.45 / 0.80) ? PowerUpType.FREEZE : PowerUpType.INTEGRITY_PATCH;
        }
        return roll < (0.45 / 0.65) ? PowerUpType.FREEZE : PowerUpType.FIREWALL_BURST;
    }

    private double endlessPowerUpSpawnChance() {
        double t = Math.min(1.0, Math.max(0.0, difficultyTier / 10.0));
        return ENDLESS_POWER_UP_CHANCE_MIN + t * (ENDLESS_POWER_UP_CHANCE_MAX - ENDLESS_POWER_UP_CHANCE_MIN);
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
        attackProgress = 0;
        typedIndex = 0;
        incorrectLettersBuffer = "";
        wrongKeyFeedbackRemainingSec = 0;
        if (currentWordPowerUpType != null) {
            activePoweredWordCount = Math.max(0, activePoweredWordCount - 1);
            currentWordPowerUpType = null;
        }
        pickNewWord();
        publishHudEvent(PowerUpType.FIREWALL_BURST, "FIREWALL BURST", HUD_EVENT_FLASH_SECONDS);
    }

    private void applyIntegrityPatchEffect() {
        systemIntegrity = Math.min(1.0, systemIntegrity + INTEGRITY_PATCH_HEAL_AMOUNT);
        publishHudEvent(PowerUpType.INTEGRITY_PATCH, "INTEGRITY PATCH", HUD_EVENT_FLASH_SECONDS);
    }

    private void publishHudEvent(PowerUpType type, String message, double secondsRemaining) {
        double normalized = Math.max(0, secondsRemaining);
        lastPowerUpHudEvent = new GameplayState.PowerUpHudEvent(type, message, normalized);
        powerUpHudEventRemainingSec = normalized;
    }

    private int healthUnitsForUi() {
        if (systemIntegrity <= 1e-9) {
            return 0;
        }
        return Math.max(1, Math.min(MAX_HEALTH_UNITS, (int) Math.ceil(systemIntegrity * MAX_HEALTH_UNITS)));
    }

    /**
     * Returns the threat level label for difficulty tier (LOW, MEDIUM, HIGH, EXTREME).
     *
     * @return threat level display string
     */
    public String threatLevelLabel() {
        if (difficultyTier <= 0) {
            return "LOW";
        }
        if (difficultyTier == 1) {
            return "MEDIUM";
        }
        if (difficultyTier <= 3) {
            return "HIGH";
        }
        return "EXTREME";
    }

    /**
     * Converts current engine state to a GameplayState for UI rendering.
     * This method was implemented with assistance from Claude Haiku 4.5
     *
     * @param bestSurvivalSecondsStored best endless run time from previous sessions
     * @return GameplayState snapshot
     */
    public GameplayState toGameplayState(int bestSurvivalSecondsStored) {
        double integrity = systemIntegrity;
        int sec = getSurvivalSecondsInt();
        int wpm = sec > 0 ? (int) Math.round(wordsNeutralized * 60.0 / sec) : 0;
        int score = sec;
        int high = Math.max(bestSurvivalSecondsStored, sec);

        var wordChip = new GameplayState.WordTargetState(
            currentWord,
            attackProgress,
            typedIndex,
            wrongKeyFeedbackRemainingSec > 1e-9,
            true,
            incorrectLettersBuffer,
            currentWordPowerUpType);

        List<GameplayState.ActivePowerEffectState> activeEffects = new ArrayList<>();
        if (activeFreezeSeconds > 1e-9) {
            activeEffects.add(new GameplayState.ActivePowerEffectState(PowerUpType.FREEZE, activeFreezeSeconds));
        }

        return new GameplayState(
            integrity,
            score,
            high,
            "ENDLESS",
            1,
            0,
            getWaveProgressForUi(),
            healthUnitsForUi(),
            threatLevelLabel(),
            wpm,
            List.of(),
            List.copyOf(activeEffects),
            lastPowerUpHudEvent,
            List.of(new GameplayState.AttackLaneState(1, attackProgress, true, List.of(wordChip), null, true)),
            sec,
            difficultyTier,
            getSecondsUntilWordBreach(),
            null,  // missionElapsedSeconds
            null,  // missionDurationSeconds
            null   // missionProgress
        );
    }
}
