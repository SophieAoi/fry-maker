package com.frymaker.stations;

import com.frymaker.entities.FryBox;
import com.frymaker.entities.Hand;
import com.frymaker.ui.Palette;
import com.frymaker.ui.Text;
import java.awt.Graphics2D;

/**
 * The service bell on the counter. Hand over a boxed order to get paid.
 *
 * PHASE 2: no customers yet, so any golden box is accepted at its size's price.
 * Phase 3 checks the box against the front customer's order instead.
 */
public final class ServeStation extends Station {

    public ServeStation(int x, int y) {
        super("SERVE", x, y, 40, 20);
    }

    @Override
    public void click(Hand hand, StationContext ctx) {
        switch (hand.held()) {
            case FryBox box -> {
                hand.take();
                switch (box.doneness()) {
                    case GOLDEN -> ctx.earn(box.size().price(), centerX(), popupY());
                    case SOGGY -> complain(ctx, "Too soggy! No sale");
                    case BURNT -> complain(ctx, "Burnt! No sale");
                }
            }
            case null -> complain(ctx, "Bring a fry box");
            default -> complain(ctx, "Box it first");
        }
    }

    @Override
    public void render(Graphics2D g, double time) {
        int x = bounds.x;
        int y = bounds.y;
        // Tray with the label printed on it, since there's no room below the counter.
        panel(g, x, y + 8, 40, 12, Palette.RED);
        Text.drawCentered(g, label(), centerX(), y + 9, Palette.WHITE, null, Text.SMALL);
        // Bell.
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(x + 15, y, 10, 9);
        g.setColor(Palette.YELLOW);
        g.fillRect(x + 16, y + 2, 8, 6);
        g.setColor(Palette.ORANGE);
        g.fillRect(x + 21, y + 3, 2, 5);
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(x + 19, y - 1, 2, 2);
    }

    @Override
    public void renderLabel(Graphics2D g) {
        // Drawn on the tray in render().
    }
}
