package com.group24.app.game;

/**
 * Player-chosen difficulty from Settings, applied to mission and endless engines.
 * Combines the difficulty tier (Easy / Normal / Hard) with the word-speed slider (1–10).
 */
public record GameplayTuning(
    double moveSpeedMultiplier,
    double damageMultiplier,
    double spawnIntervalMultiplier
) {
    public GameplayTuning {
        moveSpeedMultiplier = Math.max(0.5, Math.min(1.55, moveSpeedMultiplier));
        damageMultiplier = Math.max(0.45, Math.min(1.55, damageMultiplier));
        spawnIntervalMultiplier = Math.max(0.55, Math.min(1.75, spawnIntervalMultiplier));
    }

    public static GameplayTuning normal() {
        return new GameplayTuning(1.0, 1.0, 1.0);
    }

    /**
     * @param difficultyLabel "Easy", "Normal", or "Hard" (case-insensitive)
     * @param wordSpeedSlider 1.0–10.0 from Settings; higher = faster / harder
     */
    public static GameplayTuning fromUi(String difficultyLabel, double wordSpeedSlider) {
        String d = difficultyLabel == null ? "" : difficultyLabel.trim();
        double tierMove;
        double tierDamage;
        double tierSpawn;
        if (d.equalsIgnoreCase("Easy")) {
            tierMove = 0.88;
            tierDamage = 0.78;
            tierSpawn = 1.16;
        } else if (d.equalsIgnoreCase("Hard")) {
            tierMove = 1.14;
            tierDamage = 1.22;
            tierSpawn = 0.88;
        } else {
            tierMove = 1.0;
            tierDamage = 1.0;
            tierSpawn = 1.0;
        }

        double ws = Math.max(1.0, Math.min(10.0, wordSpeedSlider));
        double n = (ws - 1.0) / 9.0;
        double wsMove = 0.84 + n * 0.22;
        double wsDamage = 0.88 + n * 0.18;
        double wsSpawn = 1.10 - n * 0.22;

        return new GameplayTuning(tierMove * wsMove, tierDamage * wsDamage, tierSpawn * wsSpawn);
    }

    /** Scales endless-mode attack bar speed; same intent as mission move speed. */
    public double endlessAttackSpeedScale() {
        return moveSpeedMultiplier;
    }
}
