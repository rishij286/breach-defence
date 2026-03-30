package com.group24.app.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import com.group24.app.model.GameplayState;

/**
 * Endless Mode: low starting difficulty, speed and word length scale every 60 seconds,
 * health drains on breach, survival time tracked until health reaches zero.
 */
public final class EndlessModeEngine {

    private static final int MAX_HEALTH_UNITS = 3;
    private static final double DIFFICULTY_INTERVAL_SEC = 60.0;
    private static final String[] POWER_UP_LABELS = {"SHIELD", "PURGE", "SLOW"};
    private static final double POWER_UP_COOLDOWN_SEC = 25.0;
    private static final double SLOW_ATTACK_DURATION_SEC = 4.0;
    private static final double SLOW_ATTACK_FACTOR = 0.42;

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

    private int healthUnits = MAX_HEALTH_UNITS;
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
    private int wordsNeutralized;
    private int totalCharactersTyped;
    private int totalMistakes;
    /** Seconds left to show wrong-key feedback in the UI (strict sequential typing). */
    private double wrongKeyFeedbackRemainingSec;

    /** From Settings (Easy/Hard + word speed); scales attack bar fill rate. */
    private double playerAttackSpeedScale = 1.0;

    private final double[] powerUpCooldownRemaining = new double[3];
    private double slowAttackRemainingSec;
    private boolean powerUpsUiEnabled = true;

    /**
     * Sets how fast the attack meter fills relative to default (1.0). Clamped for stability.
     */
    public void setPlayerAttackSpeedScale(double scale) {
        if (Double.isNaN(scale) || Double.isInfinite(scale)) {
            this.playerAttackSpeedScale = 1.0;
            return;
        }
        this.playerAttackSpeedScale = Math.max(0.55, Math.min(1.5, scale));
    }

    public void reset() {
        healthUnits = MAX_HEALTH_UNITS;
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
        Arrays.fill(powerUpCooldownRemaining, 0.0);
        slowAttackRemainingSec = 0.0;
        applyDifficultyTier();
        pickNewWord();
    }

    public void applyDifficultyTier() {
        attackSpeed = (0.10 + difficultyTier * 0.028) * playerAttackSpeedScale;
        minWordLen = Math.min(4 + difficultyTier / 2, 11);
        maxWordLen = Math.min(6 + difficultyTier, 16);
        if (maxWordLen < minWordLen) {
            maxWordLen = minWordLen;
        }
    }

    public void setPowerUpsUiEnabled(boolean enabled) {
        this.powerUpsUiEnabled = enabled;
    }

    /**
     * Endless power-ups: shield (+1 health), purge (reset attack meter + new word), slow (attack bar fills slower).
     */
    public boolean tryPowerUp(int slotIndex) {
        if (isGameOver() || !powerUpsUiEnabled) {
            return false;
        }
        if (slotIndex < 0 || slotIndex > 2) {
            return false;
        }
        if (powerUpCooldownRemaining[slotIndex] > 1e-6) {
            return false;
        }
        boolean ok = switch (slotIndex) {
            case 0 -> tryShieldHealth();
            case 1 -> tryPurgeAttack();
            case 2 -> trySlowAttack();
            default -> false;
        };
        if (ok) {
            powerUpCooldownRemaining[slotIndex] = POWER_UP_COOLDOWN_SEC;
        }
        return ok;
    }

    private boolean tryShieldHealth() {
        if (healthUnits >= MAX_HEALTH_UNITS) {
            return false;
        }
        healthUnits++;
        return true;
    }

    private boolean tryPurgeAttack() {
        attackProgress = 0;
        typedIndex = 0;
        incorrectLettersBuffer = "";
        wrongKeyFeedbackRemainingSec = 0;
        pickNewWord();
        return true;
    }

    private boolean trySlowAttack() {
        slowAttackRemainingSec = SLOW_ATTACK_DURATION_SEC;
        return true;
    }

