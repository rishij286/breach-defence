package com.group24.app.game;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import com.group24.app.service.PlayerSession;

/**
 * Eight tracked achievements; unlock rules use {@link PlayerSession} stats and are persisted in progress JSON.
 */
public enum Achievement {

    FIRST_DEFENSE(
        "first_defense",
        "First Defense",
        "Complete a story mission",
        s -> s.getHighestCompletedMission() >= 1),

    SPEED_DEMON(
        "speed_demon",
        "Speed Demon",
        "Reach 50 WPM in a run",
        s -> s.getLifetimeBestSessionWpm() >= 50),

    SHARPSHOOTER(
        "sharpshooter",
        "Sharpshooter",
        "95% accuracy with 200+ characters typed",
        s -> s.getLifetimeTotalCharacters() >= 200 && s.getAccuracy() >= 95.0),

    MASTER_TYPER(
        "master_typer",
        "Master Typer",
        "Reach 100 WPM in a run",
        s -> s.getLifetimeBestSessionWpm() >= 100),

    CAMPAIGN_VETERAN(
        "campaign_veteran",
        "Campaign Veteran",
        "Complete 5 story missions",
        s -> s.getHighestCompletedMission() >= 5),

    ENDURANCE_RUN(
        "endurance_run",
        "Endurance Run",
        "Survive 2 minutes in Endless mode",
        s -> s.getBestSurvivalSeconds() >= 120),

    DEDICATED_OPERATOR(
        "dedicated_operator",
        "Dedicated Operator",
        "Play for 1 hour total",
        s -> s.getLifetimeTotalPlayTimeSeconds() >= 3600),

    WORD_HUNTER(
        "word_hunter",
        "Word Hunter",
        "Neutralize 300 words total",
        s -> s.getLifetimeTotalWordsNeutralized() >= 300);

    private static final List<Achievement> DISPLAY_ORDER =
        Arrays.stream(values()).sorted(Comparator.comparing(Achievement::id)).toList();

    private final String id;
    private final String title;
    private final String description;
    private final Predicate<PlayerSession> unlockedWhen;

    Achievement(String id, String title, String description, Predicate<PlayerSession> unlockedWhen) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.unlockedWhen = unlockedWhen;
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }

    public String description() {
        return description;
    }

    public boolean isUnlocked(PlayerSession session) {
        return session != null && unlockedWhen.test(session);
    }

    public static List<Achievement> allInDisplayOrder() {
        return DISPLAY_ORDER;
    }

    public static boolean isValidId(String raw) {
        if (raw == null || raw.isBlank()) {
            return false;
        }
        for (Achievement a : values()) {
            if (a.id.equals(raw)) {
                return true;
            }
        }
        return false;
    }
}
