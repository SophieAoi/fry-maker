package com.frymaker.ui;

import com.frymaker.entities.BoxSize;
import com.frymaker.entities.CookedFries;
import com.frymaker.entities.CutFries;
import com.frymaker.entities.Doneness;
import com.frymaker.entities.FryBox;
import com.frymaker.entities.Item;
import com.frymaker.entities.Potato;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Placeholder pixel art for items, drawn with rectangles in a 16x16 cell.
 * Phase 4 replaces these bodies with sprite blits; callers stay the same.
 */
public final class ItemArt {

    public static final int SIZE = 16;

    private static final int[] STICK_HEIGHTS = {9, 11, 10, 12, 9};

    private ItemArt() {}

    /** Draws {@code item} with its 16x16 cell's top-left at (x, y). */
    public static void draw(Graphics2D g, Item item, int x, int y) {
        switch (item) {
            case Potato p -> potato(g, x, y);
            case CutFries c -> fries(g, x, y, Palette.WHITE, Palette.PEACH, false);
            case CookedFries f -> fries(g, x, y, light(f.doneness()), shade(f.doneness()), f.salted());
            case FryBox b -> box(g, x, y, b.size(), b.doneness(), b.salted());
        }
    }

    /** An empty box, as stacked on the box rack. */
    public static void emptyBox(Graphics2D g, BoxSize size, int x, int y) {
        box(g, x, y, size, null, false);
    }

    public static Color light(Doneness d) {
        return switch (d) {
            case SOGGY -> Palette.PEACH;
            case GOLDEN -> Palette.YELLOW;
            case BURNT -> Palette.BROWN;
        };
    }

    public static Color shade(Doneness d) {
        return switch (d) {
            case SOGGY -> Palette.LIGHT_GREY;
            case GOLDEN -> Palette.ORANGE;
            case BURNT -> Palette.DARK_GREY;
        };
    }

    public static void potato(Graphics2D g, int x, int y) {
        g.setColor(Palette.DARK_NAVY);
        g.fillOval(x, y + 2, 16, 12);
        g.setColor(Palette.BROWN);
        g.fillOval(x + 1, y + 3, 14, 10);
        g.setColor(Palette.PEACH);
        g.fillRect(x + 4, y + 6, 1, 1);
        g.fillRect(x + 9, y + 5, 1, 1);
        g.fillRect(x + 11, y + 9, 1, 1);
    }

    /** A loose pile of 5 sticks, bottoms aligned near the cell bottom. */
    private static void fries(Graphics2D g, int x, int y, Color light, Color shade, boolean salted) {
        int bottom = y + 14;
        for (int i = 0; i < STICK_HEIGHTS.length; i++) {
            stick(g, x + 2 + i * 3, bottom - STICK_HEIGHTS[i], STICK_HEIGHTS[i], light, shade);
        }
        if (salted) {
            salt(g, x + 2, bottom - 12, STICK_HEIGHTS.length);
        }
    }

    private static void box(Graphics2D g, int x, int y, BoxSize size, Doneness d, boolean salted) {
        int boxW = switch (size) { case SMALL -> 10; case MEDIUM -> 12; case LARGE -> 14; };
        int boxH = switch (size) { case SMALL -> 7; case MEDIUM -> 8; case LARGE -> 9; };
        int sticks = switch (size) { case SMALL -> 3; case MEDIUM -> 4; case LARGE -> 5; };
        int bx = x + (SIZE - boxW) / 2;
        int by = y + SIZE - 1 - boxH;

        if (d != null) {
            int startX = bx + (boxW - (sticks * 3 - 1)) / 2;
            for (int i = 0; i < sticks; i++) {
                int h = 5 + (i % 2) * 2;
                stick(g, startX + i * 3, by - h + 2, h, light(d), shade(d));
            }
            if (salted) {
                salt(g, startX, by - 6, sticks);
            }
        }

        g.setColor(Palette.DARK_NAVY);
        g.fillRect(bx - 1, by - 1, boxW + 2, boxH + 2);
        g.setColor(Palette.RED);
        g.fillRect(bx, by, boxW, boxH);
        g.setColor(Palette.WHITE);
        g.fillRect(bx, by + 2, boxW, 1);
        g.setColor(Palette.DARK_PURPLE);
        g.fillRect(bx + boxW - 2, by, 2, boxH);
    }

    private static void stick(Graphics2D g, int x, int top, int h, Color light, Color shade) {
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(x - 1, top - 1, 4, h + 2);
        g.setColor(light);
        g.fillRect(x, top, 2, h);
        g.setColor(shade);
        g.fillRect(x + 1, top + 1, 1, h - 1);
    }

    /** White salt specks scattered over the stick tops. */
    private static void salt(Graphics2D g, int x, int y, int sticks) {
        g.setColor(Palette.WHITE);
        for (int i = 0; i < sticks; i++) {
            g.fillRect(x + i * 3 + (i % 2), y + 2 + (i % 3), 1, 1);
        }
    }
}
