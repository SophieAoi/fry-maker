package com.frymaker.ui;

import java.awt.Color;
import java.awt.Graphics2D;

/** Tiny pixel icons drawn from text patterns ('#' = filled). */
public final class Icons {

    private static final String[] STAR = {
        "...#...",
        "..###..",
        "#######",
        ".#####.",
        "..###..",
        ".##.##.",
        ".#...#.",
    };

    private Icons() {}

    /** 7x7 star. Filled stars are yellow; lost ones are dark grey. */
    public static void star(Graphics2D g, int x, int y, boolean filled) {
        pattern(g, STAR, x, y, filled ? Palette.YELLOW : Palette.DARK_GREY);
    }

    /** Small salt shaker (5x8). With {@code crossedOut}, a red slash means "no salt". */
    public static void saltShaker(Graphics2D g, int x, int y, boolean crossedOut) {
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(x, y, 5, 8);
        g.setColor(Palette.LIGHT_GREY);
        g.fillRect(x + 1, y + 1, 3, 2);
        g.setColor(Palette.WHITE);
        g.fillRect(x + 1, y + 3, 3, 4);
        if (crossedOut) {
            g.setColor(Palette.RED);
            g.drawLine(x - 1, y + 8, x + 5, y);
        }
    }

    private static void pattern(Graphics2D g, String[] rows, int x, int y, Color color) {
        g.setColor(color);
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows[row].length(); col++) {
                if (rows[row].charAt(col) == '#') {
                    g.fillRect(x + col, y + row, 1, 1);
                }
            }
        }
    }
}
