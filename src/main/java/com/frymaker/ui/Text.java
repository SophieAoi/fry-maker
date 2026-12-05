package com.frymaker.ui;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Text drawing with the game's pixel font. All positions use the TOP of the text.
 * Capital letters are 7 pixels tall at scale 1.
 */
public final class Text {

    /** How big and how heavy to draw text. Bold draws the text twice, one pixel apart. */
    public record Style(int scale, boolean bold) {}

    public static final Style SMALL = new Style(1, false);
    public static final Style MEDIUM = new Style(1, true);
    public static final Style LARGE = new Style(3, false);

    private static final PixelFont FONT = new PixelFont(Art.FONT);

    private Text() {}

    public static int width(Graphics2D g, String text, Style style) {
        return FONT.width(text, style.bold()) * style.scale();
    }

    public static void draw(Graphics2D g, String text, int x, int y, Color color, Style style) {
        FONT.draw(g, text, x, y, color, style.scale(), style.bold());
    }

    /** Draws with a drop shadow (down-right) for readability on busy backgrounds. */
    public static void drawShadowed(Graphics2D g, String text, int x, int y,
                                    Color color, Color shadow, Style style) {
        draw(g, text, x + style.scale(), y + style.scale(), shadow, style);
        draw(g, text, x, y, color, style);
    }

    public static void drawCentered(Graphics2D g, String text, int centerX, int y,
                                    Color color, Color shadow, Style style) {
        int x = centerX - width(g, text, style) / 2;
        if (shadow != null) {
            drawShadowed(g, text, x, y, color, shadow, style);
        } else {
            draw(g, text, x, y, color, style);
        }
    }
}
