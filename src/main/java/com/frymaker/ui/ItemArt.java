package com.frymaker.ui;

import com.frymaker.entities.BoxSize;
import com.frymaker.entities.CookedFries;
import com.frymaker.entities.CutFries;
import com.frymaker.entities.Doneness;
import com.frymaker.entities.FryBox;
import com.frymaker.entities.Item;
import com.frymaker.entities.Potato;
import java.awt.Graphics2D;

/** Draws items from their sprites. Every item fits a 16x16 cell. */
public final class ItemArt {

    public static final int SIZE = 16;

    private ItemArt() {}

    /** Draws {@code item} with its 16x16 cell's top-left at (x, y). */
    public static void draw(Graphics2D g, Item item, int x, int y) {
        switch (item) {
            case Potato p -> Art.POTATO.draw(g, x, y);
            case CutFries c -> Art.FRIES_RAW.draw(g, x, y);
            case CookedFries f -> {
                Art.fries(f.doneness()).draw(g, x, y);
                if (f.salted()) {
                    Art.SALT_ON_FRIES.draw(g, x, y);
                }
            }
            case FryBox b -> {
                box(g, x, y, b.size(), b.doneness(), b.salted(), 1);
                if (b.ketchup()) {
                    Art.KETCHUP_ON_BOX.draw(g, b.size().ordinal(), x, y);
                }
            }
        }
    }

    /** An empty carton, as stacked on the box rack. */
    public static void emptyBox(Graphics2D g, BoxSize size, int x, int y) {
        Art.BOX.draw(g, size.ordinal(), x, y);
    }

    public static void potato(Graphics2D g, int x, int y) {
        Art.POTATO.draw(g, x, y);
    }

    /** A filled carton at a whole-number scale (the title screen draws one big). */
    public static void box(Graphics2D g, int x, int y, BoxSize size, Doneness doneness, boolean salted, int scale) {
        int frame = size.ordinal();
        Art.boxFries(doneness).drawScaled(g, frame, x, y, scale);
        if (salted) {
            Art.SALT_ON_BOX.drawScaled(g, frame, x, y, scale);
        }
        Art.BOX.drawScaled(g, frame, x, y, scale);
    }
}
