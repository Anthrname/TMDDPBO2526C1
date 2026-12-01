/* ==========================================================================
 * AudioSynthesizer - 8-Bit Chiptune Edition
 * ==========================================================================
 * Menghasilkan seluruh suara game ECO WARRIOR dalam gaya "8-bit" (chiptune):
 * - Instrumen berbasis kotak (square) / gelombang segitiga sederhana, bukan
 *   sinus halus, supaya terasa seperti PSG (Programmable Sound Generator)
 *   chip computer kelas 80-an/90-an.
 * - BGM Menu: melodi pentatonik yang lembut, arpeggio, bass, dan kick halus.
 * - BGM Permainan: ritme arpeggio lebih cepat, bass mengemban, kick markov.
 * - SFX:
 *     • Water Shoot   : desisan "plip" (sine naik cepat) seperti air semprot.
 *     • Extinguish    : droplet "plop" (low thud + noise).
 *     • Destroyer Hit : "boing" menurun (descending) saat Transformer dilumpuhkan.
 *     • Click UI      : blip kotak tajam untuk tombol.
 * Semua suara dihasilkan 100% dari perhitungan gelombang PCM 16-bit 44.1kHz
 * tanpa file audio eksternal, bebas lisensi/royalti.
 * ==========================================================================
 * @author Najib Nurohman (NIM: 2509653) - Kelas C1 DPBO 2026
 *        (rekompilasi gaya 8-bit)
 * ========================================================================== */

package ecowarrior.audio;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

/** Pembangkit audio 8-bit prosedural (chiptune). */
public class AudioSynthesizer {

    private static final float SAMPLE_RATE = 44100.0f;
    private static final int SAMPLE_BITS = 16;
    private static final int CHANNELS = 1; // mono

    // Frekuensi NOTNUMBER TUNING (MIDI note -> Hz). A4 = 69.
    private static double midiToHz(int midi) {
        return 440.0 * Math.pow(2.0, (midi - 69) / 12.0);
    }

    // C Major pentatonic: C4 D4 E4 G4 A4  (C5 = 72)
    private static final int[] PENTA = {60, 62, 64, 67, 69, 72};

    // ---------- Helper: fase accumulator ----------
    /** Phase accumulator helper (0.0 .. 1.0). */
    private static class Phase {
        private double phase = 0.0;
        private final double inc;
        Phase(double freq) { this.inc = freq / SAMPLE_RATE; }
        double next() {
            phase += inc;
            if (phase >= 1.0) phase -= 1.0;
            return phase;
        }
        double nextNoise() { return (Math.random() * 2.0 - 1.0); }
    }

    /** Kotak (square) wave dengan sedikit gelombang segitiga sebagai "shape". */
    private static double squareWave(Phase p) {
        double v = p.next() < 0.5 ? 1.0 : -1.0;
        // add a touch of triangle for a less harsh chip sound
        double t = 2.0 * p.next() - 1.0;
        return 0.7 * v + 0.3 * t;
    }

    /** Gelombang segitiga bersih. */
    private static double triWave(Phase p) {
        double v = 2.0 * p.next() - 1.0;
        return 2.0 * Math.abs(v) - 1.0;
    }

    /** Deru (noise) untuk kotoran (grit) chiptune. */
    private static double noise(Phase p) {
        return p.nextNoise();
    }

