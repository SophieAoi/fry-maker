package com.frymaker.game;

import com.frymaker.engine.Game;
import com.frymaker.engine.Input;
import com.frymaker.engine.Scene;
import com.frymaker.ui.Palette;
import com.frymaker.ui.Text;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/** Results screen shown when the day's timer runs out. */
public final class EndOfDayScene implements Scene {

    /** Ignore input briefly so a click from the previous scene can't skip this one. */
    private static final double INPUT_DELAY = 0.75;

    private final Game game;
    private final int earned;
    private final int goal;
    private double time;

    public EndOfDayScene(Game game, int earned, int goal) {
        this.game = game;
        this.earned = earned;
        this.goal = goal;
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
            game.scenes().change(new TitleScene(game));
        }
    }

    @Override
    public void render(Graphics2D g) {
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        int cx = Game.WIDTH / 2;
        Text.drawCentered(g, "DAY 1 COMPLETE", cx, 20, Palette.YELLOW, Palette.RED, Text.LARGE);
        Text.drawCentered(g, "Earned  $" + earned, cx, 64, Palette.WHITE, Palette.BLACK, Text.MEDIUM);
        Text.drawCentered(g, "Goal    $" + goal, cx, 80, Palette.LAVENDER, Palette.BLACK, Text.MEDIUM);

        boolean won = earned >= goal;
        Text.drawCentered(g, won ? "GOAL REACHED!" : "MISSED THE GOAL", cx, 104,
                won ? Palette.GREEN : Palette.RED, Palette.BLACK, Text.MEDIUM);

        if (time >= INPUT_DELAY && (int) (time * 2) % 2 == 0) {
            Text.drawCentered(g, "CLICK TO CONTINUE", cx, 140, Palette.WHITE, Palette.BLACK, Text.MEDIUM);
        }
    }
}
