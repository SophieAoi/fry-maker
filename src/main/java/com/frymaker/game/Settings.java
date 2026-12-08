package com.frymaker.game;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Player preferences: volumes and window size. Stored next to the save file in
 * {@code ~/.fry-maker/settings.properties}. Like the save file, problems never crash the game.
 */
public final class Settings {

    public static final int VOLUME_STEP = 10;
    public static final int MIN_SCALE = 2;
    public static final int MAX_SCALE = 6;

    private int musicVolume = 60;
    private int soundVolume = 80;
    private int windowScale = 4;

    /** Music volume, 0-100. */
    public int musicVolume() {
        return musicVolume;
    }

    /** Sound effect volume, 0-100. */
    public int soundVolume() {
        return soundVolume;
    }

    /** Whole-number window scale (4 = 1280x720). */
    public int windowScale() {
        return windowScale;
    }

    public void setMusicVolume(int v) {
        musicVolume = Math.clamp(v, 0, 100);
    }

    public void setSoundVolume(int v) {
        soundVolume = Math.clamp(v, 0, 100);
    }

    public void setWindowScale(int s) {
        windowScale = Math.clamp(s, MIN_SCALE, MAX_SCALE);
    }

    public static Path defaultPath() {
        return Path.of(System.getProperty("user.home"), ".fry-maker", "settings.properties");
    }

    public static Settings load(Path path) {
        Settings s = new Settings();
        if (!Files.exists(path)) {
            return s;
        }
        try (Reader in = Files.newBufferedReader(path)) {
            Properties p = new Properties();
            p.load(in);
            s.setMusicVolume(Integer.parseInt(p.getProperty("musicVolume", "60").strip()));
            s.setSoundVolume(Integer.parseInt(p.getProperty("soundVolume", "80").strip()));
            s.setWindowScale(Integer.parseInt(p.getProperty("windowScale", "4").strip()));
        } catch (IOException | RuntimeException e) {
            System.err.println("Couldn't read settings " + path + ", using defaults: " + e);
            return new Settings();
        }
        return s;
    }

    public void save(Path path) {
        Properties p = new Properties();
        p.setProperty("musicVolume", String.valueOf(musicVolume));
        p.setProperty("soundVolume", String.valueOf(soundVolume));
        p.setProperty("windowScale", String.valueOf(windowScale));
        try {
            Files.createDirectories(path.getParent());
            try (Writer out = Files.newBufferedWriter(path)) {
                p.store(out, "Fry Maker settings");
            }
        } catch (IOException e) {
            System.err.println("Couldn't save settings to " + path + ": " + e);
        }
    }
}
