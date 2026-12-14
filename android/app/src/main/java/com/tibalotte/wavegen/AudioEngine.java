package com.tibalotte.wavegen;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTimestamp;
import android.media.AudioTrack;
import android.os.Process;
import android.util.Base64;

import org.json.JSONObject;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Moteur audio natif : port exact du moteur AudioWorklet de index.html
 * (wavegenWorkletSource). La page envoie les mêmes messages (params, env,
 * pan) via le pont JavaScript ; ce moteur calcule le signal échantillon par
 * échantillon et l'écrit dans un AudioTrack, depuis un fil à priorité audio
 * maximale, avec un tampon d'environ 100 ms (au lieu de ~3 ms dans Chrome) :
 * bien plus résistant aux ralentissements du téléphone.
 */
final class AudioEngine implements Runnable {

    // --- mêmes constantes que index.html ---
    private static final int TABLE = 2048;
    private static final int HARMONICS = 128;
    private static final double TARGET_RMS = 0.48;
    private static final int BLOCK = 256;               // trames par écriture
    private static final int SCOPE = 2048;              // fenêtre affichée par l'oscilloscope
    private static final int RING = 32768;              // historique (~0,7 s) ≥ tampon + fenêtre

    final int sampleRate;
    private final AudioTrack track;
    private final Thread thread;
    private volatile boolean running = true;
    private final ConcurrentLinkedQueue<Object> inbox = new ConcurrentLinkedQueue<>();

    // tables de forme [forme][tranche][TABLE], RMS 1 ; seuils de tranche (Hz)
    private final float[][][] bases;
    private final double[] tops = new double[9];

    // réglages cibles (p) et lissés (s)
    private volatile Params p = null;
    private double sVol = 0, sCf = 440, sA0 = 1, sA1 = 0, sSw = 0, sBal = 0, sPw = 0, sSp = 0, sSk = 0, sAs = 0, sPol = 1;
    private final double k;
    private final Fader env = new Fader(new float[4096]);
    private final Fader pan = new Fader(new float[4096]);
    private double cph = 0, mph = 0, pph = 0;
    private double lastPos = Double.NaN, gL = Math.sqrt(0.5), gR = Math.sqrt(0.5);

    // lus par la page (fil JavaScript)
    private volatile double reportT = 0, reportM = 0, reportP = 0;
    private volatile long framesDone = 0;
    // échantillons rendus, indexés par numéro de trame absolu (& (RING-1))
    private final float[] ringL = new float[RING], ringR = new float[RING];
    private final AudioTimestamp stamp = new AudioTimestamp();

    static final class Params {
        double vol, cf, a0, a1, sw, bal, pw, modRate, panRate, panMult, panOff, sp, sk, as, pol = 1;
        boolean dbl;
    }
    private static final class TableMsg {
        final boolean isEnv; final float[] tab; final double fade;
        TableMsg(boolean isEnv, float[] tab, double fade) { this.isEnv = isEnv; this.tab = tab; this.fade = fade; }
    }

    /** Table avec fondu enchaîné ; un fondu en cours est figé sur place (pas d'allocation). */
    private final class Fader {
        float[] cur, old; double x = 1, step = 1;
        Fader(float[] t) { cur = t; }
        void set(float[] t, double dur) {
            if (old != null && x < 1 && old.length == cur.length) {
                for (int i = 0; i < cur.length; i++) old[i] += (float) ((cur[i] - old[i]) * x);
            } else old = cur;
            if (old.length != t.length) { old = null; x = 1; }
            else { x = 0; step = 1.0 / Math.max(1, dur * sampleRate); }
            cur = t;
        }
        double read(double ph) {
            double v = look(cur, ph);
            if (old != null) { double o = look(old, ph); v = o + (v - o) * x; }
            return v;
        }
        void advance() { if (x < 1) { x += step; if (x >= 1) { x = 1; old = null; } } }
    }

