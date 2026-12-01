package com.frymaker.stations;

import com.frymaker.entities.Hand;
import com.frymaker.ui.Palette;
import com.frymaker.ui.Text;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * A clickable spot in the kitchen. The player clicks a station; the station looks at
 * what's in the player's {@link Hand} and decides what happens (take, give, transform).
 */
public abstract class Station {

    protected final Rectangle bounds;
    private final String label;

    protected Station(String label, int x, int y, int width, int height) {
        this.label = label;
        this.bounds = new Rectangle(x, y, width, height);
    }

    public String label() {
        return label;
    }

    public Rectangle bounds() {
        return new Rectangle(bounds);
    }

    public boolean contains(int x, int y) {
        return bounds.contains(x, y);
    }

    /** Advance timers. Most stations have none. */
    public void update(double dt, StationContext ctx) {}

    /** The player clicked this station. */
    public abstract void click(Hand hand, StationContext ctx);

    /** Draw the station within {@link #bounds}. */
    public abstract void render(Graphics2D g, double time);

    /** Draws the name tag under the station. */
    public void renderLabel(Graphics2D g) {
        Text.drawCentered(g, label, centerX(), bounds.y + bounds.height + 2, Palette.WHITE, Palette.DARK_NAVY,
                Text.SMALL);
    }

    protected int centerX() {
        return bounds.x + bounds.width / 2;
    }

    /** Where feedback popups start: high enough to clear the fryer timer bar. */
    protected int popupY() {
        return bounds.y - 16;
    }

    /** Neutral/positive feedback above the station. */
    protected void say(StationContext ctx, String text) {
        ctx.popup(text, centerX(), popupY(), Palette.WHITE);
    }

    /** "You can't do that" feedback above the station. */
    protected void complain(StationContext ctx, String text) {
        ctx.popup(text, centerX(), popupY(), Palette.PINK);
    }

    /** Navy outline + fill, the base of most placeholder station art. */
    protected static void panel(Graphics2D g, int x, int y, int w, int h, java.awt.Color fill) {
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(x, y, w, h);
        g.setColor(fill);
        g.fillRect(x + 1, y + 1, w - 2, h - 2);
    }
}
