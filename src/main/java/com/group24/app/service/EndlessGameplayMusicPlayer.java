package com.group24.app.service;

import java.net.URL;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

/**
 * Background loop for Endless Mode gameplay only. Loads
 * {@code grind-through-the-glitch.mp3} from the classpath; if missing, all calls no-op.
 */
public class EndlessGameplayMusicPlayer {

    private static final String AUDIO_RESOURCE_PATH = "/com/group24/app/audio/grind-through-the-glitch.mp3";

    private final MediaPlayer mediaPlayer;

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

    public void pause() {
        if (mediaPlayer == null) {
            return;
        }
        mediaPlayer.pause();
    }

    public void stop() {
        if (mediaPlayer == null) {
            return;
        }
        mediaPlayer.stop();
    }

    public void dispose() {
        if (mediaPlayer != null) {
            mediaPlayer.dispose();
        }
    }
}
