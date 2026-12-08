package com.frymaker.game;

import com.frymaker.audio.Sfx;
import com.frymaker.engine.Game;
import com.frymaker.engine.Input;
import com.frymaker.engine.Scene;
import com.frymaker.entities.BoxSize;
import com.frymaker.entities.Doneness;
import com.frymaker.ui.Art;
import com.frymaker.ui.Button;
import com.frymaker.ui.ItemArt;
import com.frymaker.ui.Palette;
import com.frymaker.ui.Text;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/**
 * Title screen: logo and a big bobbing box of fries. A first-time player just clicks to start;
 * with a saved game there are CONTINUE and NEW GAME buttons (new game asks twice).
 */
public final class TitleScene implements Scene {

    private static final int BOX_SCALE = 4;
    private static final int COUNTER_Y = 132;
    /** How long the "click again to erase" confirmation stays up. */
    private static final double CONFIRM_SECONDS = 3;

    private final Game game;
    private final Button continueButton;
    private final Button newGameButton;
    private final Button settingsButton;
    private double time;
    private double confirmLeft;

    public TitleScene(Game game) {
        this.game = game;
        continueButton = new Button("CONTINUE - DAY " + game.progress().day(), Game.WIDTH / 2 - 118, 150, 128, 15);
        newGameButton = new Button("NEW GAME", Game.WIDTH / 2 + 18, 150, 100, 15);
        settingsButton = new Button("SETTINGS", 4, 4, 64, 15);
    }

    @Override
    public void update(double dt) {
        time += dt;
        Input in = game.input();
        boolean enter = in.wasKeyPressed(KeyEvent.VK_ENTER) || in.wasKeyPressed(KeyEvent.VK_SPACE);

        if (settingsButton.wasClicked(in)) {
            game.audio().play(Sfx.CLICK);
            game.scenes().change(new SettingsScene(game, this));
            return;
        }

        if (!game.progress().hasStarted()) {
            // First time: click anywhere.
            boolean clicked = in.wasMousePressed(Input.MOUSE_LEFT) && in.isMouseInView()
                    && !settingsButton.isHovered(in);
            if (clicked || enter) {
                game.audio().play(Sfx.CLICK);
                game.scenes().change(new GameScene(game));
            }
            return;
        }

        confirmLeft = Math.max(0, confirmLeft - dt);
        newGameButton.setLabel(confirmLeft > 0 ? "SURE? CLICK" : "NEW GAME");
        if (continueButton.wasClicked(in) || enter) {
            game.audio().play(Sfx.CLICK);
            game.scenes().change(new ShopScene(game));
        } else if (newGameButton.wasClicked(in)) {
            if (confirmLeft > 0) {
                game.audio().play(Sfx.CLICK);
                game.startNewGame();
                game.scenes().change(new GameScene(game));
            } else {
                game.audio().play(Sfx.ERROR);
                confirmLeft = CONFIRM_SECONDS;
            }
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

        if (game.progress().hasStarted()) {
            continueButton.render(g, game.input());
            newGameButton.render(g, game.input());
            if (confirmLeft > 0) {
                Text.drawCentered(g, "This erases your saved game", Game.WIDTH / 2 + 68, 168, Palette.PINK,
                        Palette.DARK_NAVY, Text.SMALL);
            }
        } else {
            g.setColor(Palette.DARK_NAVY);
            g.fillRect(Game.WIDTH / 2 - 52, 150, 104, 15);
            if ((int) (time * 2) % 2 == 0) {
                Text.drawCentered(g, "CLICK TO START", Game.WIDTH / 2, 154, Palette.WHITE, null, Text.MEDIUM);
            }
        }

        settingsButton.render(g, game.input());

        String version = "v" + Game.VERSION;
        Text.drawShadowed(g, version, Game.WIDTH - Text.width(g, version, Text.SMALL) - 4, Game.HEIGHT - 10,
                Palette.LAVENDER, Palette.DARK_NAVY, Text.SMALL);
    }
}
