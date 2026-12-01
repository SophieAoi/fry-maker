package com.frymaker.stations;

import com.frymaker.entities.Hand;
import com.frymaker.entities.Potato;
import com.frymaker.ui.ItemArt;
import com.frymaker.ui.Palette;
import java.awt.Graphics2D;

/** Infinite supply of raw potatoes. Clicking while holding a potato puts it back. */
public final class PotatoBin extends Station {

    public PotatoBin(int x, int y) {
        super("BIN", x, y, 32, 32);
    }

    @Override
    public void click(Hand hand, StationContext ctx) {
        if (hand.isEmpty()) {
            hand.put(new Potato());
        } else if (hand.held() instanceof Potato) {
            hand.take();
            say(ctx, "Put back");
        } else {
            complain(ctx, "Hands full");
        }
    }

    @Override
    public void render(Graphics2D g, double time) {
        int x = bounds.x;
        int y = bounds.y;
        // Potatoes heaped above the crate rim.
        ItemArt.potato(g, x + 1, y + 4);
        ItemArt.potato(g, x + 15, y + 3);
        ItemArt.potato(g, x + 8, y);
        // Wooden crate.
        panel(g, x, y + 14, 32, 18, Palette.BROWN);
        g.setColor(Palette.ORANGE);
        g.fillRect(x + 1, y + 15, 30, 1);
        g.setColor(Palette.DARK_PURPLE);
        g.fillRect(x + 1, y + 22, 30, 1);
        g.fillRect(x + 10, y + 16, 1, 15);
        g.fillRect(x + 21, y + 16, 1, 15);
    }
}
