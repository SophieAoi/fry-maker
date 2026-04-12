package com.frymaker.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.frymaker.ui.Art;
import com.frymaker.ui.Palette;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AssetsTest {

    @Test
    void everyIndexedSpriteLoads() {
        assertFalse(Assets.names().isEmpty());
        for (String name : Assets.names()) {
            Sprite s = Assets.sprite(name);
            assertTrue(s.frames() >= 1, name);
        }
    }

    @Test
    void artClassLoadsEverySpriteItNeeds() {
        // Touching Art runs its static initializer, which loads and recolors everything.
        assertEquals(3, Art.BOX.frames());
        assertEquals(3, Art.CUSTOMER.frames());
        assertEquals(4, Art.CUSTOMER_FACE.frames());
        assertEquals(4, Art.FRYER_OIL.frames());
        assertEquals(95, Art.FONT.frames());
    }

    @Test
    void unknownSpriteFailsWithAHelpfulMessage() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> Assets.sprite("nope"));
        assertTrue(e.getMessage().contains("gradlew sprites"));
    }

    @Test
    void recolorSwapsOnlyTheListedColors() {
        BufferedImage img = new BufferedImage(3, 1, BufferedImage.TYPE_INT_ARGB);
        img.setRGB(0, 0, Palette.YELLOW.getRGB());
        img.setRGB(1, 0, Palette.DARK_NAVY.getRGB());
        img.setRGB(2, 0, 0); // transparent
        Sprite s = new Sprite(img, 3, 1).recolor(Map.of(Palette.YELLOW, Palette.BROWN));

        BufferedImage out = render(s);
        assertEquals(Palette.BROWN.getRGB(), out.getRGB(0, 0));
        assertEquals(Palette.DARK_NAVY.getRGB(), out.getRGB(1, 0));
        assertEquals(0, out.getRGB(2, 0) >>> 24);
    }

    @Test
    void framesAreDrawnFromTheRightPartOfTheSheet() {
        BufferedImage img = new BufferedImage(2, 1, BufferedImage.TYPE_INT_ARGB);
        img.setRGB(0, 0, Color.RED.getRGB());
        img.setRGB(1, 0, Color.BLUE.getRGB());
        Sprite s = new Sprite(img, 1, 1);
        assertEquals(2, s.frames());

        BufferedImage out = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        var g = out.createGraphics();
        s.draw(g, 1, 0, 0);
        s.draw(g, 3, 0, 0); // frame numbers wrap: 3 -> 1
        g.dispose();
        assertEquals(Color.BLUE.getRGB(), out.getRGB(0, 0));
    }

    private static BufferedImage render(Sprite s) {
        BufferedImage out = new BufferedImage(s.width(), s.height(), BufferedImage.TYPE_INT_ARGB);
        var g = out.createGraphics();
        s.draw(g, 0, 0);
        g.dispose();
        return out;
    }
}
