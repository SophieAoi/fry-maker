package com.frymaker.game;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SettingsTest {

    @TempDir
    Path dir;

    @Test
    void savesAndLoads() {
        Settings s = new Settings();
        s.setMusicVolume(30);
        s.setSoundVolume(100);
        s.setWindowScale(3);
        Path path = dir.resolve("a/settings.properties");
        s.save(path);

        Settings loaded = Settings.load(path);
        assertEquals(30, loaded.musicVolume());
        assertEquals(100, loaded.soundVolume());
        assertEquals(3, loaded.windowScale());
    }

    @Test
    void valuesAreClamped() {
        Settings s = new Settings();
        s.setMusicVolume(-20);
        s.setSoundVolume(500);
        s.setWindowScale(99);
        assertEquals(0, s.musicVolume());
        assertEquals(100, s.soundVolume());
        assertEquals(Settings.MAX_SCALE, s.windowScale());
    }

    @Test
    void missingOrBrokenFilesGiveDefaults() throws Exception {
        assertEquals(new Settings().windowScale(), Settings.load(dir.resolve("none")).windowScale());
        Path bad = dir.resolve("bad.properties");
        Files.writeString(bad, "musicVolume=loud\n");
        assertEquals(new Settings().musicVolume(), Settings.load(bad).musicVolume());
    }
}
