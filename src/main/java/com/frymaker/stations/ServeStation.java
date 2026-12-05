package com.frymaker.stations;

import com.frymaker.customers.CustomerQueue;
import com.frymaker.entities.FryBox;
import com.frymaker.entities.Hand;
import com.frymaker.ui.Art;
import com.frymaker.ui.Palette;
import com.frymaker.ui.Text;
import java.awt.Graphics2D;

/**
 * The service bell on the counter. Hands the box you're holding to the customer
 * at the front of the line, who checks it against their order.
 */
public final class ServeStation extends Station {

    private final CustomerQueue customers;

    public ServeStation(int x, int y, CustomerQueue customers) {
        super("SERVE", x, y, 40, 20);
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
        // Bell on a tray, with the label printed on the tray (there's no room below the counter).
        Art.BELL.draw(g, bounds.x, bounds.y);
        Text.drawCentered(g, label(), centerX(), bounds.y + 11, Palette.WHITE, Palette.DARK_PURPLE, Text.SMALL);
    }

    @Override
    public void renderLabel(Graphics2D g) {
        // Drawn on the tray in render().
    }
}
