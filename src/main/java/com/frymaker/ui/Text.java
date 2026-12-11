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

    /**
     * Neon-tube lettering: a dark outer glow, a bright glow ring, then a pale core.
     * Use NEON_PINK / NEON_PINK_LIGHT or NEON_CYAN / NEON_CYAN_LIGHT for the classic diner look.
     */
    public static void drawNeonCentered(Graphics2D g, String text, int centerX, int y, Color glow, Color core,
                                        Color outerGlow, Style style) {
        int x = centerX - width(g, text, style) / 2;
        int ring = Math.max(1, style.scale() / 2);
        int far = ring + 1;
        for (int[] d : new int[][] {{-far, 0}, {far, 0}, {0, -far}, {0, far}}) {
            draw(g, text, x + d[0], y + d[1], outerGlow, style);
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0) {
                    draw(g, text, x + dx * ring, y + dy * ring, glow, style);
                }
            }
        }
        draw(g, text, x, y, core, style);
    }

    /** Pink neon, the default diner sign color. */
    public static void drawNeonCentered(Graphics2D g, String text, int centerX, int y, Style style) {
        drawNeonCentered(g, text, centerX, y, Palette.NEON_PINK, Palette.NEON_PINK_LIGHT, Palette.CHERRY_DARK, style);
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
