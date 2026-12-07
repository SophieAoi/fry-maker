import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

/**
 * Synthesizes the game's retro sound effects and music loop into .wav files.
 *
 * Run with:  ./gradlew sounds
 *   or:      java art/tools/BuildSounds.java src/main/resources/sounds
 *
 * Every sound is built from a few simple voices (square, triangle, sine, saw and noise)
 * with pitch slides and fading volume, the way old consoles made sound. Tweak the numbers
 * in main() and rerun to change a sound, or replace a .wav with your own recording
 * (keep the file name).
 */
public class BuildSounds {

    static final int RATE = 22050;
    static final Random RANDOM = new Random(7); // fixed seed: rebuilding gives identical files

    enum Wave { SQUARE, PULSE25, TRIANGLE, SAW, SINE, NOISE }

    public static void main(String[] args) throws IOException {
        Path out = Path.of(args.length > 0 ? args[0] : "src/main/resources/sounds");
        Files.createDirectories(out);

        // ---- Kitchen
        double[] chop = buffer(0.12);
        tone(chop, 0, 0.05, Wave.NOISE, 2400, 1200, 0.5, 2);
        tone(chop, 0, 0.09, Wave.SQUARE, 150, 55, 0.35, 1.5);
        write(out, "chop", chop);

        double[] sizzle = buffer(0.8);
        for (int i = 0; i < 40; i++) { // crackles over a soft hiss
            double at = RANDOM.nextDouble() * 0.65;
            tone(sizzle, at, 0.02, Wave.NOISE, 6000, 6000, 0.25 * (1 - at / 0.8), 1);
        }
        noise(sizzle, 0, 0.8, 0.18, 1.2, 0.3);
        write(out, "sizzle", sizzle);

        double[] ding = buffer(0.7);
        tone(ding, 0, 0.7, Wave.SINE, 1318, 1318, 0.45, 3);
        tone(ding, 0, 0.4, Wave.SINE, 2636, 2636, 0.15, 3);
        write(out, "ding", ding);

        double[] warn = buffer(0.25);
        tone(warn, 0, 0.07, Wave.SQUARE, 880, 880, 0.22, 0.5);
        tone(warn, 0.12, 0.07, Wave.SQUARE, 880, 880, 0.22, 0.5);
        write(out, "warn", warn);

        double[] burnt = buffer(0.45);
        tone(burnt, 0, 0.45, Wave.SAW, 220, 90, 0.3, 1);
        noise(burnt, 0, 0.3, 0.15, 2, 0.5);
        write(out, "burnt", burnt);

        double[] pickup = buffer(0.08);
        tone(pickup, 0, 0.07, Wave.SQUARE, 520, 900, 0.2, 1);
        write(out, "pickup", pickup);

        double[] drop = buffer(0.08);
        tone(drop, 0, 0.07, Wave.SQUARE, 700, 330, 0.2, 1);
        write(out, "drop", drop);

        double[] salt = buffer(0.22);
        for (int i = 0; i < 3; i++) {
            tone(salt, i * 0.065, 0.03, Wave.NOISE, 9000, 9000, 0.3, 2);
        }
        write(out, "salt", salt);

        double[] box = buffer(0.14);
        tone(box, 0, 0.12, Wave.NOISE, 1500, 5000, 0.3, 1);
        tone(box, 0.08, 0.05, Wave.SQUARE, 300, 200, 0.12, 2);
        write(out, "box", box);

        double[] trash = buffer(0.22);
        tone(trash, 0, 0.2, Wave.NOISE, 700, 300, 0.4, 2);
        tone(trash, 0, 0.1, Wave.SQUARE, 110, 60, 0.25, 2);
        write(out, "trash", trash);

        double[] squirt = buffer(0.18);
        tone(squirt, 0, 0.16, Wave.NOISE, 900, 250, 0.35, 1);
        tone(squirt, 0, 0.08, Wave.SQUARE, 220, 120, 0.1, 2);
        write(out, "squirt", squirt);

        // ---- Customers
        double[] cash = buffer(0.45);
        tone(cash, 0, 0.04, Wave.NOISE, 8000, 8000, 0.25, 2);
        tone(cash, 0.02, 0.08, Wave.SQUARE, 988, 988, 0.2, 0.3);
        tone(cash, 0.1, 0.35, Wave.SQUARE, 1319, 1319, 0.2, 1.5);
        tone(cash, 0.1, 0.35, Wave.SINE, 2637, 2637, 0.1, 2);
        write(out, "cash", cash);

        double[] wrong = buffer(0.45);
        tone(wrong, 0, 0.15, Wave.SAW, 300, 250, 0.25, 0.5);
        tone(wrong, 0.17, 0.28, Wave.SAW, 200, 110, 0.25, 1);
        write(out, "wrong", wrong);

        double[] walkout = buffer(0.55);
        tone(walkout, 0, 0.55, Wave.TRIANGLE, 420, 90, 0.45, 1);
        write(out, "walkout", walkout);

        double[] door = buffer(0.75);
        tone(door, 0, 0.35, Wave.SINE, 1047, 1047, 0.3, 2);
        tone(door, 0.18, 0.55, Wave.SINE, 784, 784, 0.3, 2);
        write(out, "door", door);

        // ---- UI
        double[] error = buffer(0.09);
        tone(error, 0, 0.08, Wave.SQUARE, 180, 160, 0.15, 1);
        write(out, "error", error);

        double[] tick = buffer(0.03);
        tone(tick, 0, 0.025, Wave.SQUARE, 1500, 1500, 0.12, 2);
        write(out, "tick", tick);

        double[] click = buffer(0.05);
        tone(click, 0, 0.04, Wave.SQUARE, 1000, 1400, 0.18, 2);
        write(out, "click", click);

        double[] buy = buffer(0.25);
        tone(buy, 0, 0.05, Wave.SQUARE, 1568, 1568, 0.18, 0.3);
        tone(buy, 0.06, 0.18, Wave.SQUARE, 2093, 2093, 0.18, 1.5);
        write(out, "buy", buy);

        double[] win = buffer(1.0);
        String[] up = {"C5", "E5", "G5", "C6"};
        for (int i = 0; i < up.length; i++) {
            double len = i == up.length - 1 ? 0.55 : 0.1;
            tone(win, i * 0.11, len, Wave.PULSE25, freq(up[i]), freq(up[i]), 0.22, i == up.length - 1 ? 1.5 : 0.3);
            tone(win, i * 0.11, len, Wave.TRIANGLE, freq(up[i]) / 2, freq(up[i]) / 2, 0.2, 1);
        }
        write(out, "day_win", win);

        double[] lose = buffer(1.1);
        String[] down = {"G4", "F4", "D#4"};
        for (int i = 0; i < down.length; i++) {
            double len = i == down.length - 1 ? 0.7 : 0.2;
            tone(lose, i * 0.22, len, Wave.TRIANGLE, freq(down[i]), freq(down[i]) * (i == 2 ? 0.94 : 1), 0.35, 1);
        }
        write(out, "day_lose", lose);

        // ---- Music: an upbeat 8-bar diner loop (C Am F G twice) at 120 bpm.
        write(out, "music_loop", music());

        System.out.println("Built sounds into " + out);
    }

