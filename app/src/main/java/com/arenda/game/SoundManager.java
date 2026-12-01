package com.arenda.game;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.AudioManager;
import java.util.Random;

/** Small synthesized sound effects; no external audio files or permissions required. */
public final class SoundManager {
    private static final int RATE = 22050;
    private static final Random RANDOM = new Random();

    private SoundManager() {}

    public static void playFootstep() { playTone("step"); }
    public static void playKnock() { playTone("knock"); }
    public static void playDoorOpen() { playTone("open"); }
    public static void playDoorClose() { playTone("close"); }
    public static void playStatic() { playTone("static"); }
    public static void playSwitch() { playTone("switch"); }
    public static void playScare() { playTone("scare"); }
    public static void playMonsterSteps() { playTone("monster"); }

    private static void playTone(final String kind) {
        Thread thread = new Thread(() -> {
            short[] pcm = make(kind);
            AudioTrack track = null;
            try {
                AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
                AudioFormat format = new AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build();
                track = new AudioTrack(attrs, format, pcm.length * 2,
                    AudioTrack.MODE_STATIC, AudioManager.AUDIO_SESSION_ID_GENERATE);
                track.write(pcm, 0, pcm.length);
                track.play();
                Thread.sleep(Math.max(80, pcm.length * 1000L / RATE));
            } catch (Exception ignored) {
            } finally {
                if (track != null) {
                    try { track.stop(); } catch (Exception ignored) {}
                    track.release();
                }
            }
        }, "ArendaSfx-" + kind);
        thread.setDaemon(true);
        thread.start();
    }

    private static short[] make(String kind) {
        int duration = kind.equals("static") ? 3200 :
            kind.equals("open") ? 1150 : kind.equals("knock") ? 1050 :
            kind.equals("step") ? 190 : kind.equals("close") ? 420 : kind.equals("scare") ? 850 : kind.equals("monster") ? 700 : 260;
        int count = RATE * duration / 1000;
        short[] out = new short[count];
        for (int i = 0; i < count; i++) {
            double t = i / (double) RATE;
            double v = 0;
            if (kind.equals("static")) {
                double crackle = RANDOM.nextDouble() < 0.035 ? 1.0 : 0.0;
                v = (RANDOM.nextDouble() * 2 - 1) * (0.28 + crackle * 0.55);
            } else if (kind.equals("knock")) {
                v = impact(t, 0.08) + impact(t, 0.39) + impact(t, 0.70);
            } else if (kind.equals("step")) {
                v = impact(t, 0.025) * 0.8;
            } else if (kind.equals("open")) {
                double env = Math.sin(Math.PI * Math.min(1, t / 1.15));
                v = (Math.sin(2 * Math.PI * (95 + 32 * Math.sin(t * 7)) * t) * 0.20
                    + (RANDOM.nextDouble() * 2 - 1) * 0.13) * env;
            } else if (kind.equals("close")) {
                v = impact(t, 0.12) * 1.2;
            } else if (kind.equals("scare")) {
                double sweep = 520 + 1500 * Math.min(1, t / 0.85);
                v = Math.sin(2 * Math.PI * sweep * t) * 0.48 * Math.exp(-t * 1.2)
                    + (RANDOM.nextDouble() * 2 - 1) * 0.18 * Math.exp(-t * 2.0);
            } else if (kind.equals("monster")) {
                double pulse = Math.sin(2 * Math.PI * 48 * t) > 0 ? 1 : 0.25;
                v = (Math.sin(2 * Math.PI * 62 * t) * 0.35
                    + (RANDOM.nextDouble() * 2 - 1) * 0.18) * pulse;
            } else if (kind.equals("switch")) {
                v = impact(t, 0.025) * 0.42 + Math.sin(2 * Math.PI * 1450 * t) * Math.exp(-t * 35) * 0.12;
            }
            double fade = Math.min(1, Math.min(i / 180.0, (count - i) / 250.0));
            out[i] = (short) (Math.max(-1, Math.min(1, v * fade)) * 22000);
        }
        return out;
    }

    private static double impact(double t, double start) {
        double x = t - start;
        if (x < 0 || x > 0.22) return 0;
        double env = Math.exp(-x * 23);
        return (Math.sin(2 * Math.PI * 72 * x) * 0.8
            + (RANDOM.nextDouble() * 2 - 1) * 0.35) * env;
    }
}
