package com.group24.app.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Unit tests for {@link CsvAuthService}.
 * <p>
 * Uses a temporary directory for the CSV file to avoid polluting the project. Tests cover
 * team account validation, CSV user registration and login, duplicate checking, and
 * edge cases (null, empty, wrong password).
 * </p>
 */
class CsvAuthServiceTest {

    /** Temporary directory for test CSV files (cleaned up after each test). */
    @TempDir
    Path tempDir;

    /** Path to the test users.csv file. */
    private Path csvPath;
    /** The CsvAuthService under test. */
    private CsvAuthService authService;

    /**
     * Initializes a fresh CsvAuthService with a temp CSV path before each test.
     */
    @BeforeEach
    void setUp() {
        csvPath = tempDir.resolve("users.csv");
        authService = new CsvAuthService(csvPath);
    }

    /** Verifies ensureFileExists creates the CSV file when it does not exist. */
    @Test
    void ensureFileExists_createsFileWithTeamAccount() {
        authService.ensureFileExists();

        assertTrue(csvPath.toFile().exists());
    }

    /** Verifies team account login with username "group24" is accepted. */
    @Test
    void validateUser_teamUsername_accepts() {
        authService.ensureFileExists();

        assertTrue(authService.validateUser("group24", "group24"));
    }

    /** Verifies team account login with email "group24@gmail.com" is accepted. */
    @Test
    void validateUser_teamEmail_accepts() {
        authService.ensureFileExists();

        assertTrue(authService.validateUser("group24@gmail.com", "group24"));
    }

    /** Verifies team account email login is case-insensitive. */
    @Test
    void validateUser_teamEmailCaseInsensitive_accepts() {
        authService.ensureFileExists();

        assertTrue(authService.validateUser("GROUP24@GMAIL.COM", "group24"));
    }

    /** Verifies wrong password for team account is rejected. */
    @Test
    void validateUser_wrongPassword_rejects() {
        authService.ensureFileExists();

        assertFalse(authService.validateUser("group24", "wrong"));
    }

    /** Verifies null or empty username/password is rejected. */
    @Test
    void validateUser_nullOrEmpty_rejects() {
        authService.ensureFileExists();

        assertFalse(authService.validateUser(null, "group24"));
        assertFalse(authService.validateUser("group24", null));
        assertFalse(authService.validateUser("", "group24"));
        assertFalse(authService.validateUser("group24", ""));
    }

    /** Verifies a user appended via appendUser can log in by username or email. */
    @Test
    void appendUser_and_validateUser_registeredUserCanLogin() throws IOException {
        authService.ensureFileExists();
        authService.appendUser("alice@test.com", "alice", "secret123");

        assertTrue(authService.validateUser("alice", "secret123"));
        assertTrue(authService.validateUser("alice@test.com", "secret123"));
    }

    /** Verifies wrong password for a registered user is rejected. */
    @Test
    void appendUser_wrongPassword_rejects() throws IOException {
        authService.ensureFileExists();
        authService.appendUser("bob@test.com", "bob", "mypass");

        assertFalse(authService.validateUser("bob", "wrongpass"));
    }

    /** Verifies existsByUsernameOrEmail returns true for team account. */
    @Test
    void existsByUsernameOrEmail_teamAccount_returnsTrue() {
        authService.ensureFileExists();

        assertTrue(authService.existsByUsernameOrEmail("group24"));
        assertTrue(authService.existsByUsernameOrEmail("group24@gmail.com"));
    }

    /** Verifies existsByUsernameOrEmail returns true for a registered user. */
    @Test
    void existsByUsernameOrEmail_registeredUser_returnsTrue() throws IOException {
        authService.ensureFileExists();
        authService.appendUser("charlie@test.com", "charlie", "pass");

        assertTrue(authService.existsByUsernameOrEmail("charlie"));
        assertTrue(authService.existsByUsernameOrEmail("charlie@test.com"));
    }

    /** Verifies existsByUsernameOrEmail returns false for unknown user. */
    @Test
    void existsByUsernameOrEmail_unknownUser_returnsFalse() {
        authService.ensureFileExists();

        assertFalse(authService.existsByUsernameOrEmail("unknown"));
        assertFalse(authService.existsByUsernameOrEmail("unknown@test.com"));
    }

    /** Verifies existsByUsernameOrEmail returns false for null or blank input. */
    @Test
    void existsByUsernameOrEmail_nullOrBlank_returnsFalse() {
        assertFalse(authService.existsByUsernameOrEmail(null));
        assertFalse(authService.existsByUsernameOrEmail(""));
        assertFalse(authService.existsByUsernameOrEmail("   "));
    }

    @Test
    void appendUser_writesFourColumnRow_emptyPin() throws IOException {
        authService.ensureFileExists();
        authService.appendUser("d@e.com", "dee", "pw");

        String content = Files.readString(csvPath, java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(content.contains("email,username,password,pin"));
        assertTrue(content.contains("dee"));
    }

    @Test
    void updateStoredPin_firstSet_thenChangeRequiresOld() throws IOException {
        authService.ensureFileExists();
        authService.appendUser("p@e.com", "pat", "secret");

        assertEquals("", authService.getStoredPin("pat"));
        assertTrue(authService.updateStoredPin("pat", "", "1111"));
        assertEquals("1111", authService.getStoredPin("pat"));
        assertFalse(authService.updateStoredPin("pat", "wrong", "2222"));
        assertTrue(authService.updateStoredPin("pat", "1111", "2222"));
        assertEquals("2222", authService.getStoredPin("pat"));
    }
}
