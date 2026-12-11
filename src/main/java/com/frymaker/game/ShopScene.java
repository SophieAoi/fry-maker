package com.frymaker.game;

import com.frymaker.audio.Sfx;
import com.frymaker.engine.Game;
import com.frymaker.engine.Input;
import com.frymaker.engine.Scene;
import com.frymaker.ui.Button;
import com.frymaker.ui.Palette;
import com.frymaker.ui.Text;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.EnumMap;
import java.util.Map;

/** Between days: spend the wallet on upgrades, then start the next day. */
public final class ShopScene implements Scene {

    private static final int ROW_Y = 43;
    private static final int ROW_HEIGHT = 21;

    private final Game game;
    private final Map<Upgrade, Button> buyButtons = new EnumMap<>(Upgrade.class);
    private final Button start;
    private final Button settings = new Button("SETTINGS", 4, 4, 64, 15);

    public ShopScene(Game game) {
        this.game = game;
        int y = ROW_Y;
        for (Upgrade u : Upgrade.values()) {
            buyButtons.put(u, new Button("", 252, y + 2, 56, 15));
            y += ROW_HEIGHT;
        }
        start = Button.centered("", Game.WIDTH / 2 + 40, 154, 110);
        refreshButtons();
    }

    private void refreshButtons() {
        Progress p = game.progress();
        for (Map.Entry<Upgrade, Button> e : buyButtons.entrySet()) {
            Upgrade u = e.getKey();
            Button b = e.getValue();
            if (p.owns(u)) {
                b.setLabel("OWNED");
                b.setEnabled(false);
            } else {
                b.setLabel("$" + u.price());
                b.setEnabled(p.canAfford(u));
                b.setTextColor(Palette.YELLOW);
            }
        }
        start.setLabel("START DAY " + p.day());
    }

    @Override
    public void update(double dt) {
        Input in = game.input();
        if (settings.wasClicked(in)) {
            game.audio().play(Sfx.CLICK);
            game.scenes().change(new SettingsScene(game, this)); // comes back to the shop
            return;
        }
        for (Map.Entry<Upgrade, Button> e : buyButtons.entrySet()) {
            if (e.getValue().wasClicked(in) && game.progress().buy(e.getKey())) {
                game.audio().play(Sfx.BUY);
                game.save();
                refreshButtons();
            }
        }
        if (start.wasClicked(in) || in.wasKeyPressed(KeyEvent.VK_ENTER) || in.wasKeyPressed(KeyEvent.VK_SPACE)) {
            game.audio().play(Sfx.CLICK);
            game.scenes().change(new GameScene(game));
        } else if (in.wasKeyPressed(KeyEvent.VK_ESCAPE)) {
            game.scenes().change(new TitleScene(game));
        }
    }

    @Override
    public void render(Graphics2D g) {
        Progress p = game.progress();
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        Text.drawCentered(g, "UPGRADES", Game.WIDTH / 2, 6, Palette.YELLOW, Palette.RED, Text.LARGE);
        Text.drawCentered(g, "Wallet: $" + p.wallet(), Game.WIDTH / 2, 31, Palette.WHITE, Palette.BLACK, Text.MEDIUM);

        int y = ROW_Y;
        Input in = game.input();
        for (Upgrade u : Upgrade.values()) {
            boolean owned = p.owns(u);
            g.setColor(owned ? Palette.DARK_GREEN : Palette.BLACK);
            g.fillRect(10, y, 300, ROW_HEIGHT - 2);
            Text.draw(g, u.title(), 16, y + 3, owned ? Palette.GREEN : Palette.WHITE, Text.MEDIUM);
            Text.draw(g, u.description(), 16, y + 11, Palette.LAVENDER, Text.SMALL);
            buyButtons.get(u).render(g, in);
            y += ROW_HEIGHT;
        }

        Text.draw(g, "Goal: $" + p.rules().goal(), 14, 158, Palette.LAVENDER, Text.SMALL);
        start.render(g, in);
        settings.render(g, in);
        Text.draw(g, "ESC title", 14, 168, Palette.DARK_GREY, Text.SMALL);
    }
}
