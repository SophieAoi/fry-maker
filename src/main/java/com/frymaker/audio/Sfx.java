package com.frymaker.audio;

/** Every sound effect. Each one is {@code src/main/resources/sounds/<name>.wav}. */
public enum Sfx {
    // Kitchen
    CHOP, SIZZLE, DING, WARN, BURNT, PICKUP, DROP, SALT, BOX, TRASH,
    // Customers
    CASH, WRONG, WALKOUT, DOOR,
    // UI
    ERROR, TICK, CLICK, DAY_WIN, DAY_LOSE;

    public String fileName() {
        return name().toLowerCase() + ".wav";
    }
}
