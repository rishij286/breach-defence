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
    /** Gameplay scene showing active defense rounds */
    GAMEPLAY,
    /** Settings scene for user preferences and configuration */
    SETTINGS,
    /** Player dashboard scene for profile, stats, and achievements */
    PLAYER_DASHBOARD,
    /** Profile scene for operator identity and performance summary */
    PROFILE,
    /** Notifications feed for system and mission alerts */
    NOTIFICATIONS
}
