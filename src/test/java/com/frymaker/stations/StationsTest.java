package com.frymaker.stations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.frymaker.audio.Sfx;
import com.frymaker.customers.CustomerQueue;
import com.frymaker.customers.Order;
import com.frymaker.customers.ServeResult;
import com.frymaker.entities.BoxSize;
import com.frymaker.entities.CookedFries;
import com.frymaker.entities.CutFries;
import com.frymaker.entities.Doneness;
import com.frymaker.entities.FryBox;
import com.frymaker.entities.Hand;
import com.frymaker.entities.Potato;
import com.frymaker.ui.Effect;
import java.util.Random;
import org.junit.jupiter.api.Test;

class StationsTest {

    private static final double TICK = 1 / 60.0;

    private final Hand hand = new Hand();
    private final RecordingContext ctx = new RecordingContext();

    private static void fryFor(FryerBasket fryer, double seconds, StationContext ctx) {
        for (int i = 0; i < Math.round(seconds / TICK); i++) {
            fryer.update(TICK, ctx);
        }
    }

    /** A closed queue (no random arrivals) with one customer already standing at the bell. */
    private static CustomerQueue queueWithCustomer(Order order) {
        CustomerQueue queue = new CustomerQueue(new Random(1));
        queue.setOpen(false);
        queue.arrive(order);
        for (int i = 0; i < 10 * 60; i++) {
            queue.update(TICK, c -> {});
        }
        return queue;
    }

    // ---------------------------------------------------------------- full flow

    @Test
    void potatoToMoney() {
        PotatoBin bin = new PotatoBin(0, 0);
        CuttingBoard board = new CuttingBoard(0, 0);
        FryerBasket fryer = new FryerBasket(0, 0);
        SaltShaker salt = new SaltShaker(0, 0);
        BoxSlot medium = new BoxSlot(BoxSize.MEDIUM, 0, 0);
        CustomerQueue queue = queueWithCustomer(new Order(BoxSize.MEDIUM, true));
        ServeStation serve = new ServeStation(0, 0, queue);

        bin.click(hand, ctx);
        assertInstanceOf(Potato.class, hand.held());

        board.click(hand, ctx); // place
        for (int i = 0; i < CuttingBoard.CHOPS_NEEDED; i++) {
            board.click(hand, ctx); // chop
        }
        board.click(hand, ctx); // pick up
        assertInstanceOf(CutFries.class, hand.held());

        fryer.click(hand, ctx);
        fryFor(fryer, 7, ctx);
        fryer.click(hand, ctx);
        assertEquals(new CookedFries(Doneness.GOLDEN, false), hand.held());

        salt.click(hand, ctx);
        medium.click(hand, ctx);
        assertEquals(new FryBox(BoxSize.MEDIUM, Doneness.GOLDEN, true), hand.held());

        serve.click(hand, ctx);
        assertTrue(hand.isEmpty());
        assertEquals(ServeResult.PERFECT, ctx.outcomes.getFirst().result());
        // Price plus a tip; the customer waited ~10 s of 30, so the tip is $1.
        assertEquals(BoxSize.MEDIUM.price() + 1, ctx.earned);
    }

    // ---------------------------------------------------------------- bin

    @Test
    void binGivesPotatoAndTakesItBack() {
        PotatoBin bin = new PotatoBin(0, 0);
        bin.click(hand, ctx);
        assertInstanceOf(Potato.class, hand.held());
        bin.click(hand, ctx);
        assertTrue(hand.isEmpty());
    }

    @Test
    void binRefusesWhenHoldingSomethingElse() {
        hand.put(new CutFries());
        new PotatoBin(0, 0).click(hand, ctx);
        assertInstanceOf(CutFries.class, hand.held());
        assertEquals("Hands full", ctx.lastPopup());
    }

    // ---------------------------------------------------------------- board

    @Test
    void boardNeedsExactlyThreeChops() {
        CuttingBoard board = new CuttingBoard(0, 0);
        hand.put(new Potato());
        board.click(hand, ctx);
        board.click(hand, ctx);
        board.click(hand, ctx);
        assertInstanceOf(Potato.class, board.onBoard());
        assertEquals(2, board.chops());
        board.click(hand, ctx);
        assertInstanceOf(CutFries.class, board.onBoard());
    }

