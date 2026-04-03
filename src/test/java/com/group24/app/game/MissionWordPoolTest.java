/**
 * Contains unit tests for the MissionWordPool helper.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Vinesh Ranganathan
 *
 * Notes:
 * Test cases were designed with some assistance from AI tools to identify edge cases,
 * but all test implementations were written by the team.
 */
package com.group24.app.game;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class MissionWordPoolTest {

    /**
     * Tests that the JSON parser reads the words array correctly.
     */
    @Test
    void parseWordsJson_readsWordsArray() throws Exception {
        String json = "{\"words\": [\"alpha\", \"beta\"]}";
        List<String> words = MissionWordPool.parseWordsJson(json);
        assertEquals(List.of("alpha", "beta"), words);
    }

    /**
     * Tests that the standard word pool loads as a non-empty list.
     */
    @Test
    void loadStandardPool_isNonEmpty() {
        List<String> pool = MissionWordPool.loadStandardPool();
        assertTrue(pool.size() > 50);
    }
}
