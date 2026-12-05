package com.frymaker.stations;

import com.frymaker.audio.Sfx;
import com.frymaker.entities.BoxSize;
import com.frymaker.entities.CookedFries;
import com.frymaker.entities.FryBox;
import com.frymaker.entities.Hand;
import com.frymaker.ui.Art;
import com.frymaker.ui.ItemArt;
import java.awt.Graphics2D;

/** One stack on the box rack. Click while holding cooked fries to box them in this size. */
public final class BoxSlot extends Station {

    private final BoxSize size;

    public BoxSlot(BoxSize size, int x, int y) {
        super(size.letter(), x, y, 18, 32);
        this.size = size;
    }

    public BoxSize size() {
        return size;
    }

    @Override
    public void click(Hand hand, StationContext ctx) {
        switch (hand.held()) {
            case CookedFries f -> {
                hand.take();
                hand.put(FryBox.of(size, f));
                ctx.play(Sfx.BOX);
                say(ctx, size.letter() + " box");
            }
            case FryBox b -> complain(ctx, "Already boxed");
            case null -> complain(ctx, "Bring cooked fries");
            default -> complain(ctx, "Fry it first");
        }
    }

    @Override
    public void render(Graphics2D g, double time) {
        int x = bounds.x;
        int y = bounds.y;
        Art.SHELF.draw(g, x, y + 28);
        // A stack of three empty boxes.
        for (int i = 0; i < 3; i++) {
            ItemArt.emptyBox(g, size, x + 1, y + 13 - i * 6);
        }
    }
}
