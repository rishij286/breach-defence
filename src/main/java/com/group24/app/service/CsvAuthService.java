/**
 * Handles CSV based account storage and lookup.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Yuvraj Sharma
 */
package com.group24.app.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * CSV-based authentication service.
 * <p>
 * Manages user credentials in a CSV file with columns: email, username, password, pin.
 * Validates logins against users stored in the CSV. New users are appended via
 * registration; optional plain-text parent PIN is stored for settings lock. No backend server.
 * </p>
 *
 * @version 1.0
 */
public class CsvAuthService {

    /**
     * Email and username from a row in {@code users.csv}.
     *
     * @param email    email column
     * @param username username column
     */
    public record CsvUserProfile(String email, String username) {
    }

    /** Username for the shared team account. */
    private static final String TEAM_USERNAME = "group24";
    /** Email for the shared team account. */
    private static final String TEAM_EMAIL = "group24@gmail.com";
    /** Password for the shared team account. */
    private static final String TEAM_PASSWORD = "group24";
    /** Legacy header before the {@code pin} column was added. */
    private static final String CSV_HEADER_LEGACY = "email,username,password";
    /** Header row for the CSV file. */
    private static final String CSV_HEADER = "email,username,password,pin";

    private static final Pattern USERNAME_RENAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{1,64}$");

    /** Path to the CSV file storing user credentials. */
    private final Path csvPath;

    /**
     * Creates a CsvAuthService using {@code users.csv} in the JVM working directory
     * ({@code user.dir}), i.e. the folder from which the app is launched (IDE run
     * working directory, {@code mvn} cwd, or directory used to start a JAR).
     */
    public CsvAuthService() {
        this(Path.of(System.getProperty("user.dir")).resolve("users.csv").normalize());
    }

    /**
     * Creates a CsvAuthService with a custom CSV path.
     * <p>
     * Used primarily for testing with a temporary file to avoid polluting the project
     * users.csv.
     * </p>
     *
     * @param csvPath path to the CSV file for storing and reading user credentials
     */
    public CsvAuthService(Path csvPath) {
        this.csvPath = csvPath;
    }

