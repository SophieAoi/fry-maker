package com.frymaker.game;

import com.frymaker.engine.Game;
import com.frymaker.engine.Input;
import com.frymaker.engine.Scene;
import com.frymaker.ui.Palette;
import com.frymaker.ui.Text;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/** Title screen: logo, a bobbing fry box, and "click to start". */
public final class TitleScene implements Scene {

    private final Game game;
    private double time;

    public TitleScene(Game game) {
        this.game = game;
    }

    @Override
    public void update(double dt) {
        time += dt;
        Input in = game.input();
        boolean clicked = in.wasMousePressed(Input.MOUSE_LEFT) && in.isMouseInView();
        if (clicked || in.wasKeyPressed(KeyEvent.VK_ENTER) || in.wasKeyPressed(KeyEvent.VK_SPACE)) {
            game.scenes().change(new GameScene(game));
        }
    }

    @Override
    public void render(Graphics2D g) {
        // Background: navy with a darker band at the bottom.
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
        g.setColor(Palette.DARK_PURPLE);
        g.fillRect(0, 150, Game.WIDTH, 30);

        Text.drawCentered(g, "FRY MAKER", Game.WIDTH / 2, 22, Palette.YELLOW, Palette.RED, Text.LARGE);

        int bob = (int) Math.round(Math.sin(time * 3) * 2);
        drawFryBox(g, Game.WIDTH / 2 - 12, 70 + bob);

        if ((int) (time * 2) % 2 == 0) {
            Text.drawCentered(g, "CLICK TO START", Game.WIDTH / 2, 126, Palette.WHITE, Palette.BLACK, Text.MEDIUM);
        }

        String version = "v" + Game.VERSION;
        Text.draw(g, version, Game.WIDTH - Text.width(g, version, Text.SMALL) - 3, Game.HEIGHT - 11,
                Palette.LAVENDER, Text.SMALL);
    }

    /** A 24x32 placeholder fry box drawn with rectangles (real sprite in Phase 4). */
    static void drawFryBox(Graphics2D g, int x, int y) {
        // Fries sticking out: alternating heights, yellow with an orange shade pixel column.
        int[] heights = {12, 15, 11, 14, 13, 16, 12};
        for (int i = 0; i < heights.length; i++) {
            int fx = x + 2 + i * 3;
            int fy = y + 16 - heights[i];
            g.setColor(Palette.DARK_NAVY);
            g.fillRect(fx - 1, fy - 1, 4, heights[i] + 1);
            g.setColor(Palette.YELLOW);
            g.fillRect(fx, fy, 2, heights[i]);
            g.setColor(Palette.ORANGE);
            g.fillRect(fx + 1, fy + 1, 1, heights[i] - 1);
        }
        // Box: red with a white stripe, navy outline, slightly wider at the top.
        g.setColor(Palette.DARK_NAVY);
        g.fillRect(x - 1, y + 13, 26, 20);
        g.setColor(Palette.RED);
        g.fillRect(x, y + 14, 24, 18);
        g.setColor(Palette.WHITE);
        g.fillRect(x, y + 20, 24, 3);
        g.setColor(Palette.DARK_PURPLE);
        g.fillRect(x + 20, y + 14, 4, 18);
    }
}
