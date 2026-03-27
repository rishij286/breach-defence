package com.group24.app.service;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Optional;

/**
 * CSV-based authentication service.
 * <p>
 * Manages user credentials in a CSV file with columns: email, username, password.
 * Validates logins against users stored in the CSV. New users are appended via
 * registration; no backend server is required.
 * </p>
 *
 * @version 1.0
 */
public class CsvAuthService {

    /** Email and username from a CSV row (password is never exposed). */
    public record CsvUserRecord(String email, String username) {
    }

    /** Username for the shared team account. */
    private static final String TEAM_USERNAME = "group24";
    /** Email for the shared team account. */
    private static final String TEAM_EMAIL = "group24@gmail.com";
    /** Password for the shared team account. */
    private static final String TEAM_PASSWORD = "group24";
    /** Header row for the CSV file. */
    private static final String CSV_HEADER = "email,username,password";

    /** Path to the CSV file storing user credentials. */
    private final Path csvPath;

    /**
     * Resolves the project root (directory containing pom.xml) so user.csv is
     * always read/written in the same location. Uses class location first (reliable
     * for IDE/Maven runs), then falls back to walking up from user.dir.
     */
    private static Path resolveProjectRoot() {
        try {
            Path classDir = Path.of(CsvAuthService.class.getProtectionDomain()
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

    /**
     * Creates a CsvAuthService using user.csv in the project root (directory
     * containing pom.xml). Ensures the same file is used for read/write regardless
     * of how the app is launched.
     */
    public CsvAuthService() {
        this(resolveProjectRoot().resolve("user.csv"));
    }

    /**
     * Creates a CsvAuthService with a custom CSV path.
     * <p>
     * Used primarily for testing with a temporary file to avoid polluting the project
     * user.csv.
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
     * If the file does not exist, creates it with the header "email,username,password"
     * and a row for the team account (group24@gmail.com, group24, group24). Does nothing
     * if the file already exists.
     * </p>
     */
    public void ensureFileExists() {
        migrateLegacyUsersCsvIfNeeded();
        if (Files.exists(csvPath)) {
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
            String content = CSV_HEADER + "\n" + escapeCsv(TEAM_EMAIL) + "," + escapeCsv(TEAM_USERNAME) + "," + escapeCsv(TEAM_PASSWORD) + "\n";
            Files.writeString(csvPath, content, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create user.csv", e);
        }
    }

    /**
     * If {@code user.csv} is missing but legacy {@code users.csv} exists beside it, copies the file.
     */
    private void migrateLegacyUsersCsvIfNeeded() {
        try {
            if (Files.exists(csvPath)) {
                return;
            }
            Path legacy = csvPath.resolveSibling("users.csv");
            if (Files.exists(legacy)) {
                Files.copy(legacy, csvPath);
            }
        } catch (IOException ignored) {
            // ensureFileExists may create a fresh file below
        }
    }

    /**
     * Looks up email and username for a login id (matches email or username column, case-insensitive).
     *
     * @param usernameOrEmail session id or canonical username from {@link #resolveCanonicalIdentity(String)}
     */
    public Optional<CsvUserRecord> findProfile(String usernameOrEmail) {
        if (usernameOrEmail == null || usernameOrEmail.isBlank()) {
            return Optional.empty();
        }
        try {
            Path pathToRead = csvPath.toAbsolutePath().normalize();
            if (!Files.exists(pathToRead)) {
                return Optional.empty();
            }
            List<String> lines = Files.readAllLines(pathToRead, StandardCharsets.UTF_8);
            if (lines.size() < 2) {
                return Optional.empty();
            }
            String id = usernameOrEmail.trim().toLowerCase();
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = parseCsvLine(lines.get(i));
                if (parts.length >= 3) {
                    String email = parts[0].trim();
                    String username = parts[1].trim();
                    if (email.toLowerCase().equals(id) || username.toLowerCase().equals(id)) {
                        return Optional.of(new CsvUserRecord(email, username));
                    }
                }
            }
        } catch (IOException e) {
            return Optional.empty();
        }
        return Optional.empty();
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
        String line = escapeCsv(email) + "," + escapeCsv(username) + "," + escapeCsv(password) + "\n";
        Files.writeString(csvPath, line, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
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
     * Prefers username from CSV so login by email and username map to the same progress file.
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
     * Escapes a value for safe inclusion in a CSV field (handles commas, quotes, newlines).
     *
     * @param value the string to escape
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
