package com.frymaker.game;

import com.frymaker.customers.CustomerQueue;
import com.frymaker.customers.Order;
import com.frymaker.entities.BoxSize;
import com.frymaker.entities.CookedFries;
import com.frymaker.entities.CutFries;
import com.frymaker.entities.Doneness;
import com.frymaker.entities.FryBox;
import com.frymaker.entities.Hand;
import com.frymaker.entities.Item;
import com.frymaker.entities.Potato;
import com.frymaker.stations.BoxSlot;
import com.frymaker.stations.CuttingBoard;
import com.frymaker.stations.FryerBasket;
import com.frymaker.stations.KetchupBottle;
import com.frymaker.stations.PotatoBin;
import com.frymaker.stations.SaltShaker;
import com.frymaker.stations.ServeStation;
import com.frymaker.stations.Station;
import com.frymaker.stations.TrashCan;
import java.util.List;
import java.util.Map;

/**
 * First-day coaching: works out the single next thing to do from what's on screen
 * (what you're holding, the board, the fryers, the next order) and points at it.
 *
 * It doesn't follow a script, so it never gets "stuck" if the player does things out of order.
 */
public final class Tutorial {

    /** One instruction and the station it's about. */
    public record Hint(String text, Station target) {}

    private final Hand hand;
    private final CustomerQueue customers;
    private final PotatoBin bin;
    private final CuttingBoard board;
    private final List<FryerBasket> fryers;
    private final SaltShaker salt;
    private final Map<BoxSize, BoxSlot> boxes;
    private final KetchupBottle ketchup; // null until unlocked
    private final TrashCan trash;
    private final ServeStation serve;

    public Tutorial(Hand hand, CustomerQueue customers, PotatoBin bin, CuttingBoard board, List<FryerBasket> fryers,
                    SaltShaker salt, Map<BoxSize, BoxSlot> boxes, KetchupBottle ketchup, TrashCan trash,
                    ServeStation serve) {
        this.hand = hand;
        this.customers = customers;
        this.bin = bin;
        this.board = board;
        this.fryers = fryers;
        this.salt = salt;
        this.boxes = boxes;
        this.ketchup = ketchup;
        this.trash = trash;
        this.serve = serve;
    }

    public Hint current() {
        Order order = customers.nextOrder();
        Item held = hand.held();
        return switch (held) {
            case null -> emptyHanded();
            case Potato p -> board.onBoard() == null
                    ? new Hint("Put the potato on the BOARD", board)
                    : new Hint("The board is busy. Put the potato back in the BIN", bin);
            case CutFries c -> freeFryer() != null
                    ? new Hint("Drop the fries in a FRYER", freeFryer())
                    : new Hint("Both fryers are busy. Wait for one", fryers.getFirst());
            case CookedFries f -> cooked(f, order);
            case FryBox b -> boxed(b, order);
        };
    }

    private Hint emptyHanded() {
        for (FryerBasket f : fryers) {
            if (f.isFrying() && f.doneness() == Doneness.GOLDEN) {
                return new Hint("Golden! Click the FRYER to take them out", f);
            }
            if (f.isFrying() && f.doneness() == Doneness.BURNT) {
                return new Hint("Burnt! Take them out and toss them", f);
            }
        }
        if (board.onBoard() instanceof CutFries) {
            return new Hint("Click the BOARD to pick up the fries", board);
        }
        if (board.onBoard() instanceof Potato) {
            int left = board.chopsNeeded() - board.chops();
            return new Hint("Click the BOARD to chop (" + left + " more)", board);
        }
        for (FryerBasket f : fryers) {
            if (f.isFrying()) {
                return new Hint("Frying... wait for the green part of the bar", f);
            }
        }
        return new Hint("Click the BIN to grab a potato", bin);
    }

    private Hint cooked(CookedFries f, Order order) {
        if (f.doneness() != Doneness.GOLDEN) {
            return new Hint(f.doneness().label() + " fries won't sell. Click the TRASH", trash);
        }
        if (order != null && order.salted() && !f.salted()) {
            return new Hint("The bubble shows a salt shaker: click SALT", salt);
        }
        if (order == null) {
            return new Hint("Pick a box size (a customer is coming)", boxes.get(BoxSize.MEDIUM));
        }
        return new Hint("They want size " + order.size().letter() + ": click the " + order.size().letter() + " box",
                boxes.get(order.size()));
    }

    private Hint boxed(FryBox b, Order order) {
        if (b.doneness() != Doneness.GOLDEN) {
            return new Hint("Those won't sell. Click the TRASH", trash);
        }
        if (order != null && order.ketchup() && !b.ketchup() && ketchup != null) {
            return new Hint("They want ketchup: click the bottle", ketchup);
        }
        if (customers.front() == null) {
            return new Hint("Wait for the customer to reach the bell", serve);
        }
        return new Hint("Click SERVE to hand it over!", serve);
    }

    private FryerBasket freeFryer() {
        for (FryerBasket f : fryers) {
            if (!f.isFrying()) {
                return f;
            }
        }
        return null;
    }
}
