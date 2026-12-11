package com.frymaker.ui;

import com.frymaker.engine.Game;
import java.awt.Graphics2D;

/**
 * Draws the diner set that several screens share: mint tiled walls with a checker band and
 * cherry vinyl, a chrome-edged counter, the checker floor, pendant lamps, the neon OPEN sign, and a backdrop for menu screens.
 */
public final class Diner {

    private Diner() {}

    /** A full wall from {@code top} to {@code bottom}: subway tile, then the trim along the bottom. */
    public static void wall(Graphics2D g, int top, int bottom) {
        int trimTop = bottom - Art.WALL_TRIM.height();
        Graphics2D clip = (Graphics2D) g.create();
        clip.clipRect(0, top, Game.WIDTH, trimTop - top);
        for (int y = trimTop - Art.SUBWAY.height(); y > top - Art.SUBWAY.height(); y -= Art.SUBWAY.height()) {
            tileRow(clip, Art.SUBWAY, y);
        }
        clip.dispose();
        tileRow(g, Art.WALL_TRIM, trimTop);
    }

    public static void counter(Graphics2D g, int y) {
        tileRow(g, Art.COUNTER, y);
    }

    public static void floor(Graphics2D g, int top, int bottom) {
        Graphics2D clip = (Graphics2D) g.create();
        clip.clipRect(0, top, Game.WIDTH, bottom - top);
        for (int y = top; y < bottom; y += Art.FLOOR.height()) {
            tileRow(clip, Art.FLOOR, y);
        }
        clip.dispose();
    }

    /** A pendant lamp hanging from {@code y}, centered on {@code centerX}. */
    public static void lamp(Graphics2D g, int centerX, int y) {
        Art.WALL_LAMP.draw(g, centerX - Art.WALL_LAMP.width() / 2, y);
    }

    /** The neon OPEN sign; it flickers off for a moment every few seconds. */
    public static void neonSign(Graphics2D g, int x, int y, double time) {
        int t = (int) (time * 12);
        boolean flicker = t % 71 == 0 || t % 71 == 2 || t % 113 == 5;
        Art.NEON_OPEN.draw(g, flicker ? 1 : 0, x, y);
    }

    /** Background for menu screens: deep teal with checker bands top and bottom. */
    public static void backdrop(Graphics2D g) {
        g.setColor(Palette.DARK_GREEN);
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
        // Faint diamond pattern, like old diner wallpaper.
        g.setColor(Palette.TEAL);
        for (int y = 10; y < Game.HEIGHT - 8; y += 8) {
            for (int x = (y / 8) % 2 * 8; x < Game.WIDTH; x += 16) {
                g.fillRect(x, y, 1, 1);
            }
        }
        checkerBand(g, 0);
        checkerBand(g, Game.HEIGHT - 6);
    }

    private static void checkerBand(Graphics2D g, int y) {
        g.setColor(Palette.CHROME_LIGHT);
        g.fillRect(0, y, Game.WIDTH, 1);
        for (int x = 0; x < Game.WIDTH; x += 2) {
            for (int r = 0; r < 2; r++) {
                g.setColor(((x / 2) + r) % 2 == 0 ? Palette.INK : Palette.WHITE);
                g.fillRect(x, y + 1 + r * 2, 2, 2);
            }
        }
        g.setColor(Palette.CHROME_DARK);
        g.fillRect(0, y + 5, Game.WIDTH, 1);
    }

    private static void tileRow(Graphics2D g, com.frymaker.engine.Sprite s, int y) {
        for (int x = 0; x < Game.WIDTH; x += s.width()) {
            s.draw(g, x, y);
        }
    }
}
