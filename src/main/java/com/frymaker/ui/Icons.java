package com.frymaker.ui;

import java.awt.Graphics2D;

/** Small UI icons. */
public final class Icons {

    private static final String[] ARROW_DOWN = {
        "..###..",
        "..###..",
        "..###..",
        "#######",
        ".#####.",
        "..###..",
        "...#...",
    };

    private Icons() {}

    /** 7x7 yellow arrow pointing down, with a navy outline. (x, y) is its top-left. */
    public static void arrowDown(Graphics2D g, int x, int y) {
        for (int[] d : new int[][] {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
            pattern(g, ARROW_DOWN, x + d[0], y + d[1], Palette.DARK_NAVY);
        }
        pattern(g, ARROW_DOWN, x, y, Palette.YELLOW);
    }

    private static void pattern(Graphics2D g, String[] rows, int x, int y, java.awt.Color color) {
        g.setColor(color);
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows[row].length(); col++) {
                if (rows[row].charAt(col) == '#') {
                    g.fillRect(x + col, y + row, 1, 1);
                }
            }
        }
    }

    /** 7x7 star: yellow when earned, grey when lost. */
    public static void star(Graphics2D g, int x, int y, boolean earned) {
        Art.STAR.draw(g, earned ? 0 : 1, x, y);
    }

    /** 6x9 salt shaker; crossed out in red for "no salt". */
    public static void saltShaker(Graphics2D g, int x, int y, boolean crossedOut) {
        Art.SALT_ICON.draw(g, crossedOut ? 1 : 0, x, y);
    }
}
