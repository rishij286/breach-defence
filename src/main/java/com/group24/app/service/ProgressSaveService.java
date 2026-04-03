/**
 * Saves and loads per-user gameplay progress data.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Yuvraj Sharma
 */
package com.group24.app.service;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.group24.app.game.Achievement;

/**
 * Saves and loads per-user gameplay progress data.
 */
public class ProgressSaveService {

    public static final int CURRENT_SCHEMA_VERSION = 6;

    /** Maximum WPM samples stored per user (oldest dropped when exceeded). */
    public static final int WPM_HISTORY_MAX_POINTS = 200;

    /**
     * One mission/session WPM sample for the dashboard trend chart.
     *
     * @param epochMs wall-clock millis when the mission ended (or was saved)
     * @param wpm     words per minute for that run
     */
    public record WpmHistoryPoint(long epochMs, int wpm) {
    }

    /** Default session time limit label (matches Settings UI combo). */
    public static final String DEFAULT_SESSION_TIME_LIMIT = "30 minutes";

    public record ProgressSnapshot(
        String username,
        int wpm,
        int score,
        String level,
        int highScore,
        int bestSurvivalSeconds,
        int highestCompletedMission,
        int currentMissionNumber,
        String sessionTimeLimit,
        long savedAtEpochMs,
        int schemaVersion,
        int lifetimeTotalCharacters,
        int lifetimeTotalMistakes,
        int lifetimeTotalWordsNeutralized,
        int lifetimeTotalPlayTimeSeconds,
        int lifetimeBestSessionWpm,
        int lifetimeMissionsPlayed,
        long lifetimeWpmSum,
        List<WpmHistoryPoint> wpmHistory,
        List<String> achievementsUnlocked
    ) {
        public static ProgressSnapshot defaults(String username) {
            String user = username == null ? "" : username.trim();
            return new ProgressSnapshot(user, 0, 0, "ROUND 1", 0, 0, 0, 1, DEFAULT_SESSION_TIME_LIMIT, 0L,
                CURRENT_SCHEMA_VERSION, 0, 0, 0, 0, 0, 0, 0L, List.of(), List.of());
        }
    }

    /**
     * Loaded progress plus the on-disk file stem (basename without {@code .json}) used for saves.
     */
    public record LoadedProgress(ProgressSnapshot snapshot, String storageStem) {
    }

    /**
     * Finds the project root by walking up from the compiled class location or the working directory.
     *
     * @return the most likely project root directory
     */
    private static Path resolveProjectRoot() {
        try {
            Path classDir = Path.of(ProgressSaveService.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI()).toAbsolutePath().normalize();
            Path current = classDir;
            for (int i = 0; i < 10; i++) {
                if (Files.exists(current.resolve("pom.xml"))) {
                    return current;
                }
                Path parent = current.getParent();
                if (parent == null || parent.equals(current)) {
                    break;
                }
                current = parent;
            }
        } catch (URISyntaxException ignored) {
            // fallback below
        }
        Path cwd = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        Path current = cwd;
        for (int i = 0; i < 10; i++) {
            if (Files.exists(current.resolve("pom.xml"))) {
                return current;
            }
            Path parent = current.getParent();
            if (parent == null || parent.equals(current)) {
                break;
            }
            current = parent;
        }
        return cwd;
    }

    private final Path progressDir;

    /**
     * Creates a service that stores progress in the default player progress folder.
     */
    public ProgressSaveService() {
        this(resolveProjectRoot().resolve("player_progress"));
    }

    /**
     * Creates a service that stores progress in a custom directory.
     *
     * @param progressDir directory used to store progress files
     */
    ProgressSaveService(Path progressDir) {
        this.progressDir = progressDir;
    }

    /**
     * Limits the number of WPM samples kept in memory.
     *
     * @param list WPM history to cap
     * @return a list containing at most {@value #WPM_HISTORY_MAX_POINTS} points
     */
    static List<WpmHistoryPoint> capWpmHistory(List<WpmHistoryPoint> list) {
        if (list == null || list.isEmpty()) {
            return List.of();
        }
        if (list.size() <= WPM_HISTORY_MAX_POINTS) {
            return List.copyOf(list);
        }
        return List.copyOf(list.subList(list.size() - WPM_HISTORY_MAX_POINTS, list.size()));
    }

