package com.frymaker.stations;

import com.frymaker.audio.Sfx;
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

    /** How long a station stays squashed down after a successful click. */
    private static final double BUMP_SECONDS = 0.1;

    protected final Rectangle bounds;
    private final String label;
    private double bumpLeft;
    private boolean showLabel = true;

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

    /** Advances the bump animation. Called every tick by the kitchen. */
    public final void updateBump(double dt) {
        bumpLeft = Math.max(0, bumpLeft - dt);
    }

    /** Pixels to draw the station lower by: 1 right after a successful click, else 0. */
    public int bumpOffset() {
        return bumpLeft > 0 ? 1 : 0;
    }

    /** The player clicked this station. */
    public abstract void click(Hand hand, StationContext ctx);

    /** Draw the station within {@link #bounds}. */
    public abstract void render(Graphics2D g, double time);

    /** Draws a small navy name tag under the station. */
    public void renderLabel(Graphics2D g) {
        if (!showLabel) {
            return;
        }
        int w = Text.width(g, label, Text.SMALL) + 4;
        int y = bounds.y + bounds.height + 2;
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(centerX() - w / 2, y, w, 9);
        Text.drawCentered(g, label, centerX(), y + 1, Palette.WHITE, null, Text.SMALL);
    }

    /** For stations whose look says what they are and have no room for a name tag. */
    public void hideLabel() {
        showLabel = false;
    }

    public int centerX() {
        return bounds.x + bounds.width / 2;
    }

    /** Where feedback popups start: high enough to clear the fryer timer bar. */
    protected int popupY() {
        return bounds.y - 16;
    }

    /** Squash the station for a moment: "that worked". */
    protected void bump() {
        bumpLeft = BUMP_SECONDS;
    }

    /** Neutral/positive feedback above the station. */
    protected void say(StationContext ctx, String text) {
        bump();
        ctx.popup(text, centerX(), popupY(), Palette.WHITE);
    }

    /** "You can't do that" feedback above the station, with a low blip. */
    protected void complain(StationContext ctx, String text) {
        ctx.play(Sfx.ERROR);
        ctx.popup(text, centerX(), popupY(), Palette.PINK);
    }
}
