/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package view;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Pengelola musik latar (.wav) dan efek suara (SFX) menggunakan javax.sound.sampled
 * dengan fitur pengatur volume MASTER_GAIN dan Mute/Unmute.
 */
public final class AudioManager {
    // Konfigurasi format audio PCM 16-bit mono dan lokasi file .wav
    private static final float SAMPLE_RATE = 22050f;
    private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
    private static final String AUDIO_DIR = "assets/audio";
    private static final String BGM_FILE = AUDIO_DIR + "/bgm.wav";
    private static final String WATER_SHOT_FILE = AUDIO_DIR + "/water_shot.wav";
    private static final String FIRE_EXTINGUISH_FILE = AUDIO_DIR + "/fire_extinguish.wav";
    private static final String DESTROYER_DOWN_FILE = AUDIO_DIR + "/destroyer_down.wav";

    // Instance Singleton AudioManager
    private static final AudioManager INSTANCE = new AudioManager();

    // Executor single-thread agar pemutaran SFX tidak memblokir thread game atau UI
    private final ExecutorService sfxExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "EcoWarrior-SFX");
        t.setDaemon(true);
        return t;
    });

    // Clip musik latar dan status volume/mute saat ini
    private Clip bgmClip;
    private float volume = 0.65f;
    private boolean muted = false;

    // Konstruktor private: memastikan file .wav bawaan tersedia di folder assets/audio
    private AudioManager() {
        ensureDefaultWavFilesExist();
    }

    // Mengambil instance tunggal AudioManager
    public static AudioManager getInstance() {
        return INSTANCE;
    }

    // Memulai musik latar instrumental secara berulang (loop) pada menu dan permainan
    public synchronized void startMenuBgm() {
        if (bgmClip != null && bgmClip.isRunning()) {
            return;
        }
        try {
            File bgmFile = new File(BGM_FILE);
            if (bgmFile.exists()) {
                try (AudioInputStream ais = AudioSystem.getAudioInputStream(bgmFile)) {
                    bgmClip = AudioSystem.getClip();
                    bgmClip.open(ais);
                }
            } else {
                byte[] melody = synthesizeNatureLoop();
                bgmClip = AudioSystem.getClip();
                bgmClip.open(FORMAT, melody, 0, melody.length);
            }
            applyVolume(bgmClip);
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (LineUnavailableException | UnsupportedAudioFileException | IOException | IllegalArgumentException ignored) {
            // Audio device unavailable; continue silently.
        }
    }

    // Mengatur level volume (0.0 s.d. 1.0) dan langsung menerapkannya ke BGM
    public synchronized void setVolume(float newVolume) {
        this.volume = Math.max(0.0f, Math.min(1.0f, newVolume));
        applyVolume(bgmClip);
    }

    public float getVolume() {
        return volume;
    }

    // Mengatur status Mute/Unmute audio
    public synchronized void setMuted(boolean muted) {
        this.muted = muted;
        applyVolume(bgmClip);
    }

    public boolean isMuted() {
        return muted;
    }

    // Memutar efek suara tembakan air
    public void playWaterShot() {
        playWavAsync(WATER_SHOT_FILE, synthesizeWaterShot());
    }

    // Memutar efek suara api berhasil dipadamkan
    public void playExtinguish() {
        playWavAsync(FIRE_EXTINGUISH_FILE, synthesizeExtinguish());
    }

    // Memutar efek suara saat destroyer atau bulldozer dilumpuhkan
    public void playNeutralize() {
        playWavAsync(DESTROYER_DOWN_FILE, synthesizeChime());
    }

    // Memutar file .wav SFX secara asinkron (atau fallback PCM jika file belum ada)
    private void playWavAsync(String filePath, byte[] fallbackPcm) {
        if (muted || volume <= 0.01f) {
            return;
        }
        sfxExecutor.submit(() -> {
            try {
                Clip clip = AudioSystem.getClip();
                File wavFile = new File(filePath);
                if (wavFile.exists()) {
                    try (AudioInputStream ais = AudioSystem.getAudioInputStream(wavFile)) {
                        clip.open(ais);
                    }
                } else {
                    clip.open(FORMAT, fallbackPcm, 0, fallbackPcm.length);
                }
                applyVolume(clip);
                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
                clip.start();
            } catch (LineUnavailableException | UnsupportedAudioFileException | IOException | IllegalArgumentException ignored) {
            }
        });
    }

    // Menerapkan nilai volume/mute ke FloatControl.Type.MASTER_GAIN pada Clip
    private void applyVolume(Clip clip) {
        if (clip == null || !clip.isOpen()) {
            return;
        }
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float effective = muted ? 0.0f : volume;
            if (effective <= 0.001f) {
                gain.setValue(gain.getMinimum());
            } else {
                float dB = (float) (20.0 * Math.log10(effective));
                dB = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB));
                gain.setValue(dB);
            }
        }
    }

    // Membuat file .wav legal bawaan di assets/audio jika belum tersedia
    private void ensureDefaultWavFilesExist() {
        File dir = new File(AUDIO_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            return;
        }
        writeWavIfMissing(BGM_FILE, synthesizeNatureLoop());
        writeWavIfMissing(WATER_SHOT_FILE, synthesizeWaterShot());
        writeWavIfMissing(FIRE_EXTINGUISH_FILE, synthesizeExtinguish());
        writeWavIfMissing(DESTROYER_DOWN_FILE, synthesizeChime());
    }

    // Menulis array PCM menjadi file .wav standar
    private void writeWavIfMissing(String path, byte[] pcmData) {
        File out = new File(path);
        if (out.exists()) {
            return;
        }
        try (ByteArrayInputStream bais = new ByteArrayInputStream(pcmData);
             AudioInputStream ais = new AudioInputStream(bais, FORMAT, pcmData.length / FORMAT.getFrameSize())) {
            AudioSystem.write(ais, AudioFileFormat.Type.WAVE, out);
        } catch (IOException ignored) {
        }
    }

    // Mensintesis melodi instrumental pentatonik bernuansa alam untuk BGM
    private byte[] synthesizeNatureLoop() {
        // Gentle C-major pentatonic instrumental loop (~4.8 seconds)
        double[] notes = {261.63, 329.63, 392.00, 523.25, 392.00, 329.63, 293.66, 392.00, 440.00, 523.25, 440.00, 329.63};
        int noteSamples = (int) (SAMPLE_RATE * 0.40);
        byte[] buffer = new byte[notes.length * noteSamples * 2];

        for (int n = 0; n < notes.length; n++) {
            double freq = notes[n];
            for (int i = 0; i < noteSamples; i++) {
                double t = i / SAMPLE_RATE;
                double env = Math.sin(Math.PI * i / noteSamples);
                double wave = 0.25 * Math.sin(2 * Math.PI * freq * t)
                        + 0.08 * Math.sin(2 * Math.PI * (freq * 0.5) * t);
                short sample = (short) (wave * env * Short.MAX_VALUE * 0.45);
                int idx = (n * noteSamples + i) * 2;
                buffer[idx] = (byte) (sample & 0xFF);
                buffer[idx + 1] = (byte) ((sample >> 8) & 0xFF);
            }
        }
        return buffer;
    }

    // Mensintesis gelombang suara semprotan air
    private byte[] synthesizeWaterShot() {
        int samples = (int) (SAMPLE_RATE * 0.12);
        byte[] buffer = new byte[samples * 2];
        for (int i = 0; i < samples; i++) {
            double progress = (double) i / samples;
            double freq = 700.0 - (400.0 * progress);
            double env = 1.0 - progress;
            double wave = Math.sin(2 * Math.PI * freq * (i / SAMPLE_RATE));
            short sample = (short) (wave * env * Short.MAX_VALUE * 0.35);
            buffer[i * 2] = (byte) (sample & 0xFF);
            buffer[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
        }
        return buffer;
    }

    // Mensintesis gelombang suara pemadaman api
    private byte[] synthesizeExtinguish() {
        int samples = (int) (SAMPLE_RATE * 0.18);
        byte[] buffer = new byte[samples * 2];
        for (int i = 0; i < samples; i++) {
            double progress = (double) i / samples;
            double freq = 520.0 + (340.0 * progress);
            double env = (1.0 - progress) * 0.8;
            double wave = Math.sin(2 * Math.PI * freq * (i / SAMPLE_RATE));
            short sample = (short) (wave * env * Short.MAX_VALUE * 0.35);
            buffer[i * 2] = (byte) (sample & 0xFF);
            buffer[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
        }
        return buffer;
    }

    // Mensintesis nada chime saat musuh berhasil dilumpuhkan
    private byte[] synthesizeChime() {
        int samples = (int) (SAMPLE_RATE * 0.22);
        byte[] buffer = new byte[samples * 2];
        for (int i = 0; i < samples; i++) {
            double progress = (double) i / samples;
            double freq = progress < 0.5 ? 523.25 : 659.25;
            double env = 1.0 - progress;
            double wave = Math.sin(2 * Math.PI * freq * (i / SAMPLE_RATE));
            short sample = (short) (wave * env * Short.MAX_VALUE * 0.40);
            buffer[i * 2] = (byte) (sample & 0xFF);
            buffer[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
        }
        return buffer;
    }
}