    // ------------------------------------------------------------------ music

    static double[] music() {
        double eighth = 0.25; // 120 bpm
        int bars = 8;
        double[] song = buffer(bars * 8 * eighth);

        String[] melody = {
            "E5 G5 C6 G5 E5 - D5 E5",
            "C5 - E5 A5 - G5 E5 -",
            "F5 A5 C6 A5 F5 - E5 F5",
            "G5 - D5 G5 B5 - A5 G5",
            "E5 G5 C6 G5 E6 - D6 C6",
            "A5 - E5 C5 A4 - C5 E5",
            "F5 - A5 C6 D6 C6 A5 F5",
            "G5 - B5 D6 G5 . . .",
        };
        String[][] bass = { // root and fifth for each bar's chord
            {"C3", "G3"}, {"A2", "E3"}, {"F2", "C3"}, {"G2", "D3"},
            {"C3", "G3"}, {"A2", "E3"}, {"F2", "C3"}, {"G2", "D3"},
        };

        for (int bar = 0; bar < bars; bar++) {
            double barStart = bar * 8 * eighth;

            // Melody: "-" holds the previous note, "." is a rest.
            String[] notes = melody[bar].split(" ");
            for (int i = 0; i < notes.length; i++) {
                if (notes[i].equals("-") || notes[i].equals(".")) {
                    continue;
                }
                int len = 1;
                while (i + len < notes.length && notes[i + len].equals("-")) {
                    len++;
                }
                double f = freq(notes[i]);
                tone(song, barStart + i * eighth, len * eighth - 0.03, Wave.PULSE25, f, f, 0.11, 0.7);
            }

            // Bass: root, fifth, root, fifth on the beats.
            for (int beat = 0; beat < 4; beat++) {
                double f = freq(bass[bar][beat % 2]);
                tone(song, barStart + beat * 2 * eighth, 2 * eighth - 0.05, Wave.TRIANGLE, f, f, 0.3, 0.4);
            }

            // Drums: kick on 1 and 3, snare on 2 and 4, hi-hat on the off-beats.
            for (int beat = 0; beat < 4; beat++) {
                double t = barStart + beat * 2 * eighth;
                if (beat % 2 == 0) {
                    tone(song, t, 0.12, Wave.SINE, 130, 45, 0.4, 2);
                } else {
                    tone(song, t, 0.09, Wave.NOISE, 3000, 2000, 0.12, 2);
                }
                tone(song, t + eighth, 0.03, Wave.NOISE, 10000, 10000, 0.05, 2);
            }
        }
        return song;
    }

