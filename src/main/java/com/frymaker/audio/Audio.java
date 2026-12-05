package com.frymaker.audio;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

/**
 * Plays sound effects and the background music loop.
 *
 * If the computer has no usable audio device, {@link #load()} falls back to a silent
 * instance, so the game still runs. Tests and tools use {@link #silent()} directly.
 */
public final class Audio {

    /** Copies of each effect, so the same sound can overlap itself (fast chopping). */
    private static final int VOICES = 3;
    private static final String MUSIC = "music_loop.wav";
    /** Keeps the music under the effects. */
    private static final float MUSIC_GAIN_DB = -8f;

    private final Map<Sfx, Clip[]> voices = new EnumMap<>(Sfx.class);
    private final Map<Sfx, Integer> nextVoice = new EnumMap<>(Sfx.class);
    private Clip music;
    private boolean soundOn = true;
    private boolean musicOn = true;
    private boolean musicPaused = true;

    private Audio() {}

    /** An Audio that does nothing. */
    public static Audio silent() {
        return new Audio();
    }

    /** Loads every sound, or returns a silent Audio if sound isn't available. */
    public static Audio load() {
        Audio audio = new Audio();
        try {
            for (Sfx s : Sfx.values()) {
                Clip[] clips = new Clip[VOICES];
                for (int i = 0; i < VOICES; i++) {
                    clips[i] = open(s.fileName());
                }
                audio.voices.put(s, clips);
            }
            audio.music = open(MUSIC);
            if (audio.music.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                ((FloatControl) audio.music.getControl(FloatControl.Type.MASTER_GAIN)).setValue(MUSIC_GAIN_DB);
            }
            return audio;
        } catch (Exception | LinkageError e) {
            System.err.println("Sound is off: " + e);
            audio.close();
            return silent();
        }
    }

    private static Clip open(String file) throws Exception {
        InputStream raw = Audio.class.getResourceAsStream("/sounds/" + file);
        if (raw == null) {
            throw new IOException("Missing sounds/" + file + ". Run ./gradlew sounds");
        }
        try (AudioInputStream in = AudioSystem.getAudioInputStream(new BufferedInputStream(raw))) {
            Clip clip = AudioSystem.getClip();
            clip.open(in);
            return clip;
        }
    }

    public void play(Sfx sfx) {
        Clip[] clips = voices.get(sfx);
        if (!soundOn || clips == null) {
            return;
        }
        int i = nextVoice.getOrDefault(sfx, 0);
        nextVoice.put(sfx, (i + 1) % clips.length);
        Clip clip = clips[i];
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    /** Starts (or resumes) the music loop, unless the player turned music off. */
    public void resumeMusic() {
        musicPaused = false;
        updateMusic();
    }

    /** Pauses the music, e.g. while a jingle plays. */
    public void pauseMusic() {
        musicPaused = true;
        updateMusic();
    }

    public boolean toggleMusic() {
        musicOn = !musicOn;
        updateMusic();
        return musicOn;
    }

    public boolean toggleSound() {
        soundOn = !soundOn;
        return soundOn;
    }

    public boolean isMusicOn() {
        return musicOn;
    }

    public boolean isSoundOn() {
        return soundOn;
    }

    private void updateMusic() {
        if (music == null) {
            return;
        }
        if (musicOn && !musicPaused) {
            if (!music.isRunning()) {
                music.loop(Clip.LOOP_CONTINUOUSLY);
            }
        } else {
            music.stop();
        }
    }

    private void close() {
        voices.values().forEach(clips -> {
            for (Clip c : clips) {
                if (c != null) {
                    c.close();
                }
            }
        });
        voices.clear();
        if (music != null) {
            music.close();
            music = null;
        }
    }
}
