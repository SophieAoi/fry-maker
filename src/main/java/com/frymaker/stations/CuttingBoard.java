package com.frymaker.stations;

import com.frymaker.entities.CutFries;
import com.frymaker.entities.Hand;
import com.frymaker.entities.Item;
import com.frymaker.entities.Potato;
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
        // Wooden board.
        panel(g, x, y + 8, 40, 22, Palette.BROWN);
        g.setColor(Palette.ORANGE);
        g.fillRect(x + 1, y + 9, 38, 1);
        g.setColor(Palette.DARK_PURPLE);
        g.fillRect(x + 4, y + 16, 10, 1);
        g.fillRect(x + 24, y + 23, 12, 1);
        g.fillRect(x + 35, y + 12, 2, 2); // hanging hole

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
