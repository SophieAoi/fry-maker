package com.frymaker.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

class ParticlesTest {

    @Test
    void everyEffectSpawnsParticlesThatFadeAway() {
        Particles p = new Particles(new Random(1));
        for (Effect e : Effect.values()) {
            p.spawn(e, 100, 100);
        }
        assertTrue(p.count() > Effect.values().length);
        for (int i = 0; i < 2 * 60; i++) {
            p.update(1 / 60.0); // nothing lives longer than ~1.1 s
        }
        assertEquals(0, p.count());
    }
}
