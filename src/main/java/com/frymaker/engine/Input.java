package com.frymaker.engine;

import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Keyboard and mouse state, sampled once per game tick.
 *
 * AWT delivers events on its own thread (the Event Dispatch Thread) while the game
 * updates on the game-loop thread. To avoid races, listeners only push events onto a
 * thread-safe queue; {@link #poll()} drains that queue at the start of each tick. Within
 * a tick the state is stable, so "was pressed this tick" checks are reliable.
 *
 * Mouse coordinates are reported in virtual (game) pixels, not window pixels.
 */
public final class Input implements KeyListener, MouseListener, MouseMotionListener, FocusListener {

    public static final int MOUSE_LEFT = MouseEvent.BUTTON1;
    public static final int MOUSE_MIDDLE = MouseEvent.BUTTON2;
    public static final int MOUSE_RIGHT = MouseEvent.BUTTON3;
    private static final int MOUSE_BUTTONS = 4; // index 0 unused

    private sealed interface Event permits Key, Button, Move, Clear {}
    private record Key(int code, boolean down) implements Event {}
    private record Button(int button, boolean down, int x, int y) implements Event {}
    private record Move(int x, int y) implements Event {}
    private record Clear() implements Event {}

    private final Queue<Event> events = new ConcurrentLinkedQueue<>();

    // Per-tick state (game-loop thread only).
    private final Set<Integer> keysDown = new HashSet<>();
    private final Set<Integer> keysPressed = new HashSet<>();
    private final Set<Integer> keysReleased = new HashSet<>();
    private final boolean[] mouseDown = new boolean[MOUSE_BUTTONS];
    private final boolean[] mousePressed = new boolean[MOUSE_BUTTONS];
    private final boolean[] mouseReleased = new boolean[MOUSE_BUTTONS];
    private int windowMouseX = -1;
    private int windowMouseY = -1;
    private int mouseX = -1;
    private int mouseY = -1;
    private boolean focusLost;

    private volatile Viewport viewport;

    void setViewport(Viewport viewport) {
        this.viewport = viewport;
    }

    /** Applies all queued events. Call once at the start of every tick. */
    public void poll() {
        keysPressed.clear();
        focusLost = false;
        keysReleased.clear();
        java.util.Arrays.fill(mousePressed, false);
        java.util.Arrays.fill(mouseReleased, false);

        Event e;
        while ((e = events.poll()) != null) {
            switch (e) {
                case Key k when k.down() -> {
                    if (keysDown.add(k.code())) { // ignore OS key-repeat
                        keysPressed.add(k.code());
                    }
                }
                case Key k -> {
                    if (keysDown.remove(k.code())) {
                        keysReleased.add(k.code());
                    }
                }
                case Button b -> {
                    windowMouseX = b.x();
                    windowMouseY = b.y();
                    if (b.button() > 0 && b.button() < MOUSE_BUTTONS) {
                        if (b.down() && !mouseDown[b.button()]) {
                            mouseDown[b.button()] = true;
                            mousePressed[b.button()] = true;
                        } else if (!b.down() && mouseDown[b.button()]) {
                            mouseDown[b.button()] = false;
                            mouseReleased[b.button()] = true;
                        }
                    }
                }
                case Move m -> {
                    windowMouseX = m.x();
                    windowMouseY = m.y();
                }
                case Clear c -> {
                    focusLost = true;
                    keysReleased.addAll(keysDown);
                    keysDown.clear();
                    for (int i = 0; i < MOUSE_BUTTONS; i++) {
                        if (mouseDown[i]) {
                            mouseReleased[i] = true;
                        }
                        mouseDown[i] = false;
                    }
                }
            }
        }

        Viewport vp = viewport;
        if (vp != null && windowMouseX >= 0) {
            mouseX = vp.toVirtualX(windowMouseX);
            mouseY = vp.toVirtualY(windowMouseY);
        }
    }

    // ---- Queries (game-loop thread) ----

    public boolean isKeyDown(int keyCode) {
        return keysDown.contains(keyCode);
    }

    public boolean wasKeyPressed(int keyCode) {
        return keysPressed.contains(keyCode);
    }

    public boolean wasKeyReleased(int keyCode) {
        return keysReleased.contains(keyCode);
    }

    /** True on the tick after the window lost focus (the player switched to another app). */
    public boolean wasFocusLost() {
        return focusLost;
    }

    public boolean isMouseDown(int button) {
        return mouseDown[button];
    }

    public boolean wasMousePressed(int button) {
        return mousePressed[button];
    }

    public boolean wasMouseReleased(int button) {
        return mouseReleased[button];
    }

    /** Mouse X in virtual pixels. */
    public int mouseX() {
        return mouseX;
    }

    /** Mouse Y in virtual pixels. */
    public int mouseY() {
        return mouseY;
    }

    /** True when the cursor is over the game area (not the letterbox bars or outside). */
    public boolean isMouseInView() {
        Viewport vp = viewport;
        return vp != null && windowMouseX >= 0 && vp.containsVirtual(mouseX, mouseY);
    }

    // ---- AWT listeners (Event Dispatch Thread) ----

    @Override public void keyPressed(KeyEvent e) { events.add(new Key(e.getKeyCode(), true)); }
    @Override public void keyReleased(KeyEvent e) { events.add(new Key(e.getKeyCode(), false)); }
    @Override public void keyTyped(KeyEvent e) {}

    @Override public void mousePressed(MouseEvent e) { events.add(new Button(e.getButton(), true, e.getX(), e.getY())); }
    @Override public void mouseReleased(MouseEvent e) { events.add(new Button(e.getButton(), false, e.getX(), e.getY())); }
    @Override public void mouseMoved(MouseEvent e) { events.add(new Move(e.getX(), e.getY())); }
    @Override public void mouseDragged(MouseEvent e) { events.add(new Move(e.getX(), e.getY())); }
    @Override public void mouseExited(MouseEvent e) { events.add(new Move(-1, -1)); }
    @Override public void mouseEntered(MouseEvent e) { events.add(new Move(e.getX(), e.getY())); }
    @Override public void mouseClicked(MouseEvent e) {}

    /** Releasing everything on focus loss prevents "stuck" keys after alt-tabbing. */
    @Override public void focusLost(FocusEvent e) { events.add(new Clear()); }
    @Override public void focusGained(FocusEvent e) {}
}
