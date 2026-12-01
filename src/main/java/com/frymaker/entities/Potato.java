package com.frymaker.entities;

/** A whole raw potato, straight from the bin. */
public record Potato() implements Item {

    @Override
    public String describe() {
        return "Raw potato";
    }
}
