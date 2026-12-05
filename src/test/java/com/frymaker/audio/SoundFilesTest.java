package com.frymaker.audio;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedInputStream;
import java.io.InputStream;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import org.junit.jupiter.api.Test;

class SoundFilesTest {

    @Test
    void everySoundEffectHasAReadableWav() throws Exception {
        for (Sfx s : Sfx.values()) {
            assertReadable(s.fileName());
        }
    }

    @Test
    void musicLoopIsAtLeastTenSeconds() throws Exception {
        try (AudioInputStream in = open("music_loop.wav")) {
            double seconds = in.getFrameLength() / in.getFormat().getFrameRate();
            assertTrue(seconds >= 10, "music is " + seconds + "s");
        }
    }

    @Test
    void silentAudioIgnoresEverything() {
        Audio a = Audio.silent();
        assertDoesNotThrow(() -> {
            a.play(Sfx.CASH);
            a.resumeMusic();
            a.toggleMusic();
            a.pauseMusic();
        });
    }

    private static void assertReadable(String file) throws Exception {
        try (AudioInputStream in = open(file)) {
            assertTrue(in.getFrameLength() > 0, file + " is empty");
        }
    }

    private static AudioInputStream open(String file) throws Exception {
        InputStream raw = SoundFilesTest.class.getResourceAsStream("/sounds/" + file);
        assertNotNull(raw, "missing sounds/" + file);
        return AudioSystem.getAudioInputStream(new BufferedInputStream(raw));
    }
}
