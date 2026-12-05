package com.frymaker.engine;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * A sprite sheet: one or more equal-sized frames laid out left to right in one image.
 * Sprites are immutable; {@link #recolor} returns a new sprite.
 */
public final class Sprite {

    private final BufferedImage sheet;
    private final int frameWidth;
    private final int frameHeight;
    private final int frames;

    public Sprite(BufferedImage sheet, int frameWidth, int frameHeight) {
        if (sheet.getWidth() % frameWidth != 0 || sheet.getHeight() != frameHeight) {
            throw new IllegalArgumentException("Sheet " + sheet.getWidth() + "x" + sheet.getHeight()
                    + " doesn't divide into " + frameWidth + "x" + frameHeight + " frames");
        }
        this.sheet = sheet;
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
        this.frames = sheet.getWidth() / frameWidth;
    }

    public int width() {
        return frameWidth;
    }

    public int height() {
        return frameHeight;
    }

    public int frames() {
        return frames;
    }

    public void draw(Graphics2D g, int x, int y) {
        draw(g, 0, x, y);
    }

    public void draw(Graphics2D g, int frame, int x, int y) {
        drawScaled(g, frame, x, y, 1);
    }

    /** Draws a frame at a whole-number scale. Frame numbers wrap, so animations can pass a counter. */
    public void drawScaled(Graphics2D g, int frame, int x, int y, int scale) {
        int sx = Math.floorMod(frame, frames) * frameWidth;
        g.drawImage(sheet, x, y, x + frameWidth * scale, y + frameHeight * scale,
                sx, 0, sx + frameWidth, frameHeight, null);
    }

    /** Draws only columns [fromX, fromX + columns) of a frame. Used for trimmed font glyphs. */
    public void drawColumns(Graphics2D g, int frame, int fromX, int columns, int x, int y, int scale) {
        int sx = Math.floorMod(frame, frames) * frameWidth + fromX;
        g.drawImage(sheet, x, y, x + columns * scale, y + frameHeight * scale,
                sx, 0, sx + columns, frameHeight, null);
    }

    /** True if the pixel at (x, y) inside {@code frame} is not transparent. */
    public boolean isOpaque(int frame, int x, int y) {
        return (sheet.getRGB(frame * frameWidth + x, y) >>> 24) != 0;
    }

    /** A copy with some colors swapped, e.g. golden fries -> burnt fries. Transparent pixels are kept. */
    public Sprite recolor(Map<Color, Color> swaps) {
        Map<Integer, Integer> rgb = new HashMap<>();
        swaps.forEach((from, to) -> rgb.put(from.getRGB() & 0xFFFFFF, to.getRGB() & 0xFFFFFF));
        return mapPixels(p -> {
            Integer to = rgb.get(p & 0xFFFFFF);
            return to == null ? p : (p & 0xFF000000) | to;
        });
    }

    /** A copy with every visible pixel set to {@code color}. Used to color the font. */
    public Sprite tint(Color color) {
        int c = color.getRGB() & 0xFFFFFF;
        return mapPixels(p -> (p & 0xFF000000) | c);
    }

    private Sprite mapPixels(java.util.function.IntUnaryOperator op) {
        BufferedImage copy = new BufferedImage(sheet.getWidth(), sheet.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < sheet.getHeight(); y++) {
            for (int x = 0; x < sheet.getWidth(); x++) {
                int p = sheet.getRGB(x, y);
                copy.setRGB(x, y, (p >>> 24) == 0 ? 0 : op.applyAsInt(p));
            }
        }
        return new Sprite(copy, frameWidth, frameHeight);
    }
}
