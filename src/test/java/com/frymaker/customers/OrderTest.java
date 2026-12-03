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
    void saltMustMatchBothWays() {
        assertEquals(ServeResult.WANTED_SALT,
                mediumSalted.check(new FryBox(BoxSize.MEDIUM, Doneness.GOLDEN, false)));
        assertEquals(ServeResult.NO_SALT_WANTED,
                new Order(BoxSize.MEDIUM, false).check(new FryBox(BoxSize.MEDIUM, Doneness.GOLDEN, true)));
    }
}
