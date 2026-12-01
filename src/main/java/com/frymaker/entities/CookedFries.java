package com.frymaker.entities;

import java.util.Objects;

/** Fries out of the fryer, optionally salted. */
public record CookedFries(Doneness doneness, boolean salted) implements Item {

    public CookedFries {
        Objects.requireNonNull(doneness, "doneness");
    }

    public CookedFries salt() {
        return new CookedFries(doneness, true);
    }

    @Override
    public String describe() {
        return doneness.label() + " fries" + (salted ? ", salted" : "");
    }
}