    /**
     * Normalizes achievement ids and removes duplicates.
     *
     * @param raw achievement ids to normalize
     * @return an immutable sorted list of valid achievement ids
     */
    static List<String> normalizeAchievementIds(List<String> raw) {
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        ArrayList<String> out = new ArrayList<>();
        for (String s : raw) {
            if (s != null && Achievement.isValidId(s.trim()) && !out.contains(s.trim())) {
                out.add(s.trim());
            }
        }
        Collections.sort(out);
        return List.copyOf(out);
    }

    /**
     * Writes session stats for the given user. No-op if {@code username} is null or blank.
     *
     * @return true if the file was written successfully
     */
    public boolean save(String username, int wpm, int score, String level, int highScore, int bestSurvivalSeconds) {
        ProgressSnapshot current = loadProgress(username);
        ProgressSnapshot snapshot = new ProgressSnapshot(
            canonicalUser(username),
            Math.max(0, wpm),
            Math.max(0, score),
            (level == null || level.isBlank()) ? "ROUND 1" : level,
            Math.max(0, highScore),
            Math.max(Math.max(0, bestSurvivalSeconds), current.bestSurvivalSeconds()),
            Math.max(0, current.highestCompletedMission()),
            Math.max(1, current.currentMissionNumber()),
            normalizeSessionTimeLimit(current.sessionTimeLimit()),
            System.currentTimeMillis(),
            CURRENT_SCHEMA_VERSION,
            current.lifetimeTotalCharacters(),
            current.lifetimeTotalMistakes(),
            current.lifetimeTotalWordsNeutralized(),
            current.lifetimeTotalPlayTimeSeconds(),
            current.lifetimeBestSessionWpm(),
            current.lifetimeMissionsPlayed(),
            current.lifetimeWpmSum(),
            capWpmHistory(current.wpmHistory()),
            normalizeAchievementIds(current.achievementsUnlocked())
        );
        return saveSnapshot(snapshot, safeFileName(canonicalUser(username)));
    }

    /**
     * Saves a fully built progress snapshot.
     *
     * @param snapshot snapshot to persist
     * @return true when the file was written successfully
     */
    public boolean saveProgress(ProgressSnapshot snapshot) {
        if (snapshot == null || snapshot.username() == null || snapshot.username().isBlank()) {
            return false;
        }
        ProgressSnapshot normalized = new ProgressSnapshot(
            canonicalUser(snapshot.username()),
            Math.max(0, snapshot.wpm()),
            Math.max(0, snapshot.score()),
            snapshot.level() == null || snapshot.level().isBlank() ? "ROUND 1" : snapshot.level(),
            Math.max(0, snapshot.highScore()),
            Math.max(0, snapshot.bestSurvivalSeconds()),
            Math.max(0, snapshot.highestCompletedMission()),
            Math.max(1, snapshot.currentMissionNumber()),
            normalizeSessionTimeLimit(snapshot.sessionTimeLimit()),
            snapshot.savedAtEpochMs() > 0 ? snapshot.savedAtEpochMs() : System.currentTimeMillis(),
            CURRENT_SCHEMA_VERSION,
            Math.max(0, snapshot.lifetimeTotalCharacters()),
            Math.max(0, snapshot.lifetimeTotalMistakes()),
            Math.max(0, snapshot.lifetimeTotalWordsNeutralized()),
            Math.max(0, snapshot.lifetimeTotalPlayTimeSeconds()),
            Math.max(0, snapshot.lifetimeBestSessionWpm()),
            Math.max(0, snapshot.lifetimeMissionsPlayed()),
            Math.max(0, snapshot.lifetimeWpmSum()),
            capWpmHistory(snapshot.wpmHistory()),
            normalizeAchievementIds(snapshot.achievementsUnlocked())
        );
        return saveSnapshot(normalized, safeFileName(normalized.username()));
    }

