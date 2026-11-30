package com.frymaker.ui;

import java.awt.Color;

/**
 * The 16-color PICO-8 palette (see art/palette/fry-maker.gpl and docs/DESIGN.md §8).
 * Draw only with these so code-drawn shapes match the sprites.
 */
public final class Palette {

    public static final Color BLACK       = new Color(0x000000);
    public static final Color DARK_NAVY   = new Color(0x1D2B53); // outlines
    public static final Color DARK_PURPLE = new Color(0x7E2553);
    public static final Color DARK_GREEN  = new Color(0x008751);
    public static final Color BROWN       = new Color(0xAB5236); // potato skin, burnt
    public static final Color DARK_GREY   = new Color(0x5F574F); // fryer shade
    public static final Color LIGHT_GREY  = new Color(0xC2C3C7); // fryer metal
    public static final Color WHITE       = new Color(0xFFF1E8);
    public static final Color RED         = new Color(0xFF004D); // ketchup, fry box
    public static final Color ORANGE      = new Color(0xFFA300); // golden shade, oil
    public static final Color YELLOW      = new Color(0xFFEC27); // golden fries
    public static final Color GREEN       = new Color(0x00E436);
    public static final Color BLUE        = new Color(0x29ADFF);
    public static final Color LAVENDER    = new Color(0x83769C);
    public static final Color PINK        = new Color(0xFF77A8);
    public static final Color PEACH       = new Color(0xFFCCAA); // potato flesh, soggy

    private Palette() {}
}
