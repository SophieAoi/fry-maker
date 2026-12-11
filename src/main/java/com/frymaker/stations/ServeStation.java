package com.frymaker.stations;

import com.frymaker.customers.CustomerQueue;
import com.frymaker.entities.FryBox;
import com.frymaker.entities.Hand;
import com.frymaker.ui.Art;
import com.frymaker.ui.Palette;
import com.frymaker.ui.Text;
import java.awt.Graphics2D;

/**
 * The pass: the service bell on the counter between the kitchen and the dining room. Hands the box you're holding to the customer
 * at the front of the line, who checks it against their order.
 */
public final class ServeStation extends Station {

    private final CustomerQueue customers;

    /** The whole pass is clickable: the wall gap above the counter and the counter itself. */
    public ServeStation(int x, int y, CustomerQueue customers) {
        super("SERVE", x, y, 26, 40);
        this.customers = customers;
    }

    /** Where "+$N" pops up when someone pays. */
    public int payPopupX() {
        return centerX();
    }

    public int payPopupY() {
        return popupY();
    }

    @Override
    public void click(Hand hand, StationContext ctx) {
        switch (hand.held()) {
            case FryBox box -> {
                if (customers.front() == null) {
                    complain(ctx, "No one's waiting");
                    return;
                }
                hand.take();
                bump();
                ctx.served(customers.serve(box));
            }
            case null -> complain(ctx, "Bring a fry box");
            default -> complain(ctx, "Box it first");
        }
    }

    @Override
    public void render(Graphics2D g, double time) {
        // The bell sits on the pass counter, whose top is 20 px down.
        Art.BELL.draw(g, centerX() - Art.BELL.width() / 2, bounds.y + 20 - Art.BELL.height());
    }

    @Override
    public void renderLabel(Graphics2D g) {
        // Printed on the front of the pass counter.
        int w = Text.width(g, label(), Text.SMALL) + 4;
        int y = bounds.y + 25;
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(centerX() - w / 2, y, w, 9);
        Text.drawCentered(g, label(), centerX(), y + 1, Palette.WHITE, null, Text.SMALL);
    }
}
