/**
 * Contains unit tests for the CsvAuthService class.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Yuvraj Sharma
 *
 * Notes:
 * Test cases were designed with some assistance from AI tools to identify edge cases,
 * but all test implementations were written by the team.
 */
package com.group24.app.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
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

    /**
     * Tests that appendUser writes a four-column row with an empty pin value.
     */
    @Test
    void appendUser_writesFourColumnRow_emptyPin() throws IOException {
        authService.ensureFileExists();
        authService.appendUser("d@e.com", "dee", "pw");

        String content = Files.readString(csvPath, java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(content.contains("email,username,password,pin"));
        assertTrue(content.contains("dee"));
    }

    /**
     * Tests that the first pin update succeeds and later changes require the old pin.
     */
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

    /**
     * Tests that team and team email identities resolve to the canonical group24 name.
     */
    @Test
    void resolveCanonicalIdentity_teamAndEmailMapToGroup24() {
        authService.ensureFileExists();
        assertEquals("group24", authService.resolveCanonicalIdentity("group24"));
        assertEquals("group24", authService.resolveCanonicalIdentity("GROUP24@GMAIL.COM"));
    }

    /**
     * Tests that a registered user resolves to the CSV username when looked up by email.
     */
    @Test
    void resolveCanonicalIdentity_registeredUserByEmailReturnsCsvUsername() throws IOException {
        authService.ensureFileExists();
        authService.appendUser("sam@x.com", "sammy", "pw");
        assertEquals("sammy", authService.resolveCanonicalIdentity("sam@x.com"));
        assertEquals("sammy", authService.resolveCanonicalIdentity("Sammy"));
    }

    /**
     * Tests that unknown users return the trimmed input as the canonical identity.
     */
    @Test
    void resolveCanonicalIdentity_unknownUserReturnsTrimmedInput() {
        assertEquals("nobody", authService.resolveCanonicalIdentity("  nobody  "));
    }

    /**
     * Tests that lookupProfile returns the stored row when queried by username.
     */
    @Test
    void lookupProfile_returnsRowByUsername() throws IOException {
        authService.ensureFileExists();
        authService.appendUser("z@z.com", "zeke", "p");
        Optional<CsvAuthService.CsvUserProfile> p = authService.lookupProfile("zeke");
        assertTrue(p.isPresent());
        assertEquals("z@z.com", p.get().email());
        assertEquals("zeke", p.get().username());
    }

    /**
     * Tests that lookupProfile returns an empty result for blank or unknown inputs.
     */
    @Test
    void lookupProfile_blankOrUnknown_empty() throws IOException {
        authService.ensureFileExists();
        assertTrue(authService.lookupProfile("").isEmpty());
        assertTrue(authService.lookupProfile("nope").isEmpty());
    }

    /**
     * Tests that renaming a username updates the stored username column.
     */
    @Test
    void renameUsername_successUpdatesUsernameColumn() throws IOException {
        authService.ensureFileExists();
        authService.appendUser("r@r.com", "oldname", "pw");
        assertTrue(authService.renameUsername("oldname", "newname").isEmpty());
        assertTrue(authService.validateUser("newname", "pw"));
        assertFalse(authService.validateUser("oldname", "pw"));
    }

    /**
     * Tests that renaming to the same username succeeds without changing the record.
     */
    @Test
    void renameUsername_sameName_noError() throws IOException {
        authService.ensureFileExists();
        authService.appendUser("s@s.com", "same", "pw");
        assertTrue(authService.renameUsername("same", "same").isEmpty());
    }

    /**
     * Tests that invalid new usernames are rejected during rename.
     */
    @Test
    void renameUsername_invalidNewUsername_returnsMessage() throws IOException {
        authService.ensureFileExists();
        authService.appendUser("t@t.com", "tom", "pw");
        assertTrue(authService.renameUsername("tom", "bad name").isPresent());
    }

    /**
     * Tests that duplicate target usernames are rejected during rename.
     */
    @Test
    void renameUsername_duplicateTarget_returnsMessage() throws IOException {
        authService.ensureFileExists();
        authService.appendUser("a@a.com", "alice", "p1");
        authService.appendUser("b@b.com", "bob", "p2");
        assertTrue(authService.renameUsername("alice", "bob").isPresent());
    }

    /**
     * Tests that blank rename inputs return validation messages.
     */
    @Test
    void renameUsername_blankInputs_returnMessages() {
        authService.ensureFileExists();
        assertTrue(authService.renameUsername("", "x").isPresent());
        assertTrue(authService.renameUsername("group24", "").isPresent());
    }
}
