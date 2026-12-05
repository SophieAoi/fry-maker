package com.frymaker.ui;

import com.frymaker.engine.Sprite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The game's bitmap font (art/sprites/font.txt): ASCII 32..126 in 5x9 cells.
 * Each glyph is trimmed to its inked columns, so the font is proportional.
 */
public final class PixelFont {

    public static final int CELL_HEIGHT = 9;
    private static final int FIRST = 32;
    private static final int LAST = 126;
    private static final int SPACE_ADVANCE = 3;
    private static final int LETTER_SPACING = 1;

    private final Sprite sheet;
    private final int[] left = new int[LAST - FIRST + 1];
    private final int[] inkWidth = new int[LAST - FIRST + 1];
    private final Map<Integer, Sprite> tinted = new ConcurrentHashMap<>();

    public PixelFont(Sprite sheet) {
        this.sheet = sheet;
        for (int i = 0; i < left.length; i++) {
            int min = Integer.MAX_VALUE;
            int max = -1;
            for (int x = 0; x < sheet.width(); x++) {
                for (int y = 0; y < sheet.height(); y++) {
                    if (sheet.isOpaque(i, x, y)) {
                        min = Math.min(min, x);
                        max = Math.max(max, x);
                    }
                }
            }
            left[i] = max < 0 ? 0 : min;
            inkWidth[i] = max < 0 ? 0 : max - min + 1;
        }
    }

    /**
     * Width in pixels at scale 1, without trailing spacing. Bold glyphs are one pixel wider
     * (each is drawn twice, side by side), so bold text needs one extra pixel per letter.
     */
    public int width(String text, boolean bold) {
        int w = 0;
        for (int i = 0; i < text.length(); i++) {
            w += advance(text.charAt(i), bold);
        }
        return Math.max(0, w - LETTER_SPACING);
    }

    public void draw(Graphics2D g, String text, int x, int y, Color color, int scale, boolean bold) {
        Sprite ink = tinted.computeIfAbsent(color.getRGB(), rgb -> sheet.tint(color));
        int cx = x;
        for (int i = 0; i < text.length(); i++) {
            int idx = index(text.charAt(i));
            if (inkWidth[idx] > 0) {
                ink.drawColumns(g, idx, left[idx], inkWidth[idx], cx, y, scale);
                if (bold) {
                    ink.drawColumns(g, idx, left[idx], inkWidth[idx], cx + scale, y, scale);
                }
            }
            cx += advance(text.charAt(i), bold) * scale;
        }
    }

    private int advance(char c, boolean bold) {
        int idx = index(c);
        if (inkWidth[idx] == 0) {
            return SPACE_ADVANCE + (bold ? 1 : 0);
        }
        return inkWidth[idx] + LETTER_SPACING + (bold ? 1 : 0);
    }

    private static int index(char c) {
        return (c < FIRST || c > LAST) ? '?' - FIRST : c - FIRST;
    }
}
