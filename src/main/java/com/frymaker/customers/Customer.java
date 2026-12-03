package com.frymaker.customers;

/**
 * One customer: their order, how patient they still are, and where they're standing.
 * Position is only X (customers walk along the counter); {@link CustomerQueue} decides
 * where each one should stand.
 */
public final class Customer {

    public enum State { WAITING, LEAVING_HAPPY, LEAVING_ANGRY }

    /** Walking speed in virtual pixels per second. */
    public static final double WALK_SPEED = 60;
    /** Max tip, paid in full when served with a full patience bar. */
    public static final int MAX_TIP = 2;
    /** Customer sprite width in virtual pixels. */
    public static final int WIDTH = 24;

    private final Order order;
    private final double maxPatience;
    private final int look;
    private double patience;
    private double x;
    private double targetX;
    private State state = State.WAITING;

    Customer(Order order, double patience, double x, double targetX, int look) {
        this.order = order;
        this.maxPatience = patience;
        this.patience = patience;
        this.x = x;
        this.targetX = targetX;
        this.look = look;
    }

    void update(double dt) {
        double step = WALK_SPEED * dt;
        if (Math.abs(targetX - x) <= step) {
            x = targetX;
        } else {
            x += Math.signum(targetX - x) * step;
        }
        if (state == State.WAITING) {
            patience = Math.max(0, patience - dt);
        }
    }

    void walkTo(double newTargetX) {
        targetX = newTargetX;
    }

    void leave(boolean happy, double exitX) {
        state = happy ? State.LEAVING_HAPPY : State.LEAVING_ANGRY;
        targetX = exitX;
    }

    public Order order() {
        return order;
    }

    public State state() {
        return state;
    }

    public boolean isWaiting() {
        return state == State.WAITING;
    }

    public double x() {
        return x;
    }

    public int centerX() {
        return (int) Math.round(x) + WIDTH / 2;
    }

    public boolean isWalking() {
        return x != targetX;
    }

    /** True once a waiting customer has reached their spot in line. */
    public boolean hasArrived() {
        return state == State.WAITING && !isWalking();
    }

    public double patience() {
        return patience;
    }

    /** 1.0 = just arrived, 0.0 = about to storm off. */
    public double patienceFraction() {
        return patience / maxPatience;
    }

    public boolean isOutOfPatience() {
        return patience <= 0;
    }

    /** $0 to {@link #MAX_TIP}, scaled by remaining patience (docs/DESIGN.md §6). */
    public int tip() {
        return (int) Math.round(MAX_TIP * patienceFraction());
    }

    /** Random number that picks this customer's colors; meaningless to game logic. */
    public int look() {
        return look;
    }
}
