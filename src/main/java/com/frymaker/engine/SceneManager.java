package com.frymaker.engine;

import java.awt.Graphics2D;
import java.util.Objects;

/**
 * Holds the active scene. Scene changes are deferred to the start of the next update,
 * so a scene can safely request a change in the middle of its own update.
 */
public final class SceneManager {

    private Scene current;
    private Scene pending;

    /** Switch to {@code next} at the start of the next update. */
    public void change(Scene next) {
        pending = Objects.requireNonNull(next, "next");
    }

    public void update(double dt) {
        if (pending != null) {
            Scene next = pending;
            pending = null;
            if (current != null) {
                current.exit();
            }
            current = next;
            current.enter();
        }
        if (current != null) {
            current.update(dt);
        }
    }

    public void render(Graphics2D g) {
        if (current != null) {
            current.render(g);
        }
    }

    public Scene current() {
        return current;
    }
}
