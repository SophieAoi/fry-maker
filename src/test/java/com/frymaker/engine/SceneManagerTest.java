package com.frymaker.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SceneManagerTest {

    private final List<String> log = new ArrayList<>();

    private Scene scene(String name, Runnable onUpdate) {
        return new Scene() {
            @Override public void enter() { log.add(name + ".enter"); }
            @Override public void exit() { log.add(name + ".exit"); }
            @Override public void update(double dt) { log.add(name + ".update"); onUpdate.run(); }
            @Override public void render(Graphics2D g) {}
        };
    }

    @Test
    void changeIsDeferredUntilNextUpdate() {
        SceneManager sm = new SceneManager();
        Scene a = scene("a", () -> {});
        sm.change(a);
        assertNull(sm.current());

        sm.update(1 / 60.0);
        assertSame(a, sm.current());
        assertEquals(List.of("a.enter", "a.update"), log);
    }

    @Test
    void sceneCanRequestChangeDuringItsOwnUpdate() {
        SceneManager sm = new SceneManager();
        Scene b = scene("b", () -> {});
        Scene a = scene("a", () -> sm.change(b));

        sm.change(a);
        sm.update(1 / 60.0); // a enters, updates, requests b
        assertSame(a, sm.current());

        sm.update(1 / 60.0); // a exits, b enters and updates
        assertSame(b, sm.current());
        assertEquals(List.of("a.enter", "a.update", "a.exit", "b.enter", "b.update"), log);
    }
}