    /**
     * Deletes the persisted progress file for a user.
     *
     * @return true when a file existed and was deleted, false otherwise
     */
    public boolean deleteProgress(String username) {
        if (username == null || username.isBlank()) {
            return false;
        }
        Path file = progressDir.resolve(safeFileName(canonicalUser(username)) + ".json");
        try {
            return Files.deleteIfExists(file);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Resets persisted progress for a user back to default values.
     * This guarantees the canonical save file contains a clean snapshot,
     * even when no prior file existed.
     *
     * @return true when defaults were written successfully
     */
    public boolean resetProgress(String username) {
        if (username == null || username.isBlank()) {
            return false;
        }
        deleteProgress(username);
        return saveProgress(ProgressSnapshot.defaults(canonicalUser(username)));
    }

    /**
     * Updates the {@code username} field inside the existing progress JSON file for {@code oldUsername};
     * the on-disk filename stays the same (e.g. {@code group24.json}).
     *
     * @return false if the progress file exists but could not be read or written
     */
    public boolean renameProgressUsername(String oldUsername, String newUsername) {
        String oldC = canonicalUser(oldUsername);
        String newC = canonicalUser(newUsername);
        if (oldC.isBlank() || newC.isBlank()) {
            return false;
        }
        if (oldC.equalsIgnoreCase(newC)) {
            return true;
        }
        Path oldPath = progressDir.resolve(safeFileName(oldC) + ".json");
        if (!Files.isRegularFile(oldPath)) {
            return true;
        }
        try {
            String json = Files.readString(oldPath, StandardCharsets.UTF_8);
            ProgressSnapshot snap = parseSnapshot(json, newC);
            ProgressSnapshot renamed = new ProgressSnapshot(
                newC,
                snap.wpm(),
                snap.score(),
                snap.level(),
                snap.highScore(),
                snap.bestSurvivalSeconds(),
                snap.highestCompletedMission(),
                snap.currentMissionNumber(),
                snap.sessionTimeLimit(),
                snap.savedAtEpochMs(),
                snap.schemaVersion(),
                snap.lifetimeTotalCharacters(),
                snap.lifetimeTotalMistakes(),
                snap.lifetimeTotalWordsNeutralized(),
                snap.lifetimeTotalPlayTimeSeconds(),
                snap.lifetimeBestSessionWpm(),
                snap.lifetimeMissionsPlayed(),
                snap.lifetimeWpmSum(),
                snap.wpmHistory(),
                normalizeAchievementIds(snap.achievementsUnlocked()));
            return saveSnapshot(renamed, safeFileName(oldC));
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Writes a snapshot to the given persistence stem.
     *
     * @param snapshot snapshot to save
     * @param persistenceStem file stem to write to
     * @return true when the file was written successfully
     */
    private boolean saveSnapshot(ProgressSnapshot snapshot, String persistenceStem) {
        if (snapshot == null || snapshot.username() == null || snapshot.username().isBlank()) {
            return false;
        }
        if (persistenceStem == null || persistenceStem.isBlank()) {
            return false;
        }
        try {
            Files.createDirectories(progressDir);
        } catch (IOException e) {
            return false;
        }
        Path file = progressDir.resolve(safeFileName(persistenceStem) + ".json");
        String json = toJson(snapshot);
        try {
            Files.writeString(file, json, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Reads best endless survival seconds from the user's progress file, or 0 if missing.
     */
    public int loadBestSurvivalSeconds(String username) {
        return loadProgress(username).bestSurvivalSeconds();
    }

    /**
     * Loads the progress snapshot for a user.
     *
     * @param username username or email to load
     * @return the loaded progress snapshot, or defaults when no file exists
     */
    public ProgressSnapshot loadProgress(String username) {
        if (username == null || username.isBlank()) {
            return ProgressSnapshot.defaults("");
        }
        return loadProgress(username, username);
    }

    /**
     * Loads progress using a canonical username plus optional alternate ids.
     *
     * @param canonicalUsername canonical username to load
     * @param alternateIds alternate ids that may point to the same account
     * @return the loaded progress snapshot
     */
    public ProgressSnapshot loadProgress(String canonicalUsername, String... alternateIds) {
        return loadProgressWithStem(canonicalUsername, alternateIds).snapshot();
    }

    /**
     * Like {@link #loadProgress(String, String...)} but also returns the file stem used for persistence
     * (so the session can keep saving to the same path after an in-place username change).
     */
    public LoadedProgress loadProgressWithStem(String canonicalUsername, String... alternateIds) {
        if (canonicalUsername == null || canonicalUsername.isBlank()) {
            return new LoadedProgress(ProgressSnapshot.defaults(""), safeFileName(""));
        }
        String canonical = canonicalUser(canonicalUsername);
        String canonicalStem = safeFileName(canonical);
        Path canonicalFile = progressDir.resolve(canonicalStem + ".json");

        Path source = null;
        String persistenceStem = canonicalStem;
        boolean aliasPathMismatch = false;

        if (Files.isRegularFile(canonicalFile)) {
            source = canonicalFile;
        } else if (alternateIds != null) {
            for (String alias : alternateIds) {
                if (alias == null || alias.isBlank()) {
                    continue;
                }
                Path aliasFile = progressDir.resolve(safeFileName(alias.trim()) + ".json");
                if (Files.isRegularFile(aliasFile)) {
                    source = aliasFile;
                    aliasPathMismatch = !canonicalFile.equals(aliasFile);
                    persistenceStem = canonicalStem;
                    break;
                }
            }
        }

        if (source == null) {
            try {
                source = findProgressFileByJsonUsername(canonical, alternateIds);
            } catch (IOException ignored) {
                source = null;
            }
            if (source != null) {
                persistenceStem = storageStemFromPath(source);
                aliasPathMismatch = false;
            }
        }

        ProgressSnapshot snapshot = ProgressSnapshot.defaults(canonical);
        boolean needsMigrationWrite = false;

        if (source != null && Files.isRegularFile(source)) {
            try {
                String content = Files.readString(source, StandardCharsets.UTF_8);
                snapshot = parseSnapshot(content, canonical);
                needsMigrationWrite = !hasField(content, "schemaVersion")
                    || !hasField(content, "highestCompletedMission")
                    || !hasField(content, "currentMissionNumber")
                    || !hasField(content, "sessionTimeLimit")
                    || !hasField(content, "lifetimeTotalCharacters")
                    || !hasField(content, "wpmHistory")
                    || !hasField(content, "achievementsUnlocked")
                    || snapshot.schemaVersion() < CURRENT_SCHEMA_VERSION;
            } catch (IOException e) {
                snapshot = ProgressSnapshot.defaults(canonical);
                needsMigrationWrite = true;
            }
        } else {
            needsMigrationWrite = true;
        }

        if (aliasPathMismatch) {
            needsMigrationWrite = true;
        }

        if (needsMigrationWrite) {
            saveSnapshot(snapshot, persistenceStem);
        }
        return new LoadedProgress(snapshot, persistenceStem);
    }

    /**
     * Extracts the file stem from a JSON file path.
     *
     * @param file progress file path
     * @return the file stem without the {@code .json} suffix
     */
    private static String storageStemFromPath(Path file) {
        String name = file.getFileName().toString();
        if (name.endsWith(".json")) {
            return name.substring(0, name.length() - ".json".length());
        }
        return name;
    }

    /**
     * Finds a progress file whose JSON username matches one of the known ids.
     *
     * @param canonical canonical username to look for
     * @param alternateIds alternate ids that may appear in the file
     * @return a matching file path, or null when none is found
     * @throws IOException if the directory cannot be read
     */
    private Path findProgressFileByJsonUsername(String canonical, String[] alternateIds) throws IOException {
        if (!Files.isDirectory(progressDir)) {
            return null;
        }
        List<String> identities = new ArrayList<>();
        identities.add(canonical);
        if (alternateIds != null) {
            for (String a : alternateIds) {
                if (a != null && !a.isBlank()) {
                    identities.add(a.trim());
                }
            }
        }
        try (Stream<Path> stream = Files.list(progressDir)) {
            return stream
                .filter(p -> p.getFileName().toString().endsWith(".json"))
                .filter(Files::isRegularFile)
                .sorted()
                .filter(p -> {
                    try {
                        String json = Files.readString(p, StandardCharsets.UTF_8);
                        String fileUser = parseStringField(json, "username", "");
                        for (String id : identities) {
                            if (id.equalsIgnoreCase(fileUser)) {
                                return true;
                            }
                        }
                    } catch (IOException ignored) {
                        return false;
                    }
                    return false;
                })
                .findFirst()
                .orElse(null);
        }
    }

    /**
     * Reads a progress snapshot from the existing persistence stem.
     *
     * @param canonical canonical username to use in the returned snapshot
     * @param persistenceStem file stem to read
     * @return the loaded snapshot, or defaults when the file is missing or invalid
     */
    private ProgressSnapshot readSnapshotAtPersistenceStem(String canonical, String persistenceStem) {
        Path file = progressDir.resolve(safeFileName(persistenceStem) + ".json");
        if (!Files.isRegularFile(file)) {
            return ProgressSnapshot.defaults(canonical);
        }
        try {
            String content = Files.readString(file, StandardCharsets.UTF_8);
            return parseSnapshot(content, canonical);
        } catch (IOException e) {
            return ProgressSnapshot.defaults(canonical);
        }
    }

    private static final Pattern BEST_SURVIVAL_PATTERN =
        Pattern.compile("\"bestSurvivalSeconds\"\\s*:\\s*(\\d+)");

    /**
     * Parses the best survival time from raw JSON text.
     *
     * @param json JSON text
     * @return the parsed best survival time, or 0 when missing
     */
    static int parseBestSurvivalSeconds(String json) {
        if (json == null || json.isEmpty()) {
            return 0;
        }
        Matcher m = BEST_SURVIVAL_PATTERN.matcher(json);
        if (m.find()) {
            try {
                return Integer.parseInt(m.group(1));
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }

    /**
     * Saves using the current user and last recorded gameplay values from the session.
     */
    public boolean save(PlayerSession session) {
        if (session == null || session.getLoggedInUser() == null || session.getLoggedInUser().isBlank()) {
            return false;
        }
        String canonical = canonicalUser(session.getLoggedInUser());
        String stem = session.getProgressStorageStem();
        if (stem == null || stem.isBlank()) {
            stem = safeFileName(canonical);
        } else {
            stem = safeFileName(stem);
        }
        ProgressSnapshot existing = readSnapshotAtPersistenceStem(canonical, stem);
        session.refreshAchievementsFromStats();
        ProgressSnapshot snapshot = new ProgressSnapshot(
            canonical,
            session.getLastWpm(),
            session.getLastScore(),
            session.getLastLevel(),
            session.getLastHighScore(),
            Math.max(session.getBestSurvivalSeconds(), existing.bestSurvivalSeconds()),
            Math.max(session.getHighestCompletedMission(), existing.highestCompletedMission()),
            Math.max(1, session.getCurrentMissionNumber()),
            normalizeSessionTimeLimit(session.getSessionTimeLimit()),
            System.currentTimeMillis(),
            CURRENT_SCHEMA_VERSION,
            session.getLifetimeTotalCharacters(),
            session.getLifetimeTotalMistakes(),
            session.getLifetimeTotalWordsNeutralized(),
            session.getLifetimeTotalPlayTimeSeconds(),
            session.getLifetimeBestSessionWpm(),
            session.getLifetimeMissionsPlayed(),
            session.getLifetimeWpmSum(),
            capWpmHistory(session.getWpmHistory()),
            normalizeAchievementIds(session.getUnlockedAchievementIds())
        );
        return saveSnapshot(snapshot, stem);
    }

    /**
     * Normalizes the session time limit label for storage.
     *
     * @param value session time limit label
     * @return a supported session time limit label
     */
    private static String normalizeSessionTimeLimit(String value) {
        if (value == null || value.isBlank()) {
            return DEFAULT_SESSION_TIME_LIMIT;
        }
        String v = value.trim();
        if ("30 minutes".equals(v) || "60 minutes".equals(v) || "90 minutes".equals(v)) {
            return v;
        }
        return DEFAULT_SESSION_TIME_LIMIT;
    }

    /**
     * Converts a user name into a safe file name.
     *
     * @param username user name to sanitize
     * @return a safe file name stem
     */
    static String safeFileName(String username) {
        String base = username.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
        if (base.isEmpty()) {
            return "player";
        }
        if (base.length() > 80) {
            return base.substring(0, 80);
        }
        return base;
    }

    /**
     * Serializes a progress snapshot to JSON.
     *
     * @param snapshot snapshot to convert
     * @return JSON text representing the snapshot
     */
    static String toJson(ProgressSnapshot snapshot) {
        return "{\n"
            + "  \"schemaVersion\": " + CURRENT_SCHEMA_VERSION + ",\n"
            + "  \"username\": \"" + jsonEscape(snapshot.username()) + "\",\n"
            + "  \"wpm\": " + snapshot.wpm() + ",\n"
            + "  \"score\": " + snapshot.score() + ",\n"
            + "  \"level\": \"" + jsonEscape(snapshot.level()) + "\",\n"
            + "  \"highScore\": " + snapshot.highScore() + ",\n"
            + "  \"bestSurvivalSeconds\": " + snapshot.bestSurvivalSeconds() + ",\n"
            + "  \"highestCompletedMission\": " + snapshot.highestCompletedMission() + ",\n"
            + "  \"currentMissionNumber\": " + snapshot.currentMissionNumber() + ",\n"
            + "  \"sessionTimeLimit\": \"" + jsonEscape(normalizeSessionTimeLimit(snapshot.sessionTimeLimit())) + "\",\n"
            + "  \"lifetimeTotalCharacters\": " + snapshot.lifetimeTotalCharacters() + ",\n"
            + "  \"lifetimeTotalMistakes\": " + snapshot.lifetimeTotalMistakes() + ",\n"
            + "  \"lifetimeTotalWordsNeutralized\": " + snapshot.lifetimeTotalWordsNeutralized() + ",\n"
            + "  \"lifetimeTotalPlayTimeSeconds\": " + snapshot.lifetimeTotalPlayTimeSeconds() + ",\n"
            + "  \"lifetimeBestSessionWpm\": " + snapshot.lifetimeBestSessionWpm() + ",\n"
            + "  \"lifetimeMissionsPlayed\": " + snapshot.lifetimeMissionsPlayed() + ",\n"
            + "  \"lifetimeWpmSum\": " + snapshot.lifetimeWpmSum() + ",\n"
            + "  \"wpmHistory\": " + wpmHistoryToJson(snapshot.wpmHistory()) + ",\n"
            + "  \"achievementsUnlocked\": " + achievementsUnlockedToJson(snapshot.achievementsUnlocked()) + ",\n"
            + "  \"savedAtEpochMs\": " + snapshot.savedAtEpochMs() + "\n"
            + "}\n";
    }

    /**
     * Serializes achievement ids for JSON output.
     *
     * @param ids achievement ids to serialize
     * @return JSON array text
     */
    private static String achievementsUnlockedToJson(List<String> ids) {
        List<String> norm = normalizeAchievementIds(ids);
        if (norm.isEmpty()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < norm.size(); i++) {
            sb.append("    \"").append(jsonEscape(norm.get(i))).append("\"");
            if (i < norm.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("  ]");
        return sb.toString();
    }

    /**
     * Serializes WPM history points for JSON output.
     *
     * @param list WPM history points to serialize
     * @return JSON array text
     */
    private static String wpmHistoryToJson(List<WpmHistoryPoint> list) {
        List<WpmHistoryPoint> capped = capWpmHistory(list);
        if (capped.isEmpty()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < capped.size(); i++) {
            WpmHistoryPoint p = capped.get(i);
            sb.append("    {\"t\": ").append(p.epochMs()).append(", \"w\": ").append(p.wpm()).append("}");
            if (i < capped.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("  ]");
        return sb.toString();
    }

    /**
     * Parses WPM history points from raw JSON text.
     *
     * @param json JSON text
     * @return parsed WPM history points
     */
    private static List<WpmHistoryPoint> parseWpmHistory(String json) {
        int keyIdx = json.indexOf("\"wpmHistory\"");
        if (keyIdx < 0) {
            return List.of();
        }
        int openBracket = json.indexOf('[', keyIdx);
        if (openBracket < 0) {
            return List.of();
        }
        int depth = 0;
        int endBracket = -1;
        for (int i = openBracket; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '[') {
                depth++;
            } else if (c == ']') {
                depth--;
                if (depth == 0) {
                    endBracket = i;
                    break;
                }
            }
        }
        if (endBracket <= openBracket) {
            return List.of();
        }
        String inner = json.substring(openBracket + 1, endBracket);
        List<WpmHistoryPoint> out = new ArrayList<>();
        Pattern pointPattern = Pattern.compile("\\{\\s*\"t\"\\s*:\\s*(\\d+)\\s*,\\s*\"w\"\\s*:\\s*(\\d+)\\s*\\}");
        Matcher matcher = pointPattern.matcher(inner);
        while (matcher.find()) {
            try {
                long t = Long.parseLong(matcher.group(1));
                int w = Integer.parseInt(matcher.group(2));
                out.add(new WpmHistoryPoint(t, Math.max(0, w)));
            } catch (NumberFormatException ignored) {
                // skip malformed point
            }
        }
        return capWpmHistory(out);
    }

    /**
     * Parses an integer field from raw JSON text.
     *
     * @param json JSON text
     * @param fieldName field to read
     * @param defaultValue fallback value when the field is missing or invalid
     * @return the parsed integer or the fallback value
     */
    private static int parseIntField(String json, String fieldName, int defaultValue) {
        Pattern pattern = Pattern.compile("\\\"" + Pattern.quote(fieldName) + "\\\"\\s*:\\s*(-?\\d+)");
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException ignored) {
            return defaultValue;
        }
    }

    /**
     * Parses a long field from raw JSON text.
     *
     * @param json JSON text
     * @param fieldName field to read
     * @param defaultValue fallback value when the field is missing or invalid
     * @return the parsed long or the fallback value
     */
    private static long parseLongField(String json, String fieldName, long defaultValue) {
        Pattern pattern = Pattern.compile("\\\"" + Pattern.quote(fieldName) + "\\\"\\s*:\\s*(-?\\d+)");
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            return defaultValue;
        }
        try {
            return Long.parseLong(matcher.group(1));
        } catch (NumberFormatException ignored) {
            return defaultValue;
        }
    }

    /**
     * Parses a string field from raw JSON text.
     *
     * @param json JSON text
     * @param fieldName field to read
     * @param defaultValue fallback value when the field is missing or invalid
     * @return the parsed string or the fallback value
     */
    private static String parseStringField(String json, String fieldName, String defaultValue) {
        Pattern pattern = Pattern.compile("\\\"" + Pattern.quote(fieldName) + "\\\"\\s*:\\s*\\\"([^\\\"]*)\\\"");
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            return defaultValue;
        }
        return matcher.group(1)
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\t", "\t")
            .replace("\\\"", "\"")
            .replace("\\\\", "\\");
    }

    /**
     * Checks whether a JSON field is present.
     *
     * @param json JSON text
     * @param fieldName field to look for
     * @return true when the field exists in the text
     */
    private static boolean hasField(String json, String fieldName) {
        Pattern pattern = Pattern.compile("\\\"" + Pattern.quote(fieldName) + "\\\"\\s*:");
        return pattern.matcher(json).find();
    }

    /**
     * Parses a complete progress snapshot from raw JSON text.
     *
     * @param json JSON text
     * @param canonicalUsername username to use in the returned snapshot
     * @return a parsed snapshot or defaults when the JSON is blank
     */
    private static ProgressSnapshot parseSnapshot(String json, String canonicalUsername) {
        if (json == null || json.isBlank()) {
            return ProgressSnapshot.defaults(canonicalUsername);
        }
        String level = parseStringField(json, "level", "ROUND 1");
        int schemaVersion = Math.max(1, parseIntField(json, "schemaVersion", 1));
        int wpm = Math.max(0, parseIntField(json, "wpm", 0));
        int score = Math.max(0, parseIntField(json, "score", 0));
        int highScore = Math.max(0, parseIntField(json, "highScore", 0));
        int bestSurvivalSeconds = Math.max(0, parseIntField(json, "bestSurvivalSeconds", parseBestSurvivalSeconds(json)));
        int highestCompletedMission = Math.max(0, parseIntField(json, "highestCompletedMission", 0));
        int currentMissionNumber = Math.max(1, highestCompletedMission + 1);
        long savedAtEpochMs = Math.max(0L, parseLongField(json, "savedAtEpochMs", 0L));
        String sessionTimeLimit = parseStringField(json, "sessionTimeLimit", DEFAULT_SESSION_TIME_LIMIT);
        int lifetimeTotalCharacters = Math.max(0, parseIntField(json, "lifetimeTotalCharacters", 0));
        int lifetimeTotalMistakes = Math.max(0, parseIntField(json, "lifetimeTotalMistakes", 0));
        int lifetimeTotalWordsNeutralized = Math.max(0, parseIntField(json, "lifetimeTotalWordsNeutralized", 0));
        int lifetimeTotalPlayTimeSeconds = Math.max(0, parseIntField(json, "lifetimeTotalPlayTimeSeconds", 0));
        int lifetimeBestSessionWpm = Math.max(0, parseIntField(json, "lifetimeBestSessionWpm", 0));
        int lifetimeMissionsPlayed = Math.max(0, parseIntField(json, "lifetimeMissionsPlayed", 0));
        long lifetimeWpmSum = Math.max(0, parseLongField(json, "lifetimeWpmSum", 0L));
        List<WpmHistoryPoint> wpmHistory = parseWpmHistory(json);
        List<String> achievementsUnlocked = parseAchievementsUnlocked(json);
        return new ProgressSnapshot(
            canonicalUsername,
            wpm,
            score,
            level == null || level.isBlank() ? "ROUND 1" : level,
            highScore,
            bestSurvivalSeconds,
            highestCompletedMission,
            currentMissionNumber,
            normalizeSessionTimeLimit(sessionTimeLimit),
            savedAtEpochMs,
            Math.max(schemaVersion, 1),
            lifetimeTotalCharacters,
            lifetimeTotalMistakes,
            lifetimeTotalWordsNeutralized,
            lifetimeTotalPlayTimeSeconds,
            lifetimeBestSessionWpm,
            lifetimeMissionsPlayed,
            lifetimeWpmSum,
            wpmHistory,
            achievementsUnlocked
        );
    }

    /**
     * Parses unlocked achievement ids from raw JSON text.
     *
     * @param json JSON text
     * @return normalized achievement ids
     */
    private static List<String> parseAchievementsUnlocked(String json) {
        int key = json.indexOf("\"achievementsUnlocked\"");
        if (key < 0) {
            return List.of();
        }
        int open = json.indexOf('[', key);
        if (open < 0) {
            return List.of();
        }
        int depth = 0;
        int end = -1;
        for (int i = open; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '[') {
                depth++;
            } else if (c == ']') {
                depth--;
                if (depth == 0) {
                    end = i;
                    break;
                }
            }
        }
        if (end <= open) {
            return List.of();
        }
        String inner = json.substring(open + 1, end);
        List<String> raw = new ArrayList<>();
        Matcher m = Pattern.compile("\"([^\"]+)\"").matcher(inner);
        while (m.find()) {
            raw.add(m.group(1));
        }
        return normalizeAchievementIds(raw);
    }

    /**
     * Normalizes a username for persistence.
     *
     * @param username username to normalize
     * @return trimmed username or an empty string
     */
    private static String canonicalUser(String username) {
        return username == null ? "" : username.trim();
    }

    /**
     * Escapes text for JSON output.
     *
     * @param s string to escape
     * @return escaped JSON string content
     */
    private static String jsonEscape(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }
}
