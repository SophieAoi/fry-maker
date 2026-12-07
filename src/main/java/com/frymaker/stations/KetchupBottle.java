package com.frymaker.stations;

import com.frymaker.audio.Sfx;
import com.frymaker.entities.FryBox;
import com.frymaker.entities.Hand;
import com.frymaker.ui.Art;
import java.awt.Graphics2D;

/**
 * Squeeze bottle on the counter (unlocked in the shop). Click while holding a boxed order
 * to add a dollop of ketchup on top. Ketchup goes on after the fries are boxed.
 */
public final class KetchupBottle extends Station {

    public KetchupBottle(int x, int y) {
        super("KETCHUP", x, y, 16, 24);
    }

    @Override
    public void click(Hand hand, StationContext ctx) {
        switch (hand.held()) {
            case FryBox box when box.ketchup() -> complain(ctx, "Already has ketchup");
            case FryBox box -> {
                hand.take();
                hand.put(box.withKetchup());
                ctx.play(Sfx.SQUIRT);
                say(ctx, "Ketchup!");
            }
            case null -> complain(ctx, "Bring a fry box");
            default -> complain(ctx, "Box it first");
        }
    }

    @Override
    public void render(Graphics2D g, double time) {
        Art.KETCHUP.draw(g, bounds.x, bounds.y);
    }

    @Override
    public void renderLabel(Graphics2D g) {
        // The bottle sits on the counter, where there's no room for a name tag.
    }
}