    AudioEngine() {
        int sr = AudioTrack.getNativeOutputSampleRate(AudioManager.STREAM_MUSIC);
        if (sr < 8000 || sr > 192000) sr = 48000;
        sampleRate = sr;
        k = 1 - Math.exp(-1 / (0.05 * sampleRate));        // lissage, constante 50 ms
        for (int i = 0; i < tops.length; i++) tops[i] = 150 * Math.pow(2, i / 2.0);
        bases = buildBases(sampleRate, tops);

        int ch = AudioFormat.CHANNEL_OUT_STEREO, enc = AudioFormat.ENCODING_PCM_FLOAT;
        int min = AudioTrack.getMinBufferSize(sampleRate, ch, enc);
        int bytes = Math.max(min * 4, sampleRate / 10 * 8);  // ≥ 100 ms (stéréo float = 8 octets/trame)
        track = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                .setAudioFormat(new AudioFormat.Builder()
                        .setSampleRate(sampleRate).setEncoding(enc).setChannelMask(ch).build())
                .setBufferSizeInBytes(bytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build();
        thread = new Thread(this, "wavegen-audio");
    }

    void start() { track.play(); thread.start(); }

    void stop() {
        running = false;
        try { thread.join(500); } catch (InterruptedException ignored) { }
        try { track.stop(); } catch (IllegalStateException ignored) { }
        track.release();
    }

    // ---------------------------------------------------------------- page → moteur

    /** Message JSON de la page (même protocole que le port de l'AudioWorklet). */
    void post(String json) {
        try {
            JSONObject o = new JSONObject(json);
            String type = o.getString("type");
            if (type.equals("params")) {
                JSONObject j = o.getJSONObject("p");
                Params q = new Params();
                q.vol = j.getDouble("vol"); q.cf = j.getDouble("cf");
                q.a0 = j.getDouble("a0"); q.a1 = j.getDouble("a1");
                q.sw = j.getDouble("sw"); q.dbl = j.getBoolean("dbl");
                q.bal = j.getDouble("bal"); q.pw = j.getDouble("pw");
                q.modRate = j.getDouble("modRate"); q.panRate = j.getDouble("panRate");
                q.panMult = j.isNull("panMult") ? Double.NaN : j.getDouble("panMult");
                q.panOff = j.getDouble("panOff");
                q.sp = j.optDouble("sp", 0); q.sk = j.optDouble("sk", TARGET_RMS);
                q.as = j.optDouble("as", 0); q.pol = j.optDouble("pol", 1) < 0 ? -1 : 1;
                inbox.add(q);
            } else if (type.equals("env") || type.equals("pan")) {
                byte[] b = Base64.decode(o.getString("b64"), Base64.DEFAULT);
                float[] t = new float[b.length / 4];
                ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(t);
                inbox.add(new TableMsg(type.equals("env"), t, o.optDouble("fade", 0.025)));
            }
            // 'bases' : ignoré, le moteur natif calcule ses propres tables
        } catch (Exception ignored) { }
    }

    /** Coupe le son tout de suite (interruption) ; le prochain réglage de la page reprend la main. */
    void mute() {
        Params q = p;
        if (q == null) return;
        Params c = new Params();
        c.vol = 0; c.cf = q.cf; c.a0 = q.a0; c.a1 = q.a1; c.sw = q.sw; c.dbl = q.dbl; c.bal = q.bal; c.pw = q.pw;
        c.modRate = q.modRate; c.panRate = q.panRate; c.panMult = q.panMult; c.panOff = q.panOff; c.sp = q.sp; c.sk = q.sk; c.as = q.as; c.pol = q.pol;
        inbox.add(c);
    }

    double time() { return framesDone / (double) sampleRate; }

    String phases() {
        return String.format(Locale.US, "{\"t\":%.6f,\"mph\":%.6f,\"pph\":%.6f}", reportT, reportM, reportP);
    }

    /** Trame en cours de lecture par le haut-parleur (extrapolée entre deux horodatages). */
    private long playingFrame() {
        try {
            if (track.getTimestamp(stamp)) {
                long dt = System.nanoTime() - stamp.nanoTime;
                return stamp.framePosition + dt * sampleRate / 1_000_000_000L;
            }
            return track.getPlaybackHeadPosition() & 0xffffffffL;
        } catch (Exception e) { return framesDone; }
    }

    /**
     * Oscilloscope : les 2048 échantillons qui se terminent à la trame EN
     * COURS DE LECTURE (et non à la dernière calculée, ~100 ms en avance et
     * mise à jour par paquets : l'affichage saccadait). 256 points par canal,
     * entiers en millièmes : "l0,l1,…;r0,r1,…".
     */
    String scope() {
        long end = Math.min(playingFrame(), framesDone);
        long start = end - SCOPE;
        StringBuilder sb = new StringBuilder(3000);
        for (int c = 0; c < 2; c++) {
            float[] src = c == 0 ? ringL : ringR;
            if (c == 1) sb.append(';');
            for (int i = 0; i < SCOPE; i += 8) {
                if (i > 0) sb.append(',');
                long f = start + i;
                sb.append(f < 0 ? 0 : Math.round(src[(int) (f & (RING - 1))] * 1000));
            }
        }
        return sb.toString();
    }

    int underruns() { try { return track.getUnderrunCount(); } catch (Exception e) { return -1; } }
    int bufferFrames() { try { return track.getBufferSizeInFrames(); } catch (Exception e) { return 0; } }

    // ---------------------------------------------------------------- rendu

    @Override public void run() {
        Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO);
        float[] out = new float[BLOCK * 2];
        int since = 0;
        while (running) {
            drainInbox();
            render(out);
            int off = 0;
            while (off < out.length && running) {
                int n = track.write(out, off, out.length - off, AudioTrack.WRITE_BLOCKING);
                if (n < 0) break;
                off += n;
            }
            framesDone += BLOCK;
            since += BLOCK;
            if (since >= 1024) {
                since = 0;
                reportT = time(); reportM = mph; reportP = pph;
            }
        }
    }

