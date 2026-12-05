package com.frymaker.stations;

import com.frymaker.audio.Sfx;
import com.frymaker.entities.Hand;
import com.frymaker.entities.Potato;
import com.frymaker.ui.Art;
import com.frymaker.ui.ItemArt;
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
            ctx.play(Sfx.PICKUP);
            bump();
        } else if (hand.held() instanceof Potato) {
            hand.take();
            ctx.play(Sfx.DROP);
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
        // Wooden crate in front of them.
        Art.BIN.draw(g, x, y);
    }
}
