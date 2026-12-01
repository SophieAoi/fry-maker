package com.frymaker.stations;

import com.frymaker.entities.Hand;
import com.frymaker.ui.Palette;
import java.awt.Graphics2D;

/** Throws away whatever you're holding. */
public final class TrashCan extends Station {

    public TrashCan(int x, int y) {
        super("TRASH", x, y, 24, 32);
    }

    @Override
    public void click(Hand hand, StationContext ctx) {
        if (hand.isEmpty()) {
            complain(ctx, "Nothing to toss");
            return;
        }
        hand.take();
        say(ctx, "Tossed");
    }

    @Override
    public void render(Graphics2D g, double time) {
        int x = bounds.x;
        int y = bounds.y;
        // Lid + handle.
        panel(g, x + 9, y + 4, 6, 3, Palette.LIGHT_GREY);
        panel(g, x, y + 6, 24, 5, Palette.LIGHT_GREY);
        // Can body with ridges.
        panel(g, x + 2, y + 10, 20, 22, Palette.DARK_GREY);
        g.setColor(Palette.LIGHT_GREY);
        for (int i = 0; i < 3; i++) {
            g.fillRect(x + 6 + i * 5, y + 13, 1, 16);
        }
    }
}
