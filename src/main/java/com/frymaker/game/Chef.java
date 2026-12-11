package com.frymaker.game;

import com.frymaker.stations.Station;

/**
 * The player's chef. Clicking a station sends the chef walking to it; the station's
 * action happens when the chef gets there. Clicking somewhere else on the way changes
 * the destination (only the latest click counts).
 */
public final class Chef {

    /** Walking speed in pixels per second. Fast enough that walking never feels like a chore. */
    public static final double WALK_SPEED = 180;
    public static final int WIDTH = 24;

    private final int minX;
    private final int maxX;
    private double x;
    private double targetX;
    private Station pending;

    /** A chef standing at {@code x}, who can walk between {@code minX} and {@code maxX}. */
    public Chef(double x, int minX, int maxX) {
        this.x = x;
        this.targetX = x;
        this.minX = minX;
        this.maxX = maxX;
    }

    /** Head to {@code station} and use it on arrival. */
    public void goTo(Station station) {
        pending = station;
        targetX = Math.clamp(station.centerX() - WIDTH / 2, minX, maxX);
    }

    /**
     * Walks toward the target. Returns the station to use if the chef has just arrived
     * at one (and forgets it), otherwise {@code null}.
     */
    public Station update(double dt) {
        double step = WALK_SPEED * dt;
        if (Math.abs(targetX - x) <= step) {
            x = targetX;
        } else {
            x += Math.signum(targetX - x) * step;
        }
        if (pending != null && !isWalking()) {
            Station arrived = pending;
            pending = null;
            return arrived;
        }
        return null;
    }

    public boolean isWalking() {
        return x != targetX;
    }

    public double x() {
        return x;
    }

    /** The station the chef is on the way to, or {@code null}. */
    public Station destination() {
        return pending;
    }
}
