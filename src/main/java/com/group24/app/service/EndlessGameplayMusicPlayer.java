/**
 * Plays the endless mode background music.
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
 * Controls the endless mode music track.
 */
public class EndlessGameplayMusicPlayer {

    private static final String AUDIO_RESOURCE_PATH = "/com/group24/app/audio/grind-through-the-glitch.mp3";

    private final MediaPlayer mediaPlayer;

    /**
     * Creates a player for the endless mode music track.
     */
    public EndlessGameplayMusicPlayer() {
        MediaPlayer player = null;
        URL audioUrl = getClass().getResource(AUDIO_RESOURCE_PATH);
        if (audioUrl == null) {
            System.out.println("""
                [EndlessGameplayMusicPlayer] Audio file not found on classpath -- endless music disabled.
                  Add your MP3 to: src/main/resources/com/group24/app/audio/grind-through-the-glitch.mp3""");
        } else {
            try {
                Media media = new Media(audioUrl.toExternalForm());
                player = new MediaPlayer(media);
                player.setCycleCount(MediaPlayer.INDEFINITE);
                player.setVolume(0.55);
            } catch (Exception exception) {
                System.err.println("[EndlessGameplayMusicPlayer] Failed to initialise MediaPlayer: "
                    + exception.getMessage());
            }
        }
        this.mediaPlayer = player;
    }

    /**
     * Starts or resumes playback.
     */
    public void play() {
        if (mediaPlayer == null) {
            return;
        }
        MediaPlayer.Status status = mediaPlayer.getStatus();
        if (status == MediaPlayer.Status.STOPPED) {
            mediaPlayer.seek(Duration.ZERO);
        }
        mediaPlayer.play();
    }

    /**
     * Pauses playback without resetting the track position.
     */
    public void pause() {
        if (mediaPlayer == null) {
            return;
        }
        mediaPlayer.pause();
    }

    /**
     * Stops playback and resets the track state.
     */
    public void stop() {
        if (mediaPlayer == null) {
            return;
        }
        mediaPlayer.stop();
    }

    /**
     * Releases the media resources used by this player.
     */
    public void dispose() {
        if (mediaPlayer != null) {
            mediaPlayer.dispose();
        }
    }
}