    private double effectiveAttackSpeed() {
        double s = attackSpeed;
        if (slowAttackRemainingSec > 1e-9) {
            s *= SLOW_ATTACK_FACTOR;
        }
        return s;
    }

    private List<String> buildPowerUpDisplay() {
        if (!powerUpsUiEnabled) {
            return List.of("—", "—", "—");
        }
        List<String> out = new ArrayList<>(3);
        for (int i = 0; i < 3; i++) {
            String label = POWER_UP_LABELS[i];
            if (i == 2 && slowAttackRemainingSec > 1e-6) {
                out.add(label + " · ACTIVE " + (int) Math.ceil(slowAttackRemainingSec) + "s");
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

    /**
     * Advances simulation by {@code deltaSec} seconds.
     *
     * @return true if difficulty tier increased (every 60s of survival)
     */
    public boolean tick(double deltaSec) {
        survivalSeconds += deltaSec;
        timeSinceDifficultyStep += deltaSec;
        if (wrongKeyFeedbackRemainingSec > 0) {
            wrongKeyFeedbackRemainingSec = Math.max(0, wrongKeyFeedbackRemainingSec - deltaSec);
        }
        for (int i = 0; i < powerUpCooldownRemaining.length; i++) {
            powerUpCooldownRemaining[i] = Math.max(0.0, powerUpCooldownRemaining[i] - deltaSec);
        }
        if (slowAttackRemainingSec > 0) {
            slowAttackRemainingSec = Math.max(0.0, slowAttackRemainingSec - deltaSec);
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
        healthUnits = Math.max(0, healthUnits - 1);
        typedIndex = 0;
        incorrectLettersBuffer = "";
        wrongKeyFeedbackRemainingSec = 0;
        pickNewWord();
    }

    public boolean isGameOver() {
        return healthUnits <= 0;
    }

    /** For SFX: true while wrong-key feedback is shown on the current word. */
    public boolean isWrongKeyFeedbackActive() {
        return wrongKeyFeedbackRemainingSec > 1e-9;
    }

    public int getSurvivalSecondsInt() {
        return (int) survivalSeconds;
    }

    public double getSurvivalSeconds() {
        return survivalSeconds;
    }

    public int getWordsNeutralized() {
        return wordsNeutralized;
    }

    public int getTotalCharactersTyped() {
        return totalCharactersTyped;
    }

    public int getTotalMistakes() {
        return totalMistakes;
    }

    /** Average words per minute for this run (same formula as {@link #toGameplayState(int)}). */
    public int computeRunAverageWpm() {
        int sec = getSurvivalSecondsInt();
        return sec > 0 ? (int) Math.round(wordsNeutralized * 60.0 / sec) : 0;
    }

    public int getDifficultyTier() {
        return difficultyTier;
    }

    public double getSecondsUntilNextDifficulty() {
        return Math.max(0, DIFFICULTY_INTERVAL_SEC - timeSinceDifficultyStep);
    }

    public double getWaveProgressForUi() {
        return timeSinceDifficultyStep / DIFFICULTY_INTERVAL_SEC;
    }

    /**
     * Estimated seconds until the current word breaches (attack bar reaches 100%).
     */
    public double getSecondsUntilWordBreach() {
        double eff = effectiveAttackSpeed();
        if (isGameOver() || eff <= 1e-9) {
            return 0;
        }
        double remaining = 1.0 - attackProgress;
        return Math.max(0, remaining / eff);
    }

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
        attackProgress = 0;
        wordsNeutralized++;
        typedIndex = 0;
        incorrectLettersBuffer = "";
        wrongKeyFeedbackRemainingSec = 0;
        pickNewWord();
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
    }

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

    public GameplayState toGameplayState(int bestSurvivalSecondsStored) {
        double integrity = healthUnits / (double) MAX_HEALTH_UNITS;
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
            incorrectLettersBuffer);

        return new GameplayState(
            integrity,
            score,
            high,
            "ENDLESS",
            1,
            0,
            getWaveProgressForUi(),
            healthUnits,
            threatLevelLabel(),
            wpm,
            buildPowerUpDisplay(),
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