    private void drainInbox() {
        Object m;
        while ((m = inbox.poll()) != null) {
            if (m instanceof Params) {
                Params q = (Params) m;
                if (p == null) {   // premier réglage : tout sauf le volume pris tel quel
                    sCf = q.cf; sA0 = q.a0; sA1 = q.a1; sSw = q.sw; sBal = q.bal; sPw = q.pw; sSp = q.sp; sSk = q.sk; sAs = q.as; sPol = q.pol;
                }
                p = q;
            } else {
                TableMsg t = (TableMsg) m;
                (t.isEnv ? env : pan).set(t.tab, t.fade);
            }
        }
    }

    private void render(float[] out) {
        final Params p = this.p;
        if (p == null) { java.util.Arrays.fill(out, 0); return; }
        final double isr = 1.0 / sampleRate;
        final int last = tops.length - 1;
        final boolean synced = !Double.isNaN(p.panMult);
        for (int i = 0; i < BLOCK; i++) {
            sVol += (p.vol - sVol) * k; sCf += (p.cf - sCf) * k;
            sA0 += (p.a0 - sA0) * k;   sA1 += (p.a1 - sA1) * k;
            sSw += (p.sw - sSw) * k;   sBal += (p.bal - sBal) * k; sPw += (p.pw - sPw) * k;
            sSp += (p.sp - sSp) * k;   sSk += (p.sk - sSk) * k;
            sAs += (p.as - sAs) * k;   sPol += (p.pol - sPol) * k;
            // enveloppe ∈ [-1, 1]
            double m = env.read(mph);
            env.advance();
            mph += p.modRate * isr; if (mph >= 1) mph -= 1;
            // porteuse
            double lfo = p.dbl ? 2 * Math.abs(m) - 1 : m;
            double f = sCf + sSw * lfo; if (f < 1) f = 1;
            int ti = 0; while (ti < last && f > tops[ti]) ti++;
            double w = ti < last ? (f - 0.8 * tops[ti]) / (0.2 * tops[ti]) : 0;
            if (w < 0) w = 0; else if (w > 1) w = 1;
            double c = shape(cph, ti, w, sSp, sSk);
            // onde asymétrique (même calcul que le moteur AudioWorklet)
            if (sAs > 1e-4) c = (c - sAs * Math.cos(4 * Math.PI * cph)) / (1 + sAs);
            c *= sPol;
            cph += f * isr; if (cph >= 1) cph -= Math.floor(cph);
            // pan à puissance constante
            if (synced) { double q = mph * p.panMult + p.panOff; pph = q - Math.floor(q); }
            else { pph += p.panRate * isr; if (pph >= 1) pph -= 1; }
            double pos = sBal;
            if (sPw > 1e-5) pos += sPw * pan.read(pph);
            pan.advance();
            if (pos > 1) pos = 1; else if (pos < -1) pos = -1;
            if (pos != lastPos) {
                double th = (pos + 1) * (Math.PI / 4);
                gL = Math.cos(th); gR = Math.sin(th); lastPos = pos;
            }
            double g = c * (sA0 + sA1 * m) * sVol;
            float l = (float) (g * gL), r = (float) (g * gR);
            out[2 * i] = l; out[2 * i + 1] = r;
            int ri = (int) ((framesDone + i) & (RING - 1));
            ringL[ri] = l; ringR[ri] = r;
        }
    }