    @Test
    void cannotChopWithFullHands() {
        CuttingBoard board = new CuttingBoard(0, 0);
        hand.put(new Potato());
        board.click(hand, ctx);
        hand.put(new Potato());
        board.click(hand, ctx);
        assertEquals(0, board.chops());
        assertEquals("Hands full", ctx.lastPopup());
    }

    @Test
    void boardRejectsNonPotatoes() {
        CuttingBoard board = new CuttingBoard(0, 0);
        hand.put(new CookedFries(Doneness.GOLDEN, false));
        board.click(hand, ctx);
        assertNull(board.onBoard());
        assertFalse(hand.isEmpty());
    }

    // ---------------------------------------------------------------- fryer

    @Test
    void fryerDonenessDependsOnTime() {
        assertEquals(Doneness.SOGGY, fryAndTake(3));
        assertEquals(Doneness.GOLDEN, fryAndTake(7));
        assertEquals(Doneness.BURNT, fryAndTake(11));
    }

    private Doneness fryAndTake(double seconds) {
        Hand h = new Hand();
        FryerBasket fryer = new FryerBasket(0, 0);
        h.put(new CutFries());
        fryer.click(h, ctx);
        fryFor(fryer, seconds, ctx);
        fryer.click(h, ctx);
        assertFalse(fryer.isFrying());
        return ((CookedFries) h.held()).doneness();
    }

    @Test
    void fryerAnnouncesEachStageOnce() {
        FryerBasket fryer = new FryerBasket(0, 0);
        hand.put(new CutFries());
        fryer.click(hand, ctx);
        ctx.popups.clear();
        ctx.sounds.clear();
        fryFor(fryer, 12, ctx);
        assertEquals(java.util.List.of("Golden!", "Hurry!", "Burnt!"), ctx.popups);
        assertEquals(java.util.List.of(Sfx.DING, Sfx.WARN, Sfx.BURNT), ctx.sounds);
    }

    @Test
    void fryingSizzlesSplashesAndSteams() {
        FryerBasket fryer = new FryerBasket(0, 0);
        hand.put(new CutFries());
        fryer.click(hand, ctx);
        assertEquals(java.util.List.of(Sfx.SIZZLE), ctx.sounds);
        assertTrue(ctx.effects.contains(Effect.OIL_SPLASH));
        fryFor(fryer, 2, ctx);
        assertTrue(ctx.effects.contains(Effect.STEAM));
    }

    @Test
    void choppingMakesNoiseAndBits() {
        CuttingBoard board = new CuttingBoard(0, 0);
        hand.put(new Potato());
        board.click(hand, ctx);
        board.click(hand, ctx);
        assertEquals(Sfx.CHOP, ctx.sounds.getLast());
        assertTrue(ctx.effects.contains(Effect.CHOP_BITS));
    }

    @Test
    void mistakesPlayTheErrorBlip() {
        new TrashCan(0, 0).click(hand, ctx); // nothing to toss
        assertEquals(java.util.List.of(Sfx.ERROR), ctx.sounds);
    }

    @Test
    void successfulClicksBumpTheStation() {
        PotatoBin bin = new PotatoBin(0, 0);
        assertEquals(0, bin.bumpOffset());
        bin.click(hand, ctx);
        assertEquals(1, bin.bumpOffset());
        bin.updateBump(0.2);
        assertEquals(0, bin.bumpOffset());
    }

    @Test
    void fryerOnlyAcceptsCutFries() {
        FryerBasket fryer = new FryerBasket(0, 0);
        hand.put(new Potato());
        fryer.click(hand, ctx);
        assertFalse(fryer.isFrying());
        assertInstanceOf(Potato.class, hand.held());
    }

    @Test
    void idleFryerDoesNotCook() {
        FryerBasket fryer = new FryerBasket(0, 0);
        fryFor(fryer, 5, ctx);
        assertEquals(0, fryer.timeInOil());
    }

    // ---------------------------------------------------------------- salt

