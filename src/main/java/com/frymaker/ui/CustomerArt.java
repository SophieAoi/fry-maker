package com.frymaker.ui;

import com.frymaker.customers.Customer;
import com.frymaker.entities.Doneness;
import com.frymaker.entities.FryBox;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Placeholder customer art (24x38) plus the order bubble above their head.
 * Phase 4 swaps the body for sprites; the bubble can stay code-drawn.
 */
public final class CustomerArt {

    /** Top of the customer's head. Feet land on the counter top at y=80. */
    public static final int TOP_Y = 42;
    /** Where reaction popups ("Yum!") appear, over the bubble. */
    public static final int POPUP_Y = 26;

    private static final int BUBBLE_Y = 18;
    private static final int BUBBLE_W = 34;
    private static final int BUBBLE_H = 22;

    private static final Color[] SHIRTS = {
        Palette.BLUE, Palette.GREEN, Palette.PINK, Palette.ORANGE, Palette.DARK_GREEN, Palette.RED,
    };
    private static final Color[] SKIN = {Palette.PEACH, Palette.BROWN};
    private static final Color[] HAIR = {Palette.BLACK, Palette.DARK_NAVY, Palette.YELLOW, Palette.DARK_PURPLE};

    private enum Mood { NEUTRAL, WORRIED, HAPPY, ANGRY }

    private CustomerArt() {}

    public static void draw(Graphics2D g, Customer c, double time) {
        int x = (int) Math.round(c.x());
        boolean walking = c.isWalking();
        int step = walking ? (int) (time * 8) % 2 : 0;
        int y = TOP_Y - step; // little bounce while walking

        int look = c.look();
        Color shirt = SHIRTS[look % SHIRTS.length];
        Color skin = SKIN[(look / SHIRTS.length) % SKIN.length];
        Color hair = HAIR[(look / (SHIRTS.length * SKIN.length)) % HAIR.length];
        Mood mood = switch (c.state()) {
            case LEAVING_HAPPY -> Mood.HAPPY;
            case LEAVING_ANGRY -> Mood.ANGRY;
            case WAITING -> c.patienceFraction() < 0.25 ? Mood.WORRIED : Mood.NEUTRAL;
        };

        // Legs (alternate while walking).
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(x + 7, y + 28, 4, 10 + step);
        g.fillRect(x + 13, y + 28, 4, 10 + (walking ? 1 - step : 0));

        // Body + arms.
        g.fillRect(x + 3, y + 13, 18, 16);
        g.setColor(shirt);
        g.fillRect(x + 4, y + 14, 16, 14);
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(x + 7, y + 14, 1, 10);
        g.fillRect(x + 16, y + 14, 1, 10);

        // Head.
        g.fillRect(x + 5, y, 14, 14);
        g.setColor(skin);
        g.fillRect(x + 6, y + 1, 12, 12);
        g.setColor(hair);
        g.fillRect(x + 6, y + 1, 12, 3);
        g.fillRect(x + 6, y + 4, 2, 3);
        g.fillRect(x + 16, y + 4, 2, 3);

        // Face.
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(x + 9, y + 6, 1, 2);
        g.fillRect(x + 14, y + 6, 1, 2);
        switch (mood) {
            case NEUTRAL -> g.fillRect(x + 10, y + 10, 4, 1);
            case HAPPY -> {
                g.fillRect(x + 9, y + 9, 1, 1);
                g.fillRect(x + 10, y + 10, 4, 1);
                g.fillRect(x + 14, y + 9, 1, 1);
            }
            case WORRIED -> {
                g.fillRect(x + 11, y + 10, 2, 2);
                g.setColor(Palette.BLUE); // sweat drop
                g.fillRect(x + 18, y + 3, 1, 1);
                g.fillRect(x + 18, y + 4, 2, 2);
            }
            case ANGRY -> {
                g.fillRect(x + 9, y + 11, 1, 1);
                g.fillRect(x + 10, y + 10, 4, 1);
                g.fillRect(x + 14, y + 11, 1, 1);
                g.setColor(Palette.RED);
                g.fillRect(x + 8, y + 5, 3, 1); // brows
                g.fillRect(x + 13, y + 5, 3, 1);
            }
        }

        if (c.isWaiting()) {
            drawBubble(g, c, x);
        }
    }

    /** Speech bubble: the box they want, its size letter, salt or no salt, and a patience bar. */
    private static void drawBubble(Graphics2D g, Customer c, int x) {
        int bx = x + Customer.WIDTH / 2 - BUBBLE_W / 2;
        int by = BUBBLE_Y;

        g.setColor(Palette.DARK_NAVY);
        g.fillRect(bx, by, BUBBLE_W, BUBBLE_H);
        g.fillRect(bx + BUBBLE_W / 2 - 2, by + BUBBLE_H, 4, 1); // tail
        g.fillRect(bx + BUBBLE_W / 2 - 1, by + BUBBLE_H + 1, 2, 1);
        g.setColor(Palette.WHITE);
        g.fillRect(bx + 1, by + 1, BUBBLE_W - 2, BUBBLE_H - 2);

        var order = c.order();
        ItemArt.draw(g, new FryBox(order.size(), Doneness.GOLDEN, false), bx + 1, by + 1);
        Text.drawCentered(g, order.size().letter(), bx + 21, by + 2, Palette.DARK_NAVY, null, Text.MEDIUM);
        Icons.saltShaker(g, bx + 27, by + 5, !order.salted());

        // Patience bar along the bottom.
        int barW = BUBBLE_W - 4;
        double f = c.patienceFraction();
        g.setColor(Palette.LIGHT_GREY);
        g.fillRect(bx + 2, by + 18, barW, 2);
        g.setColor(f > 0.5 ? Palette.GREEN : f > 0.25 ? Palette.ORANGE : Palette.RED);
        g.fillRect(bx + 2, by + 18, (int) Math.ceil(barW * f), 2);
    }
}
