package com.frymaker.game;

import com.frymaker.audio.Sfx;
import com.frymaker.engine.Game;
import com.frymaker.engine.Input;
import com.frymaker.engine.Scene;
import com.frymaker.ui.Icons;
import com.frymaker.ui.Diner;
import com.frymaker.ui.Palette;
import com.frymaker.ui.Text;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/** Results screen shown when the day's timer runs out. Banks the money and saves, then opens the shop. */
public final class EndOfDayScene implements Scene {

    /** Ignore input briefly so a click from the previous scene can't skip this one. */
    private static final double INPUT_DELAY = 0.75;

    private final Game game;
    private final DayResult result;
    private double time;

    public EndOfDayScene(Game game, DayResult result) {
        this.game = game;
        this.result = result;
    }

    @Override
    public void enter() {
        game.progress().finishDay(result);
        game.save();
        // Stop the music for a win or lose jingle; it comes back in the shop.
        game.audio().pauseMusic();
        game.audio().play(result.reachedGoal() ? Sfx.DAY_WIN : Sfx.DAY_LOSE);
    }

    @Override
    public void exit() {
        game.audio().resumeMusic();
    }

    @Override
    public void update(double dt) {
        time += dt;
        if (time < INPUT_DELAY) {
            return;
        }
        Input in = game.input();
        boolean clicked = in.wasMousePressed(Input.MOUSE_LEFT) && in.isMouseInView();
        if (clicked || in.wasKeyPressed(KeyEvent.VK_ENTER) || in.wasKeyPressed(KeyEvent.VK_SPACE)) {
            game.audio().play(Sfx.CLICK);
            game.scenes().change(new ShopScene(game));
        }
    }

    @Override
    public void render(Graphics2D g) {
        Diner.backdrop(g);
        g.setColor(Palette.INK);
        g.fillRect(Game.WIDTH / 2 - 76, 57, 152, 69);

        int cx = Game.WIDTH / 2;
        Text.drawNeonCentered(g, "DAY " + result.day() + " DONE", cx, 10, Text.LARGE);

        // Stars, scaled up 2x so they read as a rating.
        for (int i = 0; i < DayResult.MAX_STARS; i++) {
            Graphics2D sg = (Graphics2D) g.create();
            sg.translate(cx - 24 + i * 17, 42);
            sg.scale(2, 2);
            Icons.star(sg, 0, 0, i < result.stars());
            sg.dispose();
        }

        int labelX = cx - 60;
        int valueX = cx + 60;
        int y = 62;
        y = row(g, "Earned", "$" + result.earned(), Palette.YELLOW, labelX, valueX, y);
        y = row(g, "Goal", "$" + result.goal(), Palette.LAVENDER, labelX, valueX, y);
        y = row(g, "Customers served", String.valueOf(result.served()), Palette.GREEN, labelX, valueX, y);
        y = row(g, "Wrong orders", String.valueOf(result.refused()), Palette.PINK, labelX, valueX, y);
        y = row(g, "Walked out", String.valueOf(result.walkouts()), Palette.RED, labelX, valueX, y);
        row(g, "Wallet", "$" + game.progress().wallet(), Palette.YELLOW, labelX, valueX, y + 2);

        boolean won = result.reachedGoal();
        String verdict = won ? "GOAL REACHED! ON TO DAY " + (result.day() + 1)
                : "MISSED IT. TRY DAY " + result.day() + " AGAIN";
        Text.drawCentered(g, verdict, cx, 128,
                won ? Palette.GREEN : Palette.RED, Palette.BLACK, Text.MEDIUM);

        if (time >= INPUT_DELAY && (int) (time * 2) % 2 == 0) {
            Text.drawCentered(g, "CLICK TO CONTINUE", cx, 152, Palette.WHITE, Palette.BLACK, Text.MEDIUM);
        }
    }

    /** One "label ..... value" line; returns the next row's y. */
    private static int row(Graphics2D g, String label, String value, Color valueColor,
                           int labelX, int valueX, int y) {
        Text.draw(g, label, labelX, y, Palette.WHITE, Text.SMALL);
        Text.draw(g, value, valueX - Text.width(g, value, Text.SMALL), y, valueColor, Text.SMALL);
        return y + 10;
    }
}
