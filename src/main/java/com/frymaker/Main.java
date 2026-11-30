package com.frymaker;

import com.frymaker.engine.Game;

/** Entry point for Fry Maker. */
public final class Main {

    private Main() {}

    public static void main(String[] args) throws Exception {
        // macOS: show "Fry Maker" in the menu bar instead of the main class name.
        System.setProperty("apple.awt.application.name", Game.TITLE);
        new Game().start();
    }
}
