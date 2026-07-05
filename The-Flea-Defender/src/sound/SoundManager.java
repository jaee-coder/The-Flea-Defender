package sound;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SoundManager {
    private static final Map<String, Clip> clips = new HashMap<>();
    private static boolean soundEnabled = true;

    static {
        // Preload semua suara (opsional)
        loadSound("attack");
        loadSound("buy");
        loadSound("train");
        loadSound("gameover");
        loadSound("win");
    }

    public static void loadSound(String name) {
        try {
            File file = new File("assets/sound/" + name + ".wav");
            if (!file.exists()) {
                System.err.println("File suara tidak ditemukan: " + file.getAbsolutePath());
                return;
            }
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(file);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clips.put(name, clip);
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Gagal memuat suara: " + name + " - " + e.getMessage());
        }
    }

    public static void play(String name) {
        if (!soundEnabled) return;
        Clip clip = clips.get(name);
        if (clip == null) {
            System.err.println("Suara '" + name + "' belum dimuat.");
            return;
        }
        // Jika clip sedang berjalan, stop dan reset ke awal
        if (clip.isRunning()) {
            clip.stop();
        }
        clip.setFramePosition(0);
        clip.start();
    }

    public static void setSoundEnabled(boolean enabled) {
        soundEnabled = enabled;
        if (!enabled) {
            // Hentikan semua suara yang sedang berjalan
            for (Clip c : clips.values()) {
                if (c.isRunning()) c.stop();
            }
        }
    }

    public static boolean isSoundEnabled() {
        return soundEnabled;
    }
}