    // ------------------------------------------------------------------ synth

    static double[] buffer(double seconds) {
        return new double[(int) Math.round(seconds * RATE)];
    }

    /**
     * Adds a voice to {@code out} starting at {@code at} seconds. The pitch slides from f0
     * to f1 and the volume fades out over {@code dur}; a bigger {@code fade} fades faster.
     */
    static void tone(double[] out, double at, double dur, Wave wave, double f0, double f1, double vol, double fade) {
        int start = (int) (at * RATE);
        int n = (int) (dur * RATE);
        double phase = 0;
        double held = 0;
        long lastStep = -1;
        for (int i = 0; i < n && start + i < out.length; i++) {
            double t = (double) i / RATE;
            double p = (double) i / n;
            phase += (f0 + (f1 - f0) * p) / RATE;
            double frac = phase - Math.floor(phase);
            double s = switch (wave) {
                case SQUARE -> frac < 0.5 ? 1 : -1;
                case PULSE25 -> frac < 0.25 ? 1 : -1;
                case TRIANGLE -> 4 * Math.abs(frac - 0.5) - 1;
                case SAW -> 2 * frac - 1;
                case SINE -> Math.sin(2 * Math.PI * frac);
                case NOISE -> {
                    long step = (long) phase; // new random value each cycle, like the NES noise channel
                    if (step != lastStep) {
                        held = RANDOM.nextDouble() * 2 - 1;
                        lastStep = step;
                    }
                    yield held;
                }
            };
            double attack = Math.min(1, t / 0.004);
            double env = attack * Math.pow(1 - p, fade);
            out[start + i] += s * vol * env;
        }
    }

    /** Smoothed white noise; {@code smooth} near 1 sounds duller. */
    static void noise(double[] out, double at, double dur, double vol, double fade, double smooth) {
        int start = (int) (at * RATE);
        int n = (int) (dur * RATE);
        double y = 0;
        for (int i = 0; i < n && start + i < out.length; i++) {
            double p = (double) i / n;
            y = y * smooth + (RANDOM.nextDouble() * 2 - 1) * (1 - smooth);
            out[start + i] += y * vol * Math.min(1, i / (0.004 * RATE)) * Math.pow(1 - p, fade);
        }
    }

    /** "A4" -> 440 Hz. Supports sharps like "D#4". */
    static double freq(String note) {
        String names = "C C#D D#E F F#G G#A A#B ";
        int octave = note.charAt(note.length() - 1) - '0';
        String name = note.substring(0, note.length() - 1);
        int semitone = names.indexOf(name.length() == 1 ? name + " " : name) / 2;
        int midi = (octave + 1) * 12 + semitone;
        return 440 * Math.pow(2, (midi - 69) / 12.0);
    }

    static void write(Path dir, String name, double[] samples) throws IOException {
        byte[] bytes = new byte[samples.length * 2];
        for (int i = 0; i < samples.length; i++) {
            int v = (int) Math.round(Math.max(-1, Math.min(1, samples[i])) * 32767 * 0.9);
            bytes[i * 2] = (byte) v;
            bytes[i * 2 + 1] = (byte) (v >> 8);
        }
        AudioFormat format = new AudioFormat(RATE, 16, 1, true, false);
        try (AudioInputStream in = new AudioInputStream(new ByteArrayInputStream(bytes), format, samples.length)) {
            AudioSystem.write(in, AudioFileFormat.Type.WAVE, new File(dir.toFile(), name + ".wav"));
        }
    }
}
