package com.frymaker.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Canvas;
import java.awt.Component;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import org.junit.jupiter.api.Test;

class InputTest {

    private final Component src = new Canvas();
    private final Input input = new Input();

    private KeyEvent key(int id, int code) {
        return new KeyEvent(src, id, 0, 0, code, KeyEvent.CHAR_UNDEFINED);
    }

    private MouseEvent mouse(int id, int button, int x, int y) {
        return new MouseEvent(src, id, 0, 0, x, y, 1, false, button);
    }

    @Test
    void pressedIsTrueForExactlyOneTick() {
        input.keyPressed(key(KeyEvent.KEY_PRESSED, KeyEvent.VK_A));
        input.poll();
        assertTrue(input.wasKeyPressed(KeyEvent.VK_A));
        assertTrue(input.isKeyDown(KeyEvent.VK_A));

        input.poll();
        assertFalse(input.wasKeyPressed(KeyEvent.VK_A));
        assertTrue(input.isKeyDown(KeyEvent.VK_A));
    }

    @Test
    void osKeyRepeatDoesNotRetrigger() {
        input.keyPressed(key(KeyEvent.KEY_PRESSED, KeyEvent.VK_A));
        input.poll();
        input.keyPressed(key(KeyEvent.KEY_PRESSED, KeyEvent.VK_A)); // auto-repeat
        input.poll();
        assertFalse(input.wasKeyPressed(KeyEvent.VK_A));
    }

    @Test
    void tapWithinOneTickStillRegisters() {
        input.keyPressed(key(KeyEvent.KEY_PRESSED, KeyEvent.VK_SPACE));
        input.keyReleased(key(KeyEvent.KEY_RELEASED, KeyEvent.VK_SPACE));
        input.poll();
        assertTrue(input.wasKeyPressed(KeyEvent.VK_SPACE));
        assertTrue(input.wasKeyReleased(KeyEvent.VK_SPACE));
        assertFalse(input.isKeyDown(KeyEvent.VK_SPACE));
    }

    @Test
    void focusLossReleasesEverything() {
        input.keyPressed(key(KeyEvent.KEY_PRESSED, KeyEvent.VK_W));
        input.mousePressed(mouse(MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 10, 10));
        input.poll();
        input.focusLost(new FocusEvent(src, FocusEvent.FOCUS_LOST));
        input.poll();
        assertFalse(input.isKeyDown(KeyEvent.VK_W));
        assertFalse(input.isMouseDown(Input.MOUSE_LEFT));
        assertTrue(input.wasMouseReleased(Input.MOUSE_LEFT));
    }

    @Test
    void focusLossIsReportedForOneTick() {
        input.focusLost(new FocusEvent(src, FocusEvent.FOCUS_LOST));
        input.poll();
        assertTrue(input.wasFocusLost());
        input.poll();
        assertFalse(input.wasFocusLost());
    }

    @Test
    void mouseIsReportedInVirtualPixels() {
        input.setViewport(Viewport.fit(1440, 900, 320, 180)); // scale 4, offset (80, 90)
        input.mousePressed(mouse(MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 80 + 4 * 100, 90 + 4 * 50));
        input.poll();
        assertEquals(100, input.mouseX());
        assertEquals(50, input.mouseY());
        assertTrue(input.isMouseInView());
        assertTrue(input.wasMousePressed(Input.MOUSE_LEFT));
    }

    @Test
    void mouseInLetterboxIsNotInView() {
        input.setViewport(Viewport.fit(1440, 900, 320, 180));
        input.mouseMoved(mouse(MouseEvent.MOUSE_MOVED, 0, 10, 10)); // left bar
        input.poll();
        assertFalse(input.isMouseInView());
    }
}
