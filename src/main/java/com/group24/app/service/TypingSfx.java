package com.group24.app.service;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;

/**
 * Lightweight keypress feedback using the system audio line (no asset files).
 */
public final class TypingSfx {

    private TypingSfx() {
    }

    /**
     * @param wrong     lower tone when the last key did not match the expected character
     * @param volume01  combined SFX level 0–1 (master × SFX × mute already applied)
     */
    public static void playTyping(boolean wrong, double volume01) {
        if (volume01 <= 0.001) {
            return;
        }
        int freqHz = wrong ? 220 : 920;
        int durationMs = wrong ? 70 : 42;
        playTone(freqHz, durationMs, volume01);
    }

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
