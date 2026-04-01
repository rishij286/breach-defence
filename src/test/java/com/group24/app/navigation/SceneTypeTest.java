package com.group24.app.navigation;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import org.junit.jupiter.api.Test;

class SceneTypeTest {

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
