package com.frymaker.stations;

import java.awt.Color;

/**
 * What a station can do to the wider game. Implemented by the kitchen scene,
 * and by a simple recorder in tests. Phase 5 adds sound effects here.
 */
public interface StationContext {

    /** Shows a floating message centered at (x, y). */
    void popup(String text, int x, int y, Color color);

    /** Adds money to the day's total and shows "+$amount" at (x, y). */
    void earn(int amount, int x, int y);
}
