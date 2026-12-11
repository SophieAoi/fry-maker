package com.frymaker.game;

import com.frymaker.audio.Sfx;
import com.frymaker.customers.Customer;
import com.frymaker.customers.CustomerQueue;
import com.frymaker.customers.Order;
import com.frymaker.customers.ServeOutcome;
import com.frymaker.engine.Game;
import com.frymaker.engine.Input;
import com.frymaker.engine.Scene;
import com.frymaker.entities.BoxSize;
import com.frymaker.entities.Hand;
import com.frymaker.stations.BoxSlot;
import com.frymaker.stations.CuttingBoard;
import com.frymaker.stations.FryerBasket;
import com.frymaker.stations.KetchupBottle;
import com.frymaker.stations.PotatoBin;
import com.frymaker.stations.SaltShaker;
import com.frymaker.stations.ServeStation;
import com.frymaker.stations.Station;
import com.frymaker.stations.StationContext;
import com.frymaker.stations.TrashCan;
import com.frymaker.ui.Art;
import com.frymaker.ui.Button;
import com.frymaker.ui.CustomerArt;
import com.frymaker.ui.Effect;
import com.frymaker.ui.Icons;
import com.frymaker.ui.ItemArt;
import com.frymaker.ui.Palette;
import com.frymaker.ui.Particles;
import com.frymaker.ui.Popups;
import com.frymaker.ui.Text;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The kitchen: customers, stations, the player's hand, the day timer and money.
 *
 * Click a station to interact with it; what happens depends on what you're holding
 * (docs/DESIGN.md §4). Customers line up with orders (§6); hand a box to the one at
 * the bell by clicking SERVE.
 */
public final class GameScene implements Scene, StationContext, CustomerQueue.Listener {

    // Layout (docs/DESIGN.md §7).
    static final int HUD_HEIGHT = 16;
    static final int COUNTER_Y = 80;
    static final int COUNTER_HEIGHT = 8;
    static final int KITCHEN_Y = COUNTER_Y + COUNTER_HEIGHT;
    static final int STATION_Y = 112;
    static final int STATUS_BAR_Y = 164;

    static final double DAY_LENGTH_SECONDS = 180;
    /** No new customers in the last few seconds; there wouldn't be time to serve them. */
    static final double LAST_CALL_SECONDS = 15;

    private static final Color PAUSE_DIM = new Color(0, 0, 0, 170);
    /** The clock ticks audibly for the last few seconds. */
    private static final int TICKING_SECONDS = 10;
    private static final double SHAKE_SECONDS = 0.25;
    private static final int SHAKE_PIXELS = 2;
    /** How fast the money display counts up to the real total, in dollars per second. */
    private static final double MONEY_COUNT_SPEED = 20;

    private final Game game;
    private final DayRules rules;
    private final Random random = new Random();
    private final Hand hand = new Hand();
    private final Popups popups = new Popups();
    private final Particles particles = new Particles(random);
    private final CustomerQueue customers;
    private final ServeStation serveStation;
    private final List<Station> stations = new ArrayList<>();

    private double timeLeft = DAY_LENGTH_SECONDS;
    private double elapsed;
    private int money;
    private int stars = DayResult.MAX_STARS;
    private int served;
    private int refused;
    private int walkouts;
    private boolean paused;
    /** Non-null until the first correct order on a brand-new game. */
    private Tutorial tutorial;
    private final Button resumeButton = Button.centered("RESUME", Game.WIDTH / 2, 84, 110);
    private final Button settingsButton = Button.centered("SETTINGS", Game.WIDTH / 2, 103, 110);
    private final Button quitButton = Button.centered("QUIT TO TITLE", Game.WIDTH / 2, 122, 110);
    /** Always-visible pause button in the top bar, so the menu (and settings) are easy to find. */
    private final Button menuButton = new Button("II", 106, 1, 18, 14);
    private Station hovered;
    /** Money as shown in the HUD; counts up toward {@link #money}. */
    private double shownMoney;
    private double shakeLeft;
    private int lastWholeSecond = (int) DAY_LENGTH_SECONDS;

