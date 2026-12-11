package com.frymaker.game;

import com.frymaker.audio.Sfx;
import com.frymaker.engine.Game;
import com.frymaker.engine.Input;
import com.frymaker.engine.Scene;
import com.frymaker.entities.BoxSize;
import com.frymaker.entities.Doneness;
import com.frymaker.ui.Art;
import com.frymaker.ui.Button;
import com.frymaker.ui.Diner;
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
        continueButton = new Button("CONTINUE - DAY " + game.progress().day(), 74, 150, 112, 15);
        newGameButton = new Button("NEW GAME", 192, 150, 88, 15);
        settingsButton = new Button("SETTINGS", 4, Game.HEIGHT - 19, 64, 15);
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
        // Inside the diner: tiled wall with lamps, the counter, checker floor.
        Diner.wall(g, 0, COUNTER_Y);
        Diner.lamp(g, 30, 0);
        Diner.lamp(g, Game.WIDTH - 30, 0);
        Diner.counter(g, COUNTER_Y);
        Diner.floor(g, COUNTER_Y + Art.COUNTER.height(), Game.HEIGHT);
        renderSign(g);

        // A big golden, salted large box sitting on the counter, bobbing gently.
        int bob = (int) Math.round(Math.sin(time * 3) * 2);
        int size = ItemArt.SIZE * BOX_SCALE;
        ItemArt.box(g, Game.WIDTH / 2 - size / 2, COUNTER_Y - size + 4 + bob,
                BoxSize.LARGE, Doneness.GOLDEN, true, BOX_SCALE);

        if (game.progress().hasStarted()) {
            continueButton.render(g, game.input());
            newGameButton.render(g, game.input());
            if (confirmLeft > 0) {
                Text.drawCentered(g, "This erases your saved game", 236, 168, Palette.PINK,
                        Palette.DARK_NAVY, Text.SMALL);
            }
        } else {
            g.setColor(Palette.DARK_NAVY);
            g.fillRect(Game.WIDTH / 2 - 53, 149, 106, 17);
            g.setColor(Palette.CHROME_LIGHT);
            g.fillRect(Game.WIDTH / 2 - 52, 150, 104, 1);
            g.setColor(Palette.INK);
            g.fillRect(Game.WIDTH / 2 - 52, 151, 104, 14);
            if ((int) (time * 2) % 2 == 0) {
                Text.drawNeonCentered(g, "CLICK TO START", Game.WIDTH / 2, 154, Text.MEDIUM);
            }
        }

        settingsButton.render(g, game.input());

        String version = "v" + Game.VERSION;
        Text.drawShadowed(g, version, Game.WIDTH - Text.width(g, version, Text.SMALL) - 4, Game.HEIGHT - 10,
                Palette.WHITE, Palette.INK, Text.SMALL);
    }

    /** The diner sign: chrome-framed black board, cyan neon border, pink neon name that flickers. */
    private void renderSign(Graphics2D g) {
        int x = 62;
        int y = 8;
        int w = Game.WIDTH - 2 * x;
        int h = 48;
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(x - 1, y - 1, w + 2, h + 2);
        g.setColor(Palette.CHROME_LIGHT);
        g.fillRect(x, y, w, 1);
        g.fillRect(x, y, 1, h);
        g.setColor(Palette.CHROME);
        g.fillRect(x, y + h - 1, w, 1);
        g.fillRect(x + w - 1, y, 1, h);
        g.setColor(Palette.INK);
        g.fillRect(x + 2, y + 2, w - 4, h - 4);

        int t = (int) (time * 12);
        boolean flicker = t % 47 == 0 || t % 47 == 3 || t % 89 == 7;
        // Neon tube border with rounded corners.
        g.setColor(flicker ? Palette.DARK_GREEN : Palette.NEON_CYAN);
        g.fillRect(x + 6, y + 4, w - 12, 1);
        g.fillRect(x + 6, y + h - 5, w - 12, 1);
        g.fillRect(x + 4, y + 6, 1, h - 12);
        g.fillRect(x + w - 5, y + 6, 1, h - 12);
        g.fillRect(x + 5, y + 5, 1, 1);
        g.fillRect(x + w - 6, y + 5, 1, 1);
        g.fillRect(x + 5, y + h - 6, 1, 1);
        g.fillRect(x + w - 6, y + h - 6, 1, 1);

        if (flicker) {
            Text.drawCentered(g, "FRY MAKER", Game.WIDTH / 2, y + 9, Palette.DARK_PURPLE, null, Text.LARGE);
        } else {
            Text.drawNeonCentered(g, "FRY MAKER", Game.WIDTH / 2, y + 9, Text.LARGE);
        }
        Text.drawCentered(g, "- OPEN ALL NIGHT -", Game.WIDTH / 2, y + 35, Palette.NEON_CYAN_LIGHT, null, Text.SMALL);
    }
}
