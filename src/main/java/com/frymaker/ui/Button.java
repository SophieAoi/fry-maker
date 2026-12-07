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
        boolean hot = enabled && isHovered(in);
        g.setColor(hot ? Palette.YELLOW : Palette.BLACK);
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        g.setColor(enabled ? Palette.DARK_NAVY : Palette.DARK_GREY);
        g.fillRect(bounds.x + 1, bounds.y + 1, bounds.width - 2, bounds.height - 2);
        Color text = !enabled ? Palette.LIGHT_GREY : hot ? Palette.YELLOW : textColor;
        Text.drawCentered(g, label, bounds.x + bounds.width / 2, bounds.y + (bounds.height - 7) / 2, text, null,
                Text.MEDIUM);
    }
}
