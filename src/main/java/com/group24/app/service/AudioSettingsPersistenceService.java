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
 * Persists global audio settings across app restarts.
 */
public class AudioSettingsPersistenceService {

    private static final int CURRENT_SCHEMA_VERSION = 1;

    public record AudioSettingsSnapshot(
        int masterPercent,
        int musicPercent,
        int sfxPercent,
        boolean muteAll,
        long savedAtEpochMs,
        int schemaVersion
    ) {
        public static AudioSettingsSnapshot defaults() {
            return new AudioSettingsSnapshot(100, 100, 100, false, 0L, CURRENT_SCHEMA_VERSION);
        }

        public AudioSettingsSnapshot normalized() {
            return new AudioSettingsSnapshot(
                clampPercent(masterPercent),
                clampPercent(musicPercent),
                clampPercent(sfxPercent),
                muteAll,
                savedAtEpochMs > 0 ? savedAtEpochMs : System.currentTimeMillis(),
                CURRENT_SCHEMA_VERSION
            );
        }
    }

    private final Path settingsFile;

    public AudioSettingsPersistenceService() {
        this(resolveProjectRoot().resolve("player_progress").resolve("audio_settings.json"));
    }

    AudioSettingsPersistenceService(Path settingsFile) {
        this.settingsFile = settingsFile;
    }

    public AudioSettingsSnapshot loadOrDefault() {
        if (!Files.isRegularFile(settingsFile)) {
            AudioSettingsSnapshot defaults = AudioSettingsSnapshot.defaults().normalized();
            save(defaults);
            return defaults;
        }
        try {
            String json = Files.readString(settingsFile, StandardCharsets.UTF_8);
            AudioSettingsSnapshot loaded = parse(json).normalized();
            // Rewrite to current schema and complete fields when needed.
            save(loaded);
            return loaded;
        } catch (IOException e) {
            AudioSettingsSnapshot defaults = AudioSettingsSnapshot.defaults().normalized();
            save(defaults);
            return defaults;
        }
    }

    public boolean save(AudioSettingsSnapshot snapshot) {
        if (snapshot == null) {
            return false;
        }
        AudioSettingsSnapshot normalized = snapshot.normalized();
        try {
            Path parent = settingsFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(
                settingsFile,
                toJson(normalized),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
            );
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static AudioSettingsSnapshot parse(String json) {
        if (json == null || json.isBlank()) {
            return AudioSettingsSnapshot.defaults();
        }
        int master = parseInt(json, "masterPercent", 100);
        int music = parseInt(json, "musicPercent", 100);
        int sfx = parseInt(json, "sfxPercent", 100);
        boolean mute = parseBoolean(json, "muteAll", false);
        long savedAt = parseLong(json, "savedAtEpochMs", 0L);
        int schema = parseInt(json, "schemaVersion", CURRENT_SCHEMA_VERSION);
        return new AudioSettingsSnapshot(master, music, sfx, mute, savedAt, schema);
    }

    private static String toJson(AudioSettingsSnapshot snapshot) {
        return "{\n"
            + "  \"schemaVersion\": " + CURRENT_SCHEMA_VERSION + ",\n"
            + "  \"masterPercent\": " + snapshot.masterPercent() + ",\n"
            + "  \"musicPercent\": " + snapshot.musicPercent() + ",\n"
            + "  \"sfxPercent\": " + snapshot.sfxPercent() + ",\n"
            + "  \"muteAll\": " + snapshot.muteAll() + ",\n"
            + "  \"savedAtEpochMs\": " + snapshot.savedAtEpochMs() + "\n"
            + "}\n";
    }

    private static int parseInt(String json, String fieldName, int defaultValue) {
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

    private static long parseLong(String json, String fieldName, long defaultValue) {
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

    private static boolean parseBoolean(String json, String fieldName, boolean defaultValue) {
        Pattern pattern = Pattern.compile("\\\"" + Pattern.quote(fieldName) + "\\\"\\s*:\\s*(true|false)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(matcher.group(1));
    }

    private static int clampPercent(int percent) {
        return Math.max(0, Math.min(100, percent));
    }

    private static Path resolveProjectRoot() {
        try {
            Path classDir = Path.of(AudioSettingsPersistenceService.class.getProtectionDomain()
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
}
