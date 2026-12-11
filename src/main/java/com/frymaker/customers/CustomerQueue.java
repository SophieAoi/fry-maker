package com.frymaker.customers;

import com.frymaker.entities.FryBox;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * The line of customers at the counter.
 *
 * Customers come in through the front door on the left, stand in one of {@link #MAX_WAITING}
 * spots (the front spot is at the pass, next to the service bell), and walk back out the
 * door when served or when their patience runs out. Everyone behind steps forward when
 * the front leaves.
 */
public final class CustomerQueue {

    public static final int MAX_WAITING = 3;
    public static final double FIRST_ARRIVAL_SECONDS = 2;

    /** X of each spot in line, front first (the front spot is at the pass). 32px apart so bubbles don't overlap. */
    static final int[] SPOT_X = {104, 72, 40};
    /** Customers come in through the front door on the left, and leave the same way. */
    static final int ENTRY_X = 4;
    static final int EXIT_X = 4;

    /** Notified when customers come and go on their own. */
    public interface Listener {
        /** A customer gave up waiting. */
        void walkedOut(Customer customer);

        /** A new customer walked in. */
        default void arrived(Customer customer) {}
    }

    private final RandomGenerator random;
    private final QueueRules rules;
    private final List<Customer> waiting = new ArrayList<>();
    private final List<Customer> leaving = new ArrayList<>();
    private double untilNextArrival = FIRST_ARRIVAL_SECONDS;
    private boolean open = true;
    private boolean patienceFrozen;

    /** A queue with day-1 rules. */
    public CustomerQueue(RandomGenerator random) {
        this(random, QueueRules.DEFAULT);
    }

    public CustomerQueue(RandomGenerator random, QueueRules rules) {
        this.random = random;
        this.rules = rules;
    }

    public QueueRules rules() {
        return rules;
    }

    /** While frozen, nobody loses patience (used by the tutorial). */
    public void setPatienceFrozen(boolean frozen) {
        this.patienceFrozen = frozen;
    }

    /** When closed, nobody new arrives (used near the end of the day). */
    public void setOpen(boolean open) {
        this.open = open;
    }

    public void update(double dt, Listener listener) {
        if (open && waiting.size() < MAX_WAITING) {
            untilNextArrival -= dt;
            if (untilNextArrival <= 0) {
                listener.arrived(arrive(Order.random(random, rules.ketchupChance())));
                untilNextArrival = rules.minArrivalGap()
                        + random.nextDouble() * (rules.maxArrivalGap() - rules.minArrivalGap());
            }
        }

        for (int i = 0; i < waiting.size(); i++) {
            Customer c = waiting.get(i);
            c.walkTo(SPOT_X[i]);
            c.update(dt, !patienceFrozen);
        }
        for (int i = waiting.size() - 1; i >= 0; i--) {
            Customer c = waiting.get(i);
            if (c.isOutOfPatience()) {
                waiting.remove(i);
                c.leave(false, EXIT_X);
                leaving.add(c);
                listener.walkedOut(c);
            }
        }

        for (Customer c : leaving) {
            c.update(dt, false);
        }
        leaving.removeIf(c -> !c.isWalking());
    }

    /** Adds a customer with a specific order at the back of the line. Public for tests and tutorials. */
    public Customer arrive(Order order) {
        if (waiting.size() >= MAX_WAITING) {
            throw new IllegalStateException("Line is full");
        }
        Customer c = new Customer(order, rules.patienceSeconds(), rules.maxTip(), ENTRY_X, SPOT_X[waiting.size()], random.nextInt(1 << 16));
        waiting.add(c);
        return c;
    }

    /** The order of whoever is first in line (even if still walking up), or {@code null}. */
    public Order nextOrder() {
        return waiting.isEmpty() ? null : waiting.getFirst().order();
    }

    /** The customer at the bell, ready to be served, or {@code null}. */
    public Customer front() {
        if (waiting.isEmpty()) {
            return null;
        }
        Customer c = waiting.getFirst();
        // Must actually be standing at the bell, not still in their old spot further back.
        return c.hasArrived() && c.x() == SPOT_X[0] ? c : null;
    }

    /** Hands {@code box} to the front customer, who then leaves. Requires {@link #front()} != null. */
    public ServeOutcome serve(FryBox box) {
        Customer c = front();
        if (c == null) {
            throw new IllegalStateException("Nobody at the counter");
        }
        ServeResult result = c.order().check(box);
        int payment = result.isSuccess() ? c.order().price() + c.tip() : 0;
        waiting.removeFirst();
        c.leave(result.isSuccess(), EXIT_X);
        leaving.add(c);
        return new ServeOutcome(c, result, payment);
    }

    public int waitingCount() {
        return waiting.size();
    }

    /** Everyone on screen, for drawing. Leaving customers first so the line draws on top. */
    public List<Customer> everyone() {
        List<Customer> all = new ArrayList<>(leaving);
        all.addAll(waiting);
        return Collections.unmodifiableList(all);
    }
}
