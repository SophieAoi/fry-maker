package com.frymaker.stations;

import com.frymaker.audio.Sfx;
import com.frymaker.entities.CookedFries;
import com.frymaker.entities.CutFries;
import com.frymaker.entities.Doneness;
import com.frymaker.entities.Hand;
import com.frymaker.ui.Art;
import com.frymaker.ui.Effect;
import com.frymaker.ui.Palette;
import java.awt.Graphics2D;

/**
 * One fryer basket. Drop in cut fries; they cook in real time:
 * soggy until {@link Doneness#GOLDEN_AT}, golden until {@link Doneness#BURNT_AT}, then burnt.
 * Click with empty hands to pull them out at whatever doneness they've reached.
 */
public final class FryerBasket extends Station {

    /** The timer bar shows a little past "burnt" so the red zone is visible. */
    private static final double BAR_MAX_SECONDS = Doneness.BURNT_AT * 1.2;

    private static final double STEAM_EVERY = 0.35;

    private boolean frying;
    private double steamTimer;
    private double timeInOil;
    /** 1.0 normally; higher with the hot oil upgrade. */
    private final double cookSpeed;

    public FryerBasket(int x, int y) {
        this(x, y, 1.0);
    }

    public FryerBasket(int x, int y, double cookSpeed) {
        super("FRYER", x, y, 36, 32);
        this.cookSpeed = cookSpeed;
    }

    public boolean isFrying() {
        return frying;
    }

    public double timeInOil() {
        return timeInOil;
    }

    public Doneness doneness() {
        return Doneness.after(timeInOil);
    }

    @Override
    public void update(double dt, StationContext ctx) {
        if (!frying) {
            return;
        }
        double before = timeInOil;
        timeInOil += dt * cookSpeed;
        if (crossed(before, timeInOil, Doneness.GOLDEN_AT)) {
            ctx.popup("Golden!", centerX(), popupY(), Palette.GREEN);
            ctx.play(Sfx.DING);
        } else if (crossed(before, timeInOil, Doneness.WARNING_AT)) {
            ctx.popup("Hurry!", centerX(), popupY(), Palette.YELLOW);
            ctx.play(Sfx.WARN);
        } else if (crossed(before, timeInOil, Doneness.BURNT_AT)) {
            ctx.popup("Burnt!", centerX(), popupY(), Palette.RED);
            ctx.play(Sfx.BURNT);
        }

        // A wisp of steam every so often while frying.
        steamTimer -= dt;
        if (steamTimer <= 0) {
            steamTimer = STEAM_EVERY;
            ctx.effect(Effect.STEAM, centerX(), bounds.y + 6);
        }
    }

    private static boolean crossed(double before, double after, double threshold) {
        return before < threshold && after >= threshold;
    }

    @Override
    public void click(Hand hand, StationContext ctx) {
        if (!frying) {
            if (hand.held() instanceof CutFries) {
                hand.take();
                frying = true;
                timeInOil = 0;
                ctx.play(Sfx.SIZZLE);
                ctx.effect(Effect.OIL_SPLASH, centerX(), bounds.y + 10);
                say(ctx, "Sizzle!");
            } else if (hand.isEmpty()) {
                complain(ctx, "Add cut fries");
            } else {
                complain(ctx, "Cut fries only");
            }
            return;
        }
        if (!hand.isEmpty()) {
            complain(ctx, "Hands full");
            return;
        }
        Doneness d = doneness();
        hand.put(new CookedFries(d, false));
        ctx.play(Sfx.PICKUP);
        frying = false;
        timeInOil = 0;
        if (d == Doneness.GOLDEN) {
            say(ctx, "Perfect!");
        } else {
            complain(ctx, d.label() + "...");
        }
    }

    @Override
    public void render(Graphics2D g, double time) {
        int x = bounds.x;
        int y = bounds.y;
        int w = bounds.width;

        renderTimerBar(g, x, y, w);

        boolean warning = frying && timeInOil >= Doneness.WARNING_AT && timeInOil < Doneness.BURNT_AT;
        boolean blinkOn = (int) (time * 6) % 2 == 0;

        // Steel body; outline flashes yellow in the warning window.
        (warning && blinkOn ? Art.FRYER_WARNING : Art.FRYER).draw(g, x, y);
        // Power light.
        g.setColor(frying ? Palette.RED : Palette.DARK_NAVY);
        g.fillRect(x + 4, y + 25, 3, 3);

        if (frying) {
            // Fries poke up out of the oil, colored by doneness; the oil is drawn over their bottoms.
            Art.fryerFries(doneness()).draw(g, x + 8, y + 4);
            Art.FRYER_OIL.draw(g, 1 + (int) (time * 6) % 3, x + 4, y + 10);
            // Smoke once burnt.
            if (doneness() == Doneness.BURNT) {
                for (int i = 0; i < 3; i++) {
                    int rise = (int) ((time * 8 + i * 4) % 12);
                    g.setColor(i % 2 == 0 ? Palette.DARK_GREY : Palette.LIGHT_GREY);
                    g.fillRect(x + 10 + i * 7, y + 2 - rise, 2, 2);
                }
            }
        } else {
            Art.FRYER_OIL.draw(g, 0, x + 4, y + 10);
        }
    }

    /** Thin bar above the fryer: grey = soggy, green zone = golden, red = burnt. */
    private void renderTimerBar(Graphics2D g, int x, int y, int w) {
        int inner = w - 2;
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(x, y - 3, w, 4);
        // Golden target window, always visible so the player learns where to aim.
        int goldenStart = barPixel(Doneness.GOLDEN_AT, inner);
        int goldenEnd = barPixel(Doneness.BURNT_AT, inner);
        g.setColor(Palette.DARK_GREEN);
        g.fillRect(x + 1 + goldenStart, y - 2, goldenEnd - goldenStart, 2);

        if (frying) {
            int fill = barPixel(timeInOil, inner);
            g.setColor(switch (doneness()) {
                case SOGGY -> Palette.LIGHT_GREY;
                case GOLDEN -> Palette.GREEN;
                case BURNT -> Palette.RED;
            });
            g.fillRect(x + 1, y - 2, fill, 2);
        }
    }

    private static int barPixel(double seconds, int width) {
        return (int) Math.round(Math.min(seconds, BAR_MAX_SECONDS) / BAR_MAX_SECONDS * width);
    }
}
