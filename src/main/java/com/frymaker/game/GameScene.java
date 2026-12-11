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
import com.frymaker.ui.Diner;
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
 * A day at the diner, seen from the side: the dining room on the left (customers come in
 * through the front door and line up at the pass), the kitchen on the right, where the
 * chef (the player) walks between stations.
 *
 * Click a station and the chef walks over and uses it; what happens depends on what
 * you're holding (docs/DESIGN.md §4). Hand a box to the customer at the pass by clicking SERVE.
 */
public final class GameScene implements Scene, StationContext, CustomerQueue.Listener {

    // Layout (docs/DESIGN.md §7): dining room | pass | kitchen, all on one floor line.
    static final int HUD_HEIGHT = 16;
    static final int STATUS_BAR_Y = 164;
    /** Where the walls meet the checker floor, in both rooms. */
    static final int FLOOR_Y = 140;
    /** The pass between the rooms: a steel wall with a gap, over a counter with the bell. */
    static final int PASS_X = 132;
    static final int PASS_W = 26;
    static final int KITCHEN_X = PASS_X + PASS_W;
    /** Top of the kitchen counter; the fryers, board and potato crate stand on it. */
    static final int COUNTER_TOP = 120;
    /** The wall shelf with boxes, salt and ketchup. */
    static final int SHELF_Y = 72;
    /** Top of the chef sprite, so the chef's feet land at y=162. */
    static final int CHEF_TOP = 121;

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
    /** Stations that stand on the floor in front of the chef rather than behind. */
    private final List<Station> floorStations = new ArrayList<>();
    private final Chef chef = new Chef(200, KITCHEN_X, Game.WIDTH - Chef.WIDTH - 2);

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
        this.serveStation = new ServeStation(PASS_X, COUNTER_TOP - 20, customers);
        // On the counter, right to left the way an order flows: potatoes, board, fryers.
        int onCounter = COUNTER_TOP - 32;
        PotatoBin bin = new PotatoBin(286, onCounter);
        CuttingBoard board = new CuttingBoard(244, onCounter, rules.chopsNeeded());
        List<FryerBasket> fryers = List.of(
                new FryerBasket(164, onCounter, rules.cookSpeed()),
                new FryerBasket(204, onCounter, rules.cookSpeed()));
        // On the wall shelf above the fryers: ketchup (once bought), boxes, salt.
        KetchupBottle ketchup = rules.ketchup() ? new KetchupBottle(162, SHELF_Y - 24) : null;
        Map<BoxSize, BoxSlot> boxes = new EnumMap<>(BoxSize.class);
        boxes.put(BoxSize.SMALL, new BoxSlot(BoxSize.SMALL, 182, SHELF_Y - 32));
        boxes.put(BoxSize.MEDIUM, new BoxSlot(BoxSize.MEDIUM, 202, SHELF_Y - 32));
        boxes.put(BoxSize.LARGE, new BoxSlot(BoxSize.LARGE, 222, SHELF_Y - 32));
        SaltShaker salt = new SaltShaker(244, SHELF_Y - 32);
        // On the floor at the end of the kitchen.
        TrashCan trash = new TrashCan(294, STATUS_BAR_Y - 36);
        trash.hideLabel();
        floorStations.add(trash);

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
            chef.goTo(hovered); // the chef walks over; the action happens on arrival
        }
        Station arrived = chef.update(dt);
        if (arrived != null) {
            arrived.click(hand, this);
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

        // Back to front: stations on the wall and counter, the chef, then things on the floor.
        for (Station s : stations) {
            if (!floorStations.contains(s)) {
                renderStation(g, s);
            }
        }
        renderChef(g);
        for (Station s : floorStations) {
            renderStation(g, s);
        }
        for (Station s : stations) {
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

    private void renderStation(Graphics2D g, Station s) {
        int bump = s.bumpOffset();
        g.translate(0, bump); // squash down a pixel right after a successful click
        s.render(g, elapsed);
        g.translate(0, -bump);
    }

    /** The chef, walking or standing, carrying whatever is in hand in front of them. */
    private void renderChef(Graphics2D g) {
        int x = (int) Math.round(chef.x());
        int frame = chef.isWalking() ? 1 + (int) (elapsed * 8) % 2 : 0;
        int y = CHEF_TOP - (frame == 1 ? 1 : 0);
        // Soft shadow on the floor.
        g.setColor(Palette.INK);
        g.fillRect(x + 4, CHEF_TOP + 41, 16, 2);
        Art.CHEF.draw(g, frame, x, y);
        if (!hand.isEmpty()) {
            ItemArt.draw(g, hand.held(), x + 4, y + 17);
        }
    }

    private void renderRoom(Graphics2D g) {
        // Dining room: mint tile wall, the front door with the neon sign over it, a lamp.
        Graphics2D dining = (Graphics2D) g.create();
        dining.clipRect(0, 0, PASS_X, Game.HEIGHT);
        Diner.wall(dining, HUD_HEIGHT, FLOOR_Y);
        dining.dispose();
        boolean doorOpen = customers.everyone().stream().anyMatch(c -> c.x() < 32);
        Art.DOOR.draw(g, doorOpen ? 1 : 0, 2, FLOOR_Y - Art.DOOR.height());
        Diner.neonSign(g, 1, FLOOR_Y - Art.DOOR.height() - 16, elapsed);
        Diner.lamp(g, 116, HUD_HEIGHT);

        // Kitchen: cream tiles, the wall shelf, a clock, and the stainless counter.
        for (int y = HUD_HEIGHT; y < COUNTER_TOP; y += Art.KITCHEN_TILE.height()) {
            for (int x = PASS_X; x < Game.WIDTH; x += Art.KITCHEN_TILE.width()) {
                Art.KITCHEN_TILE.draw(g, x, y);
            }
        }
        renderShelf(g);
        renderClock(g, 296, 38);
        for (int x = KITCHEN_X; x < Game.WIDTH; x += Art.KITCHEN_COUNTER.width()) {
            Art.KITCHEN_COUNTER.draw(g, x, COUNTER_TOP);
        }

        // The pass: steel wall with a heat lamp, an opening, and the counter with the bell.
        Art.PASS_WALL.draw(g, PASS_X, HUD_HEIGHT);
        Art.PASS_COUNTER.draw(g, PASS_X, COUNTER_TOP);

        Diner.floor(g, FLOOR_Y, STATUS_BAR_Y);
    }

    private void renderShelf(Graphics2D g) {
        int x0 = KITCHEN_X + 2;
        int x1 = 268;
        g.setColor(Palette.CHROME_LIGHT);
        g.fillRect(x0, SHELF_Y, x1 - x0, 1);
        g.setColor(Palette.CHROME);
        g.fillRect(x0, SHELF_Y + 1, x1 - x0, 1);
        g.setColor(Palette.CHROME_DARK);
        g.fillRect(x0, SHELF_Y + 2, x1 - x0, 1);
        for (int bx : new int[] {x0 + 6, x1 - 8}) {
            for (int i = 0; i < 4; i++) {
                g.fillRect(bx, SHELF_Y + 3 + i, 4 - i, 1);
            }
        }
    }

    /** A kitchen wall clock whose hand goes round once over the day. */
    private void renderClock(Graphics2D g, int cx, int cy) {
        g.setColor(Palette.DARK_NAVY);
        g.fillOval(cx - 10, cy - 10, 21, 21);
        g.setColor(Palette.CHROME);
        g.fillOval(cx - 9, cy - 9, 19, 19);
        g.setColor(Palette.WHITE);
        g.fillOval(cx - 7, cy - 7, 15, 15);
        g.setColor(Palette.DARK_NAVY);
        for (int[] d : new int[][] {{0, -6}, {6, 0}, {0, 6}, {-6, 0}}) {
            g.fillRect(cx + d[0], cy + d[1], 1, 1);
        }
        double angle = elapsed / DAY_LENGTH_SECONDS * Math.PI * 2 - Math.PI / 2;
        g.setColor(Palette.RED);
        g.drawLine(cx, cy, cx + (int) Math.round(Math.cos(angle) * 5), cy + (int) Math.round(Math.sin(angle) * 5));
        g.setColor(Palette.DARK_NAVY);
        g.drawLine(cx, cy, cx, cy - 4);
        g.fillRect(cx, cy, 1, 1);
    }

    private void renderMenuBoard(Graphics2D g) {
        int x = 40;
        int y = 24;
        Art.MENU_BOARD.draw(g, x, y);
        Text.drawNeonCentered(g, "MENU", x + 32, y + 6, Palette.NEON_CYAN, Palette.NEON_CYAN_LIGHT,
                Palette.DARK_GREEN, Text.MEDIUM);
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
        g.setColor(Palette.INK);
        g.fillRect(0, STATUS_BAR_Y, Game.WIDTH, Game.HEIGHT - STATUS_BAR_Y);
        g.setColor(Palette.CHROME_LIGHT);
        g.fillRect(0, STATUS_BAR_Y, Game.WIDTH, 1);
        g.setColor(Palette.CHROME);
        g.fillRect(0, STATUS_BAR_Y + 1, Game.WIDTH, 1);
        if (tutorial != null) {
            Text.draw(g, "TIP: " + tutorial.current().text(), 6, STATUS_BAR_Y + 5, Palette.YELLOW, Text.SMALL);
            return;
        }
        String text = hand.isEmpty()
                ? "Hands empty - click the BIN for a potato"
                : "Holding: " + hand.held().describe();
        Text.draw(g, text, 6, STATUS_BAR_Y + 5, hand.isEmpty() ? Palette.CHROME : Palette.WHITE, Text.SMALL);
        String menuHint = "ESC menu";
        Text.draw(g, menuHint, Game.WIDTH - Text.width(g, menuHint, Text.SMALL) - 6, STATUS_BAR_Y + 5,
                Palette.CHROME, Text.SMALL);
    }

    private void renderHud(Graphics2D g) {
        // Black bar with a chrome rim along the bottom.
        g.setColor(Palette.INK);
        g.fillRect(0, 0, Game.WIDTH, HUD_HEIGHT);
        g.setColor(Palette.CHROME_LIGHT);
        g.fillRect(0, HUD_HEIGHT - 2, Game.WIDTH, 1);
        g.setColor(Palette.CHROME_DARK);
        g.fillRect(0, HUD_HEIGHT - 1, Game.WIDTH, 1);

        // Text cap height is 7px, so y=4 centers it in the 16px bar.
        Text.drawShadowed(g, "$" + (int) shownMoney, 6, 4, Palette.YELLOW, Palette.BLACK, Text.MEDIUM);
        Text.draw(g, "GOAL $" + rules.goal(), 40, 4, Palette.MINT, Text.SMALL);
        menuButton.render(g, game.input());
        Text.drawNeonCentered(g, "DAY " + rules.day(), Game.WIDTH / 2, 4, Text.MEDIUM);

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
        Text.drawNeonCentered(g, "PAUSED", Game.WIDTH / 2, 50, Text.LARGE);
        resumeButton.render(g, game.input());
        settingsButton.render(g, game.input());
        quitButton.render(g, game.input());
        String hint = game.debugMode() ? "ESC resume   E end day (debug)" : "ESC resume";
        Text.drawCentered(g, hint, Game.WIDTH / 2, 144, Palette.LAVENDER, Palette.BLACK, Text.SMALL);
    }
}
