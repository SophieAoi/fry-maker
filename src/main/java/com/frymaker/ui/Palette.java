package com.frymaker.ui;

import java.awt.Color;

/**
 * The 32-color "Diner" palette (see art/palette/fry-maker.gpl and docs/DESIGN.md §8).
 * Draw only with these so code-drawn shapes match the sprites.
 *
 * The first 16 keep their original roles (and names) from the PICO-8 palette the game
 * started with, recolored for a 1950s diner. The second 16 add mint tile, chrome,
 * neon, cherry vinyl and wood tones. Sprite files use one character per color: 0-9, a-v.
 */
public final class Palette {

    // 0-f: original roles
    public static final Color BLACK       = new Color(0x0D0B10); // 0
    public static final Color DARK_NAVY   = new Color(0x241A2E); // 1 outlines, UI panels (now a plum-black)
    public static final Color DARK_PURPLE = new Color(0x6E1E33); // 2 dark cherry
    public static final Color DARK_GREEN  = new Color(0x1F6E68); // 3 deep teal
    public static final Color BROWN       = new Color(0x9C5530); // 4 potato skin, wood
    public static final Color DARK_GREY   = new Color(0x5B5664); // 5
    public static final Color LIGHT_GREY  = new Color(0xC3CAD2); // 6 brushed steel
    public static final Color WHITE       = new Color(0xFFF5E1); // 7 cream
    public static final Color RED         = new Color(0xE3263F); // 8 cherry red
    public static final Color ORANGE      = new Color(0xF7A428); // 9 golden shade, oil
    public static final Color YELLOW      = new Color(0xFFD84D); // a butter yellow, golden fries
    public static final Color GREEN       = new Color(0x45D483); // b
    public static final Color BLUE        = new Color(0x45C4D9); // c turquoise
    public static final Color LAVENDER    = new Color(0x9890B0); // d
    public static final Color PINK        = new Color(0xFF93AE); // e
    public static final Color PEACH       = new Color(0xFFD4B2); // f potato flesh, skin

    // g-v: diner extras
    public static final Color INK             = new Color(0x17151C); // g black checker tiles
    public static final Color CHARCOAL        = new Color(0x34303D); // h
    public static final Color MINT_LIGHT      = new Color(0xB5F0E1); // i tile highlights
    public static final Color MINT            = new Color(0x77D6C3); // j diner wall
    public static final Color TEAL            = new Color(0x3A9A8E); // k grout, wall shade
    public static final Color CHROME_LIGHT    = new Color(0xF4F7FA); // l chrome highlight
    public static final Color CHROME          = new Color(0x8D99A6); // m chrome shade
    public static final Color CHROME_DARK     = new Color(0x515C69); // n chrome shadow
    public static final Color NEON_PINK       = new Color(0xFF3D9A); // o
    public static final Color NEON_PINK_LIGHT = new Color(0xFFB8DD); // p neon tube core
    public static final Color NEON_CYAN       = new Color(0x38E4FF); // q
    public static final Color NEON_CYAN_LIGHT = new Color(0xC4FAFF); // r neon tube core
    public static final Color CHERRY_DARK     = new Color(0xA81B33); // s vinyl shade
    public static final Color WOOD_DARK       = new Color(0x5C3A24); // t
    public static final Color WOOD_LIGHT      = new Color(0xD79B62); // u
    public static final Color WARM_LIGHT      = new Color(0xFFF0B8); // v lamp glow, fry highlights

    private Palette() {}
}