    /**
     * Ensures the CSV file exists with header row and team account.
     * <p>
     * If the file does not exist, creates it with the header including {@code pin}
     * and a row for the team account (group24@gmail.com, group24, group24, empty pin).
     * If the file exists with the legacy 3-column header, it is migrated in place.
     * </p>
     */
    public void ensureFileExists() {
        if (Files.exists(csvPath)) {
            migrateLegacyCsvIfNeeded();
            return;
        }
        try {
            Path parent = csvPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException ignored) {
            // parent may be null (current dir)
        }
        try {
            String content = CSV_HEADER + "\n" + dataLine(TEAM_EMAIL, TEAM_USERNAME, TEAM_PASSWORD, "") + "\n";
            Files.writeString(csvPath, content, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create users.csv", e);
        }
    }

    /**
     * Upgrades {@code email,username,password} files to include an empty {@code pin} column.
      *
     */
    private void migrateLegacyCsvIfNeeded() {
        try {
            if (!Files.exists(csvPath)) {
                return;
            }
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            if (lines.isEmpty()) {
                return;
            }
            String header = lines.get(0).trim();
            if (CSV_HEADER.equals(header)) {
                return;
            }
            if (!CSV_HEADER_LEGACY.equals(header)) {
                return;
            }
            StringBuilder out = new StringBuilder();
            out.append(CSV_HEADER).append('\n');
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = parseCsvLine(line);
                String email = parts.length > 0 ? parts[0] : "";
                String username = parts.length > 1 ? parts[1] : "";
                String password = parts.length > 2 ? parts[2] : "";
                String pin = parts.length > 3 ? parts[3] : "";
                out.append(dataLine(email, username, password, pin)).append('\n');
            }
            Files.writeString(csvPath, out.toString(), StandardCharsets.UTF_8,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        } catch (IOException ignored) {
            // leave file unchanged if migration fails
        }
    }

    /**
     * Builds one CSV data row.
     *
     * @param email user email
     * @param username user name
     * @param password user password
     * @param pin stored parent PIN
     * @return one escaped CSV line
     */
    private String dataLine(String email, String username, String password, String pin) {
        return escapeCsv(email) + "," + escapeCsv(username) + "," + escapeCsv(password) + "," + escapeCsv(pin == null ? "" : pin);
    }

    /**
     * Validates login credentials against the CSV file.
     * <p>
     * Looks up the user in the CSV by username or email and verifies the password
     * matches. Only users present in the CSV can log in.
     * </p>
     *
     * @param usernameOrEmail username or email entered by the user
     * @param password        password entered by the user
     * @return true if credentials match a CSV user; false otherwise
     */
    public boolean validateUser(String usernameOrEmail, String password) {
        if (usernameOrEmail == null || password == null) {
            return false;
        }
        String id = usernameOrEmail.trim();
        if (id.isEmpty() || password.isEmpty()) {
            return false;
        }
        return findInCsv(id, password);
    }

    /**
     * Appends a new user to the CSV.
     *
     * @param email    user email
     * @param username username
     * @param password password
     * @throws IOException if write fails
     */
    public void appendUser(String email, String username, String password) throws IOException {
        ensureFileExists();
        if (Files.exists(csvPath)) {
            String existing = Files.readString(csvPath, StandardCharsets.UTF_8);
            if (!existing.isEmpty() && !existing.endsWith("\n")) {
                Files.writeString(csvPath, "\n", StandardCharsets.UTF_8, StandardOpenOption.APPEND);
            }
        }
        String line = dataLine(email, username, password, "") + "\n";
        Files.writeString(csvPath, line, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
    }

    /**
     * Returns the stored parent PIN for the account (plain text), or empty if unset.
     * Matches by canonical username (column 2) or email (column 1), case-insensitive.
    *
    * @param canonicalUsername username or email used to find the stored PIN
    * @return the stored PIN, or an empty string when none exists
     */
    public String getStoredPin(String canonicalUsername) {
        if (canonicalUsername == null || canonicalUsername.isBlank()) {
            return "";
        }
        String key = canonicalUsername.trim().toLowerCase();
        try {
            if (!Files.exists(csvPath)) {
                return "";
            }
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = parseCsvLine(lines.get(i));
                if (parts.length < 3) {
                    continue;
                }
                String email = parts[0].trim().toLowerCase();
                String username = parts[1].trim().toLowerCase();
                if (username.equals(key) || email.equals(key)) {
                    return parts.length >= 4 ? parts[3].trim() : "";
                }
            }
        } catch (IOException ignored) {
            return "";
        }
        return "";
    }

    /**
     * Sets or updates the parent PIN. If no PIN is stored yet, {@code oldPin} is ignored.
     * If a PIN exists, {@code oldPin} must match it (after trim).
     *
        * @param canonicalUsername username or email used to find the account row
        * @param oldPin current PIN value, if one already exists
        * @param newPin new PIN to store
     * @return false if user not found, new PIN blank, or existing PIN mismatch
     */
    public boolean updateStoredPin(String canonicalUsername, String oldPin, String newPin) {
        if (canonicalUsername == null || canonicalUsername.isBlank() || newPin == null || newPin.isBlank()) {
            return false;
        }
        String userKey = canonicalUsername.trim().toLowerCase();
        String trimmedNew = newPin.trim();
        String old = oldPin == null ? "" : oldPin.trim();
        try {
            migrateLegacyCsvIfNeeded();
            if (!Files.exists(csvPath)) {
                return false;
            }
            List<String> lines = new java.util.ArrayList<>(Files.readAllLines(csvPath, StandardCharsets.UTF_8));
            if (lines.isEmpty()) {
                return false;
            }
            int rowIndex = -1;
            String[] foundParts = null;
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = parseCsvLine(lines.get(i));
                if (parts.length < 3) {
                    continue;
                }
                String email = parts[0].trim().toLowerCase();
                String username = parts[1].trim().toLowerCase();
                if (username.equals(userKey) || email.equals(userKey)) {
                    rowIndex = i;
                    foundParts = parts;
                    break;
                }
            }
            if (rowIndex < 0 || foundParts == null) {
                return false;
            }
            String currentPin = foundParts.length >= 4 ? foundParts[3].trim() : "";
            if (!currentPin.isEmpty() && !currentPin.equals(old)) {
                return false;
            }
            String email = foundParts[0];
            String username = foundParts[1];
            String password = foundParts[2];
            lines.set(rowIndex, dataLine(email, username, password, trimmedNew));
            Files.writeString(csvPath, String.join("\n", lines) + "\n", StandardCharsets.UTF_8,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Renames the username column for the row matching {@code currentUsername} (username or email),
     * preserving email, password, and PIN.
     *
        * @param currentUsername username or email used to find the row
        * @param newUsername replacement username
     * @return empty if successful, or a user-facing error message
     */
    public Optional<String> renameUsername(String currentUsername, String newUsername) {
        if (currentUsername == null || currentUsername.isBlank()) {
            return Optional.of("No logged-in account.");
        }
        if (newUsername == null || newUsername.isBlank()) {
            return Optional.of("Username cannot be empty.");
        }
        String nu = newUsername.trim();
        if (!USERNAME_RENAME_PATTERN.matcher(nu).matches()) {
            return Optional.of("Use 1–64 characters: letters, numbers, dots, underscores, or hyphens.");
        }
        String key = currentUsername.trim().toLowerCase();
        if (key.equals(nu.toLowerCase())) {
            return Optional.empty();
        }
        try {
            migrateLegacyCsvIfNeeded();
            if (!Files.exists(csvPath)) {
                return Optional.of("Account file is missing.");
            }
            List<String> lines = new java.util.ArrayList<>(Files.readAllLines(csvPath, StandardCharsets.UTF_8));
            if (lines.size() < 2) {
                return Optional.of("No accounts found.");
            }
            int rowIndex = -1;
            String[] foundParts = null;
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = parseCsvLine(line);
                if (parts.length < 3) {
                    continue;
                }
                String email = parts[0].trim().toLowerCase();
                String username = parts[1].trim().toLowerCase();
                if (username.equals(key) || email.equals(key)) {
                    rowIndex = i;
                    foundParts = parts;
                    break;
                }
            }
            if (rowIndex < 0 || foundParts == null) {
                return Optional.of("Account not found in users file.");
            }
            String nuLower = nu.toLowerCase();
            for (int i = 1; i < lines.size(); i++) {
                if (i == rowIndex) {
                    continue;
                }
                String line = lines.get(i);
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = parseCsvLine(line);
                if (parts.length < 2) {
                    continue;
                }
                String email = parts[0].trim().toLowerCase();
                String username = parts[1].trim().toLowerCase();
                if (email.equals(nuLower) || username.equals(nuLower)) {
                    return Optional.of("That username is already taken.");
                }
            }
            String email = foundParts[0];
            String password = foundParts[2];
            String pin = foundParts.length >= 4 ? foundParts[3] : "";
            lines.set(rowIndex, dataLine(email, nu, password, pin));
            Files.writeString(csvPath, String.join("\n", lines) + "\n", StandardCharsets.UTF_8,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
            return Optional.empty();
        } catch (IOException e) {
            return Optional.of("Could not save username change.");
        }
    }

    /**
     * Checks if a username or email already exists in the CSV or is the team account.
     * <p>
     * Used during registration to prevent duplicate usernames or emails. Comparison
     * is case-insensitive for email and username.
     * </p>
     *
     * @param usernameOrEmail username or email to check for existence
     * @return true if the team account, or if a CSV row has matching email or username
     */
    public boolean existsByUsernameOrEmail(String usernameOrEmail) {
        if (usernameOrEmail == null || usernameOrEmail.isBlank()) {
            return false;
        }
        String id = usernameOrEmail.trim().toLowerCase();
        if (TEAM_USERNAME.equalsIgnoreCase(id) || TEAM_EMAIL.equalsIgnoreCase(id)) {
            return true;
        }
        try {
            if (!Files.exists(csvPath)) {
                return false;
            }
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            if (lines.size() < 2) {
                return false;
            }
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = parseCsvLine(lines.get(i));
                if (parts.length >= 3) {
                    String email = parts[0].trim().toLowerCase();
                    String username = parts[1].trim().toLowerCase();
                    if (email.equals(id) || username.equals(id)) {
                        return true;
                    }
                }
            }
        } catch (IOException e) {
            return false;
        }
        return false;
    }

    /**
     * Looks up a user in the CSV by username or email and verifies the password.
     *
     * @param usernameOrEmail username or email to look up
     * @param password        password to verify
     * @return true if a matching row is found with correct password; false otherwise
     */
    private boolean findInCsv(String usernameOrEmail, String password) {
        try {
            Path pathToRead = csvPath.toAbsolutePath().normalize();
            if (!Files.exists(pathToRead)) {
                return false;
            }
            List<String> lines = Files.readAllLines(pathToRead, StandardCharsets.UTF_8);
            if (lines.size() < 2) {
                return false;
            }
            String id = usernameOrEmail.toLowerCase();
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = parseCsvLine(lines.get(i));
                if (parts.length >= 3) {
                    String email = parts[0].trim().toLowerCase();
                    String username = parts[1].trim().toLowerCase();
                    String pwd = parts[2].trim();
                    boolean idMatch = email.equals(id) || username.equals(id);
                    if (idMatch && pwd.equals(password)) {
                        return true;
                    }
                }
            }
        } catch (IOException e) {
            return false;
        }
        return false;
    }

    /**
     * Resolves a stable identity key for persistence.
     * Prefers the stored username so login by email and username map to the same progress file.
     *
     * @param usernameOrEmail username or email entered by the user
     * @return the canonical username, or the input when no stored row is found
     */
    public String resolveCanonicalIdentity(String usernameOrEmail) {
        if (usernameOrEmail == null || usernameOrEmail.isBlank()) {
            return "";
        }
        String id = usernameOrEmail.trim();
        if (TEAM_USERNAME.equalsIgnoreCase(id) || TEAM_EMAIL.equalsIgnoreCase(id)) {
            return TEAM_USERNAME;
        }
        try {
            Path pathToRead = csvPath.toAbsolutePath().normalize();
            if (!Files.exists(pathToRead)) {
                return id;
            }
            List<String> lines = Files.readAllLines(pathToRead, StandardCharsets.UTF_8);
            if (lines.size() < 2) {
                return id;
            }
            String lowered = id.toLowerCase();
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = parseCsvLine(lines.get(i));
                if (parts.length >= 3) {
                    String email = parts[0].trim();
                    String username = parts[1].trim();
                    boolean idMatch = email.equalsIgnoreCase(lowered) || username.equalsIgnoreCase(lowered);
                    if (idMatch) {
                        return username.isBlank() ? id : username;
                    }
                }
            }
        } catch (IOException ignored) {
            return id;
        }
        return id;
    }

