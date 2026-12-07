package com.frymaker.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class ProgressTest {

    private static DayResult result(int day, int earned, int goal) {
        return new DayResult(day, earned, goal, 0, 0, 0, 3);
    }

    @Test
    void reachingTheGoalBanksMoneyAndAdvances() {
        Progress p = Progress.fresh();
        p.finishDay(result(1, 30, 25));
        assertEquals(2, p.day());
        assertEquals(30, p.wallet());
        assertTrue(p.hasStarted());
    }

    @Test
    void missingTheGoalKeepsTheMoneyButRepeatsTheDay() {
        Progress p = Progress.fresh();
        p.finishDay(result(1, 10, 25));
        assertEquals(1, p.day());
        assertEquals(10, p.wallet());
    }

    @Test
    void buyingSpendsMoneyOnce() {
        Progress p = new Progress(2, 40, Set.of());
        assertTrue(p.buy(Upgrade.SHARP_KNIFE));
        assertEquals(40 - Upgrade.SHARP_KNIFE.price(), p.wallet());
        assertTrue(p.owns(Upgrade.SHARP_KNIFE));
        assertFalse(p.buy(Upgrade.SHARP_KNIFE)); // already owned
        assertEquals(40 - Upgrade.SHARP_KNIFE.price(), p.wallet());
    }

    @Test
    void cannotBuyWhatYouCannotAfford() {
        Progress p = new Progress(1, Upgrade.KETCHUP.price() - 1, Set.of());
        assertFalse(p.canAfford(Upgrade.KETCHUP));
        assertFalse(p.buy(Upgrade.KETCHUP));
        assertFalse(p.owns(Upgrade.KETCHUP));
    }

    @Test
    void freshProgressHasNotStarted() {
        assertFalse(Progress.fresh().hasStarted());
        assertEquals(1, new Progress(-3, -5, Set.of()).day());
    }
}
