package com.frymaker.game;

import com.frymaker.engine.Game;
import com.frymaker.engine.Input;
import com.frymaker.engine.Scene;
import com.frymaker.ui.Palette;
import com.frymaker.ui.Text;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;

/**
 * The kitchen. PHASE 1 SANDBOX: proves the engine works end-to-end with one item
 * you can pick up and drop on a SERVE zone, plus the HUD, day timer and pause menu.
 * Phase 2 replaces the sandbox item with real stations (docs/DESIGN.md §4).
 */
public final class GameScene implements Scene {

    // Layout (docs/DESIGN.md §7).
    static final int HUD_HEIGHT = 16;
    static final int COUNTER_Y = 80;
    static final int COUNTER_HEIGHT = 8;
    static final int KITCHEN_Y = COUNTER_Y + COUNTER_HEIGHT;

    static final double DAY_LENGTH_SECONDS = 180;
    static final int DAY_GOAL = 25;
    private static final int SANDBOX_PRICE = 3;
    private static final int ITEM_SIZE = 16;

    private static final Color PAUSE_DIM = new Color(0, 0, 0, 170);

    private final Game game;
    private double timeLeft = DAY_LENGTH_SECONDS;
    private int money;
    private boolean paused;

    // Sandbox state.
    private final Rectangle binZone = new Rectangle(16, KITCHEN_Y + 20, 32, 32);
    private final Rectangle serveZone = new Rectangle(264, KITCHEN_Y + 20, 40, 40);
    private final Rectangle item = new Rectangle(0, 0, ITEM_SIZE, ITEM_SIZE);
    private boolean holding;
    private boolean hovering;
    private double popupTime;
    private int popupX;
    private int popupY;

    public GameScene(Game game) {
        this.game = game;
        respawnItem();
    }

    @Override
    public void update(double dt) {
        Input in = game.input();

        if (in.wasKeyPressed(KeyEvent.VK_ESCAPE) || in.wasKeyPressed(KeyEvent.VK_P)) {
            paused = !paused;
        }
        if (paused) {
            if (in.wasKeyPressed(KeyEvent.VK_Q)) {
                game.scenes().change(new TitleScene(game));
            } else if (in.wasKeyPressed(KeyEvent.VK_E)) {
                endDay();
            }
            return;
        }

        timeLeft -= dt;
        if (timeLeft <= 0) {
            timeLeft = 0;
            endDay();
            return;
        }
        popupTime = Math.max(0, popupTime - dt);

        int mx = in.mouseX();
        int my = in.mouseY();
        hovering = !holding && in.isMouseInView() && item.contains(mx, my);

        if (holding) {
            item.setLocation(mx - ITEM_SIZE / 2, my - ITEM_SIZE / 2);
        }

        if (in.wasMousePressed(Input.MOUSE_LEFT) && in.isMouseInView()) {
            if (holding) {
                drop(mx, my);
            } else if (hovering) {
                holding = true;
                item.setLocation(mx - ITEM_SIZE / 2, my - ITEM_SIZE / 2);
            }
        }
    }

    private void drop(int mx, int my) {
        holding = false;
        if (serveZone.contains(mx, my)) {
            money += SANDBOX_PRICE;
            popupTime = 1.0;
            popupX = serveZone.x + serveZone.width / 2;
            popupY = serveZone.y - 4;
            respawnItem();
            return;
        }
        // Keep the item on the kitchen floor.
        int x = Math.clamp(mx - ITEM_SIZE / 2, 0, Game.WIDTH - ITEM_SIZE);
        int y = Math.clamp(my - ITEM_SIZE / 2, KITCHEN_Y, Game.HEIGHT - ITEM_SIZE);
        item.setLocation(x, y);
    }

    private void respawnItem() {
        item.setLocation(binZone.x + (binZone.width - ITEM_SIZE) / 2,
                binZone.y + (binZone.height - ITEM_SIZE) / 2);
    }

    private void endDay() {
        game.scenes().change(new EndOfDayScene(game, money, DAY_GOAL));
    }

    // ---------------------------------------------------------------- rendering

    @Override
    public void render(Graphics2D g) {
        renderRoom(g);
        renderZone(g, binZone, "BIN", Palette.BROWN);
        renderZone(g, serveZone, "SERVE", Palette.GREEN);
        Text.drawCentered(g, "Click the potato, then click SERVE", Game.WIDTH / 2, 40,
                Palette.WHITE, Palette.DARK_NAVY, Text.MEDIUM);
        renderItem(g);
        renderPopup(g);
        renderHud(g);
        if (paused) {
            renderPause(g);
        }
    }

