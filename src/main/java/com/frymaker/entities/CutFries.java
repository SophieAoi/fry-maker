package com.frymaker.entities;

/** A chopped potato, ready for the fryer. */
public record CutFries() implements Item {

    @Override
    public String describe() {
        return "Cut fries (raw)";
    }
}
