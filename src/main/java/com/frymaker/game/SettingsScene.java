package com.frymaker.game;

import com.frymaker.audio.Sfx;
import com.frymaker.engine.Game;
import com.frymaker.engine.Input;
import com.frymaker.engine.Scene;
import com.frymaker.ui.Button;
import com.frymaker.ui.Diner;
import com.frymaker.ui.Palette;
import com.frymaker.ui.Text;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/**
 * Volume and window size. Opened from the title screen or the pause menu, and returns
 * to whichever scene opened it. Changes apply (and save) immediately.
 */
public final class SettingsScene implements Scene {

    private static final int LABEL_X = 40;
    private static final int MINUS_X = 150;
    private static final int VALUE_X = 170;
    private static final int VALUE_W = 70;
    private static final int PLUS_X = 244;
    private static final int[] ROW_Y = {52, 78, 104};

    private final Game game;
    private final Scene returnTo;
    private final Button[] minus = new Button[3];
    private final Button[] plus = new Button[3];
    private final Button back = Button.centered("BACK", Game.WIDTH / 2, 140, 80);

    public SettingsScene(Game game, Scene returnTo) {
        this.game = game;
        this.returnTo = returnTo;
        for (int i = 0; i < 3; i++) {
            minus[i] = new Button("-", MINUS_X, ROW_Y[i], 16, 15);
            plus[i] = new Button("+", PLUS_X, ROW_Y[i], 16, 15);
        }
    }

    @Override
    public void update(double dt) {
        Input in = game.input();
        Settings s = game.settings();
        int step = Settings.VOLUME_STEP;

        boolean changed = false;
        if (minus[0].wasClicked(in)) {
            s.setMusicVolume(s.musicVolume() - step);
            changed = true;
        } else if (plus[0].wasClicked(in)) {
            s.setMusicVolume(s.musicVolume() + step);
            changed = true;
        } else if (minus[1].wasClicked(in)) {
            s.setSoundVolume(s.soundVolume() - step);
            changed = true;
        } else if (plus[1].wasClicked(in)) {
            s.setSoundVolume(s.soundVolume() + step);
            changed = true;
        } else if (minus[2].wasClicked(in)) {
            s.setWindowScale(s.windowScale() - 1);
            changed = true;
        } else if (plus[2].wasClicked(in)) {
            s.setWindowScale(Math.min(s.windowScale() + 1, maxScale()));
            changed = true;
        }
        if (changed) {
            game.applySettings();
            game.audio().play(Sfx.CLICK); // preview the new sound volume
        }

        if (back.wasClicked(in) || in.wasKeyPressed(KeyEvent.VK_ESCAPE) || in.wasKeyPressed(KeyEvent.VK_ENTER)) {
            game.audio().play(Sfx.CLICK);
            game.scenes().change(returnTo);
        }
    }

    private static int maxScale() {
        return Math.min(Settings.MAX_SCALE,
                com.frymaker.engine.Window.largestScaleThatFits(Game.WIDTH, Game.HEIGHT));
    }

    @Override
    public void render(Graphics2D g) {
        Settings s = game.settings();
        Input in = game.input();
        Diner.backdrop(g);
        // A black panel behind the controls keeps them readable on the wallpaper.
        g.setColor(Palette.INK);
        g.fillRect(28, 44, Game.WIDTH - 56, 80);
        Text.drawNeonCentered(g, "SETTINGS", Game.WIDTH / 2, 12, Text.LARGE);

        row(g, 0, "Music", in);
        volumeBar(g, ROW_Y[0], s.musicVolume());
        row(g, 1, "Sound effects", in);
        volumeBar(g, ROW_Y[1], s.soundVolume());
        row(g, 2, "Window size", in);
        int scale = Math.min(s.windowScale(), maxScale());
        Text.drawCentered(g, scale + "x  " + Game.WIDTH * scale + "x" + Game.HEIGHT * scale,
                VALUE_X + VALUE_W / 2, ROW_Y[2] + 4, Palette.WHITE, null, Text.SMALL);

        back.render(g, in);
        Text.drawCentered(g, "M and N mute music and sound anywhere", Game.WIDTH / 2, 162, Palette.MINT_LIGHT, null,
                Text.SMALL);
    }

    private void row(Graphics2D g, int i, String label, Input in) {
        Text.draw(g, label, LABEL_X, ROW_Y[i] + 4, Palette.WHITE, Text.MEDIUM);
        minus[i].render(g, in);
        plus[i].render(g, in);
    }

    /** Ten little blocks, lit for each 10%. */
    private static void volumeBar(Graphics2D g, int y, int volume) {
        int lit = volume / Settings.VOLUME_STEP;
        for (int i = 0; i < 10; i++) {
            g.setColor(i < lit ? Palette.GREEN : Palette.BLACK);
            g.fillRect(VALUE_X + i * 7, y + 3, 6, 9);
        }
    }
}
