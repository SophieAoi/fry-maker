package com.frymaker.customers;

/**
 * How demanding the customers are on a given day.
 *
 * @param patienceSeconds how long each customer waits before walking out
 * @param minArrivalGap   shortest time between new customers
 * @param maxArrivalGap   longest time between new customers
 * @param maxTip          tip paid when served instantly (scaled down by waiting time)
 * @param ketchupChance   chance (0..1) that an order asks for ketchup
 */
public record QueueRules(double patienceSeconds, double minArrivalGap, double maxArrivalGap,
                         int maxTip, double ketchupChance) {

    /** Day 1 with no upgrades (docs/DESIGN.md §6). */
    public static final QueueRules DEFAULT = new QueueRules(30, 12, 18, 2, 0);

    public QueueRules {
        if (patienceSeconds <= 0 || minArrivalGap <= 0 || maxArrivalGap < minArrivalGap) {
            throw new IllegalArgumentException("Bad queue rules: " + patienceSeconds + ", "
                    + minArrivalGap + "-" + maxArrivalGap);
        }
    }
}
