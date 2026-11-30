package com.frymaker.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

/**
 * Placeholder text drawing using system fonts (anti-aliasing is off globally).
 * Phase 4 swaps this for a real bitmap pixel font; scenes call only these helpers,
 * so that swap stays in one file.
 *
 * All positions use the TOP of the text, not the baseline.
 */
public final class Text {

    public static final Font SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 9);
    public static final Font MEDIUM = new Font(Font.SANS_SERIF, Font.BOLD, 10);
    public static final Font LARGE = new Font(Font.SANS_SERIF, Font.BOLD, 24);

    private Text() {}

    public static int width(Graphics2D g, String text, Font font) {
        return g.getFontMetrics(font).stringWidth(text);
    }

    public static void draw(Graphics2D g, String text, int x, int y, Color color, Font font) {
        FontMetrics fm = g.getFontMetrics(font);
        g.setFont(font);
        g.setColor(color);
        g.drawString(text, x, y + fm.getAscent());
    }

    /** Draws with a 1px drop shadow (down-right) for readability on busy backgrounds. */
    public static void drawShadowed(Graphics2D g, String text, int x, int y,
                                    Color color, Color shadow, Font font) {
        draw(g, text, x + 1, y + 1, shadow, font);
        draw(g, text, x, y, color, font);
    }

    public static void drawCentered(Graphics2D g, String text, int centerX, int y,
                                    Color color, Color shadow, Font font) {
        int x = centerX - width(g, text, font) / 2;
        if (shadow != null) {
            drawShadowed(g, text, x, y, color, shadow, font);
        } else {
            draw(g, text, x, y, color, font);
        }
    }
}
