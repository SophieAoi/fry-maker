package com.frymaker.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class TextTest {

    @Test
    void fontIsProportional() {
        assertTrue(Text.width(null, "i", Text.SMALL) < Text.width(null, "M", Text.SMALL));
        assertEquals(5, Text.width(null, "M", Text.SMALL)); // M fills the whole 5px cell
    }

    @Test
    void emptyTextHasNoWidth() {
        assertEquals(0, Text.width(null, "", Text.SMALL));
    }

    @Test
    void boldAddsAPixelPerLetterAndLargeIsTripled() {
        String s = "FRY";
        int small = Text.width(null, s, Text.SMALL);
        assertEquals(small + s.length(), Text.width(null, s, Text.MEDIUM));
        assertEquals(small * 3, Text.width(null, s, Text.LARGE));
    }

    @Test
    void unknownCharactersDrawAsQuestionMarks() {
        assertEquals(Text.width(null, "?", Text.SMALL), Text.width(null, "é", Text.SMALL));
    }

    @Test
    void drawingPutsInkInTheRequestedColor() {
        BufferedImage img = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
        var g = img.createGraphics();
        Text.draw(g, "I", 0, 0, Palette.RED, Text.SMALL);
        g.dispose();
        boolean found = false;
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 10; x++) {
                found |= img.getRGB(x, y) == Palette.RED.getRGB();
            }
        }
        assertTrue(found);
    }
}
