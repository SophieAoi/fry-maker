package com.frymaker.ui;

import com.frymaker.engine.Game;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Short floating messages ("Chop!", "+$4", "Burnt!") that rise and fade out. */
public final class Popups {

    private static final double LIFETIME = 0.9;
    private static final int RISE_PIXELS = 10;

    private static final class Popup {
        final String text;
        final int x;
        final int y;
        final Color color;
        final Text.Style style;
        double age;

        Popup(String text, int x, int y, Color color, Text.Style style) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.color = color;
            this.style = style;
        }
    }

    private final List<Popup> active = new ArrayList<>();

    /** Adds a popup centered on (x, y). Replaces any popup already at that spot, so rapid clicks don't pile up. */
    public void add(String text, int x, int y, Color color) {
        add(text, x, y, color, Text.SMALL);
    }

    /** Same, in a chosen text style (e.g. bold for money). */
    public void add(String text, int x, int y, Color color, Text.Style style) {
        active.removeIf(p -> p.x == x && p.y == y);
        active.add(new Popup(text, x, y, color, style));
    }

    public void update(double dt) {
        for (Iterator<Popup> it = active.iterator(); it.hasNext(); ) {
            Popup p = it.next();
            p.age += dt;
            if (p.age >= LIFETIME) {
                it.remove();
            }
        }
    }

    public void render(Graphics2D g) {
        for (Popup p : active) {
            int rise = (int) (p.age / LIFETIME * RISE_PIXELS);
            int half = Text.width(g, p.text, p.style) / 2;
            int cx = Math.clamp(p.x, half + 2, Game.WIDTH - half - 2);
            Text.drawCentered(g, p.text, cx, p.y - rise, p.color, Palette.DARK_NAVY, p.style);
        }
    }
}
