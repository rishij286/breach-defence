/**
 * Contains unit tests for the BreachGameplayEngine class.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Vinesh Ranganathan
 *
 * Notes:
 * Test cases were designed with some assistance from AI tools to identify edge cases,
 * but all test implementations were written by the team.
 */
package com.group24.app.model;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.group24.app.game.MissionCatalog;
import com.group24.app.game.MissionDefinition;
import com.group24.app.game.MissionDifficulty;
import com.group24.app.game.MissionMode;

class BreachGameplayEngineTest {

    private static void invokePowerUpEffect(BreachGameplayEngine engine, PowerUpType type) {
        try {
            Method method = BreachGameplayEngine.class.getDeclaredMethod("applyPowerUpEffect", PowerUpType.class);
            method.setAccessible(true);
            method.invoke(engine, type);
        } catch (ReflectiveOperationException ex) {
            throw new RuntimeException(ex);
        }
    }

    private static void setDoubleField(Object target, String fieldName, double value) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.setDouble(target, value);
        } catch (ReflectiveOperationException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Tests that mission mode only exposes the expected story and endless modes.
     */
    @Test
    void missionModeContainsOnlyStoryOpsAndEndless() {
        MissionMode[] modes = MissionMode.values();
        assertEquals(2, modes.length);
        assertTrue(List.of(modes).contains(MissionMode.STORY_OPS));
        assertTrue(List.of(modes).contains(MissionMode.ENDLESS));
    }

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

    /**
     * Tests that hostile words move right at the configured speed.
     */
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

    /**
     * Tests that correct typing removes a word and adds score.
     */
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

    /**
     * Tests that a started word stays locked instead of retargeting to another word.
     */
    @Test
    void startedWordStaysLockedInsteadOfRetargetingToAnotherWord() {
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
            List.of(
                List.of(new BreachGameplayEngine.LaneWordSpawn("cat", 0.10)),
                List.of(new BreachGameplayEngine.LaneWordSpawn("dog", 0.90))
            )
        );

        engine.onCharacterTyped("c");
        engine.onCharacterTyped("d");

        GameplayState state = engine.toGameplayState(0L);
        GameplayState.WordTargetState cat = state.lanes().get(0).words().get(0);
        GameplayState.WordTargetState dog = state.lanes().get(1).words().get(0);

        assertEquals(1, cat.highlightPrefixLength());
        assertEquals("d", cat.incorrectLettersChain());
        assertEquals(0, dog.highlightPrefixLength());
        assertEquals("", dog.incorrectLettersChain());
    }

    /**
     * Tests that a different word can be started after clearing the current prefix.
     */
    @Test
    void canStartDifferentWordAfterClearingTheCurrentPrefix() {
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
            List.of(
                List.of(new BreachGameplayEngine.LaneWordSpawn("cat", 0.10)),
                List.of(new BreachGameplayEngine.LaneWordSpawn("dog", 0.90))
            )
        );

        engine.onCharacterTyped("c");
        engine.onBackspace();
        engine.onCharacterTyped("d");

        GameplayState state = engine.toGameplayState(0L);
        GameplayState.WordTargetState cat = state.lanes().get(0).words().get(0);
        GameplayState.WordTargetState dog = state.lanes().get(1).words().get(0);

        assertEquals(0, cat.highlightPrefixLength());
        assertEquals(1, dog.highlightPrefixLength());
        assertEquals("", dog.incorrectLettersChain());
    }

    /**
     * Tests that a wrong character builds an incorrect chain until backspaced.
     */
    @Test
    void wrongCharacterBuildsIncorrectChainUntilBackspaced() {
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

        GameplayState wrongState = engine.toGameplayState(0L);
        GameplayState.WordTargetState target = wrongState.lanes().get(0).words().get(0);
        assertEquals(1, target.highlightPrefixLength());
        assertEquals("x", target.incorrectLettersChain());

        engine.onCharacterTyped("y");
        GameplayState chained = engine.toGameplayState(0L);
        assertEquals("xy", chained.lanes().get(0).words().get(0).incorrectLettersChain());

        engine.onBackspace();
        GameplayState afterOneBackspace = engine.toGameplayState(0L);
        assertEquals("x", afterOneBackspace.lanes().get(0).words().get(0).incorrectLettersChain());

        engine.onBackspace();
        GameplayState corrected = engine.toGameplayState(0L);
        assertEquals("", corrected.lanes().get(0).words().get(0).incorrectLettersChain());

        engine.onCharacterTyped("o");
        engine.onCharacterTyped("g");
        assertTrue(engine.toGameplayState(0L).lanes().get(0).words().isEmpty());
    }

    /**
     * Tests that a breach reduces system integrity.
     */
    @Test
    void breachReducesSystemIntegrity() {
        BreachGameplayEngine engine = singleWordEngine(0.99, 0.5, 0.07);
        assertEquals(1.0, engine.getSystemIntegrity(), 1e-9);
        engine.tick(0.1, 0L);
        assertTrue(engine.getSystemIntegrity() < 1.0);
        assertEquals(0.93, engine.getSystemIntegrity(), 1e-9);
    }

    /**
     * Tests that depleted integrity ends the game.
     */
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

    /**
     * Tests that backspace removes the last typed character.
     */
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

    /**
     * Tests that backspace consumes the wrong chain before the correct prefix.
     */
    @Test
    void wrongChainConsumesBackspaceBeforeCorrectPrefix() {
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
            List.of(List.of(new BreachGameplayEngine.LaneWordSpawn("cat", 0.0)))
        );

        engine.onCharacterTyped("c");
        engine.onCharacterTyped("x");
        engine.onCharacterTyped("y");
        engine.onBackspace();

        GameplayState mid = engine.toGameplayState(0L);
        GameplayState.WordTargetState target = mid.lanes().get(0).words().get(0);
        assertEquals(1, target.highlightPrefixLength());
        assertEquals("x", target.incorrectLettersChain());

        engine.onBackspace();
        GameplayState clearedWrong = engine.toGameplayState(0L);
        assertEquals(1, clearedWrong.lanes().get(0).words().get(0).highlightPrefixLength());
        assertEquals("", clearedWrong.lanes().get(0).words().get(0).incorrectLettersChain());

        engine.onBackspace();
        GameplayState removedCorrect = engine.toGameplayState(0L);
        assertEquals(0, removedCorrect.lanes().get(0).words().get(0).highlightPrefixLength());
    }

    /**
     * Tests that round one defaults expose the expected lane words.
     */
    @Test
    void roundOneDefaultsHasExpectedLaneWords() {
        BreachGameplayEngine engine = BreachGameplayEngine.roundOneDefaults();
        GameplayState state = engine.toGameplayState(0L);
        assertEquals(1, state.lanes().size());
        assertEquals(3, state.lanes().get(0).words().size());
        assertNotNull(state.lanes().get(0).words().get(0).text());
    }

    /**
     * Tests that round one still has no hostile breach after three seconds.
     */
    @Test
    void roundOneAfterThreeSecondsNoHostilesBreach() {
        BreachGameplayEngine engine = BreachGameplayEngine.roundOneDefaults();
        // encryption starts at x=0.0 with moveSpeedPerSecond=0.09, so reaching x=1.0 takes ~11.1s.
        engine.tick(3.0, 0L);
        GameplayState state = engine.toGameplayState(0L);
        assertEquals(3, state.threatsRemaining());
        assertEquals(3, state.lanes().get(0).words().size());
    }

    /**
     * Tests that the three lane defaults start with the expected hostile count and wave.
     */
    @Test
    void threeLaneDefaultsInitialHostilesAndWave() {
        BreachGameplayEngine engine = BreachGameplayEngine.threeLaneDefaults();
        GameplayState state = engine.toGameplayState(0L);
        assertEquals(7, state.threatsRemaining());
        assertEquals(3, state.currentWave());
        assertEquals(3, state.totalWaves());
        assertEquals(3, state.lanes().size());
    }

    /**
     * Tests that mission initialization is derived from the mission definition.
     */
    @Test
    void missionInitializationFromDefinition() {
        MissionDefinition mission = new MissionDefinition(
            1,
            "Test Op",
            "Test brief",
            30,
            List.of(MissionDifficulty.EASY)
        );
        List<String> words = List.of("alpha", "bravo", "charlie");
        BreachGameplayEngine engine = BreachGameplayEngine.fromMissionDefinition(mission, words);

        GameplayState state = engine.toGameplayState(0L);
        assertEquals(1, state.lanes().size());
        assertEquals(30, state.missionDurationSeconds().intValue());
        assertEquals(0, state.missionElapsedSeconds().intValue());
        assertNotNull(state.missionProgress());
        assertEquals(0.0, state.missionProgress(), 1e-6);
        assertEquals("Test Op", state.level());
        assertEquals(
            MissionCatalog.attackLaneDisplayName(1, 0, MissionDifficulty.EASY),
            state.lanes().get(0).attackFamilyLabel());
    }

    /**
     * Tests that mission spawning continues per lane over time.
     */
    @Test
    void missionContinuousSpawningPerLane() {
        MissionDefinition mission = new MissionDefinition(
            1,
            "Test Op",
            "Test brief",
            30,
            List.of(MissionDifficulty.EASY, MissionDifficulty.MEDIUM)
        );
        List<String> words = List.of("a", "b", "c", "d", "e", "f");
        BreachGameplayEngine engine = BreachGameplayEngine.fromMissionDefinition(mission, words);

        // After ~3 seconds, EASY lane (1.0x multiplier, base 2500ms interval) should spawn 1 word
        // After ~2.3 seconds, MEDIUM lane (1.08x multiplier) should spawn 1 word (interval ~2315ms)
        engine.tick(3.5, 0L);
        GameplayState state = engine.toGameplayState(0L);

        assertTrue(state.lanes().get(0).words().size() > 0, "Lane 0 should have spawned words");
        assertTrue(state.lanes().get(1).words().size() > 0, "Lane 1 should have spawned words");
    }

    /**
     * Tests that mission spawns continue over time instead of front loading.
     */
    @Test
    void missionSpawnsContinueOverTimeRatherThanFrontLoading() {
        MissionDefinition mission = new MissionDefinition(
            1,
            "Flow Test",
            "Spawn throughout mission",
            20,
            List.of(MissionDifficulty.EASY)
        );
        List<String> words = List.of("alpha", "bravo", "charlie", "delta", "echo", "foxtrot", "golf");
        BreachGameplayEngine engine = BreachGameplayEngine.fromMissionDefinition(mission, words);

        engine.tick(0.05, 0L);
        int initialCount = engine.toGameplayState(0L).lanes().get(0).words().size();
        assertEquals(1, initialCount, "Only first spawn should appear immediately");

        engine.tick(3.6, 0L);
        int laterCount = engine.toGameplayState(0L).lanes().get(0).words().size();
        assertTrue(laterCount > initialCount, "Later tick should add additional spawned words");
    }

    /**
     * Tests that mission difficulty changes the spawn interval.
     */
    @Test
    void missionDifficultyAffectsSpawnInterval() {
        MissionDefinition easyMission = new MissionDefinition(
            1,
            "Easy Op",
            "Easy lane",
            30,
            List.of(MissionDifficulty.EASY)
        );
        MissionDefinition hardMission = new MissionDefinition(
            1,
            "Hard Op",
            "Hard lane",
            30,
            List.of(MissionDifficulty.HARD)
        );
        List<String> words = List.of(
            "alpha", "bravo", "charlie", "delta", "echo", "foxtrot", "golf", "hotel", "india", "juliet"
        );
        BreachGameplayEngine easyEngine = BreachGameplayEngine.fromMissionDefinition(easyMission, words);
        BreachGameplayEngine hardEngine = BreachGameplayEngine.fromMissionDefinition(hardMission, words);

        // Before one-lane cap is reached, HARD should accumulate words faster than EASY.
        easyEngine.tick(5.0, 0L);
        hardEngine.tick(5.0, 0L);

        int easySpawned = easyEngine.toGameplayState(0L).lanes().get(0).words().size();
        int hardSpawned = hardEngine.toGameplayState(0L).lanes().get(0).words().size();
        assertTrue(
            hardSpawned >= easySpawned,
            "HARD lane should spawn >= EASY spawns; easy=" + easySpawned + " hard=" + hardSpawned
        );
    }

    /**
     * Tests that mission word uniqueness stays enforced during spawning.
     */
    @Test
    void missionWordUniquenessConstraint() {
        MissionDefinition mission = new MissionDefinition(
            1,
            "Test Op",
            "Test brief",
            30,
            List.of(MissionDifficulty.EASY)
        );
        // Only 2 words available
        List<String> words = List.of("unique1", "unique2");
        BreachGameplayEngine engine = BreachGameplayEngine.fromMissionDefinition(mission, words);

        // Tick for 10 seconds to allow multiple spawns per lane
        engine.tick(10.0, 0L);
        GameplayState state = engine.toGameplayState(0L);

        List<String> spawnedWords = state.lanes().get(0).words().stream()
            .map(GameplayState.WordTargetState::text)
            .toList();

        // Verify all spawned words are unique
        long uniqueCount = spawnedWords.stream().distinct().count();
        assertEquals(spawnedWords.size(), uniqueCount, "All spawned words should be unique");

        // Verify they're from the pool
        assertTrue(spawnedWords.stream().allMatch(w -> w.equals("unique1") || w.equals("unique2")));
    }

    /**
     * Tests that a mission expires when its duration is reached.
     */
    @Test
    void missionExpiresWhenDurationReached() {
        MissionDefinition mission = new MissionDefinition(
            1,
            "Test Op",
            "Test brief",
            5,  // 5 seconds
            List.of(MissionDifficulty.EASY)
        );
        List<String> words = List.of("a", "b", "c");
        BreachGameplayEngine engine = BreachGameplayEngine.fromMissionDefinition(mission, words);

        assertFalse(engine.isGameOver());
        engine.tick(3.0, 0L);
        assertFalse(engine.isGameOver());
        GameplayState mid = engine.toGameplayState(0L);
        assertEquals(5, mid.missionDurationSeconds().intValue());
        assertEquals(3, mid.missionElapsedSeconds().intValue());
        assertTrue(mid.missionProgress() < 1.0);

        engine.tick(2.5, 0L);
        assertTrue(engine.isGameOver());
        GameplayState end = engine.toGameplayState(0L);
        assertEquals(5, end.missionElapsedSeconds().intValue());
        assertEquals(1.0, end.missionProgress(), 1e-6);
    }

    /**
     * Tests that mission typing uses strict highlight and wrong-key flash behavior.
     */
    @Test
    void missionUsesStrictHighlightAndWrongKeyFlash() {
        MissionDefinition mission = new MissionDefinition(
            1,
            "Test Op",
            "Test brief",
            30,
            List.of(MissionDifficulty.EASY)
        );
        List<String> words = List.of("alpha", "bravo", "charlie");
        BreachGameplayEngine engine = BreachGameplayEngine.fromMissionDefinition(mission, words);

        // Force first spawn in lane 1.
        engine.tick(3.0, 0L);
        GameplayState beforeTyping = engine.toGameplayState(0L);
        assertFalse(beforeTyping.lanes().get(0).words().isEmpty());

        GameplayState.WordTargetState targetBefore = beforeTyping.lanes().get(0).words().get(0);
        assertTrue(targetBefore.strictPerLetterHighlight());
        assertFalse(targetBefore.wrongKeyFlash());

        // Type wrong first character to trigger flash.
        engine.onCharacterTyped("z");
        GameplayState afterWrong = engine.toGameplayState(0L);
        GameplayState.WordTargetState targetAfter = afterWrong.lanes().get(0).words().get(0);
        assertTrue(targetAfter.strictPerLetterHighlight());
        assertTrue(targetAfter.wrongKeyFlash());
    }

    /**
     * Tests that the first word spawns immediately without a start delay.
     */
    @Test
    void missionSpawnsFirstWordImmediatelyWithoutStartDelay() {
        MissionDefinition mission = new MissionDefinition(
            1,
            "Test Op",
            "Test brief",
            30,
            List.of(MissionDifficulty.EASY)
        );
        BreachGameplayEngine engine = BreachGameplayEngine.fromMissionDefinition(mission, List.of("alpha"));

        // Very first tick should already spawn due to zeroed initial lane timer.
        engine.tick(0.01, 0L);
        GameplayState state = engine.toGameplayState(0L);
        assertFalse(state.lanes().get(0).words().isEmpty());
    }

    /**
     * Tests that multi-lane mission spawns are staggered at the start.
     */
    @Test
    void missionMultiLaneSpawnsAreStaggeredAtStart() {
        MissionDefinition mission = new MissionDefinition(
            1,
            "Stagger Test",
            "Two easy lanes",
            30,
            List.of(MissionDifficulty.EASY, MissionDifficulty.EASY)
        );
        BreachGameplayEngine engine = BreachGameplayEngine.fromMissionDefinition(
            mission,
            List.of("alpha", "bravo", "charlie", "delta", "echo", "foxtrot")
        );

        // Lane 0 should spawn immediately, lane 1 should still be waiting because of stagger offset.
        engine.tick(0.05, 0L);
        GameplayState state = engine.toGameplayState(0L);
        assertFalse(state.lanes().get(0).words().isEmpty());
        assertTrue(state.lanes().get(1).words().isEmpty());
    }

    /**
     * Tests that lane word lengths stay within the configured difficulty bands.
     */
    @Test
    void missionLaneWordLengthsFollowDifficultyBands() {
        MissionDefinition mission = new MissionDefinition(
            1,
            "Length Test",
            "Easy and hard lane",
            30,
            List.of(MissionDifficulty.EASY, MissionDifficulty.HARD)
        );
        BreachGameplayEngine engine = BreachGameplayEngine.fromMissionDefinition(
            mission,
            List.of(
                "code", "proxy", "cipher", "kernel", // easy-range words (4-7)
                "encryption", "firewalls", "intrusion" // hard-range words (8-12)
            )
        );

        engine.tick(3.5, 0L);
        GameplayState state = engine.toGameplayState(0L);

        assertTrue(state.lanes().get(0).words().stream().allMatch(w -> {
            int len = w.text().length();
            return len >= MissionDifficulty.EASY.getMinWordLength()
                && len <= MissionDifficulty.EASY.getMaxWordLength();
        }));

        assertTrue(state.lanes().get(1).words().stream().allMatch(w -> {
            int len = w.text().length();
            return len >= MissionDifficulty.HARD.getMinWordLength()
                && len <= MissionDifficulty.HARD.getMaxWordLength();
        }));
    }

    /**
     * Tests that mission completion and failure signals are reported correctly.
     */
    @Test
    void missionCompletionAndFailureSignalsAreReported() {
        MissionDefinition successMission = new MissionDefinition(
            1,
            "Success",
            "Hold integrity until time expires",
            1,
            List.of(MissionDifficulty.EASY)
        );
        BreachGameplayEngine successEngine = BreachGameplayEngine.fromMissionDefinition(successMission, List.of("a"));
        successEngine.tick(1.1, 0L);
        assertTrue(successEngine.isGameOver());
        assertTrue(successEngine.isMissionCompleted());
        assertFalse(successEngine.isMissionFailed());

        BreachGameplayEngine failEngine = new BreachGameplayEngine(
            0.03,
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
            List.of(List.of(new BreachGameplayEngine.LaneWordSpawn("a", 0.98)))
        );
        failEngine.tick(0.2, 0L);
        assertTrue(failEngine.isGameOver());
        assertFalse(failEngine.isMissionCompleted());
        assertFalse(failEngine.isMissionFailed());
    }

    /**
     * Tests that a mission does not complete before the progress bar ends.
     */
    @Test
    void missionDoesNotCompleteBeforeProgressBarEnds() {
        MissionDefinition mission = new MissionDefinition(
            2,
            "Timer Gate",
            "Completion only at end",
            6,
            List.of(MissionDifficulty.EASY)
        );
        BreachGameplayEngine engine = BreachGameplayEngine.fromMissionDefinition(
            mission,
            List.of("alpha", "bravo", "charlie", "delta")
        );

        engine.tick(5.0, 0L);
        assertFalse(engine.isGameOver());
        assertFalse(engine.isMissionCompleted());

        engine.tick(1.2, 0L);
        assertTrue(engine.isGameOver());
        assertTrue(engine.isMissionCompleted());
    }

    /**
     * Tests that typing can target any lane instead of only the active lane.
     */
    @Test
    void typingCanTargetAnyLaneNotOnlyActiveLane() {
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
            List.of(
                List.of(new BreachGameplayEngine.LaneWordSpawn("alpha", 0.2)),
                List.of(new BreachGameplayEngine.LaneWordSpawn("delta", 0.2))
            )
        );

        // Active lane starts at 0, but typing should still lock to lane 1 word "delta".
        engine.onCharacterTyped("d");
        engine.onCharacterTyped("e");
        engine.onCharacterTyped("l");
        engine.onCharacterTyped("t");
        engine.onCharacterTyped("a");

        GameplayState state = engine.toGameplayState(0L);
        assertEquals(1, state.lanes().get(0).words().size(), "Lane 0 word should remain");
        assertTrue(state.lanes().get(1).words().isEmpty(), "Lane 1 word should be neutralized");
    }

    /**
     * Tests that multiple lanes do not spawn words with the same starting letter at the same time.
     */
    @Test
    void multiLaneMissionDoesNotSpawnSameStartingLetterConcurrently() {
        MissionDefinition mission = new MissionDefinition(
            3,
            "Initial Collision",
            "No same-leading-letter conflicts",
            20,
            List.of(MissionDifficulty.EASY, MissionDifficulty.EASY)
        );
        BreachGameplayEngine engine = BreachGameplayEngine.fromMissionDefinition(
            mission,
            List.of("alpha", "atom", "beta", "bravo", "charlie", "delta")
        );

        engine.tick(4.0, 0L);
        GameplayState state = engine.toGameplayState(0L);
        List<String> wordsOnScreen = state.lanes().stream()
            .flatMap(lane -> lane.words().stream())
            .map(GameplayState.WordTargetState::text)
            .toList();

        long distinctInitials = wordsOnScreen.stream()
            .map(w -> Character.toLowerCase(w.charAt(0)))
            .distinct()
            .count();
        assertEquals(distinctInitials, wordsOnScreen.size(),
            "On-screen mission words must not share the same starting letter");
    }

    /**
     * Tests that firewall burst removes the front-most word in each lane.
     */
    @Test
    void firewallBurstRemovesFrontMostWordInEachLane() {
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
            List.of(
                List.of(
                    new BreachGameplayEngine.LaneWordSpawn("lane1front", 0.70),
                    new BreachGameplayEngine.LaneWordSpawn("lane1back", 0.20)
                ),
                List.of(
                    new BreachGameplayEngine.LaneWordSpawn("lane2front", 0.80),
                    new BreachGameplayEngine.LaneWordSpawn("lane2back", 0.30)
                )
            )
        );

        invokePowerUpEffect(engine, PowerUpType.FIREWALL_BURST);

        GameplayState state = engine.toGameplayState(0L);
        List<String> lane1 = state.lanes().get(0).words().stream().map(GameplayState.WordTargetState::text).toList();
        List<String> lane2 = state.lanes().get(1).words().stream().map(GameplayState.WordTargetState::text).toList();

        assertEquals(List.of("lane1back"), lane1);
        assertEquals(List.of("lane2back"), lane2);
    }

    /**
     * Tests that integrity patch heals forty percent and caps at full health.
     */
    @Test
    void integrityPatchHealsFortyPercentAndCapsAtMax() {
        BreachGameplayEngine mid = new BreachGameplayEngine(
            0.20,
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
            List.of(List.of())
        );
        invokePowerUpEffect(mid, PowerUpType.INTEGRITY_PATCH);
        assertEquals(0.60, mid.getSystemIntegrity(), 1e-9);

        BreachGameplayEngine nearMax = new BreachGameplayEngine(
            0.75,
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
            List.of(List.of())
        );
        invokePowerUpEffect(nearMax, PowerUpType.INTEGRITY_PATCH);
        assertEquals(1.0, nearMax.getSystemIntegrity(), 1e-9);
    }

    /**
     * Tests that freeze applies a five second slow effect and uses the max refresh policy.
     */
    @Test
    void freezeAppliesSlowForFiveSecondsAndUsesMaxRefreshPolicy() {
        BreachGameplayEngine engine = new BreachGameplayEngine(
            1.0,
            0,
            0,
            "TEST",
            1,
            1,
            "LOW",
            List.of(),
            0.10,
            0.1,
            50,
            List.of(List.of(new BreachGameplayEngine.LaneWordSpawn("slow", 0.0)))
        );

        invokePowerUpEffect(engine, PowerUpType.FREEZE);
        GameplayState first = engine.toGameplayState(0L);
        assertFalse(first.activePowerEffects().isEmpty());
        assertEquals(PowerUpType.FREEZE, first.activePowerEffects().get(0).type());
        assertEquals(5.0, first.activePowerEffects().get(0).secondsRemaining(), 1e-6);

        engine.tick(1.0, 0L);
        GameplayState afterOneSecond = engine.toGameplayState(0L);
        assertEquals(0.05, afterOneSecond.lanes().get(0).words().get(0).position01(), 1e-6);

        // Refresh while active uses max(remaining, 5.0), not additive.
        invokePowerUpEffect(engine, PowerUpType.FREEZE);
        GameplayState refreshed = engine.toGameplayState(0L);
        assertEquals(5.0, refreshed.activePowerEffects().get(0).secondsRemaining(), 1e-6);
    }

    /**
     * Tests that freeze duration hard caps at eight seconds.
     */
    @Test
    void freezeDurationHardCapsAtEightSeconds() {
        BreachGameplayEngine engine = singleWordEngine(0.0, 0.10, 0.05);
        invokePowerUpEffect(engine, PowerUpType.FREEZE);

        setDoubleField(engine, "activeFreezeSeconds", 9.5);
        invokePowerUpEffect(engine, PowerUpType.FREEZE);

        GameplayState state = engine.toGameplayState(0L);
        assertFalse(state.activePowerEffects().isEmpty());
        assertEquals(8.0, state.activePowerEffects().get(0).secondsRemaining(), 1e-9);
    }

    /**
     * Tests that firewall burst clears typing lock when the front word is removed.
     */
    @Test
    void firewallBurstClearsTypingLockWhenFrontWordRemoved() {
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
            List.of(
                List.of(
                    new BreachGameplayEngine.LaneWordSpawn("alpha", 0.80),
                    new BreachGameplayEngine.LaneWordSpawn("bravo", 0.20)
                )
            )
        );

        engine.onCharacterTyped("a");
        GameplayState before = engine.toGameplayState(0L);
        assertEquals(1, before.lanes().get(0).words().get(0).highlightPrefixLength());

        invokePowerUpEffect(engine, PowerUpType.FIREWALL_BURST);
        GameplayState after = engine.toGameplayState(0L);

        // Front-most "alpha" removed; remaining word should not carry stale typed prefix.
        assertEquals(1, after.lanes().get(0).words().size());
        assertEquals("bravo", after.lanes().get(0).words().get(0).text());
        assertEquals(0, after.lanes().get(0).words().get(0).highlightPrefixLength());
        assertEquals("", after.lanes().get(0).words().get(0).incorrectLettersChain());
    }
}
