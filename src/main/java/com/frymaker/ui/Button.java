package com.frymaker.ui;

import com.frymaker.engine.Input;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/** A clickable text button. Highlights yellow under the mouse; greyed out when disabled. */
public final class Button {

    private final Rectangle bounds;
    private String label;
    private boolean enabled = true;
    private Color textColor = Palette.WHITE;

    public Button(String label, int x, int y, int width, int height) {
        this.label = label;
        this.bounds = new Rectangle(x, y, width, height);
    }

    /** A button horizontally centered on {@code centerX}. */
    public static Button centered(String label, int centerX, int y, int width) {
        return new Button(label, centerX - width / 2, y, width, 15);
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /** Text color when enabled and not hovered. */
    public void setTextColor(Color color) {
        this.textColor = color;
    }

    public boolean isHovered(Input in) {
        return in.isMouseInView() && bounds.contains(in.mouseX(), in.mouseY());
    }

    public boolean wasClicked(Input in) {
        return enabled && isHovered(in) && in.wasMousePressed(Input.MOUSE_LEFT);
    }

    public void render(Graphics2D g, Input in) {
        // Diner style: black face with a chrome rim (bright top, dark bottom); neon pink when hovered.
        boolean hot = enabled && isHovered(in);
        int x = bounds.x;
        int y = bounds.y;
        int w = bounds.width;
        int h = bounds.height;
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(x, y, w, h);
        g.setColor(hot ? Palette.NEON_PINK : enabled ? Palette.CHROME_LIGHT : Palette.CHROME_DARK);
        g.fillRect(x + 1, y + 1, w - 2, 1);
        g.fillRect(x + 1, y + 1, 1, h - 2);
        g.setColor(hot ? Palette.CHERRY_DARK : enabled ? Palette.CHROME : Palette.CHARCOAL);
        g.fillRect(x + 1, y + h - 2, w - 2, 1);
        g.fillRect(x + w - 2, y + 2, 1, h - 3);
        g.setColor(enabled ? Palette.INK : Palette.CHARCOAL);
        g.fillRect(x + 2, y + 2, w - 4, h - 4);
        Color text = !enabled ? Palette.DARK_GREY : hot ? Palette.NEON_PINK_LIGHT : textColor;
        Text.drawCentered(g, label, bounds.x + bounds.width / 2, bounds.y + (bounds.height - 7) / 2, text, null,
                Text.MEDIUM);
    }
}