    /** Plays the day the player's progress is on, with their upgrades. */
    public GameScene(Game game) {
        this.game = game;
        this.rules = game.progress().rules();
        this.customers = new CustomerQueue(random, rules.customers());
        this.serveStation = new ServeStation(232, COUNTER_Y - 18, customers);
        PotatoBin bin = new PotatoBin(8, STATION_Y);
        CuttingBoard board = new CuttingBoard(48, STATION_Y, rules.chopsNeeded());
        List<FryerBasket> fryers = List.of(
                new FryerBasket(98, STATION_Y, rules.cookSpeed()),
                new FryerBasket(140, STATION_Y, rules.cookSpeed()));
        SaltShaker salt = new SaltShaker(186, STATION_Y);
        Map<BoxSize, BoxSlot> boxes = new EnumMap<>(BoxSize.class);
        boxes.put(BoxSize.SMALL, new BoxSlot(BoxSize.SMALL, 214, STATION_Y));
        boxes.put(BoxSize.MEDIUM, new BoxSlot(BoxSize.MEDIUM, 234, STATION_Y));
        boxes.put(BoxSize.LARGE, new BoxSlot(BoxSize.LARGE, 254, STATION_Y));
        TrashCan trash = new TrashCan(284, STATION_Y);
        // On the counter, right of the bell, once bought.
        KetchupBottle ketchup = rules.ketchup() ? new KetchupBottle(284, COUNTER_Y - 22) : null;

        stations.add(bin);
        stations.add(board);
        stations.addAll(fryers);
        stations.add(salt);
        stations.addAll(boxes.values());
        stations.add(trash);
        stations.add(serveStation);
        if (ketchup != null) {
            stations.add(ketchup);
        }

        // Brand-new players get coached through their first order, with nobody losing patience.
        if (!game.progress().hasStarted()) {
            tutorial = new Tutorial(hand, customers, bin, board, fryers, salt, boxes, ketchup, trash, serveStation);
            customers.setPatienceFrozen(true);
        }
    }

    // ---------------------------------------------------------------- update

    @Override
    public void update(double dt) {
        Input in = game.input();

        if (!paused && menuButton.wasClicked(in)) {
            game.audio().play(Sfx.CLICK);
            paused = true;
        } else if (in.wasKeyPressed(KeyEvent.VK_ESCAPE) || in.wasKeyPressed(KeyEvent.VK_P)) {
            paused = !paused;
        } else if (in.wasFocusLost()) {
            paused = true; // switched to another app: don't let customers walk out meanwhile
        }
        if (paused) {
            updatePauseMenu(in);
            return;
        }

        elapsed += dt;
        timeLeft -= dt;
        if (timeLeft <= 0) {
            timeLeft = 0;
            endDay();
            return;
        }
        int wholeSecond = (int) Math.ceil(timeLeft);
        if (wholeSecond != lastWholeSecond) {
            lastWholeSecond = wholeSecond;
            if (wholeSecond <= TICKING_SECONDS) {
                play(Sfx.TICK);
            }
        }

        customers.setOpen(timeLeft > LAST_CALL_SECONDS);
        customers.update(dt, this);
        for (Station s : stations) {
            s.update(dt, this);
            s.updateBump(dt);
        }
        popups.update(dt);
        particles.update(dt);
        shakeLeft = Math.max(0, shakeLeft - dt);
        shownMoney = Math.min(money, shownMoney + MONEY_COUNT_SPEED * dt);

        hovered = in.isMouseInView() ? stationAt(in.mouseX(), in.mouseY()) : null;
        if (hovered != null && in.wasMousePressed(Input.MOUSE_LEFT)) {
            hovered.click(hand, this);
        }
    }

    private void updatePauseMenu(Input in) {
        if (resumeButton.wasClicked(in)) {
            game.audio().play(Sfx.CLICK);
            paused = false;
        } else if (settingsButton.wasClicked(in)) {
            game.audio().play(Sfx.CLICK);
            game.scenes().change(new SettingsScene(game, this)); // comes back here, still paused
        } else if (quitButton.wasClicked(in) || in.wasKeyPressed(KeyEvent.VK_Q)) {
            game.audio().play(Sfx.CLICK);
            game.scenes().change(new TitleScene(game));
        } else if (game.debugMode() && in.wasKeyPressed(KeyEvent.VK_E)) {
            endDay(); // developer shortcut, only with the F3 overlay on
        }
    }

    private Station stationAt(int x, int y) {
        for (Station s : stations) {
            if (s.contains(x, y)) {
                return s;
            }
        }
        return null;
    }

    private void endDay() {
        game.scenes().change(new EndOfDayScene(game,
                new DayResult(rules.day(), money, rules.goal(), served, refused, walkouts, stars)));
    }

    // ---------------------------------------------------------------- StationContext / Listener

    @Override
    public void popup(String text, int x, int y, Color color) {
        popups.add(text, x, y, color);
    }

