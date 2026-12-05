package com.frymaker.stations;

import com.frymaker.audio.Sfx;
import com.frymaker.entities.CookedFries;
import com.frymaker.entities.Doneness;
import com.frymaker.entities.FryBox;
import com.frymaker.entities.Hand;
import com.frymaker.ui.Art;
import com.frymaker.ui.Effect;
import java.awt.Graphics2D;

/** Click while holding golden fries to salt them. Salt goes on before boxing. */
public final class SaltShaker extends Station {

    public SaltShaker(int x, int y) {
        super("SALT", x, y, 20, 32);
    }

    @Override
    public void click(Hand hand, StationContext ctx) {
        switch (hand.held()) {
            case CookedFries f when f.salted() -> complain(ctx, "Already salted");
            case CookedFries f when f.doneness() == Doneness.GOLDEN -> {
                hand.take();
                hand.put(f.salt());
                ctx.play(Sfx.SALT);
                ctx.effect(Effect.SALT, centerX(), bounds.y + 5);
                say(ctx, "Salted!");
            }
            case FryBox b -> complain(ctx, "Salt before boxing");
            case null -> complain(ctx, "Bring golden fries");
            default -> complain(ctx, "Golden fries only");
        }
    }

    @Override
    public void render(Graphics2D g, double time) {
        Art.SALT_SHAKER.draw(g, bounds.x, bounds.y);
    }
}
