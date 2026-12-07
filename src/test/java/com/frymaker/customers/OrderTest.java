package com.frymaker.customers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.frymaker.entities.BoxSize;
import com.frymaker.entities.Doneness;
import com.frymaker.entities.FryBox;
import org.junit.jupiter.api.Test;

class OrderTest {

    private final Order mediumSalted = new Order(BoxSize.MEDIUM, true);

    @Test
    void exactMatchIsPerfect() {
        assertEquals(ServeResult.PERFECT, mediumSalted.check(new FryBox(BoxSize.MEDIUM, Doneness.GOLDEN, true)));
    }

    @Test
    void cookingProblemsComeFirst() {
        // Wrong size AND burnt: the customer complains about the burning.
        assertEquals(ServeResult.BURNT, mediumSalted.check(new FryBox(BoxSize.SMALL, Doneness.BURNT, true)));
        assertEquals(ServeResult.SOGGY, mediumSalted.check(new FryBox(BoxSize.MEDIUM, Doneness.SOGGY, true)));
    }

    @Test
    void wrongSize() {
        assertEquals(ServeResult.WRONG_SIZE, mediumSalted.check(new FryBox(BoxSize.LARGE, Doneness.GOLDEN, true)));
    }

    @Test
    void ketchupMustMatchBothWaysAndCostsExtra() {
        Order withKetchup = new Order(BoxSize.SMALL, false, true);
        FryBox plain = new FryBox(BoxSize.SMALL, Doneness.GOLDEN, false);
        assertEquals(ServeResult.WANTED_KETCHUP, withKetchup.check(plain));
        assertEquals(ServeResult.PERFECT, withKetchup.check(plain.withKetchup()));
        assertEquals(ServeResult.NO_KETCHUP_WANTED, new Order(BoxSize.SMALL, false).check(plain.withKetchup()));
        assertEquals(BoxSize.SMALL.price() + Order.KETCHUP_PRICE, withKetchup.price());
    }

    @Test
    void noKetchupOrdersUntilItIsUnlocked() {
        java.util.Random r = new java.util.Random(3);
        for (int i = 0; i < 200; i++) {
            assertEquals(false, Order.random(r).ketchup());
        }
    }

    @Test
    void saltMustMatchBothWays() {
        assertEquals(ServeResult.WANTED_SALT,
                mediumSalted.check(new FryBox(BoxSize.MEDIUM, Doneness.GOLDEN, false)));
        assertEquals(ServeResult.NO_SALT_WANTED,
                new Order(BoxSize.MEDIUM, false).check(new FryBox(BoxSize.MEDIUM, Doneness.GOLDEN, true)));
    }
}
