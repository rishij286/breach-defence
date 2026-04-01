package com.group24.app.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class MissionWordPoolTest {

    @Test
    void parseWordsJson_readsWordsArray() throws Exception {
        String json = "{\"words\": [\"alpha\", \"beta\"]}";
        List<String> words = MissionWordPool.parseWordsJson(json);
        assertEquals(List.of("alpha", "beta"), words);
    }

    @Test
    void loadStandardPool_isNonEmpty() {
        List<String> pool = MissionWordPool.loadStandardPool();
        assertTrue(pool.size() > 50);
    }
}
