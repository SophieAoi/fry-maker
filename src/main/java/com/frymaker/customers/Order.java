package com.frymaker.customers;

import com.frymaker.entities.BoxSize;
import com.frymaker.entities.Doneness;
import com.frymaker.entities.FryBox;
import java.util.Objects;
import java.util.random.RandomGenerator;

/**
 * What a customer wants: a box size, salted or not, and (once unlocked) ketchup or not.
 * Fries must always be golden.
 */
public record Order(BoxSize size, boolean salted, boolean ketchup) {

    /** Extra charge for ketchup. */
    public static final int KETCHUP_PRICE = 1;

    public Order {
        Objects.requireNonNull(size, "size");
    }

    /** An order without ketchup. */
    public Order(BoxSize size, boolean salted) {
        this(size, salted, false);
    }

    public static Order random(RandomGenerator random) {
        return random(random, 0);
    }

    /** A random order; {@code ketchupChance} is 0 until ketchup is on the menu. */
    public static Order random(RandomGenerator random, double ketchupChance) {
        BoxSize[] sizes = BoxSize.values();
        return new Order(sizes[random.nextInt(sizes.length)], random.nextBoolean(),
                random.nextDouble() < ketchupChance);
    }

    /** What the customer pays for a correct box, before tip. */
    public int price() {
        return size.price() + (ketchup ? KETCHUP_PRICE : 0);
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
        if (ketchup && !box.ketchup()) {
            return ServeResult.WANTED_KETCHUP;
        }
        if (!ketchup && box.ketchup()) {
            return ServeResult.NO_KETCHUP_WANTED;
        }
        return ServeResult.PERFECT;
    }
}