    @Test
    void saltOnlyGoldenUnsaltedFries() {
        SaltShaker salt = new SaltShaker(0, 0);

        hand.put(new CookedFries(Doneness.SOGGY, false));
        salt.click(hand, ctx);
        assertEquals(new CookedFries(Doneness.SOGGY, false), hand.held());

        hand.take();
        hand.put(new CookedFries(Doneness.GOLDEN, false));
        salt.click(hand, ctx);
        assertEquals(new CookedFries(Doneness.GOLDEN, true), hand.held());

        salt.click(hand, ctx);
        assertEquals("Already salted", ctx.lastPopup());
    }

    // ---------------------------------------------------------------- box

    @Test
    void boxKeepsDonenessAndSalt() {
        hand.put(new CookedFries(Doneness.BURNT, false));
        new BoxSlot(BoxSize.LARGE, 0, 0).click(hand, ctx);
        assertEquals(new FryBox(BoxSize.LARGE, Doneness.BURNT, false), hand.held());
    }

    @Test
    void cannotBoxRawItems() {
        hand.put(new CutFries());
        new BoxSlot(BoxSize.SMALL, 0, 0).click(hand, ctx);
        assertInstanceOf(CutFries.class, hand.held());
    }

    // ---------------------------------------------------------------- serve

    @Test
    void serveRejectsBadFriesWithoutPaying() {
        ServeStation serve = new ServeStation(0, 0, queueWithCustomer(new Order(BoxSize.LARGE, false)));
        hand.put(new FryBox(BoxSize.LARGE, Doneness.BURNT, false));
        serve.click(hand, ctx);
        assertTrue(hand.isEmpty());
        assertEquals(ServeResult.BURNT, ctx.outcomes.getFirst().result());
        assertEquals(0, ctx.earned);
    }

    @Test
    void serveNeedsABox() {
        hand.put(new CookedFries(Doneness.GOLDEN, true));
        new ServeStation(0, 0, queueWithCustomer(new Order(BoxSize.SMALL, true))).click(hand, ctx);
        assertFalse(hand.isEmpty());
        assertTrue(ctx.outcomes.isEmpty());
    }

    @Test
    void serveKeepsTheBoxWhenNobodyIsWaiting() {
        CustomerQueue empty = new CustomerQueue(new Random(1));
        empty.setOpen(false);
        hand.put(new FryBox(BoxSize.SMALL, Doneness.GOLDEN, false));
        new ServeStation(0, 0, empty).click(hand, ctx);
        assertFalse(hand.isEmpty());
        assertEquals("No one's waiting", ctx.lastPopup());
    }

    // ---------------------------------------------------------------- ketchup & upgrades

    @Test
    void ketchupGoesOnBoxesOnly() {
        KetchupBottle bottle = new KetchupBottle(0, 0);
        hand.put(new CookedFries(Doneness.GOLDEN, false));
        bottle.click(hand, ctx);
        assertEquals("Box it first", ctx.lastPopup());

        hand.take();
        hand.put(new FryBox(BoxSize.MEDIUM, Doneness.GOLDEN, true));
        bottle.click(hand, ctx);
        assertEquals(new FryBox(BoxSize.MEDIUM, Doneness.GOLDEN, true, true), hand.held());
        assertEquals(Sfx.SQUIRT, ctx.sounds.getLast());

        bottle.click(hand, ctx);
        assertEquals("Already has ketchup", ctx.lastPopup());
    }

    @Test
    void sharpKnifeNeedsFewerChops() {
        CuttingBoard board = new CuttingBoard(0, 0, 2);
        hand.put(new Potato());
        board.click(hand, ctx);
        board.click(hand, ctx);
        board.click(hand, ctx);
        assertInstanceOf(CutFries.class, board.onBoard());
    }

    @Test
    void hotOilCooksFaster() {
        FryerBasket fryer = new FryerBasket(0, 0, 1.25);
        hand.put(new CutFries());
        fryer.click(hand, ctx);
        fryFor(fryer, 5, ctx); // 5 s at 1.25x = 6.25 s of cooking
        assertEquals(Doneness.GOLDEN, fryer.doneness());
    }

    // ---------------------------------------------------------------- trash

    @Test
    void trashEmptiesHand() {
        hand.put(new FryBox(BoxSize.SMALL, Doneness.SOGGY, false));
        new TrashCan(0, 0).click(hand, ctx);
        assertTrue(hand.isEmpty());
    }
}
