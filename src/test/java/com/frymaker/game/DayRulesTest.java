package com.frymaker.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.frymaker.customers.QueueRules;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DayRulesTest {

    @Test
    void dayOneWithNoUpgradesMatchesTheOriginalDesign() {
        DayRules r = DayRules.forDay(1, Set.of());
        assertEquals(25, r.goal());
        assertEquals(QueueRules.DEFAULT, r.customers());
        assertEquals(3, r.chopsNeeded());
        assertEquals(1.0, r.cookSpeed());
        assertFalse(r.ketchup());
    }

    @Test
    void laterDaysAreHarder() {
        DayRules d1 = DayRules.forDay(1, Set.of());
        DayRules d4 = DayRules.forDay(4, Set.of());
        assertEquals(25 + 3 * 8, d4.goal());
        assertTrue(d4.customers().patienceSeconds() < d1.customers().patienceSeconds());
        assertTrue(d4.customers().maxArrivalGap() < d1.customers().maxArrivalGap());
    }

    @Test
    void difficultyBottomsOutSoLateDaysStayPlayable() {
        QueueRules late = DayRules.forDay(50, Set.of()).customers();
        assertEquals(18, late.patienceSeconds());
        assertEquals(6, late.minArrivalGap());
        assertEquals(10, late.maxArrivalGap());
    }

    @Test
    void upgradesChangeTheRules() {
        DayRules r = DayRules.forDay(1, EnumSet.allOf(Upgrade.class));
        assertEquals(2, r.chopsNeeded());
        assertEquals(1.25, r.cookSpeed());
        assertEquals(30 * 1.25, r.customers().patienceSeconds());
        assertEquals(3, r.customers().maxTip());
        assertTrue(r.ketchup());
        assertTrue(r.customers().ketchupChance() > 0);
    }
}
