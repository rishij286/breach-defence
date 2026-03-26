package com.group24.app.navigation;

/**
 * Enumeration of all available scenes in the application.
 * <p>
 * This enum defines the different scene types used for navigation within the Breach Defense application.
 * Each scene type is associated with a unique view and layout.
 * </p>
 *
 * @version 1.0
 * @see SceneNavigator
 */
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
