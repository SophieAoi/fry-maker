package com.frymaker.stations;

import com.frymaker.entities.CookedFries;
import com.frymaker.entities.Doneness;
import com.frymaker.entities.FryBox;
import com.frymaker.entities.Hand;
import com.frymaker.ui.Palette;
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
                say(ctx, "Salted!");
            }
            case FryBox b -> complain(ctx, "Salt before boxing");
            case null -> complain(ctx, "Bring golden fries");
            default -> complain(ctx, "Golden fries only");
        }
    }

    @Override
    public void render(Graphics2D g, double time) {
        int x = bounds.x + 3;
        int y = bounds.y + 6;
        // Cap with holes.
        panel(g, x + 1, y, 12, 7, Palette.LIGHT_GREY);
        g.setColor(Palette.DARK_GREY);
        g.fillRect(x + 4, y + 2, 1, 1);
        g.fillRect(x + 7, y + 3, 1, 1);
        g.fillRect(x + 10, y + 2, 1, 1);
        // Glass body full of salt.
        panel(g, x, y + 6, 14, 20, Palette.WHITE);
        g.setColor(Palette.LIGHT_GREY);
        g.fillRect(x + 10, y + 8, 2, 16);
        g.setColor(Palette.BLUE);
        g.fillRect(x + 2, y + 8, 1, 6);
    }
}
