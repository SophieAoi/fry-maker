package com.frymaker.entities;

/** How cooked a batch of fries is. Determined purely by time in the fryer (docs/DESIGN.md §5). */
public enum Doneness {
    SOGGY("Soggy"),
    GOLDEN("Golden"),
    BURNT("Burnt");

    /** Fries turn golden at this many seconds in the oil... */
    public static final double GOLDEN_AT = 6.0;
    /** ...the fryer starts warning here... */
    public static final double WARNING_AT = 8.0;
    /** ...and they burn here. */
    public static final double BURNT_AT = 10.0;

    private final String label;

    Doneness(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static Doneness after(double secondsInOil) {
        if (secondsInOil < GOLDEN_AT) {
            return SOGGY;
        }
        if (secondsInOil < BURNT_AT) {
            return GOLDEN;
        }
        return BURNT;
    }
}
