package com.frymaker;

/**
 * Entry point for Fry Maker.
 *
 * Phase 0 placeholder: confirms the build works. The window, game loop and
 * pixel-perfect scaling arrive in Phase 1 (see docs/DESIGN.md).
 */
public final class Main {

    /** Internal (virtual) resolution. Everything is drawn at this size, then scaled up. */
    public static final int VIRTUAL_WIDTH = 320;
    public static final int VIRTUAL_HEIGHT = 180;

    /** Default integer scale factor: 320x180 * 4 = 1280x720 window. */
    public static final int DEFAULT_SCALE = 4;

    private Main() {}

    public static void main(String[] args) {
        System.out.printf("Fry Maker v0.1.0 - virtual resolution %dx%d @ %dx%n",
                VIRTUAL_WIDTH, VIRTUAL_HEIGHT, DEFAULT_SCALE);
    }
}
