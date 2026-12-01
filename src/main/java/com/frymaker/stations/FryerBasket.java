package com.frymaker.stations;

import com.frymaker.entities.CookedFries;
import com.frymaker.entities.CutFries;
import com.frymaker.entities.Doneness;
import com.frymaker.entities.Hand;
import com.frymaker.ui.ItemArt;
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

    private boolean frying;
    private double timeInOil;

    public FryerBasket(int x, int y) {
        super("FRYER", x, y, 36, 32);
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
        timeInOil += dt;
        if (crossed(before, timeInOil, Doneness.GOLDEN_AT)) {
            ctx.popup("Golden!", centerX(), popupY(), Palette.GREEN);
        } else if (crossed(before, timeInOil, Doneness.WARNING_AT)) {
            ctx.popup("Hurry!", centerX(), popupY(), Palette.YELLOW);
        } else if (crossed(before, timeInOil, Doneness.BURNT_AT)) {
            ctx.popup("Burnt!", centerX(), popupY(), Palette.RED);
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
        g.setColor(warning && blinkOn ? Palette.YELLOW : Palette.DARK_NAVY);
        g.fillRect(x, y + 7, w, 25);
        g.setColor(Palette.LIGHT_GREY);
        g.fillRect(x + 1, y + 8, w - 2, 23);
        g.setColor(Palette.DARK_GREY);
        g.fillRect(x + 1, y + 22, w - 2, 9);
        // Power light.
        g.setColor(frying ? Palette.RED : Palette.DARK_NAVY);
        g.fillRect(x + 4, y + 25, 3, 3);

        // Oil well.
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(x + 3, y + 9, w - 6, 11);
        g.setColor(Palette.ORANGE);
        g.fillRect(x + 4, y + 10, w - 8, 9);

        if (frying) {
            // Fries poking out of the oil, colored by doneness.
            Doneness d = doneness();
            for (int i = 0; i < 4; i++) {
                int fx = x + 9 + i * 5;
                int top = y + 6 + (i % 2);
                g.setColor(Palette.DARK_NAVY);
                g.fillRect(fx - 1, top - 1, 4, 6);
                g.setColor(ItemArt.light(d));
                g.fillRect(fx, top, 2, 5);
                g.setColor(ItemArt.shade(d));
                g.fillRect(fx + 1, top + 1, 1, 4);
            }
            // Bubbles.
            g.setColor(Palette.YELLOW);
            for (int i = 0; i < 4; i++) {
                int bx = x + 5 + (i * 7 + (int) (time * 9)) % (w - 10);
                int by = y + 11 + (i * 3 + (int) (time * 5)) % 7;
                g.fillRect(bx, by, 1, 1);
            }
            // Smoke once burnt.
            if (d == Doneness.BURNT) {
                for (int i = 0; i < 3; i++) {
                    int rise = (int) ((time * 8 + i * 4) % 12);
                    g.setColor(i % 2 == 0 ? Palette.DARK_GREY : Palette.LIGHT_GREY);
                    g.fillRect(x + 10 + i * 7, y + 4 - rise, 2, 2);
                }
            }
        }
        // Basket handle.
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(x + w - 6, y + 2, 2, 8);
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
