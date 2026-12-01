package com.frymaker.entities;

import java.util.Objects;

/** What the player is carrying: at most one item at a time. */
public final class Hand {

    private Item item;

    public boolean isEmpty() {
        return item == null;
    }

    /** The held item, or {@code null}. Does not remove it. */
    public Item held() {
        return item;
    }

    /** Removes and returns the held item. */
    public Item take() {
        if (item == null) {
            throw new IllegalStateException("Hand is empty");
        }
        Item taken = item;
        item = null;
        return taken;
    }

    public void put(Item newItem) {
        Objects.requireNonNull(newItem, "newItem");
        if (item != null) {
            throw new IllegalStateException("Hand already holds " + item);
        }
        item = newItem;
    }
}
