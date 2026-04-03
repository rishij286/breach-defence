/**
 * Static mission campaign and attack family definitions.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
public final class MissionCatalog {

    private static final List<AttackType> ATTACK_TYPES = List.of(
        new AttackType("email_phish", "Email Phish", AttackSeverity.LOW),
        new AttackType("brute_force_login", "Brute Force Login", AttackSeverity.LOW),
        new AttackType("spyware", "Spyware", AttackSeverity.LOW),
        new AttackType("sql_injection", "SQL Injection", AttackSeverity.MEDIUM),
        new AttackType("trojan_malware", "Trojan Malware", AttackSeverity.MEDIUM),
        new AttackType("bot_swarm", "Bot Swarm", AttackSeverity.MEDIUM),
        new AttackType("ddos", "DDoS", AttackSeverity.HIGH),
        new AttackType("data_exfiltration", "Data Exfiltration", AttackSeverity.HIGH),
        new AttackType("ransomware", "Ransomware", AttackSeverity.CRITICAL),
        new AttackType("wiper_malware", "Wiper Malware", AttackSeverity.CRITICAL),
        new AttackType("domain_takeover", "Domain Takeover", AttackSeverity.CRITICAL)
    );

    private static final List<MissionDefinition> MISSIONS = List.of(
        new MissionDefinition(1, "MAIL FILTER", "Harden incoming comms against low-grade intrusions.", 90,
            List.of(MissionDifficulty.EASY)),
        new MissionDefinition(2, "EDGE AUTH", "Stabilize login perimeter under mixed pressure.", 100,
            List.of(MissionDifficulty.EASY, MissionDifficulty.MEDIUM)),
        new MissionDefinition(3, "TRIPLE PROXY", "Defend three low-severity vectors at once.", 105,
            List.of(MissionDifficulty.EASY, MissionDifficulty.EASY, MissionDifficulty.EASY)),
        new MissionDefinition(4, "GATE ARRAY", "Contain two soft probes plus one escalated lane.", 110,
            List.of(MissionDifficulty.EASY, MissionDifficulty.EASY, MissionDifficulty.MEDIUM)),
        new MissionDefinition(5, "MIDLINE SHIFT", "One low lane now supports two medium threat lanes.", 115,
            List.of(MissionDifficulty.EASY, MissionDifficulty.MEDIUM, MissionDifficulty.MEDIUM)),
        new MissionDefinition(6, "CORE MIDNET", "All channels now sustain medium-class hostiles.", 120,
            List.of(MissionDifficulty.MEDIUM, MissionDifficulty.MEDIUM, MissionDifficulty.MEDIUM)),
        new MissionDefinition(7, "HARDENED BRIDGE", "First high-severity lane enters live traffic.", 125,
            List.of(MissionDifficulty.HARD, MissionDifficulty.MEDIUM, MissionDifficulty.MEDIUM)),
        new MissionDefinition(8, "FIREWALL CLAMP", "Dual high-severity lanes pressure the core.", 130,
            List.of(MissionDifficulty.HARD, MissionDifficulty.HARD, MissionDifficulty.MEDIUM)),
        new MissionDefinition(9, "BLACKSTORM", "Three high-severity lanes run concurrently.", 135,
            List.of(MissionDifficulty.HARD, MissionDifficulty.HARD, MissionDifficulty.HARD)),
        new MissionDefinition(10, "LAST CITADEL", "Critical lane leads a final two-lane hard assault.", 140,
            List.of(MissionDifficulty.CRITICAL, MissionDifficulty.HARD, MissionDifficulty.HARD))
    );

    private MissionCatalog() {
    }

    /**
     * Returns the complete list of story missions in campaign order.
     *
     * @return immutable list of all missions
     */
    public static List<MissionDefinition> allMissions() {
        return MISSIONS;
    }

    /**
     * Returns the total number of story missions.
     *
     * @return mission count
     */
    public static int totalMissions() {
        return MISSIONS.size();
    }

    /**
     * Retrieves a specific mission by campaign number.
     *
     * @param missionNumber 1-based mission index
     * @return the MissionDefinition for that number
     * @throws IllegalArgumentException when mission number is out of range
     */
    public static MissionDefinition mission(int missionNumber) {
        if (missionNumber < 1 || missionNumber > MISSIONS.size()) {
            throw new IllegalArgumentException("missionNumber out of range: " + missionNumber);
        }
        return MISSIONS.get(missionNumber - 1);
    }

    /**
     * Returns all defined attack types across all severity levels.
     *
     * @return immutable list of all attack types
     */
    public static List<AttackType> allAttackTypes() {
        return ATTACK_TYPES;
    }

    /**
     * Filters attack types by severity level.
     *
     * @param severity attack severity to filter by
     * @return immutable list of matching attack types
     */
    public static List<AttackType> attackTypesForSeverity(AttackSeverity severity) {
        return ATTACK_TYPES.stream().filter(type -> type.severity() == severity).toList();
    }

    /**
     * Generates a human-readable attack vector name for a campaign lane.
     * This method was implemented with assistance from Claude Haiku 4.5
     *
     * @param missionNumber mission campaign number
     * @param laneIndex lane position within the mission
     * @param laneDifficulty difficulty tier for the lane
     * @return display name chosen deterministically from the catalog
     */
    public static String attackLaneDisplayName(int missionNumber, int laneIndex, MissionDifficulty laneDifficulty) {
        Objects.requireNonNull(laneDifficulty, "laneDifficulty");
        List<AttackType> types = attackTypesForSeverity(laneDifficulty.getSeverity());
        if (types.isEmpty()) {
            return laneDifficulty.getSeverity().name();
        }
        int idx = Math.floorMod(missionNumber * 31 + laneIndex * 17, types.size());
        return types.get(idx).displayName();
    }

    /**
     * Generates display labels for each lane in a mission.
     *
     * @param mission the mission definition
     * @return list of threat labels, one per lane
     */
    public static List<String> laneThreatLabelsForMission(MissionDefinition mission) {
        List<MissionDifficulty> diffs = mission.laneDifficulties();
        List<String> labels = new ArrayList<>(diffs.size());
        for (int i = 0; i < diffs.size(); i++) {
            List<AttackType> types = attackTypesForSeverity(diffs.get(i).getSeverity());
            AttackType pick = types.get(i % types.size());
            labels.add(pick.displayName());
        }
        return labels;
    }
}
