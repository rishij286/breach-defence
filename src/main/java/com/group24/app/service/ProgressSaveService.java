package com.group24.app.service;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Persists WPM, score, level, high score, best endless survival time, and settings such as
 * session time limit to a per-user JSON file.
 */
public class ProgressSaveService {

    public static final int CURRENT_SCHEMA_VERSION = 3;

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
        int schemaVersion
    ) {
        public static ProgressSnapshot defaults(String username) {
            String user = username == null ? "" : username.trim();
            return new ProgressSnapshot(user, 0, 0, "ROUND 1", 0, 0, 0, 1, DEFAULT_SESSION_TIME_LIMIT, 0L,
                CURRENT_SCHEMA_VERSION);
        }
    }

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

    public ProgressSaveService() {
        this(resolveProjectRoot().resolve("player_progress"));
    }

    ProgressSaveService(Path progressDir) {
        this.progressDir = progressDir;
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
            CURRENT_SCHEMA_VERSION
        );
        return saveSnapshot(snapshot);
    }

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
            CURRENT_SCHEMA_VERSION
        );
        return saveSnapshot(normalized);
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

    private boolean saveSnapshot(ProgressSnapshot snapshot) {
        if (snapshot == null || snapshot.username() == null || snapshot.username().isBlank()) {
            return false;
        }
        try {
            Files.createDirectories(progressDir);
        } catch (IOException e) {
            return false;
        }
        Path file = progressDir.resolve(safeFileName(snapshot.username()) + ".json");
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

    public ProgressSnapshot loadProgress(String username) {
        if (username == null || username.isBlank()) {
            return ProgressSnapshot.defaults("");
        }
        return loadProgress(username, username);
    }

    public ProgressSnapshot loadProgress(String canonicalUsername, String... alternateIds) {
        if (canonicalUsername == null || canonicalUsername.isBlank()) {
            return ProgressSnapshot.defaults("");
        }
        String canonical = canonicalUser(canonicalUsername);
        Path canonicalFile = progressDir.resolve(safeFileName(canonical) + ".json");

        Path source = canonicalFile;
        if (!Files.isRegularFile(source) && alternateIds != null) {
            for (String alias : alternateIds) {
                if (alias == null || alias.isBlank()) {
                    continue;
                }
                Path aliasFile = progressDir.resolve(safeFileName(alias.trim()) + ".json");
                if (Files.isRegularFile(aliasFile)) {
                    source = aliasFile;
                    break;
                }
            }
        }
        ProgressSnapshot snapshot = ProgressSnapshot.defaults(canonical);
        boolean needsMigrationWrite = false;

        if (Files.isRegularFile(source)) {
            try {
                String content = Files.readString(source, StandardCharsets.UTF_8);
                snapshot = parseSnapshot(content, canonical);
                // migrate files from older schema or missing fields to full v2 schema
                needsMigrationWrite = !hasField(content, "schemaVersion")
                    || !hasField(content, "highestCompletedMission")
                    || !hasField(content, "currentMissionNumber")
                    || !hasField(content, "sessionTimeLimit")
                    || snapshot.schemaVersion() < CURRENT_SCHEMA_VERSION;
            } catch (IOException e) {
                snapshot = ProgressSnapshot.defaults(canonical);
                needsMigrationWrite = true;
            }
        } else {
            // Ensure each logged-in account gets a persisted progress file immediately.
            needsMigrationWrite = true;
        }

        if (!source.equals(canonicalFile)) {
            needsMigrationWrite = true;
        }

        if (needsMigrationWrite) {
            saveProgress(snapshot);
        }
        return snapshot;
    }

    private static final Pattern BEST_SURVIVAL_PATTERN =
        Pattern.compile("\"bestSurvivalSeconds\"\\s*:\\s*(\\d+)");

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
        ProgressSnapshot existing = loadProgress(session.getLoggedInUser());
        ProgressSnapshot snapshot = new ProgressSnapshot(
            canonicalUser(session.getLoggedInUser()),
            session.getLastWpm(),
            session.getLastScore(),
            session.getLastLevel(),
            session.getLastHighScore(),
            Math.max(session.getBestSurvivalSeconds(), existing.bestSurvivalSeconds()),
            Math.max(session.getHighestCompletedMission(), existing.highestCompletedMission()),
            Math.max(1, session.getCurrentMissionNumber()),
            normalizeSessionTimeLimit(session.getSessionTimeLimit()),
            System.currentTimeMillis(),
            CURRENT_SCHEMA_VERSION
        );
        return saveProgress(snapshot);
    }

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
            + "  \"savedAtEpochMs\": " + snapshot.savedAtEpochMs() + "\n"
            + "}\n";
    }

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

    private static boolean hasField(String json, String fieldName) {
        Pattern pattern = Pattern.compile("\\\"" + Pattern.quote(fieldName) + "\\\"\\s*:");
        return pattern.matcher(json).find();
    }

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
        // Normalize currentMissionNumber: should always progress to the next unplayed mission.
        // If a mission is completed, the next mission is unlocked. Otherwise, stay on the same mission.
        int currentMissionNumber = Math.max(1, highestCompletedMission + 1);
        long savedAtEpochMs = Math.max(0L, parseLongField(json, "savedAtEpochMs", 0L));
        String sessionTimeLimit = parseStringField(json, "sessionTimeLimit", DEFAULT_SESSION_TIME_LIMIT);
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
            Math.max(schemaVersion, 1)
        );
    }

    private static String canonicalUser(String username) {
        return username == null ? "" : username.trim();
    }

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
