package com.group24.app.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class BreachGameplayEngineTest {

    private static BreachGameplayEngine singleWordEngine(double startX, double speed, double damage) {
        return new BreachGameplayEngine(
            1.0,
            0,
            0,
            "TEST",
            1,
            1,
            "LOW",
            List.of(),
            speed,
            damage,
            10,
            List.of(List.of(new BreachGameplayEngine.LaneWordSpawn("z", startX)))
        );
    }

    @Test
    void tickMovesHostilesRightAtConfiguredSpeed() {
        BreachGameplayEngine engine = singleWordEngine(0.0, 0.1, 0.05);
        engine.tick(1.0, 0L);
        GameplayState state = engine.toGameplayState(0L);
        assertEquals(0.1, state.lanes().get(0).words().get(0).position01(), 1e-9);
        engine.tick(2.0, 0L);
        state = engine.toGameplayState(0L);
        assertEquals(0.3, state.lanes().get(0).words().get(0).position01(), 1e-9);
    }

    @Test
    void correctTypingRemovesWordAndAddsScore() {
        BreachGameplayEngine engine = new BreachGameplayEngine(
            1.0,
            100,
            100,
            "TEST",
            1,
            1,
            "LOW",
            List.of(),
            0.01,
            0.1,
            50,
            List.of(List.of(new BreachGameplayEngine.LaneWordSpawn("cat", 0.1)))
        );
        engine.onCharacterTyped("c");
        engine.onCharacterTyped("a");
        engine.onCharacterTyped("t");
        GameplayState end = engine.toGameplayState(0L);
        assertTrue(end.lanes().get(0).words().isEmpty());
        assertEquals(100 + 3 * 50, end.score());
    }

    @Test
    void wrongCharacterResetsPrefix() {
        BreachGameplayEngine engine = new BreachGameplayEngine(
            1.0,
            0,
            0,
            "TEST",
            1,
            1,
            "LOW",
            List.of(),
            0.01,
            0.1,
            50,
            List.of(List.of(new BreachGameplayEngine.LaneWordSpawn("dog", 0.0)))
        );
        engine.onCharacterTyped("d");
        engine.onCharacterTyped("x");
        engine.onCharacterTyped("d");
        engine.onCharacterTyped("o");
        engine.onCharacterTyped("g");
        assertTrue(engine.toGameplayState(0L).lanes().get(0).words().isEmpty());
    }

    @Test
    void breachReducesSystemIntegrity() {
        BreachGameplayEngine engine = singleWordEngine(0.99, 0.5, 0.07);
        assertEquals(1.0, engine.getSystemIntegrity(), 1e-9);
        engine.tick(0.1, 0L);
        assertTrue(engine.getSystemIntegrity() < 1.0);
        assertEquals(0.93, engine.getSystemIntegrity(), 1e-9);
    }

    @Test
    void depletedIntegrityEndsGame() {
        BreachGameplayEngine engine = new BreachGameplayEngine(
            0.05,
            0,
            0,
            "TEST",
            1,
            1,
            "HIGH",
            List.of(),
            2.0,
            0.1,
            10,
            List.of(
                List.of(new BreachGameplayEngine.LaneWordSpawn("a", 0.98)),
                List.of(new BreachGameplayEngine.LaneWordSpawn("b", 0.98))
            )
        );
        assertFalse(engine.isGameOver());
        engine.tick(0.2, 0L);
        assertTrue(engine.isGameOver());
        assertEquals(0.0, engine.getSystemIntegrity(), 1e-9);
    }

    @Test
    void backspaceRemovesLastTypedCharacter() {
        BreachGameplayEngine engine = new BreachGameplayEngine(
            1.0,
            0,
            0,
            "TEST",
            1,
            1,
            "LOW",
            List.of(),
            0.01,
            0.1,
            50,
            List.of(List.of(new BreachGameplayEngine.LaneWordSpawn("ab", 0.0)))
        );
        engine.onCharacterTyped("a");
        GameplayState mid = engine.toGameplayState(0L);
        assertEquals(1, mid.lanes().get(0).words().get(0).highlightPrefixLength());
        engine.onBackspace();
        GameplayState after = engine.toGameplayState(0L);
        assertEquals(0, after.lanes().get(0).words().get(0).highlightPrefixLength());
    }

    @Test
    void roundOneDefaultsHasExpectedLaneWords() {
        BreachGameplayEngine engine = BreachGameplayEngine.roundOneDefaults();
        GameplayState state = engine.toGameplayState(0L);
        assertEquals(1, state.lanes().size());
        assertEquals(3, state.lanes().get(0).words().size());
        assertNotNull(state.lanes().get(0).words().get(0).text());
    }

    @Test
    void roundOneAfterThreeSecondsNoHostilesBreach() {
        BreachGameplayEngine engine = BreachGameplayEngine.roundOneDefaults();
        // encryption starts at x=0.0 with moveSpeedPerSecond=0.09, so reaching x=1.0 takes ~11.1s.
        engine.tick(3.0, 0L);
        GameplayState state = engine.toGameplayState(0L);
        assertEquals(3, state.threatsRemaining());
        assertEquals(3, state.lanes().get(0).words().size());
    }

    @Test
    void twoLaneDefaultsInitialHostilesAndWave() {
        BreachGameplayEngine engine = BreachGameplayEngine.twoLaneDefaults();
        GameplayState state = engine.toGameplayState(0L);
        assertEquals(5, state.threatsRemaining());
        assertEquals(2, state.currentWave());
        assertEquals(3, state.totalWaves());
        assertEquals(2, state.lanes().size());
        assertEquals(2, state.lanes().get(0).words().size());
        assertEquals(3, state.lanes().get(1).words().size());
    }

    @Test
    void threeLaneDefaultsInitialHostilesAndWave() {
        BreachGameplayEngine engine = BreachGameplayEngine.threeLaneDefaults();
        GameplayState state = engine.toGameplayState(0L);
        assertEquals(7, state.threatsRemaining());
        assertEquals(3, state.currentWave());
        assertEquals(3, state.totalWaves());
        assertEquals(3, state.lanes().size());
    }
}
