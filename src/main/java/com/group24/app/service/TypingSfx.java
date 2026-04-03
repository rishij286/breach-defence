/**
 * Plays short typing feedback sounds.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Vinesh Ranganathon
 */
package com.group24.app.service;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;

/**
 * Generates lightweight keypress feedback with the system audio line.
 */
public final class TypingSfx {

    /**
     * Prevents instantiation.
     */
    private TypingSfx() {
    }

    /**
     * Plays a short typing sound.
     *
     * @param wrong     lower tone when the last key did not match the expected character
     * @param volume01  combined SFX level from 0.0 to 1.0
     */
    public static void playTyping(boolean wrong, double volume01) {
        if (volume01 <= 0.001) {
            return;
        }
        int freqHz = wrong ? 220 : 920;
        int durationMs = wrong ? 70 : 42;
        playTone(freqHz, durationMs, volume01);
    }

    /**
     * Synthesizes and plays a tone at the requested frequency.
     *
     * @param frequencyHz tone frequency in hertz
     * @param durationMs tone length in milliseconds
     * @param volume01 playback volume from 0.0 to 1.0
     */
    private static void playTone(int frequencyHz, int durationMs, double volume01) {
        try {
            float sampleRate = 22050f;
            int sampleCount = Math.max(1, (int) (sampleRate * durationMs / 1000f));
            byte[] buf = new byte[sampleCount * 2];
            double vol = Math.max(0.05, Math.min(0.35, volume01 * 0.35));
            for (int i = 0; i < sampleCount; i++) {
                double t = i / (double) sampleRate;
                double env = 1.0 - (double) i / sampleCount;
                short s = (short) (Short.MAX_VALUE * vol * env * Math.sin(2 * Math.PI * frequencyHz * t));
                buf[i * 2] = (byte) (s & 0xff);
                buf[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
            }
            AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
            Clip clip = AudioSystem.getClip();
            clip.open(format, buf, 0, buf.length);
            clip.start();
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
        } catch (Exception ignored) {
            // No audio device or headless — ignore
        }
    }
}
