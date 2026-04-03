/**
 * Contains unit tests for the MissionCatalog class.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Meet Brahmbatt
 *
 * Notes:
 * Test cases were designed with some assistance from AI tools to identify edge cases,
 * but all test implementations were written by the team.
 */
package com.group24.app.game;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class MissionCatalogTest {

    /**
     * Tests that the mission catalog contains exactly ten missions.
     */
    @Test
    void containsExactlyTenMissions() {
        assertEquals(10, MissionCatalog.totalMissions());
        assertEquals(10, MissionCatalog.allMissions().size());
    }

    /**
     * Tests that mission lane layouts match the expected specification.
     */
    @Test
    void missionLaneLayoutsMatchSpecification() {
        assertEquals(List.of(MissionDifficulty.EASY), MissionCatalog.mission(1).laneDifficulties());
        assertEquals(List.of(MissionDifficulty.EASY, MissionDifficulty.MEDIUM), MissionCatalog.mission(2).laneDifficulties());
        assertEquals(List.of(MissionDifficulty.EASY, MissionDifficulty.EASY, MissionDifficulty.EASY), MissionCatalog.mission(3).laneDifficulties());
        assertEquals(List.of(MissionDifficulty.EASY, MissionDifficulty.EASY, MissionDifficulty.MEDIUM), MissionCatalog.mission(4).laneDifficulties());
        assertEquals(List.of(MissionDifficulty.EASY, MissionDifficulty.MEDIUM, MissionDifficulty.MEDIUM), MissionCatalog.mission(5).laneDifficulties());
        assertEquals(List.of(MissionDifficulty.MEDIUM, MissionDifficulty.MEDIUM, MissionDifficulty.MEDIUM), MissionCatalog.mission(6).laneDifficulties());
        assertEquals(List.of(MissionDifficulty.HARD, MissionDifficulty.MEDIUM, MissionDifficulty.MEDIUM), MissionCatalog.mission(7).laneDifficulties());
        assertEquals(List.of(MissionDifficulty.HARD, MissionDifficulty.HARD, MissionDifficulty.MEDIUM), MissionCatalog.mission(8).laneDifficulties());
        assertEquals(List.of(MissionDifficulty.HARD, MissionDifficulty.HARD, MissionDifficulty.HARD), MissionCatalog.mission(9).laneDifficulties());
        assertEquals(List.of(MissionDifficulty.CRITICAL, MissionDifficulty.HARD, MissionDifficulty.HARD), MissionCatalog.mission(10).laneDifficulties());
    }

    /**
     * Tests that attack types are partitioned correctly by severity.
     */
    @Test
    void attackTypesArePartitionedBySeverity() {
        assertEquals(3, MissionCatalog.attackTypesForSeverity(AttackSeverity.LOW).size());
        assertEquals(3, MissionCatalog.attackTypesForSeverity(AttackSeverity.MEDIUM).size());
        assertEquals(2, MissionCatalog.attackTypesForSeverity(AttackSeverity.HIGH).size());
        assertEquals(3, MissionCatalog.attackTypesForSeverity(AttackSeverity.CRITICAL).size());

        assertTrue(MissionCatalog.attackTypesForSeverity(AttackSeverity.HIGH)
            .stream()
            .allMatch(type -> type.severity() == AttackSeverity.HIGH));
    }

    /**
     * Tests that lane threat labels match the mission lane count and catalog entries.
     */
    @Test
    void laneThreatLabelsMatchLaneCountAndCatalog() {
        MissionDefinition m1 = MissionCatalog.mission(1);
        List<String> labels1 = MissionCatalog.laneThreatLabelsForMission(m1);
        assertEquals(1, labels1.size());
        assertTrue(MissionCatalog.attackTypesForSeverity(AttackSeverity.LOW).stream()
            .anyMatch(type -> type.displayName().equals(labels1.get(0))));

        MissionDefinition m10 = MissionCatalog.mission(10);
        List<String> labels10 = MissionCatalog.laneThreatLabelsForMission(m10);
        assertEquals(3, labels10.size());
        assertTrue(MissionCatalog.attackTypesForSeverity(AttackSeverity.CRITICAL).stream()
            .anyMatch(type -> type.displayName().equals(labels10.get(0))));
        assertTrue(MissionCatalog.attackTypesForSeverity(AttackSeverity.HIGH).stream()
            .anyMatch(type -> type.displayName().equals(labels10.get(1))));
    }

    /**
     * Tests that mission lookup rejects out-of-range mission numbers.
     */
    @Test
    void missionLookupRejectsOutOfRangeNumbers() {
        assertNotNull(assertThrows(IllegalArgumentException.class, () -> MissionCatalog.mission(0)));
        assertNotNull(assertThrows(IllegalArgumentException.class, () -> MissionCatalog.mission(11)));
    }
}
