/**
 * Saves and loads per-user UI settings.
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Saves and loads UI settings for each logged-in user.
 */
public final class UiSettingsService {

    public static final int SCHEMA = 3;

    public record UiSettings(
        String difficulty,
        double wordSpeed,
        boolean powerUpsEnabled,
        boolean showAttackProgress,
        int volume,
        int musicVolume,
        int sfxVolume,
        boolean muteAll,
        String sessionTimeLimit,
        boolean requireBreaks,
        boolean progressReports,
        boolean soundOnKeypress,
        String powerUpKey1,
        String powerUpKey2,
        String powerUpKey3
    ) {
        /**
         * Returns the default UI settings.
         *
         * @return the default UI settings snapshot
         */
        public static UiSettings defaults() {
            return new UiSettings(
                "Normal",
                5.5,
                true,
                false,
                100,
                100,
                100,
                false,
                "30 minutes",
                false,
                true,
                true,
                "F1",
                "F2",
                "F3"
            );
        }
    }

    /**
     * Finds the project root by walking up from the compiled class location or the working directory.
     *
     * @return the most likely project root directory
     */
    private static Path resolveProjectRoot() {
        try {
            Path classDir = Path.of(UiSettingsService.class.getProtectionDomain()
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
            // fallback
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

    private final Path storeDir;

    /**
     * Creates a service that stores settings in the default progress folder.
     */
    public UiSettingsService() {
        this(resolveProjectRoot().resolve("player_progress"));
    }

    /**
     * Creates a service that stores settings in a custom directory.
     *
     * @param storeDir directory that contains the per-user UI settings files
     */
    UiSettingsService(Path storeDir) {
        this.storeDir = storeDir;
    }

    /**
     * Loads UI settings for the given user or returns the defaults when no file exists.
     *
     * @param username user name to load settings for
     * @return the stored settings or the defaults
     */
    public UiSettings load(String username) {
        if (username == null || username.isBlank()) {
            return UiSettings.defaults();
        }
        Path file = storeDir.resolve(ProgressSaveService.safeFileName(username.trim()) + "_ui.json");
        if (!Files.isRegularFile(file)) {
            return UiSettings.defaults();
        }
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            return parse(json);
        } catch (IOException e) {
            return UiSettings.defaults();
        }
    }

    /**
     * Removes persisted UI settings for an account (e.g. full reset).
     *
     * @param username user name whose settings should be removed
     * @return true if a file existed and was deleted
     */
    public boolean delete(String username) {
        if (username == null || username.isBlank()) {
            return false;
        }
        Path file = storeDir.resolve(ProgressSaveService.safeFileName(username.trim()) + "_ui.json");
        try {
            return Files.deleteIfExists(file);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Saves the supplied UI settings for the given user.
     *
     * @param username user name to store settings for
     * @param settings settings to save
     * @return true when the file was written successfully
     */
    public boolean save(String username, UiSettings settings) {
        if (username == null || username.isBlank() || settings == null) {
            return false;
        }
        try {
            Files.createDirectories(storeDir);
        } catch (IOException e) {
            return false;
        }
        Path file = storeDir.resolve(ProgressSaveService.safeFileName(username.trim()) + "_ui.json");
        String json = toJson(settings);
        try {
            Files.writeString(file, json, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Serializes UI settings to JSON.
     *
     * @param s settings to convert
     * @return JSON text
     */
    private static String toJson(UiSettings s) {
        return "{\n"
            + "  \"schema\": " + SCHEMA + ",\n"
            + "  \"difficulty\": \"" + jsonEscape(s.difficulty()) + "\",\n"
            + "  \"wordSpeed\": " + s.wordSpeed() + ",\n"
            + "  \"powerUpsEnabled\": " + s.powerUpsEnabled() + ",\n"
            + "  \"showAttackProgress\": " + s.showAttackProgress() + ",\n"
            + "  \"volume\": " + s.volume() + ",\n"
            + "  \"musicVolume\": " + s.musicVolume() + ",\n"
            + "  \"sfxVolume\": " + s.sfxVolume() + ",\n"
            + "  \"muteAll\": " + s.muteAll() + ",\n"
            + "  \"sessionTimeLimit\": \"" + jsonEscape(s.sessionTimeLimit()) + "\",\n"
            + "  \"requireBreaks\": " + s.requireBreaks() + ",\n"
            + "  \"progressReports\": " + s.progressReports() + ",\n"
            + "  \"soundOnKeypress\": " + s.soundOnKeypress() + ",\n"
            + "  \"powerUpKey1\": \"" + jsonEscape(s.powerUpKey1()) + "\",\n"
            + "  \"powerUpKey2\": \"" + jsonEscape(s.powerUpKey2()) + "\",\n"
            + "  \"powerUpKey3\": \"" + jsonEscape(s.powerUpKey3()) + "\"\n"
            + "}\n";
    }

    /**
     * Parses UI settings from JSON.
     *
     * @param json JSON text to parse
     * @return parsed settings or defaults when the text is blank
     */
    private static UiSettings parse(String json) {
        if (json == null || json.isBlank()) {
            return UiSettings.defaults();
        }
        UiSettings d = UiSettings.defaults();
        return new UiSettings(
            parseString(json, "difficulty", d.difficulty()),
            parseDouble(json, "wordSpeed", d.wordSpeed()),
            parseBool(json, "powerUpsEnabled", d.powerUpsEnabled()),
            parseBool(json, "showAttackProgress", d.showAttackProgress()),
            clamp100(parseInt(json, "volume", d.volume())),
            clamp100(parseInt(json, "musicVolume", d.musicVolume())),
            clamp100(parseInt(json, "sfxVolume", d.sfxVolume())),
            parseBool(json, "muteAll", d.muteAll()),
            parseString(json, "sessionTimeLimit", d.sessionTimeLimit()),
            parseBool(json, "requireBreaks", d.requireBreaks()),
            parseBool(json, "progressReports", d.progressReports()),
            parseBool(json, "soundOnKeypress", d.soundOnKeypress()),
            parseString(json, "powerUpKey1", d.powerUpKey1()),
            parseString(json, "powerUpKey2", d.powerUpKey2()),
            parseString(json, "powerUpKey3", d.powerUpKey3())
        );
    }

    /**
     * Clamps an integer to the 0 to 100 range.
     *
     * @param v value to clamp
     * @return clamped value
     */
    private static int clamp100(int v) {
        return Math.max(0, Math.min(100, v));
    }

    /**
     * Reads a double value from JSON.
     *
     * @param json JSON text
     * @param field field name
     * @param defaultValue value to use when the field is missing
     * @return parsed double or the default value
     */
    private static double parseDouble(String json, String field, double defaultValue) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*(-?[0-9]+\\.?[0-9]*(?:[eE][+-]?[0-9]+)?)");
        Matcher m = p.matcher(json);
        if (!m.find()) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(m.group(1));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Reads an integer value from JSON.
     *
     * @param json JSON text
     * @param field field name
     * @param defaultValue value to use when the field is missing
     * @return parsed integer or the default value
     */
    private static int parseInt(String json, String field, int defaultValue) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*(-?\\d+)");
        Matcher m = p.matcher(json);
        if (!m.find()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(m.group(1));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Reads a boolean value from JSON.
     *
     * @param json JSON text
     * @param field field name
     * @param defaultValue value to use when the field is missing
     * @return parsed boolean or the default value
     */
    private static boolean parseBool(String json, String field, boolean defaultValue) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*(true|false)");
        Matcher m = p.matcher(json);
        if (!m.find()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(m.group(1));
    }

    /**
     * Reads a string value from JSON.
     *
     * @param json JSON text
     * @param field field name
     * @param defaultValue value to use when the field is missing
     * @return parsed string or the default value
     */
    private static String parseString(String json, String field, String defaultValue) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher m = p.matcher(json);
        if (!m.find()) {
            return defaultValue;
        }
        return m.group(1)
            .replace("\\\"", "\"")
            .replace("\\\\", "\\");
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
