/**
 * Contains unit tests for the scene navigation order.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Vinesh Ranganathan
 *
 * Notes:
 * Test cases were designed with some assistance from AI tools to identify edge cases,
 * but all test implementations were written by the team.
 */
package com.group24.app.navigation;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import org.junit.jupiter.api.Test;

class SceneTypeTest {

    /**
     * Tests that the scene type values expose the expected navigation order.
     */
    @Test
    void valuesExposeExpectedNavigationOrder() {
        assertArrayEquals(
            new SceneType[] {
                SceneType.LOGIN,
                SceneType.REGISTER,
                SceneType.HOME,
                SceneType.PLAYER_DASHBOARD,
                SceneType.GAMEPLAY,
                SceneType.SETTINGS,
                SceneType.TUTORIAL
            },
            SceneType.values()
        );
    }
}
