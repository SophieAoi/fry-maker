package com.frymaker.game;

/** End-of-day numbers, shown on the results screen. */
public record DayResult(int day, int earned, int goal, int served, int refused, int walkouts, int stars) {

    public static final int MAX_STARS = 3;

    public boolean reachedGoal() {
        return earned >= goal;
    }
}
