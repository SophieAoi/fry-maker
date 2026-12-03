package com.frymaker.customers;

import com.frymaker.entities.BoxSize;
import com.frymaker.entities.Doneness;
import com.frymaker.entities.FryBox;
import java.util.Objects;
import java.util.random.RandomGenerator;

/** What a customer wants: a box size, salted or not. Fries must always be golden. */
public record Order(BoxSize size, boolean salted) {

    public Order {
        Objects.requireNonNull(size, "size");
    }

    public static Order random(RandomGenerator random) {
        BoxSize[] sizes = BoxSize.values();
        return new Order(sizes[random.nextInt(sizes.length)], random.nextBoolean());
    }

    /** Checks a box against this order. Cooking problems are reported before order mistakes. */
    public ServeResult check(FryBox box) {
        if (box.doneness() == Doneness.BURNT) {
            return ServeResult.BURNT;
        }
        if (box.doneness() == Doneness.SOGGY) {
            return ServeResult.SOGGY;
        }
        if (box.size() != size) {
            return ServeResult.WRONG_SIZE;
        }
        if (salted && !box.salted()) {
            return ServeResult.WANTED_SALT;
        }
        if (!salted && box.salted()) {
            return ServeResult.NO_SALT_WANTED;
        }
        return ServeResult.PERFECT;
    }
}
