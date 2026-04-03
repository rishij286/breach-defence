/**
 * Enumeration of all available scenes in the Breach Defense application.
 *
 * <p>
 * Defines the different scene types used for navigation within the application.
 * Each scene type corresponds to a unique view and interaction layer managed
 * by SceneNavigator. Supports login, registration, player dashboard, gameplay,
 * settings, and tutorial scenes.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.navigation;

public enum SceneType {
    /** Login scene for user authentication */
    LOGIN,
    /** Registration scene for new user sign-up */
    REGISTER,
    /** Home scene showing the main application interface */
    HOME,
    /** Player dashboard scene showing profile and stats */
    PLAYER_DASHBOARD,
    /** Gameplay scene showing active defense rounds */
    GAMEPLAY,
    /** Settings scene for user preferences and configuration */
    SETTINGS,
    /** Multi-page operator tutorial (typing rules, HUD explanations) */
    TUTORIAL
}
