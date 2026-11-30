package com.frymaker.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ViewportTest {

    @Test
    void exactFitHasNoBars() {
        Viewport vp = Viewport.fit(1280, 720, 320, 180);
        assertEquals(4, vp.scale());
        assertEquals(0, vp.offsetX());
        assertEquals(0, vp.offsetY());
    }

    @Test
    void picksLargestWholeScaleAndCenters() {
        // 1440x900 fits x4 (1280x720) with 80px side bars and 90px top/bottom bars.
        Viewport vp = Viewport.fit(1440, 900, 320, 180);
        assertEquals(4, vp.scale());
        assertEquals(80, vp.offsetX());
        assertEquals(90, vp.offsetY());
    }

    @Test
    void limitedByTheTighterAxis() {
        // Tall window: width allows x3, height would allow x10.
        Viewport vp = Viewport.fit(1000, 1800, 320, 180);
        assertEquals(3, vp.scale());
    }

    @Test
    void neverScalesBelowOne() {
        Viewport vp = Viewport.fit(100, 50, 320, 180);
        assertEquals(1, vp.scale());
    }

    @Test
    void convertsWindowToVirtualCoordinates() {
        Viewport vp = Viewport.fit(1440, 900, 320, 180); // scale 4, offset (80, 90)
        assertEquals(0, vp.toVirtualX(80));
        assertEquals(0, vp.toVirtualX(83));
        assertEquals(1, vp.toVirtualX(84));
        assertEquals(319, vp.toVirtualX(80 + 1279));
        assertEquals(0, vp.toVirtualY(90));
        // In the left bar: negative, not rounded toward zero.
        assertEquals(-1, vp.toVirtualX(79));
    }

    @Test
    void containsVirtual() {
        Viewport vp = Viewport.fit(1280, 720, 320, 180);
        assertTrue(vp.containsVirtual(0, 0));
        assertTrue(vp.containsVirtual(319, 179));
        assertFalse(vp.containsVirtual(320, 0));
        assertFalse(vp.containsVirtual(-1, 10));
    }
}