    // =====================================================================
    //  BGM MENU
    // =====================================================================
    public static byte[] generateMenuBGM() {
        int totalSamples = (int) (SAMPLE_RATE * 12.0);
        byte[] audioData = new byte[totalSamples * 2];
        int idx = 0;

        // Pegangan (tracks): bass, melody, arpeggio
        double[] bassLine = {130.81, 196.00, 196.00, 261.63, 196.00, 261.63, 329.63, 392.00};
        int bassStep = 0;

        // Melodi lembut pentatonik (C D E G A)
        double[][] melody = {
            {261.63, 0.18}, {329.63, 0.18}, {392.00, 0.18}, {523.25, 0.47}, // bar 1
            {523.25, 0.25}, {440.00, 0.25}, {392.00, 0.25}, {329.63, 0.95},
            {261.63, 0.18}, {329.63, 0.18}, {392.00, 0.18}, {523.25, 0.47},
            {523.25, 0.25}, {440.00, 0.25}, {392.00, 0.25}, {329.63, 0.95}
        };

        // Arpeggio fixed rate
        int arpIdx = 0;
        double[] arpNotes = {523.25, 659.25, 783.99, 659.25, 523.25, 659.25, 783.99, 783.99};

        Phase bassPhase = new Phase(110.0);
        Phase melPhase = new Phase(440.0);
        Phase arpPhase = new Phase(659.25);

        double t = 0.0;
        for (int i = 0; i < totalSamples; i++) {
            double sample = 0.0;

            // 1. Bass (kotak, walau pelan)
            double bFreq = bassLine[bassStep % bassLine.length];
            double b = 0.25 * Math.sin(2 * Math.PI * bFreq * (t + i / SAMPLE_RATE));
            sample += b * 0.6;
            if ((i / (SAMPLE_RATE * 0.25)) % 1 < 0.5) {
                sample += 0.15 * triWave(bassPhase);
            }

            // 2. Melodi tengah
            int melIdx = (int) (t / 0.18) % melody.length;
            double mFreq = melody[melIdx][0];
            double mEnv = Math.min(1.0, t / 0.12);
            sample += mEnv * 0.35 * squareWave(melPhase) * 0.5;

            // 3. Arpeggio halus (sparkle)
            double aFreq = arpNotes[arpIdx % arpNotes.length];
            double aEnv = Math.sin(Math.PI * (t % 0.18) / 0.18);
            sample += aEnv * 0.12 * squareWave(arpPhase);

            // Kick ringan di setiap 2 detik
            double kick = 0.0;
            if ((i / (SAMPLE_RATE * 0.25)) % 2 < 1) {
                int kp = i % (int) (SAMPLE_RATE * 0.25);
                if (kp < 700) {
                    double k = Math.sin(2 * Math.PI * 65.0 * ((double) kp / SAMPLE_RATE)) * 0.6;
                    kick = k * (1.0 - kp / 700.0);
                }
            }

            sample = (sample + kick * 0.5) * 0.9;
            short val = (short) (sample * Short.MAX_VALUE);
            audioData[idx++] = (byte) (val & 0xFF);
            audioData[idx++] = (byte) ((val >> 8) & 0xFF);
        }

        return createWavBytes(audioData, CHANNELS, SAMPLE_BITS, (int) SAMPLE_RATE);
    }

    // =====================================================================
    //  BGM PERMAINAN
    // =====================================================================
    public static byte[] generateGameBGM() {
        int totalSamples = (int) (SAMPLE_RATE * 16.0);
        byte[] audioData = new byte[totalSamples * 2];
        int idx = 0;

        // Bass line yang lebih tegas
        double[] bassLine = {110.0, 110.0, 130.81, 130.81, 164.81, 146.83, 130.81, 123.47};
        double[] leadLine = {440.0, 349.23, 392.00, 349.23, 440.0, 587.33, 659.25};
        int bassStep = 0, leadStep = 0;

        Phase bassPhase = new Phase(110.0);
        Phase leadPhase = new Phase(440.0);

        double t = 0.0;
        for (int i = 0; i < totalSamples; i++) {
            double sample = 0.0;
            int step = (int) (i / (SAMPLE_RATE * 0.25));

            // Bass
            double bFreq = bassLine[(step / 2) % bassLine.length];
            double b = Math.sin(2 * Math.PI * bFreq * (t + i / SAMPLE_RATE)) * 0.4
                     + Math.sin(2 * Math.PI * (bFreq * 2) * (t + i / SAMPLE_RATE)) * 0.15;
            sample += b * 0.65;

            // Kick ringan
            int beat = i % (int) (SAMPLE_RATE * 0.25);
            double kick = 0.0;
            if ((i / (SAMPLE_RATE * 0.25)) % 1 < 0.5 && beat < 900) {
                kick = Math.sin(2 * Math.PI * 60.0 * ((double) beat / SAMPLE_RATE)) * 0.7 *
                       (1.0 - beat / 900.0);
            } else if ((i / (SAMPLE_RATE * 0.25)) % 1 >= 0.5 && beat < 500) {
                kick = Math.sin(2 * Math.PI * 50.0 * ((double) beat / SAMPLE_RATE)) * 0.6 *
                       (1.0 - beat / 500.0);
            }
            sample += kick;

            // Arpeggio lead (kotak) + noise hiss
            double leadFreq = leadLine[leadStep % leadLine.length];
            double arpHov = Math.sin(2 * Math.PI * (leadFreq * 2) * (t + i / SAMPLE_RATE)) * 0.15;
            sample += arpHov;
            if (i % (int)(SAMPLE_RATE * 0.1) < 5000) {
                sample += noise(new Phase(600.0)) * 0.1;
            }
            leadStep++;

            sample = sample * 0.9;
            short val = (short) (sample * Short.MAX_VALUE);
            audioData[idx++] = (byte) (val & 0xFF);
            audioData[idx++] = (byte) ((val >> 8) & 0xFF);
        }

        return createWavBytes(audioData, CHANNELS, SAMPLE_BITS, (int) SAMPLE_RATE);
    }

