package com.frymaker.game;

import com.frymaker.audio.Sfx;
import com.frymaker.engine.Game;
import com.frymaker.engine.Input;
import com.frymaker.engine.Scene;
import com.frymaker.entities.BoxSize;
import com.frymaker.entities.Doneness;
import com.frymaker.ui.Art;
import com.frymaker.ui.ItemArt;
import com.frymaker.ui.Palette;
import com.frymaker.ui.Text;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/** Title screen: logo, a big bobbing box of fries, and "click to start". */
public final class TitleScene implements Scene {

    private static final int BOX_SCALE = 4;
    private static final int COUNTER_Y = 132;

    private final Game game;
    private double time;

    public TitleScene(Game game) {
        this.game = game;
    }

    @Override
    public void update(double dt) {
        time += dt;
        Input in = game.input();
        boolean clicked = in.wasMousePressed(Input.MOUSE_LEFT) && in.isMouseInView();
        if (clicked || in.wasKeyPressed(KeyEvent.VK_ENTER) || in.wasKeyPressed(KeyEvent.VK_SPACE)) {
            game.audio().play(Sfx.CLICK);
            game.scenes().change(new GameScene(game));
        }
    }

    @Override
    public void render(Graphics2D g) {
        // The shop: plain wallpaper up top, one row of wall tiles, a counter, and floor below.
        int wallTop = COUNTER_Y - Art.WALL.height();
        g.setColor(Palette.LAVENDER);
        g.fillRect(0, 0, Game.WIDTH, wallTop);
        g.setColor(Palette.DARK_PURPLE);
        for (int x = 8; x < Game.WIDTH; x += Art.WALL.width()) {
            g.fillRect(x, 0, 2, wallTop);
        }
        for (int x = 0; x < Game.WIDTH; x += Art.WALL.width()) {
            Art.WALL.draw(g, x, wallTop);
        }
        for (int x = 0; x < Game.WIDTH; x += Art.FLOOR.width()) {
            Art.FLOOR.draw(g, x, COUNTER_Y + Art.COUNTER.height());
        }
        for (int x = 0; x < Game.WIDTH; x += Art.COUNTER.width()) {
            Art.COUNTER.draw(g, x, COUNTER_Y);
        }

        // Logo on a dark banner.
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(0, 10, Game.WIDTH, 34);
        g.setColor(Palette.BLACK);
        g.fillRect(0, 44, Game.WIDTH, 1);
        Text.drawCentered(g, "FRY MAKER", Game.WIDTH / 2, 15, Palette.YELLOW, Palette.RED, Text.LARGE);

        // A big golden, salted large box sitting on the counter, bobbing gently.
        int bob = (int) Math.round(Math.sin(time * 3) * 2);
        int size = ItemArt.SIZE * BOX_SCALE;
        ItemArt.box(g, Game.WIDTH / 2 - size / 2, COUNTER_Y - size + 4 + bob,
                BoxSize.LARGE, Doneness.GOLDEN, true, BOX_SCALE);

        g.setColor(Palette.DARK_NAVY);
        g.fillRect(Game.WIDTH / 2 - 52, 150, 104, 15);
        if ((int) (time * 2) % 2 == 0) {
            Text.drawCentered(g, "CLICK TO START", Game.WIDTH / 2, 154, Palette.WHITE, null, Text.MEDIUM);
        }

        String version = "v" + Game.VERSION;
        Text.drawShadowed(g, version, Game.WIDTH - Text.width(g, version, Text.SMALL) - 4, Game.HEIGHT - 10,
                Palette.LAVENDER, Palette.DARK_NAVY, Text.SMALL);
    }
}
