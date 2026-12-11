package com.frymaker.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.frymaker.stations.PotatoBin;
import com.frymaker.stations.TrashCan;
import org.junit.jupiter.api.Test;

class ChefTest {

    private static final double TICK = 1 / 60.0;

    private static com.frymaker.stations.Station walk(Chef chef, double seconds) {
        com.frymaker.stations.Station arrived = null;
        for (int i = 0; i < Math.round(seconds / TICK); i++) {
            var s = chef.update(TICK);
            if (s != null) {
                arrived = s;
            }
        }
        return arrived;
    }

    @Test
    void walksToTheStationAndUsesItOnArrival() {
        Chef chef = new Chef(100, 50, 300);
        PotatoBin bin = new PotatoBin(250, 0); // center x 266 -> chef stands at 254
        chef.goTo(bin);
        assertNull(chef.update(TICK));
        assertTrue(chef.isWalking());
        assertSame(bin, walk(chef, 2));
        assertEquals(254, chef.x());
        assertFalse(chef.isWalking());
        assertNull(chef.destination());
    }

    @Test
    void stationRightHereIsUsedOnTheNextTick() {
        PotatoBin bin = new PotatoBin(250, 0);
        Chef chef = new Chef(254, 50, 300);
        chef.goTo(bin);
        assertSame(bin, chef.update(TICK));
    }

    @Test
    void onlyTheLatestClickCounts() {
        Chef chef = new Chef(100, 50, 300);
        PotatoBin bin = new PotatoBin(250, 0);
        TrashCan trash = new TrashCan(40, 0);
        chef.goTo(bin);
        chef.update(TICK);
        chef.goTo(trash);
        assertSame(trash, walk(chef, 3));
    }

    @Test
    void staysInsideTheKitchen() {
        Chef chef = new Chef(100, 80, 200);
        chef.goTo(new TrashCan(0, 0));
        walk(chef, 3);
        assertEquals(80, chef.x());
    }

    @Test
    void walkingIsQuick() {
        // Crossing the whole kitchen (about 140 px) should take under a second.
        assertTrue(140 / Chef.WALK_SPEED < 1.0);
    }
}
