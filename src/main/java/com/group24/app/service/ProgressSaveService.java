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
 * Persists WPM, score, level, high score, and best endless survival time to a per-user JSON file.
 */
public class ProgressSaveService {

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
        if (username == null || username.isBlank()) {
            return false;
        }
        try {
            Files.createDirectories(progressDir);
        } catch (IOException e) {
            return false;
        }
        Path file = progressDir.resolve(safeFileName(username) + ".json");
        int mergedBest = Math.max(bestSurvivalSeconds, loadBestSurvivalSeconds(username));
        long savedAt = System.currentTimeMillis();
        String json = toJson(username.trim(), wpm, score, level, highScore, mergedBest, savedAt);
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
        if (username == null || username.isBlank()) {
            return 0;
        }
        Path file = progressDir.resolve(safeFileName(username.trim()) + ".json");
        if (!Files.isRegularFile(file)) {
            return 0;
        }
        try {
            String content = Files.readString(file, StandardCharsets.UTF_8);
            return parseBestSurvivalSeconds(content);
        } catch (IOException e) {
            return 0;
        }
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
        int merged = Math.max(session.getBestSurvivalSeconds(), loadBestSurvivalSeconds(session.getLoggedInUser()));
        return save(
            session.getLoggedInUser(),
            session.getLastWpm(),
            session.getLastScore(),
            session.getLastLevel(),
            session.getLastHighScore(),
            merged
        );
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

    static String toJson(String username, int wpm, int score, String level, int highScore,
                         int bestSurvivalSeconds, long savedAtEpochMs) {
        return "{\n"
            + "  \"username\": \"" + jsonEscape(username) + "\",\n"
            + "  \"wpm\": " + wpm + ",\n"
            + "  \"score\": " + score + ",\n"
            + "  \"level\": \"" + jsonEscape(level) + "\",\n"
            + "  \"highScore\": " + highScore + ",\n"
            + "  \"bestSurvivalSeconds\": " + bestSurvivalSeconds + ",\n"
            + "  \"savedAtEpochMs\": " + savedAtEpochMs + "\n"
            + "}\n";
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
