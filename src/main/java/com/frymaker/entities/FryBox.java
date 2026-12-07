package com.frymaker.entities;

import java.util.Objects;

/** A finished order: fries in a box, ready to serve. Ketchup goes on last. */
public record FryBox(BoxSize size, Doneness doneness, boolean salted, boolean ketchup) implements Item {

    public FryBox {
        Objects.requireNonNull(size, "size");
        Objects.requireNonNull(doneness, "doneness");
    }

    /** A box without ketchup. */
    public FryBox(BoxSize size, Doneness doneness, boolean salted) {
        this(size, doneness, salted, false);
    }

    public static FryBox of(BoxSize size, CookedFries fries) {
        return new FryBox(size, fries.doneness(), fries.salted());
    }

    public FryBox withKetchup() {
        return new FryBox(size, doneness, salted, true);
    }

    @Override
    public String describe() {
        return size.letter() + " box: " + doneness.label().toLowerCase() + (salted ? ", salted" : ", no salt")
                + (ketchup ? ", ketchup" : "");
    }
}
