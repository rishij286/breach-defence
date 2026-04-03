/**
 * Contains unit tests for the main application entry point.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Vinesh Ranganathan
 *
 * Notes:
 * Test cases were designed with some assistance from AI tools to identify edge cases,
 * but all test implementations were written by the team.
 */
package com.group24.app;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

class MainAppTest {

    /**
     * Tests that the MainApp class is available to the test runtime.
     */
    @Test
    void classIsAvailable() {
        assertNotNull(MainApp.class);
    }
}
