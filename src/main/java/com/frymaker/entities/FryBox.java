package com.frymaker.entities;

import java.util.Objects;

/** A finished order: fries in a box, ready to serve. */
public record FryBox(BoxSize size, Doneness doneness, boolean salted) implements Item {

    public FryBox {
        Objects.requireNonNull(size, "size");
        Objects.requireNonNull(doneness, "doneness");
    }

    public static FryBox of(BoxSize size, CookedFries fries) {
        return new FryBox(size, fries.doneness(), fries.salted());
    }

    @Override
    public String describe() {
        return size.letter() + " box: " + doneness.label().toLowerCase() + (salted ? ", salted" : ", no salt");
    }
}
