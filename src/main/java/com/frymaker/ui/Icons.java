package com.frymaker.ui;

import java.awt.Graphics2D;

/** Small UI icons. */
public final class Icons {

    private Icons() {}

    /** 7x7 star: yellow when earned, grey when lost. */
    public static void star(Graphics2D g, int x, int y, boolean earned) {
        Art.STAR.draw(g, earned ? 0 : 1, x, y);
    }

    /** 6x9 salt shaker; crossed out in red for "no salt". */
    public static void saltShaker(Graphics2D g, int x, int y, boolean crossedOut) {
        Art.SALT_ICON.draw(g, crossedOut ? 1 : 0, x, y);
    }
}