    @Override
    public void served(ServeOutcome outcome) {
        int cx = outcome.customer().centerX();
        if (outcome.result().isSuccess()) {
            served++;
            if (tutorial != null) {
                tutorial = null;
                customers.setPatienceFrozen(false);
                popups.add("You've got it! Now keep them coming", Game.WIDTH / 2, 100, Palette.YELLOW, Text.MEDIUM);
            }
            money += outcome.payment();
            play(Sfx.CASH);
            particles.spawn(Effect.SPARKLE, serveStation.payPopupX(), serveStation.payPopupY() + 18);
            popups.add(outcome.result().reaction(), cx, CustomerArt.POPUP_Y, Palette.GREEN);
            popups.add("+$" + outcome.payment(), serveStation.payPopupX(), serveStation.payPopupY(),
                    Palette.YELLOW, Text.MEDIUM);
        } else {
            refused++;
            play(Sfx.WRONG);
            shake();
            popups.add(outcome.result().reaction(), cx, CustomerArt.POPUP_Y, Palette.PINK);
        }
    }

    @Override
    public void play(Sfx sfx) {
        game.audio().play(sfx);
    }

    @Override
    public void effect(Effect effect, int x, int y) {
        particles.spawn(effect, x, y);
    }

    @Override
    public void walkedOut(Customer customer) {
        walkouts++;
        stars = Math.max(0, stars - 1);
        play(Sfx.WALKOUT);
        shake();
        popups.add("Too slow!", customer.centerX(), CustomerArt.POPUP_Y, Palette.RED);
    }

    @Override
    public void arrived(Customer customer) {
        play(Sfx.DOOR);
    }

    private void shake() {
        shakeLeft = SHAKE_SECONDS;
    }

    // ---------------------------------------------------------------- rendering

    @Override
    public void render(Graphics2D g) {
        // Everything in the room shakes; the HUD and status bar stay put.
        Graphics2D world = (Graphics2D) g.create();
        if (shakeLeft > 0) {
            g.setColor(Palette.BLACK);
            g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
            world.translate(random.nextInt(-SHAKE_PIXELS, SHAKE_PIXELS + 1),
                    random.nextInt(-SHAKE_PIXELS, SHAKE_PIXELS + 1));
        }
        renderWorld(world);
        world.dispose();

        renderStatusBar(g);
        renderHeldItem(g);
        renderHud(g);
        if (paused) {
            renderPause(g);
        }
    }

    private void renderWorld(Graphics2D g) {
        renderRoom(g);
        renderMenuBoard(g);
        for (Customer c : customers.everyone()) {
            CustomerArt.draw(g, c, elapsed);
        }

        for (Station s : stations) {
            int bump = s.bumpOffset();
            g.translate(0, bump); // squash down a pixel right after a successful click
            s.render(g, elapsed);
            g.translate(0, -bump);
            s.renderLabel(g);
        }
        if (hovered != null) {
            Rectangle r = hovered.bounds();
            g.setColor(Palette.WHITE);
            g.drawRect(r.x - 2, r.y - 2, r.width + 3, r.height + 3);
        }

        if (tutorial != null) {
            // Bouncing arrow over the station the tip is about.
            Rectangle r = tutorial.current().target().bounds();
            int bob = (int) Math.round(Math.abs(Math.sin(elapsed * 5)) * 3);
            Icons.arrowDown(g, r.x + r.width / 2 - 3, r.y - 12 - bob);
        }
        particles.render(g);
        popups.render(g);
    }

    private void renderRoom(Graphics2D g) {
        // Back wall (customers line up in front of it), kitchen floor, then the counter.
        for (int x = 0; x < Game.WIDTH; x += Art.WALL.width()) {
            Art.WALL.draw(g, x, HUD_HEIGHT);
        }
        for (int y = KITCHEN_Y; y < STATUS_BAR_Y; y += Art.FLOOR.height()) {
            for (int x = 0; x < Game.WIDTH; x += Art.FLOOR.width()) {
                Art.FLOOR.draw(g, x, y);
            }
        }
        for (int x = 0; x < Game.WIDTH; x += Art.COUNTER.width()) {
            Art.COUNTER.draw(g, x, COUNTER_Y);
        }
    }

    private void renderMenuBoard(Graphics2D g) {
        int x = 8;
        int y = 22;
        Art.MENU_BOARD.draw(g, x, y);
        Text.drawCentered(g, "MENU", x + 32, y + 6, Palette.YELLOW, null, Text.MEDIUM);
        // Four lines fit if ketchup is on the menu, so tighten the spacing then.
        int spacing = rules.ketchup() ? 8 : 10;
        int row = y + (rules.ketchup() ? 16 : 19);
        for (BoxSize size : BoxSize.values()) {
            menuLine(g, size.letter() + " fries", "$" + size.price(), x, row);
            row += spacing;
        }
        if (rules.ketchup()) {
            menuLine(g, "Ketchup", "$" + Order.KETCHUP_PRICE, x, row);
        }
    }

