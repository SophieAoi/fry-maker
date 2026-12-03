package com.frymaker.stations;

import com.frymaker.customers.CustomerQueue;
import com.frymaker.entities.FryBox;
import com.frymaker.entities.Hand;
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
                ctx.served(customers.serve(box));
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
