package com.frymaker.stations;

import com.frymaker.audio.Sfx;
import com.frymaker.entities.Hand;
import com.frymaker.ui.Art;
import com.frymaker.ui.Effect;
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
        ctx.play(Sfx.TRASH);
        ctx.effect(Effect.CRUMBS, centerX(), bounds.y + 6);
        say(ctx, "Tossed");
    }

    @Override
    public void render(Graphics2D g, double time) {
        Art.TRASH.draw(g, bounds.x, bounds.y);
    }
}
