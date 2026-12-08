package com.frymaker.game;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.frymaker.audio.Sfx;
import com.frymaker.customers.CustomerQueue;
import com.frymaker.customers.Order;
import com.frymaker.customers.ServeOutcome;
import com.frymaker.entities.BoxSize;
import com.frymaker.entities.CookedFries;
import com.frymaker.entities.Doneness;
import com.frymaker.entities.FryBox;
import com.frymaker.entities.Hand;
import com.frymaker.stations.BoxSlot;
import com.frymaker.stations.CuttingBoard;
import com.frymaker.stations.FryerBasket;
import com.frymaker.stations.PotatoBin;
import com.frymaker.stations.SaltShaker;
import com.frymaker.stations.ServeStation;
import com.frymaker.stations.StationContext;
import com.frymaker.stations.TrashCan;
import com.frymaker.ui.Effect;
import java.awt.Color;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class TutorialTest {

    private static final StationContext QUIET = new StationContext() {
        @Override public void popup(String text, int x, int y, Color color) {}
        @Override public void served(ServeOutcome outcome) {}
        @Override public void play(Sfx sfx) {}
        @Override public void effect(Effect effect, int x, int y) {}
    };

    private final Hand hand = new Hand();
    private final CustomerQueue queue = new CustomerQueue(new Random(1));
    private final PotatoBin bin = new PotatoBin(0, 0);
    private final CuttingBoard board = new CuttingBoard(0, 0);
    private final FryerBasket fryer = new FryerBasket(0, 0);
    private final SaltShaker salt = new SaltShaker(0, 0);
    private final Map<BoxSize, BoxSlot> boxes = new EnumMap<>(BoxSize.class);
    private final TrashCan trash = new TrashCan(0, 0);
    private final ServeStation serve = new ServeStation(0, 0, queue);
    private final Tutorial tutorial;

    TutorialTest() {
        for (BoxSize s : BoxSize.values()) {
            boxes.put(s, new BoxSlot(s, 0, 0));
        }
        queue.setOpen(false);
        tutorial = new Tutorial(hand, queue, bin, board, List.of(fryer), salt, boxes, null, trash, serve);
    }

    @Test
    void walksThroughAWholeOrder() {
        queue.arrive(new Order(BoxSize.LARGE, true));
        assertSame(bin, tutorial.current().target());

        bin.click(hand, QUIET);
        assertSame(board, tutorial.current().target()); // put it on the board
        board.click(hand, QUIET);
        assertTrue(tutorial.current().text().contains("3 more"));
        for (int i = 0; i < 3; i++) {
            board.click(hand, QUIET);
        }
        assertSame(board, tutorial.current().target()); // pick up the fries
        board.click(hand, QUIET);
        assertSame(fryer, tutorial.current().target()); // into the fryer
        fryer.click(hand, QUIET);
        assertTrue(tutorial.current().text().contains("wait"));
        for (int i = 0; i < 7 * 60; i++) {
            fryer.update(1 / 60.0, QUIET);
        }
        assertTrue(tutorial.current().text().contains("Golden"));
        fryer.click(hand, QUIET);
        assertSame(salt, tutorial.current().target()); // the order wants salt
        salt.click(hand, QUIET);
        assertSame(boxes.get(BoxSize.LARGE), tutorial.current().target()); // right box size
        boxes.get(BoxSize.LARGE).click(hand, QUIET);
        assertSame(serve, tutorial.current().target());
    }

    @Test
    void badFriesGoInTheTrash() {
        hand.put(new CookedFries(Doneness.BURNT, false));
        assertSame(trash, tutorial.current().target());
        hand.take();
        hand.put(new FryBox(BoxSize.SMALL, Doneness.SOGGY, false));
        assertSame(trash, tutorial.current().target());
    }
}