    private void renderRoom(Graphics2D g) {
        // Back wall (customer area).
        g.setColor(Palette.LAVENDER);
        g.fillRect(0, HUD_HEIGHT, Game.WIDTH, COUNTER_Y - HUD_HEIGHT);
        g.setColor(Palette.DARK_PURPLE);
        for (int x = 8; x < Game.WIDTH; x += 32) {
            g.fillRect(x, HUD_HEIGHT, 2, COUNTER_Y - HUD_HEIGHT);
        }

        // Kitchen floor: 16x16 checker tiles.
        for (int y = KITCHEN_Y; y < Game.HEIGHT; y += 16) {
            for (int x = 0; x < Game.WIDTH; x += 16) {
                boolean dark = ((x + y) / 16) % 2 == 0;
                g.setColor(dark ? Palette.LIGHT_GREY : Palette.WHITE);
                g.fillRect(x, y, 16, 16);
            }
        }

        // Counter: wood top with a highlight line and a dark lip.
        g.setColor(Palette.BROWN);
        g.fillRect(0, COUNTER_Y, Game.WIDTH, COUNTER_HEIGHT);
        g.setColor(Palette.ORANGE);
        g.fillRect(0, COUNTER_Y, Game.WIDTH, 1);
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(0, KITCHEN_Y - 1, Game.WIDTH, 1);
    }

    private void renderZone(Graphics2D g, Rectangle r, String label, Color color) {
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(r.x - 1, r.y - 1, r.width + 2, r.height + 12);
        g.setColor(color);
        g.drawRect(r.x, r.y, r.width - 1, r.height - 1);
        Text.drawCentered(g, label, r.x + r.width / 2, r.y + r.height, Palette.WHITE, null, Text.SMALL);
    }

    private void renderItem(Graphics2D g) {
        int x = item.x;
        int y = item.y;
        if (holding) {
            // Shadow on the floor makes it read as "lifted".
            g.setColor(Palette.DARK_NAVY);
            g.fillOval(x + 2, y + 13, 12, 4);
            y -= 3;
        }
        // Potato: navy outline, brown skin, peach "eyes".
        g.setColor(Palette.DARK_NAVY);
        g.fillOval(x, y + 2, 16, 12);
        g.setColor(Palette.BROWN);
        g.fillOval(x + 1, y + 3, 14, 10);
        g.setColor(Palette.PEACH);
        g.fillRect(x + 4, y + 6, 1, 1);
        g.fillRect(x + 9, y + 5, 1, 1);
        g.fillRect(x + 11, y + 9, 1, 1);
        if (hovering) {
            g.setColor(Palette.WHITE);
            g.drawRect(x - 2, y, ITEM_SIZE + 3, ITEM_SIZE - 1);
        }
    }

    private void renderPopup(Graphics2D g) {
        if (popupTime <= 0) {
            return;
        }
        int rise = (int) ((1.0 - popupTime) * 12);
        Text.drawCentered(g, "+$" + SANDBOX_PRICE, popupX, popupY - rise, Palette.YELLOW, Palette.DARK_NAVY,
                Text.MEDIUM);
    }

    private void renderHud(Graphics2D g) {
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(0, 0, Game.WIDTH, HUD_HEIGHT);
        g.setColor(Palette.BLACK);
        g.fillRect(0, HUD_HEIGHT - 1, Game.WIDTH, 1);

        Text.drawShadowed(g, "$" + money, 6, 2, Palette.YELLOW, Palette.BLACK, Text.MEDIUM);
        Text.draw(g, "GOAL $" + DAY_GOAL, 40, 4, Palette.LAVENDER, Text.SMALL);
        Text.drawCentered(g, "DAY 1", Game.WIDTH / 2, 2, Palette.WHITE, Palette.BLACK, Text.MEDIUM);

        int secs = (int) Math.ceil(timeLeft);
        String clock = String.format("%d:%02d", secs / 60, secs % 60);
        Color clockColor = timeLeft <= 30 && (int) (timeLeft * 4) % 2 == 0 ? Palette.RED : Palette.WHITE;
        Text.drawShadowed(g, clock, Game.WIDTH - Text.width(g, clock, Text.MEDIUM) - 6, 2, clockColor,
                Palette.BLACK, Text.MEDIUM);
    }

    private void renderPause(Graphics2D g) {
        g.setColor(PAUSE_DIM);
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
        Text.drawCentered(g, "PAUSED", Game.WIDTH / 2, 60, Palette.YELLOW, Palette.RED, Text.LARGE);
        Text.drawCentered(g, "ESC resume   Q quit   E end day", Game.WIDTH / 2, 100, Palette.WHITE,
                Palette.BLACK, Text.SMALL);
    }
}
