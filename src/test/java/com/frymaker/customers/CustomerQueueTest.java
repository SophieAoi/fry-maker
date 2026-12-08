package com.frymaker.customers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.frymaker.entities.BoxSize;
import com.frymaker.entities.Doneness;
import com.frymaker.entities.FryBox;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class CustomerQueueTest {

    private static final double TICK = 1 / 60.0;

    private final List<Customer> walkouts = new ArrayList<>();

    private void run(CustomerQueue queue, double seconds) {
        for (int i = 0; i < Math.round(seconds / TICK); i++) {
            queue.update(TICK, walkouts::add);
        }
    }

    private static CustomerQueue closedQueue() {
        CustomerQueue q = new CustomerQueue(new Random(42));
        q.setOpen(false);
        return q;
    }

    @Test
    void firstCustomerArrivesAfterTwoSeconds() {
        CustomerQueue q = new CustomerQueue(new Random(42));
        run(q, 1.9);
        assertEquals(0, q.waitingCount());
        run(q, 0.2);
        assertEquals(1, q.waitingCount());
    }

    @Test
    void lineNeverExceedsThree() {
        CustomerQueue q = new CustomerQueue(new Random(42));
        int most = 0;
        for (int i = 0; i < 180 * 60; i++) { // a whole day, nobody served
            q.update(TICK, walkouts::add);
            most = Math.max(most, q.waitingCount());
        }
        assertTrue(most <= CustomerQueue.MAX_WAITING);
        assertFalse(walkouts.isEmpty());
    }

    @Test
    void arrivingIntoAFullLineIsAnError() {
        CustomerQueue q = closedQueue();
        for (int i = 0; i < CustomerQueue.MAX_WAITING; i++) {
            q.arrive(new Order(BoxSize.SMALL, false));
        }
        assertThrows(IllegalStateException.class, () -> q.arrive(new Order(BoxSize.SMALL, false)));
    }

    @Test
    void arrivalsAreTwelveToEighteenSecondsApart() {
        CustomerQueue q = new CustomerQueue(new Random(7));
        run(q, CustomerQueue.FIRST_ARRIVAL_SECONDS + 0.05);
        assertEquals(1, q.waitingCount());
        run(q, QueueRules.DEFAULT.minArrivalGap() - 0.1);
        assertEquals(1, q.waitingCount());
        run(q, QueueRules.DEFAULT.maxArrivalGap() - QueueRules.DEFAULT.minArrivalGap() + 0.2);
        assertEquals(2, q.waitingCount());
    }

    @Test
    void listenerHearsAboutArrivals() {
        CustomerQueue q = new CustomerQueue(new Random(42));
        List<Customer> arrivals = new ArrayList<>();
        CustomerQueue.Listener listener = new CustomerQueue.Listener() {
            @Override public void walkedOut(Customer c) {}
            @Override public void arrived(Customer c) { arrivals.add(c); }
        };
        for (int i = 0; i < 3 * 60; i++) {
            q.update(TICK, listener);
        }
        assertEquals(1, arrivals.size());
    }

    @Test
    void frozenPatienceStopsWalkouts() {
        CustomerQueue q = closedQueue();
        q.setPatienceFrozen(true);
        q.arrive(new Order(BoxSize.MEDIUM, true));
        run(q, 120);
        assertTrue(walkouts.isEmpty());
        assertEquals(1.0, q.front().patienceFraction());
        q.setPatienceFrozen(false);
        run(q, QueueRules.DEFAULT.patienceSeconds() + 0.1);
        assertEquals(1, walkouts.size());
    }

    @Test
    void closedQueueGetsNoArrivals() {
        CustomerQueue q = closedQueue();
        run(q, 60);
        assertEquals(0, q.waitingCount());
    }

    @Test
    void customerMustReachTheBellBeforeBeingServed() {
        CustomerQueue q = closedQueue();
        Customer c = q.arrive(new Order(BoxSize.SMALL, false));
        assertNull(q.front()); // still walking in
        run(q, 5);
        assertSame(c, q.front());
    }

    @Test
    void perfectServePaysPriceAndTip() {
        CustomerQueue q = closedQueue();
        q.arrive(new Order(BoxSize.LARGE, true));
        run(q, 5);
        ServeOutcome out = q.serve(new FryBox(BoxSize.LARGE, Doneness.GOLDEN, true));
        assertEquals(ServeResult.PERFECT, out.result());
        // 25 of 30 s patience left -> tip rounds to $2.
        assertEquals(BoxSize.LARGE.price() + 2, out.payment());
        assertEquals(Customer.State.LEAVING_HAPPY, out.customer().state());
        assertEquals(0, q.waitingCount());
    }

    @Test
    void tipShrinksWithPatience() {
        CustomerQueue q = closedQueue();
        q.arrive(new Order(BoxSize.SMALL, false));
        run(q, 26); // ~4 s left of 30
        ServeOutcome out = q.serve(new FryBox(BoxSize.SMALL, Doneness.GOLDEN, false));
        assertEquals(BoxSize.SMALL.price(), out.payment());
    }

    @Test
    void wrongOrderPaysNothingAndCustomerLeavesAngry() {
        CustomerQueue q = closedQueue();
        q.arrive(new Order(BoxSize.SMALL, false));
        run(q, 5);
        ServeOutcome out = q.serve(new FryBox(BoxSize.LARGE, Doneness.GOLDEN, false));
        assertEquals(ServeResult.WRONG_SIZE, out.result());
        assertEquals(0, out.payment());
        assertEquals(Customer.State.LEAVING_ANGRY, out.customer().state());
    }

    @Test
    void customersWalkOutWhenPatienceRunsOut() {
        CustomerQueue q = closedQueue();
        Customer c = q.arrive(new Order(BoxSize.MEDIUM, true));
        run(q, QueueRules.DEFAULT.patienceSeconds() + 0.1);
        assertEquals(List.of(c), walkouts);
        assertEquals(0, q.waitingCount());
        assertFalse(c.isWaiting());
    }

    @Test
    void lineStepsForwardAfterServing() {
        CustomerQueue q = closedQueue();
        q.arrive(new Order(BoxSize.SMALL, false));
        Customer second = q.arrive(new Order(BoxSize.MEDIUM, false));
        run(q, 5);
        q.serve(new FryBox(BoxSize.SMALL, Doneness.GOLDEN, false));
        assertNull(q.front()); // second is walking up to the bell
        run(q, 1);
        assertSame(second, q.front());
    }

    @Test
    void leavingCustomersDisappearOnceOffScreen() {
        CustomerQueue q = closedQueue();
        q.arrive(new Order(BoxSize.SMALL, false));
        run(q, 5);
        q.serve(new FryBox(BoxSize.SMALL, Doneness.GOLDEN, false));
        assertEquals(1, q.everyone().size());
        run(q, 5);
        assertTrue(q.everyone().isEmpty());
    }

    @Test
    void servingAnEmptyCounterIsAnError() {
        assertThrows(IllegalStateException.class,
                () -> closedQueue().serve(new FryBox(BoxSize.SMALL, Doneness.GOLDEN, false)));
        assertNotNull(new CustomerQueue(new Random()).everyone());
    }
}
