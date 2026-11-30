package com.frymaker.engine;

import java.awt.Graphics2D;

/** One screen of the game (title, kitchen, results...). Only one scene is active at a time. */
public interface Scene {

    /** Called once when this scene becomes active. */
    default void enter() {}

    /** Called once when this scene is replaced. */
    default void exit() {}

    /** Advance the simulation by {@code dt} seconds (always one fixed step). */
    void update(double dt);

    /** Draw onto the virtual screen. {@code g} is in virtual pixels. */
    void render(Graphics2D g);
}
