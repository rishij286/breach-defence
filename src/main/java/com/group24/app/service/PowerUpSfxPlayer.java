/**
 * Plays sound effects for gameplay power ups.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Tejveer Saluja
 */
package com.group24.app.service;

import java.net.URL;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.group24.app.model.PowerUpType;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * Plays one-shot sound effects for gameplay power ups.
 */
public class PowerUpSfxPlayer {

    private static final String FREEZE_SFX = "/com/group24/app/audio/freeze-04.mp3";
    private static final String FIREWALL_SFX = "/com/group24/app/audio/p-flame-arrow-03.mp3";
    private static final String PATCH_SFX = "/com/group24/app/audio/heal-magic-03.mp3";
    private static final double DEFAULT_POWER_UP_ATTENUATION = 0.75;

    private final Map<PowerUpType, String> mediaUris = new EnumMap<>(PowerUpType.class);
    private final Set<MediaPlayer> activePlayers = new HashSet<>();
    private volatile double volume = 1.0;

    /**
     * Creates a sound effect player and resolves the available audio clips.
     */
    public PowerUpSfxPlayer() {
        mediaUris.put(PowerUpType.FREEZE, loadMediaUri(FREEZE_SFX));
        mediaUris.put(PowerUpType.FIREWALL_BURST, loadMediaUri(FIREWALL_SFX));
        mediaUris.put(PowerUpType.INTEGRITY_PATCH, loadMediaUri(PATCH_SFX, FREEZE_SFX));
    }

    /**
     * Sets the playback volume used for new sound effects.
     *
     * @param volume volume between 0.0 and 1.0
     */
    public void setVolume(double volume) {
        this.volume = Math.max(0.0, Math.min(1.0, volume));
    }

    /**
     * Returns the current playback volume.
     *
     * @return the current volume between 0.0 and 1.0
     */
    public double getVolume() {
        return volume;
    }

    /**
     * Plays the requested power up sound effect.
     *
     * @param type power up type to play
     */
    public void play(PowerUpType type) {
        if (type == null || volume <= 0.0) {
            return;
        }
        String uri = mediaUris.get(type);
        if (uri == null) {
            return;
        }
        try {
            MediaPlayer player = new MediaPlayer(new Media(uri));
            player.setVolume(Math.max(0.0, Math.min(1.0, volume * DEFAULT_POWER_UP_ATTENUATION)));
            player.setOnEndOfMedia(() -> disposePlayer(player));
            player.setOnStopped(() -> disposePlayer(player));
            player.setOnError(() -> {
                System.err.println("[PowerUpSfxPlayer] Playback error for " + type + ": "
                    + (player.getError() == null ? "unknown" : player.getError().getMessage()));
                disposePlayer(player);
            });
            synchronized (activePlayers) {
                activePlayers.add(player);
            }
            player.play();
        } catch (Exception exception) {
            System.err.println("[PowerUpSfxPlayer] Failed to play " + type + ": " + exception.getMessage());
        }
    }

    /**
     * Resolves the first available media resource from the given classpath names.
     *
     * @param classpathResources classpath resource names to try in order
     * @return a media URI string, or null when no resource could be loaded
     */
    private String loadMediaUri(String... classpathResources) {
        if (classpathResources == null || classpathResources.length == 0) {
            return null;
        }
        for (String classpathResource : classpathResources) {
            URL url = getClass().getResource(classpathResource);
            if (url == null) {
                System.out.println("[PowerUpSfxPlayer] Missing audio resource: " + classpathResource);
                continue;
            }
            try {
                return url.toExternalForm();
            } catch (Exception exception) {
                System.err.println("[PowerUpSfxPlayer] Failed to load clip " + classpathResource + ": " + exception.getMessage());
            }
        }
        return null;
    }

    /**
     * Removes a player from the active set and disposes it.
     *
     * @param player media player to dispose
     */
    private void disposePlayer(MediaPlayer player) {
        if (player == null) {
            return;
        }
        synchronized (activePlayers) {
            activePlayers.remove(player);
        }
        try {
            player.dispose();
        } catch (Exception ignored) {
            // Best effort cleanup only.
        }
    }
}
