/**
 * Player-chosen difficulty from Settings, applied to mission and endless engines.
 * Combines the difficulty tier with the word-speed slider.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Rishi Jogia
 */
package com.group24.app.game;
public record GameplayTuning(
    double moveSpeedMultiplier,
    double damageMultiplier,
    double spawnIntervalMultiplier
) {
    /**
     * Creates tuned gameplay multipliers (clamped for stability).
     *
     * @param moveSpeedMultiplier attack speed scale (0.5-1.55)
     * @param damageMultiplier system damage scale on breach (0.45-1.55)
     * @param spawnIntervalMultiplier delay between spawns (0.55-1.75)
     */
    public GameplayTuning {
        moveSpeedMultiplier = Math.max(0.5, Math.min(1.55, moveSpeedMultiplier));
        damageMultiplier = Math.max(0.45, Math.min(1.55, damageMultiplier));
        spawnIntervalMultiplier = Math.max(0.55, Math.min(1.75, spawnIntervalMultiplier));
    }

    /**
     * Returns the normal (unmodified) difficulty tuning.
     *
     * @return default GameplayTuning with all multipliers set to 1.0
     */
    public static GameplayTuning normal() {
        return new GameplayTuning(1.0, 1.0, 1.0);
    }

    /**
     * Creates difficulty tuning from UI-selected settings.
     * This method was implemented with assistance from Claude Haiku 4.5
     *
     * @param difficultyLabel "Easy", "Normal", or "Hard" (case-insensitive)
     * @param wordSpeedSlider 1.0 to 10.0 from Settings; higher equals faster and harder
     * @return GameplayTuning with multipliers computed from tier and slider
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

    /**
     * Scales endless-mode attack bar speed; same intent as mission move speed.
     *
     * @return the attack speed multiplier for endless mode
     */
    public double endlessAttackSpeedScale() {
        return moveSpeedMultiplier;
    }
}
