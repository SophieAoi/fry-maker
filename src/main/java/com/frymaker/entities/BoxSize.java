package com.frymaker.entities;

/** Fry box sizes and their prices (docs/DESIGN.md §6). */
public enum BoxSize {
    SMALL("S", 3),
    MEDIUM("M", 4),
    LARGE("L", 5);

    private final String letter;
    private final int price;

    BoxSize(String letter, int price) {
        this.letter = letter;
        this.price = price;
    }

    public String letter() {
        return letter;
    }

    public int price() {
        return price;
    }
}
