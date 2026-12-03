package com.lightrift.game.audio;

import android.media.AudioTrack;
import android.os.Vibrator;

import com.lightrift.game.core.ProgressStore;

/** صداها و موسیقی کاملاً برنامهنویسیشده (بدون دارایی خارجی یا اینترنت). */
public final class SoundManager {
    private static final int STREAM_MUSIC = 3;
    private static final int CHANNEL_MONO = 4;
    private static final int ENCODING_PCM16 = 2;
    private static final int MODE_STATIC = 0;
    private static final int RATE = 22050;

    private AudioTrack fx;
    private AudioTrack music;
    private final Vibrator vibrator;

    public SoundManager(ProgressStore store) {
        vibrator = resolveVibrator(store);
        if (store.music) startMusic();
    }

    private Vibrator resolveVibrator(ProgressStore store) {
        try {
            return (Vibrator) store.contextService("vibrator");
        } catch (Throwable t) {
            return null;
        }
    }

    private static byte[] tone(float freqFrom, float freqTo, float dur, float vol, boolean bell) {
        int n = (int) (RATE * dur);
        byte[] out = new byte[n * 2];
        float phase = 0;
        for (int i = 0; i < n; i++) {
            float t = (float) i / n;
            float f = freqFrom + (freqTo - freqFrom) * t;
            phase += 2f * (float) Math.PI * f / RATE;
            float env = bell
                    ? (float) (Math.exp(-3.2 * t) * (1 - Math.exp(-60 * t)))
                    : (float) (Math.min(1, t * 30) * Math.min(1, (1 - t) * 8));
            float v = (float) Math.sin(phase) * env * vol;
            if (bell) v += (float) Math.sin(phase * 2.01) * env * vol * 0.25f;
            int s = (int) Math.max(-32767, Math.min(32767, v * 32767));
            out[i * 2] = (byte) (s & 0xff);
            out[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return out;
    }

    private static byte[] concat(byte[]... arrays) {
        int len = 0;
        for (byte[] a : arrays) len += a.length;
        byte[] out = new byte[len];
        int p = 0;
        for (byte[] a : arrays) { System.arraycopy(a, 0, out, p, a.length); p += a.length; }
        return out;
    }

    private void play(byte[] pcm) {
        try {
            if (fx == null) {
                fx = new AudioTrack(STREAM_MUSIC, RATE, CHANNEL_MONO, ENCODING_PCM16,
                        Math.max(pcm.length, 4096), MODE_STATIC);
            }
            fx.write(pcm, 0, pcm.length);
            fx.play();
        } catch (Throwable t) {
            // صدا در برخی دستگاهها ممکن است در دسترس نباشد؛ بازی بدون صدا ادامه مییابد
        }
    }

    private void startMusic() {
        try {
            int frames = RATE * 8;
            byte[] buf = new byte[frames * 2];
            float[] chord = { 110f, 146.83f, 174.61f, 130.81f };
            for (int i = 0; i < frames; i++) {
                float t = (float) i / RATE;
                int seg = (int) (t / 2) % chord.length;
                float f = chord[seg];
                float lfo = 0.5f + 0.5f * (float) Math.sin(t * 0.7);
                float v = (float) (Math.sin(2 * Math.PI * f * t) * 0.55
                        + Math.sin(2 * Math.PI * f * 1.5 * t) * 0.25
                        + Math.sin(2 * Math.PI * f * 2 * t) * 0.12) * 0.075f * (0.5f + 0.5f * lfo);
                int s = (int) (v * 32767);
                buf[i * 2] = (byte) (s & 0xff);
                buf[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
            }
            music = new AudioTrack(STREAM_MUSIC, RATE, CHANNEL_MONO, ENCODING_PCM16, buf.length, MODE_STATIC);
            music.setLoopPoints(0, frames - 1, -1);
            music.play();
        } catch (Throwable t) {
            music = null;
        }
    }

    public void playTap(ProgressStore s) {
        if (s != null && s.sound) play(tone(640, 780, 0.07f, 0.18f, false));
    }
    public void playRotate(ProgressStore s) {
        if (s != null && s.sound) play(tone(360, 690, 0.13f, 0.20f, false));
    }
    public void playMove(ProgressStore s) {
        if (s != null && s.sound) play(tone(280, 520, 0.17f, 0.20f, false));
    }
    /** لحظهٔ برخورد نور به کریستال: چیم کوتاه و شفاف. */
    public void playCrystal(ProgressStore s) {
        if (s == null || !s.sound) return;
        play(concat(tone(880, 880, 0.18f, 0.20f, true),
                tone(1320, 1320, 0.32f, 0.16f, true)));
    }

    public void playWin(ProgressStore s) {
        if (s == null || !s.sound) return;
        play(concat(tone(523, 523, 0.20f, 0.22f, true),
                tone(659, 659, 0.22f, 0.22f, true),
                tone(784, 784, 0.24f, 0.24f, true),
                tone(1046, 1046, 0.55f, 0.26f, true)));
    }

    public void updateMusic(ProgressStore s) {
        if (s == null) return;
        if (s.music && music == null) startMusic();
        else if (!s.music && music != null) {
            try { music.stop(); music.release(); } catch (Throwable t) { /* نادیده */ }
            music = null;
        }
    }

    public void pauseMusic() {
        try { if (music != null) music.pause(); } catch (Throwable t) { /* نادیده */ }
    }
    public void resumeMusic() {
        try { if (music != null) music.play(); } catch (Throwable t) { /* نادیده */ }
    }

    public void vibrate(ProgressStore s, long ms) {
        if (s == null || !s.vibrate || vibrator == null) return;
        try { vibrator.vibrate(ms); } catch (Throwable t) { /* نادیده */ }
    }

    public void release() {
        try { if (fx != null) { fx.stop(); fx.release(); } } catch (Throwable t) { /* نادیده */ }
        try { if (music != null) { music.stop(); music.release(); } } catch (Throwable t) { /* نادیده */ }
        fx = null; music = null;
    }
}
