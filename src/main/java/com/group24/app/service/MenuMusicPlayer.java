/**
 * Plays the main menu background music.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Vinesh Ranganathan
 */
package com.group24.app.service;

import java.net.URL;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

/**
 * Controls background music for the main-menu scenes (Home, Login, Register, Settings).
 * <p>
 * Loads {@code Orbit of the Firewall-2.mp3} from the classpath on construction and exposes
 * {@link #playMenuMusic()} / {@link #stopMenuMusic()} for the scene navigator to call
 * whenever the active scene changes. If the audio file is absent, this class silently
 * no-ops so the application still launches without errors.
 * </p>
 *
 * <h2>Adding the music file</h2>
 * <p>
 * Place your MP3 at:
 * <pre>
 *   src/main/resources/com/group24/app/audio/Orbit of the Firewall-2.mp3
 * </pre>
 * Maven will bundle it into the JAR automatically.
 * </p>
 *
 * @version 1.0
 */
public class MenuMusicPlayer {

    /** Classpath location of the menu music file. */
    private static final String AUDIO_RESOURCE_PATH = "/com/group24/app/audio/Orbit of the Firewall-2.mp3";

    /** The underlying JavaFX media player, or {@code null} if the file was not found. */
    private final MediaPlayer mediaPlayer;

    private boolean menuMuted;
    private double volumeBeforeMute = 0.6;

    /**
     * Creates a new MenuMusicPlayer.
     * <p>
     * Attempts to locate {@code Orbit of the Firewall-2.mp3} on the classpath. If the file is missing,
     * a descriptive message is printed and music is permanently disabled for this session.
     * </p>
     */
    public MenuMusicPlayer() {
        MediaPlayer player = null;

        URL audioUrl = getClass().getResource(AUDIO_RESOURCE_PATH);
        if (audioUrl == null) {
            System.out.println("""
                               [MenuMusicPlayer] Audio file not found on classpath -- music disabled.
                                 Add your MP3 to: src/main/resources/com/group24/app/audio/Orbit of the Firewall-2.mp3""");
        } else {
            try {
                Media media = new Media(audioUrl.toExternalForm());
                player = new MediaPlayer(media);
                player.setCycleCount(MediaPlayer.INDEFINITE); // loop forever
                player.setVolume(0.6);                        // 60 % volume by default
            } catch (Exception exception) {
                System.err.println("[MenuMusicPlayer] Failed to initialise MediaPlayer: " + exception.getMessage());
            }
        }

        this.mediaPlayer = player;
    }

    /**
     * Starts (or resumes) menu music playback from the beginning if stopped, or continues
     * from the current position if already loaded.
     * <p>
     * Safe to call multiple times; a no-op when the audio file was not found.
     * </p>
     */
    public void playMenuMusic() {
        if (mediaPlayer == null) {
            return;
        }

        MediaPlayer.Status status = mediaPlayer.getStatus();

        // If the player has never played or was explicitly stopped, seek to start first.
        if (status == MediaPlayer.Status.STOPPED) {
            mediaPlayer.seek(Duration.ZERO);
        }

        mediaPlayer.play();
        if (menuMuted) {
            mediaPlayer.setVolume(0);
        }
    }

    /**
     * Pauses menu music playback.
     * <p>
     * The playback position is preserved so playback can seamlessly resume.
     * Safe to call when already paused / stopped, or when the audio file was not found.
     * </p>
     */
    public void stopMenuMusic() {
        if (mediaPlayer == null) {
            return;
        }
        mediaPlayer.pause();
    }

    /**
     * Permanently releases all media resources held by this player.
     * <p>
     * Should be called when the application exits (e.g., from {@code Application.stop()}).
     * </p>
     */
    public void dispose() {
        if (mediaPlayer != null) {
            mediaPlayer.dispose();
        }
    }

    /**
     * Returns the current volume level (0.0 – 1.0).
     *
     * @return volume level, or {@code 0.0} if the player is unavailable
     */
    public double getVolume() {
        return mediaPlayer != null ? mediaPlayer.getVolume() : 0.0;
    }

    /**
     * Sets the playback volume from settings sliders (master / music).
     * When {@link #setMenuMuted(boolean) menuMuted} is true, the audible level stays at zero but the
     * requested level is remembered so unmute restores the latest slider mix.
     *
     * @param volume a value between {@code 0.0} (mute) and {@code 1.0} (full)
     */
    public void setVolume(double volume) {
        if (mediaPlayer != null) {
            double v = Math.max(0.0, Math.min(1.0, volume));
            if (v > 0.001) {
                volumeBeforeMute = v;
            }
            if (menuMuted) {
                mediaPlayer.setVolume(0);
                return;
            }
            mediaPlayer.setVolume(v);
        }
    }

    /**
     * When true, menu music volume is forced to 0 until unmuted.
     */
    public void setMenuMuted(boolean mute) {
        if (mediaPlayer == null) {
            return;
        }
        if (mute) {
            if (!menuMuted) {
                double v = mediaPlayer.getVolume();
                if (v > 0.001) {
                    volumeBeforeMute = v;
                }
                mediaPlayer.setVolume(0);
                menuMuted = true;
            }
        } else if (menuMuted) {
            mediaPlayer.setVolume(volumeBeforeMute > 0 ? volumeBeforeMute : 0.6);
            menuMuted = false;
        }
    }

    /**
     * Returns whether the menu music is muted.
     *
     * @return true when menu music is muted
     */
    public boolean isMenuMuted() {
        return menuMuted;
    }

    /**
     * Switches the menu music mute state.
     */
    public void toggleMenuMuted() {
        setMenuMuted(!menuMuted);
    }
}