    private double carrier(float[][] tabs, double ph, int ti, double w) {
        double v = look(tabs[ti], ph);
        if (w > 0) v += (look(tabs[ti + 1], ph) - v) * w;
        return v;
    }

    private double shape(double ph, int ti, double w, double sp, double sk) {
        int n = bases.length;
        int i0 = (int) sp; if (i0 > n - 2) i0 = n - 2; if (i0 < 0) i0 = 0;
        double f = sp - i0;
        double v = carrier(bases[i0], ph, ti, w);
        if (f > 1e-6) v += (carrier(bases[i0 + 1], ph, ti, w) - v) * f;
        return v * sk;
    }

    private static double look(float[] t, double ph) {
        int n = t.length;
        double x = ph * n;
        int i = (int) x;
        double fr = x - i;
        if (i >= n) i -= n;
        int j = i + 1 == n ? 0 : i + 1;
        return t[i] + (t[j] - t[i]) * fr;
    }

    // ---------------------------------------------------------------- tables

    /** Coefficients sinus des formes de base (mêmes définitions que index.html). */
    private static double[] baseCoeffs(int type) {
        double[] b = new double[HARMONICS];
        for (int n = 1; n < HARMONICS; n++) {
            switch (type) {
                case 0: b[n] = n == 1 ? 1 : 0; break;                                            // sinus
                case 1: b[n] = 8 * Math.sin(n * Math.PI / 2) / (Math.PI * Math.PI * n * n); break; // triangle
                case 2: b[n] = ((n % 2) == 1 ? 1 : -1) * 2 / (Math.PI * n); break;                // scie
                default: b[n] = (n % 2) == 1 ? 4 / (Math.PI * n) : 0;                             // carré
            }
        }
        return b;
    }

    /** Ordre de l'axe des formes : sinus, triangle, scie, carré ; chaque forme RMS 1. */
    private static float[][][] buildBases(int sr, double[] tops) {
        float[] sin = new float[TABLE];
        for (int i = 0; i < TABLE; i++) sin[i] = (float) Math.sin(2 * Math.PI * i / TABLE);
        int mask = TABLE - 1;
        float[][][] out = new float[4][tops.length][];
        for (int s = 0; s < 4; s++) {
            double[] b = baseCoeffs(s);
            double sum = 0;
            for (int n = 1; n < HARMONICS; n++) sum += b[n] * b[n];
            double rms = Math.sqrt(sum / 2);
            for (int ti = 0; ti < tops.length; ti++) {
                int nmax = (int) Math.min(HARMONICS - 1, Math.floor(0.48 * sr / tops[ti]));
                float[] t = new float[TABLE];
                for (int n = 1; n <= nmax; n++) {
                    double a = b[n] / rms;
                    if (a == 0) continue;
                    for (int i = 0; i < TABLE; i++) t[i] += (float) (a * sin[(n * i) & mask]);
                }
                out[s][ti] = t;
            }
        }
        return out;
    }
}