    // =====================================================================
    //  SFX 8-BIT
    // =====================================================================
    /** Tembakan air: desisan "plip" (sine naik cepat). */
    public static byte[] generateWaterShootSFX() {
        int n = (int) (SAMPLE_RATE * 0.22);
        byte[] d = new byte[n * 2];
        for (int i = 0; i < n; i++) {
            double p = (double) i / n;
            // sweep 440 -> 1200 Hz (rising chirp)
            double freq = 440.0 + p * 760.0;
            double t = (double) i / n;
            double tone = Math.sin(2 * Math.PI * freq * t) * 0.6;
            double noise = (Math.random() * 2.0 - 1.0) * 0.5;
            double env = Math.pow(1.0 - p, 2.2) * (1.0 - p * 0.5);
            double sample = (tone * 0.7 + noise * 0.3) * env;
            short val = (short) (sample * Short.MAX_VALUE);
            d[i * 2] = (byte) (val & 0xFF);
            d[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
        }
        return createWavBytes(d, CHANNELS, SAMPLE_BITS, (int) SAMPLE_RATE);
    }

    /** Paku api: "plop" (low thud + bubble noise). */
    public static byte[] generateExtinguishSFX() {
        int n = (int) (SAMPLE_RATE * 0.45);
        byte[] d = new byte[n * 2];
        for (int i = 0; i < n; i++) {
            double p = (double) i / n;
            double white = Math.random() * 2.0 - 1.0;
            // low thud
            double thud = Math.sin(2 * Math.PI * (90.0 + p * 60.0) * p) * (1.0 - p);
            double bubble = Math.sin(2 * Math.PI * (500.0 + Math.sin(p * 40.0) * 150.0) * p) * 0.3;
            double env = Math.sin(Math.PI * Math.sqrt(p)) * (1.0 - p * 0.6);
            double sample = (thud * 0.6 + bubble * 0.4 + white * 0.3) * env;
            short val = (short) (sample * Short.MAX_VALUE);
            d[i * 2] = (byte) (val & 0xFF);
            d[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
        }
        return createWavBytes(d, CHANNELS, SAMPLE_BITS, (int) SAMPLE_RATE);
    }

    /** Transformer dilumpuhkan: "boing" menurun. */
    public static byte[] generateDestroyerHitSFX() {
        int n = (int) (SAMPLE_RATE * 0.35);
        byte[] d = new byte[n * 2];
        for (int i = 0; i < n; i++) {
            double p = (double) i / n;
            // descending boing: turun drastis lalu naik kecil
            double f = (p < 0.5) ? (300.0 - p * 200.0) : (100.0 + (p - 0.5) * 100.0);
            double t = (double) i / n;
            double tone = Math.sin(2 * Math.PI * f * t) * 0.6;
            double noise = Math.random() * 2.0 - 1.0;
            double env = (1.0 - p) * (1.0 - p * 0.5);
            double sample = (tone * 0.7 + noise * 0.3) * env;
            short val = (short) (sample * Short.MAX_VALUE);
            d[i * 2] = (byte) (val & 0xFF);
            d[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
        }
        return createWavBytes(d, CHANNELS, SAMPLE_BITS, (int) SAMPLE_RATE);
    }

    /** Klik tombol UI: blip kotak tajam. */
    public static byte[] generateClickSFX() {
        int n = (int) (SAMPLE_RATE * 0.06);
        byte[] d = new byte[n * 2];
        for (int i = 0; i < n; i++) {
            double p = (double) i / n;
            double sample = Math.sin(2 * Math.PI * 987.0 * p) * 0.5 * (1.0 - p);
            short val = (short) (sample * Short.MAX_VALUE);
            d[i * 2] = (byte) (val & 0xFF);
            d[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
        }
        return createWavBytes(d, CHANNELS, SAMPLE_BITS, (int) SAMPLE_RATE);
    }

    // =====================================================================
    //  Bungkus WAV
    // =====================================================================
    private static byte[] createWavBytes(byte[] pcmData, int channels, int bits, int rate) {
        AudioFormat fmt = new AudioFormat(rate, bits, channels, true, false);
        ByteArrayInputStream bais = new ByteArrayInputStream(pcmData);
        AudioInputStream ais = new AudioInputStream(bais, fmt, pcmData.length / (channels * (bits / 8)));
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            AudioSystem.write(ais, AudioFileFormat.Type.WAVE, baos);
        } catch (IOException e) {
            System.err.println("[AudioSynthesizer] Gagal encode WAV: " + e.getMessage());
            baos.reset();
            try {
                baos.write(pcmData);
            } catch (IOException e2) {
                System.err.println("[AudioSynthesizer] Fallback write gagal: " + e2.getMessage());
            }
        }
        return baos.toByteArray();
    }
}
