package com.frymaker.stations;

import com.frymaker.audio.Sfx;
import com.frymaker.entities.CutFries;
import com.frymaker.entities.Hand;
import com.frymaker.entities.Item;
import com.frymaker.entities.Potato;
import com.frymaker.ui.Art;
import com.frymaker.ui.Effect;
import com.frymaker.ui.ItemArt;
import com.frymaker.ui.Palette;
import java.awt.Graphics2D;

/**
 * Place a potato, then click (with empty hands) {@value #CHOPS_NEEDED} times to chop it
 * into fries. Click again to pick the cut fries up.
 */
public final class CuttingBoard extends Station {

    public static final int CHOPS_NEEDED = 3;

    private Item onBoard;
    private int chops;

    public CuttingBoard(int x, int y) {
        super("BOARD", x, y, 40, 32);
    }

    public Item onBoard() {
        return onBoard;
    }

    public int chops() {
        return chops;
    }

    @Override
    public void click(Hand hand, StationContext ctx) {
        switch (onBoard) {
            case null -> {
                if (hand.held() instanceof Potato) {
                    onBoard = hand.take();
                    chops = 0;
                    ctx.play(Sfx.DROP);
                    say(ctx, "Click to chop");
                } else if (hand.isEmpty()) {
                    complain(ctx, "Bring a potato");
                } else {
                    complain(ctx, "Potatoes only");
                }
            }
            case Potato p -> {
                if (!hand.isEmpty()) {
                    complain(ctx, "Hands full");
                    return;
                }
                chops++;
                ctx.play(Sfx.CHOP);
                ctx.effect(Effect.CHOP_BITS, centerX(), bounds.y + 16);
                if (chops >= CHOPS_NEEDED) {
                    onBoard = new CutFries();
                    say(ctx, "Chopped!");
                } else {
                    say(ctx, "Chop!");
                }
            }
            default -> {
                if (hand.isEmpty()) {
                    hand.put(onBoard);
                    onBoard = null;
                    ctx.play(Sfx.PICKUP);
                    bump();
                } else {
                    complain(ctx, "Hands full");
                }
            }
        }
    }

    @Override
    public void render(Graphics2D g, double time) {
        int x = bounds.x;
        int y = bounds.y;
        Art.BOARD.draw(g, x, y);
        if (onBoard != null) {
            ItemArt.draw(g, onBoard, x + 12, y + 8);
        }
        if (onBoard instanceof Potato) {
            // Knife cuts so far.
            g.setColor(Palette.WHITE);
            for (int i = 0; i < chops; i++) {
                g.fillRect(x + 16 + i * 4, y + 10, 1, 12);
            }
            // Progress pips.
            for (int i = 0; i < CHOPS_NEEDED; i++) {
                g.setColor(Palette.DARK_NAVY);
                g.fillRect(x + 13 + i * 5, y + 25, 4, 3);
                g.setColor(i < chops ? Palette.YELLOW : Palette.DARK_GREY);
                g.fillRect(x + 14 + i * 5, y + 26, 2, 1);
            }
        }
    }
}
