package com.frymaker.game;

import java.util.EnumSet;
import java.util.Set;

/**
 * The player's saved progress: which day they're on, money saved up, and upgrades bought.
 *
 * Every day's earnings go into the wallet. Reaching the goal moves you to the next day;
 * missing it means trying the same day again (you keep the money).
 */
public final class Progress {

    private int day;
    private int wallet;
    private final EnumSet<Upgrade> owned;

    public Progress(int day, int wallet, Set<Upgrade> owned) {
        this.day = Math.max(1, day);
        this.wallet = Math.max(0, wallet);
        this.owned = owned.isEmpty() ? EnumSet.noneOf(Upgrade.class) : EnumSet.copyOf(owned);
    }

    public static Progress fresh() {
        return new Progress(1, 0, Set.of());
    }

    public int day() {
        return day;
    }

    public int wallet() {
        return wallet;
    }

    public Set<Upgrade> owned() {
        return EnumSet.copyOf(owned);
    }

    public boolean owns(Upgrade u) {
        return owned.contains(u);
    }

    /** True if there's anything worth continuing from. */
    public boolean hasStarted() {
        return day > 1 || wallet > 0 || !owned.isEmpty();
    }

    public DayRules rules() {
        return DayRules.forDay(day, owned);
    }

    /** Banks the day's money and advances to the next day if the goal was reached. */
    public void finishDay(DayResult result) {
        wallet += result.earned();
        if (result.reachedGoal()) {
            day++;
        }
    }

    public boolean canAfford(Upgrade u) {
        return !owned.contains(u) && wallet >= u.price();
    }

    /** Buys {@code u} if affordable and not already owned. Returns whether it was bought. */
    public boolean buy(Upgrade u) {
        if (!canAfford(u)) {
            return false;
        }
        wallet -= u.price();
        owned.add(u);
        return true;
    }
}
