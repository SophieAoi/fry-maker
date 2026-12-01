package com.frymaker.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DonenessTest {

    @Test
    void boundaries() {
        assertEquals(Doneness.SOGGY, Doneness.after(0));
        assertEquals(Doneness.SOGGY, Doneness.after(5.99));
        assertEquals(Doneness.GOLDEN, Doneness.after(6.0));
        assertEquals(Doneness.GOLDEN, Doneness.after(9.99));
        assertEquals(Doneness.BURNT, Doneness.after(10.0));
        assertEquals(Doneness.BURNT, Doneness.after(60));
    }
}
