package com.frymaker.stations;

import com.frymaker.customers.ServeOutcome;
import java.awt.Color;

/**
 * What a station can do to the wider game. Implemented by the kitchen scene,
 * and by a simple recorder in tests. Phase 5 adds sound effects here.
 */
public interface StationContext {

    /** Shows a floating message centered at (x, y). */
    void popup(String text, int x, int y, Color color);

    /** A box was handed to a customer: pay, react and count it. */
    void served(ServeOutcome outcome);
}
