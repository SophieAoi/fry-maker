package com.frymaker.ui;

import com.frymaker.customers.Customer;
import com.frymaker.engine.Sprite;
import com.frymaker.entities.Doneness;
import com.frymaker.entities.FryBox;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Draws customers (art/sprites/customer.txt) plus the order bubble above their head.
 *
 * The customer sprite is drawn in "key" colors that get swapped per customer, so one
 * drawing makes many different-looking people: shirt (turquoise + lavender), skin (peach +
 * pink), plus four hairstyles in five hair colors (key color black) from customer_hair.
 */
public final class CustomerArt {

    /** Top of the customer sprite. Feet land on the dining room floor at y=160. */
    public static final int TOP_Y = 124;
    /** Where reaction popups ("Yum!") appear, over the bubble. */
    public static final int POPUP_Y = 100;

    private static final int BUBBLE_Y = 100;
    private static final int BUBBLE_W = 30;
    private static final int BUBBLE_H = 22;
    /** Where customer_face and customer_hair go on the body sprite. */
    private static final int FACE_X = 6;
    private static final int FACE_Y = 5;
    private static final int HAIR_X = 4;
    private static final int HAIR_Y = 0;
    private static final int HAIRSTYLES = 4;

    /** Shirt color + shade pairs: 50s diner wear, including a white tee and a leather jacket. */
    private static final Color[][] SHIRTS = {
        {Palette.RED, Palette.CHERRY_DARK},
        {Palette.BLUE, Palette.DARK_GREEN},
        {Palette.YELLOW, Palette.ORANGE},
        {Palette.PINK, Palette.DARK_PURPLE},
        {Palette.MINT, Palette.TEAL},
        {Palette.WHITE, Palette.LIGHT_GREY},
        {Palette.CHARCOAL, Palette.INK},
    };
    /** Skin color + shade pairs. */
    private static final Color[][] SKIN = {
        {Palette.PEACH, Palette.PINK},
        {Palette.WOOD_LIGHT, Palette.BROWN},
        {Palette.BROWN, Palette.WOOD_DARK},
    };
    private static final Color[] HAIR = {
        Palette.INK, Palette.WOOD_DARK, Palette.BROWN, Palette.YELLOW, Palette.DARK_GREY,
    };
    private static final int BODY_LOOKS = SHIRTS.length * SKIN.length;

    /** Order must match the frames in customer_face.txt. */
    private enum Mood { NEUTRAL, HAPPY, WORRIED, ANGRY }

    private static final Map<Integer, Sprite> BODIES = new ConcurrentHashMap<>();
    private static final Map<Integer, Sprite> HAIRS = new ConcurrentHashMap<>();

    private CustomerArt() {}

    public static void draw(Graphics2D g, Customer c, double time) {
        int x = (int) Math.round(c.x());
        // Stand still, or alternate the two walking frames and bob up on one of them.
        int frame = c.isWalking() ? 1 + (int) (time * 6) % 2 : 0;
        int y = TOP_Y - (frame == 1 ? 1 : 0);
        if (c.state() == Customer.State.LEAVING_HAPPY) {
            y -= (int) Math.round(Math.abs(Math.sin(time * 12)) * 3); // happy little hops
        }

        Mood mood = switch (c.state()) {
            case LEAVING_HAPPY -> Mood.HAPPY;
            case LEAVING_ANGRY -> Mood.ANGRY;
            case WAITING -> c.patienceFraction() < 0.25 ? Mood.WORRIED : Mood.NEUTRAL;
        };

        int look = Math.floorMod(c.look(), BODY_LOOKS * HAIR.length * HAIRSTYLES);
        body(look % BODY_LOOKS).draw(g, frame, x, y);
        Art.CUSTOMER_FACE.draw(g, mood.ordinal(), x + FACE_X, y + FACE_Y);
        int hairColor = (look / BODY_LOOKS) % HAIR.length;
        int style = look / (BODY_LOOKS * HAIR.length);
        hair(hairColor).draw(g, style, x + HAIR_X, y + HAIR_Y);

        if (c.isWaiting()) {
            drawBubble(g, c, x);
        }
    }

    /** The customer sprite with one shirt and skin tone, cached. */
    private static Sprite body(int key) {
        return BODIES.computeIfAbsent(key, k -> {
            Color[] shirt = SHIRTS[k % SHIRTS.length];
            Color[] skin = SKIN[k / SHIRTS.length];
            return Art.CUSTOMER.recolor(Map.of(
                    Palette.BLUE, shirt[0],
                    Palette.LAVENDER, shirt[1],
                    Palette.PEACH, skin[0],
                    Palette.PINK, skin[1]));
        });
    }

    /** All four hairstyles in one hair color, cached. */
    private static Sprite hair(int colorIndex) {
        return HAIRS.computeIfAbsent(colorIndex, k -> Art.CUSTOMER_HAIR.recolor(Map.of(Palette.BLACK, HAIR[k])));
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
        // The box they want, with a ketchup dollop if they asked for ketchup.
        ItemArt.draw(g, new FryBox(order.size(), Doneness.GOLDEN, false, order.ketchup()), bx + 1, by + 1);
        Text.drawCentered(g, order.size().letter(), bx + 19, by + 2, Palette.DARK_NAVY, null, Text.MEDIUM);
        Icons.saltShaker(g, bx + 23, by + 5, !order.salted());

        // Patience bar along the bottom.
        int barW = BUBBLE_W - 4;
        double f = c.patienceFraction();
        g.setColor(Palette.LIGHT_GREY);
        g.fillRect(bx + 2, by + 18, barW, 2);
        g.setColor(f > 0.5 ? Palette.GREEN : f > 0.25 ? Palette.ORANGE : Palette.RED);
        g.fillRect(bx + 2, by + 18, (int) Math.ceil(barW * f), 2);
    }
}
