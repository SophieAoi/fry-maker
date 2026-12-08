package com.frymaker.engine;

import com.frymaker.audio.Audio;
import com.frymaker.game.Progress;
import com.frymaker.game.SaveFile;
import com.frymaker.game.Settings;
import com.frymaker.game.TitleScene;
import com.frymaker.ui.Palette;
import com.frymaker.ui.Text;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import javax.swing.SwingUtilities;

/**
 * Ties the engine together: owns the virtual screen, input, scenes, window and loop.
 *
 * Every frame the active scene draws onto a 320x180 image ("virtual screen"), which the
 * {@link Window} then scales up. Scenes never deal with window pixels.
 */
public final class Game {

    public static final String TITLE = "Fry Maker";
    public static final String VERSION = "1.0.0";
    public static final int WIDTH = 320;
    public static final int HEIGHT = 180;
    public static final int DEFAULT_SCALE = 4;
    public static final int UPDATES_PER_SECOND = 60;

    private final Input input = new Input();
    private final SceneManager scenes = new SceneManager();
    private final BufferedImage screen = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
    private final GameLoop loop = new GameLoop(UPDATES_PER_SECOND, this::update, this::render);
    /** Silent until start() loads the real sounds, so scenes can be built in tests. */
    private Audio audio = Audio.silent();
    /** No save file until start(), so tests and tools never touch the player's real save. */
    private SaveFile saveFile;
    private Progress progress = Progress.fresh();
    private Settings settings = new Settings();
    private boolean settingsLoaded;
    private Window window;
    private boolean debugOverlay;
    private String notice;
    private double noticeTime;

    /** Opens the window, loads sounds and starts the loop on the title screen. */
    public void start() throws InterruptedException, InvocationTargetException {
        settings = Settings.load(Settings.defaultPath());
        settingsLoaded = true;
        SwingUtilities.invokeAndWait(() -> window = new Window(TITLE, WIDTH, HEIGHT, settings.windowScale(), input));
        audio = Audio.load();
        applyVolumes();
        saveFile = SaveFile.inUserHome();
        progress = saveFile.load();
        audio.resumeMusic();
        scenes.change(new TitleScene(this));
        loop.start();
    }

    public Input input() {
        return input;
    }

    public SceneManager scenes() {
        return scenes;
    }

    public Audio audio() {
        return audio;
    }

    public Progress progress() {
        return progress;
    }

    /** Throws away the current progress and saves a fresh game. */
    public void startNewGame() {
        progress = Progress.fresh();
        save();
    }

    public void save() {
        if (saveFile != null) {
            saveFile.save(progress);
        }
    }

    public Settings settings() {
        return settings;
    }

    /** Applies the current settings (volumes and window size) and saves them. */
    public void applySettings() {
        applyVolumes();
        if (window != null) {
            window.resize(settings.windowScale());
        }
        if (settingsLoaded) {
            settings.save(Settings.defaultPath());
        }
    }

    private void applyVolumes() {
        audio.setMusicVolume(settings.musicVolume() / 100.0);
        audio.setSoundVolume(settings.soundVolume() / 100.0);
    }

    /** True while the F3 debug overlay is on; also unlocks developer shortcuts. */
    public boolean debugMode() {
        return debugOverlay;
    }

    private void update(double dt) {
        input.poll();
        if (input.wasKeyPressed(KeyEvent.VK_F3)) {
            debugOverlay = !debugOverlay;
        }
        if (input.wasKeyPressed(KeyEvent.VK_M)) {
            showNotice(audio.toggleMusic() ? "Music on" : "Music off");
        }
        if (input.wasKeyPressed(KeyEvent.VK_N)) {
            showNotice(audio.toggleSound() ? "Sound on" : "Sound off");
        }
        noticeTime = Math.max(0, noticeTime - dt);
        scenes.update(dt);
    }

    private void showNotice(String text) {
        notice = text;
        noticeTime = 1.2;
    }

    private void render() {
        Graphics2D g = screen.createGraphics();
        try {
            preparePixelGraphics(g);
            scenes.render(g);
            if (noticeTime > 0) {
                renderNotice(g);
            }
            if (debugOverlay) {
                renderDebug(g);
            }
        } finally {
            g.dispose();
        }
        window.present(screen);
    }

    /** Small "Music off" style tag in the top-left corner, shown over any scene. */
    private void renderNotice(Graphics2D g) {
        int w = Text.width(g, notice, Text.SMALL) + 8;
        g.setColor(Palette.BLACK);
        g.fillRect(4, 20, w, 13);
        Text.draw(g, notice, 8, 23, Palette.WHITE, Text.SMALL);
    }

    /** Turns off all smoothing so shapes and text land on whole pixels. */
    public static void preparePixelGraphics(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    private void renderDebug(Graphics2D g) {
        String text = "FPS " + loop.fps() + "  UPS " + loop.ups()
                + "  M " + input.mouseX() + "," + input.mouseY();
        g.setColor(Palette.BLACK);
        g.fillRect(0, HEIGHT - 10, Text.width(g, text, Text.SMALL) + 4, 10);
        Text.draw(g, text, 2, HEIGHT - 9, Palette.GREEN, Text.SMALL);
    }
}