    private static void menuLine(Graphics2D g, String item, String price, int boardX, int y) {
        Text.draw(g, item, boardX + 7, y, Palette.WHITE, Text.SMALL);
        Text.draw(g, price, boardX + 57 - Text.width(g, price, Text.SMALL), y, Palette.YELLOW, Text.SMALL);
    }

    private void renderStatusBar(Graphics2D g) {
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(0, STATUS_BAR_Y, Game.WIDTH, Game.HEIGHT - STATUS_BAR_Y);
        if (tutorial != null) {
            Text.draw(g, "TIP: " + tutorial.current().text(), 6, STATUS_BAR_Y + 5, Palette.YELLOW, Text.SMALL);
            return;
        }
        String text = hand.isEmpty()
                ? "Hands empty - click the BIN for a potato"
                : "Holding: " + hand.held().describe();
        Text.draw(g, text, 6, STATUS_BAR_Y + 5, hand.isEmpty() ? Palette.LAVENDER : Palette.WHITE, Text.SMALL);
        String menuHint = "ESC menu";
        Text.draw(g, menuHint, Game.WIDTH - Text.width(g, menuHint, Text.SMALL) - 6, STATUS_BAR_Y + 5,
                Palette.LAVENDER, Text.SMALL);
    }

    private void renderHeldItem(Graphics2D g) {
        Input in = game.input();
        if (hand.isEmpty() || !in.isMouseInView()) {
            return;
        }
        int x = in.mouseX() - ItemArt.SIZE / 2;
        int y = in.mouseY() - ItemArt.SIZE + 2;
        // Shadow under the cursor makes the item read as "carried".
        g.setColor(Palette.DARK_NAVY);
        g.fillOval(x + 3, in.mouseY() + 2, 10, 3);
        ItemArt.draw(g, hand.held(), x, y);
    }

    private void renderHud(Graphics2D g) {
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(0, 0, Game.WIDTH, HUD_HEIGHT);
        g.setColor(Palette.BLACK);
        g.fillRect(0, HUD_HEIGHT - 1, Game.WIDTH, 1);

        // Text cap height is 7px, so y=4 centers it in the 16px bar.
        Text.drawShadowed(g, "$" + (int) shownMoney, 6, 4, Palette.YELLOW, Palette.BLACK, Text.MEDIUM);
        Text.draw(g, "GOAL $" + rules.goal(), 40, 4, Palette.LAVENDER, Text.SMALL);
        menuButton.render(g, game.input());
        Text.drawCentered(g, "DAY " + rules.day(), Game.WIDTH / 2, 4, Palette.WHITE, Palette.BLACK, Text.MEDIUM);

        int secs = (int) Math.ceil(timeLeft);
        String clock = String.format("%d:%02d", secs / 60, secs % 60);
        Color clockColor = timeLeft <= 30 && (int) (timeLeft * 4) % 2 == 0 ? Palette.RED : Palette.WHITE;
        int clockX = Game.WIDTH - Text.width(g, clock, Text.MEDIUM) - 6;
        Text.drawShadowed(g, clock, clockX, 4, clockColor, Palette.BLACK, Text.MEDIUM);

        // Reputation stars, left of the clock.
        for (int i = 0; i < DayResult.MAX_STARS; i++) {
            Icons.star(g, clockX - 32 + i * 9, 4, i < stars);
        }
    }

    private void renderPause(Graphics2D g) {
        g.setColor(PAUSE_DIM);
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
        // A panel behind the menu so it doesn't fight with the kitchen behind it.
        g.setColor(Palette.BLACK);
        g.fillRect(Game.WIDTH / 2 - 70, 40, 140, 118);
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(Game.WIDTH / 2 - 69, 41, 138, 116);
        Text.drawCentered(g, "PAUSED", Game.WIDTH / 2, 50, Palette.YELLOW, Palette.RED, Text.LARGE);
        resumeButton.render(g, game.input());
        settingsButton.render(g, game.input());
        quitButton.render(g, game.input());
        String hint = game.debugMode() ? "ESC resume   E end day (debug)" : "ESC resume";
        Text.drawCentered(g, hint, Game.WIDTH / 2, 144, Palette.LAVENDER, Palette.BLACK, Text.SMALL);
    }
}
