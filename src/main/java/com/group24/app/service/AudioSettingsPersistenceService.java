/**
 * Saves and loads global audio settings for the application.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Vinesh Ranganathan
 */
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
 * Saves and loads the shared audio settings snapshot.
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
        /**
         * Returns the default audio settings snapshot.
         *
         * @return a snapshot with full volume, no mute, and the current schema version
         */
        public static AudioSettingsSnapshot defaults() {
            return new AudioSettingsSnapshot(100, 100, 100, false, 0L, CURRENT_SCHEMA_VERSION);
        }

        /**
         * Normalizes the snapshot values for safe persistence.
         *
         * @return a snapshot with clamped percentages and a valid saved time
         */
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

    /**
     * Creates a service that stores settings in the default project progress folder.
     */
    public AudioSettingsPersistenceService() {
        this(resolveProjectRoot().resolve("player_progress").resolve("audio_settings.json"));
    }

    /**
     * Creates a service that stores settings in a custom file path.
     *
     * @param settingsFile file used to read and write the audio settings snapshot
     */
    AudioSettingsPersistenceService(Path settingsFile) {
        this.settingsFile = settingsFile;
    }

    /**
     * Loads the saved audio settings or writes the default snapshot if no file exists.
     *
     * @return the loaded or default snapshot
     */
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

    /**
     * Writes the supplied snapshot to disk.
     *
     * @param snapshot snapshot to save
     * @return true when the file was written successfully
     */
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

    /**
     * Parses an audio settings snapshot from JSON.
     *
     * @param json JSON text to parse
     * @return a snapshot built from the provided text or the default snapshot when the text is empty
     */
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

    /**
     * Serializes an audio settings snapshot to JSON.
     *
     * @param snapshot snapshot to convert
     * @return JSON text for the snapshot
     */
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

    /**
     * Reads an integer field from JSON.
     *
     * @param json JSON text
     * @param fieldName field to read
     * @param defaultValue value to return when the field is missing or invalid
     * @return the parsed integer or the default value
     */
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

    /**
     * Reads a long field from JSON.
     *
     * @param json JSON text
     * @param fieldName field to read
     * @param defaultValue value to return when the field is missing or invalid
     * @return the parsed long or the default value
     */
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

    /**
     * Reads a boolean field from JSON.
     *
     * @param json JSON text
     * @param fieldName field to read
     * @param defaultValue value to return when the field is missing or invalid
     * @return the parsed boolean or the default value
     */
    private static boolean parseBoolean(String json, String fieldName, boolean defaultValue) {
        Pattern pattern = Pattern.compile("\\\"" + Pattern.quote(fieldName) + "\\\"\\s*:\\s*(true|false)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(matcher.group(1));
    }

    /**
     * Clamps a percentage value to the valid range.
     *
     * @param percent percentage value to clamp
     * @return a value between 0 and 100
     */
    private static int clampPercent(int percent) {
        return Math.max(0, Math.min(100, percent));
    }

    /**
     * Finds the project root by walking up from the compiled class location or the working directory.
     *
     * @return the most likely project root directory
     */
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