    /**
     * Looks up the CSV row for the given canonical username (column 2), case-insensitive.
     *
     * @param canonicalUsername stable username from {@link #resolveCanonicalIdentity(String)}
     * @return email and username from the file, or empty if not found
     */
    public Optional<CsvUserProfile> lookupProfile(String canonicalUsername) {
        if (canonicalUsername == null || canonicalUsername.isBlank()) {
            return Optional.empty();
        }
        String key = canonicalUsername.trim().toLowerCase();
        try {
            Path pathToRead = csvPath.toAbsolutePath().normalize();
            if (!Files.exists(pathToRead)) {
                return Optional.empty();
            }
            List<String> lines = Files.readAllLines(pathToRead, StandardCharsets.UTF_8);
            if (lines.size() < 2) {
                return Optional.empty();
            }
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = parseCsvLine(lines.get(i));
                if (parts.length >= 2) {
                    String email = parts[0].trim();
                    String username = parts[1].trim();
                    if (username.toLowerCase().equals(key)) {
                        return Optional.of(new CsvUserProfile(email, username));
                    }
                }
            }
        } catch (IOException ignored) {
            return Optional.empty();
        }
        return Optional.empty();
    }

    /**
     * Resolves the account email for a username or email identity.
     *
     * @param usernameOrEmail username or email entered by the user
     * @return the stored email address, or the original identity when it already looks like an email
     */
    public String resolveEmail(String usernameOrEmail) {
        if (usernameOrEmail == null || usernameOrEmail.isBlank()) {
            return "";
        }
        String id = usernameOrEmail.trim();
        if (TEAM_USERNAME.equalsIgnoreCase(id) || TEAM_EMAIL.equalsIgnoreCase(id)) {
            return TEAM_EMAIL;
        }
        try {
            Path pathToRead = csvPath.toAbsolutePath().normalize();
            if (!Files.exists(pathToRead)) {
                return id.contains("@") ? id : "";
            }
            List<String> lines = Files.readAllLines(pathToRead, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = parseCsvLine(lines.get(i));
                if (parts.length >= 3) {
                    String email = parts[0].trim();
                    String username = parts[1].trim();
                    boolean idMatch = email.equalsIgnoreCase(id) || username.equalsIgnoreCase(id);
                    if (idMatch) {
                        return email;
                    }
                }
            }
        } catch (IOException e) {
            return id.contains("@") ? id : "";
        }
        return id.contains("@") ? id : "";
    }

    /**
     * Escapes a value for safe inclusion in a CSV field.
     *
     * @param value string to escape
     * @return escaped string suitable for a CSV column
     */
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /**
     * Parses a single CSV line into column values, respecting quoted fields.
     *
     * @param line the CSV line to parse
     * @return array of column values
     */
    private String[] parseCsvLine(String line) {
        if (line == null || line.isEmpty()) {
            return new String[0];
        }
        java.util.List<String> result = new java.util.ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result.toArray(String[]::new);
    }
}
