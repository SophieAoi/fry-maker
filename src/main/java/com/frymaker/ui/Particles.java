package com.frymaker.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Tiny pixel particles: oil spits, salt, sparkles, steam. Each one is a 1-2px square
 * that moves, falls under gravity and disappears after a short life.
 */
public final class Particles {

    private static final class Particle {
        double x;
        double y;
        double vx;
        double vy;
        double gravity;
        double life;
        int size;
        Color color;
    }

    private final List<Particle> live = new ArrayList<>();
    private final RandomGenerator random;

    public Particles(RandomGenerator random) {
        this.random = random;
    }

    public void spawn(Effect effect, int x, int y) {
        switch (effect) {
            case OIL_SPLASH -> burst(10, x, y, 45, -70, -25, 220, 0.45, 1, Palette.YELLOW, Palette.ORANGE);
            case CHOP_BITS -> burst(5, x, y, 35, -45, -15, 220, 0.35, 1, Palette.PEACH, Palette.WHITE);
            case SALT -> burst(12, x, y, 12, 10, 40, 60, 0.55, 1, Palette.WHITE, Palette.LIGHT_GREY);
            case SPARKLE -> {
                for (int i = 0; i < 12; i++) {
                    double angle = random.nextDouble() * Math.PI * 2;
                    double speed = 30 + random.nextDouble() * 30;
                    add(x, y, Math.cos(angle) * speed, Math.sin(angle) * speed, 0, 0.5, 1,
                            i % 3 == 0 ? Palette.WHITE : Palette.YELLOW);
                }
            }
            case STEAM -> add(x + random.nextInt(-6, 7), y, random.nextDouble() * 6 - 3, -14, -4, 0.9, 2,
                    random.nextBoolean() ? Palette.WHITE : Palette.LIGHT_GREY);
            case CRUMBS -> burst(6, x, y, 30, -50, -20, 200, 0.4, 1, Palette.DARK_GREY, Palette.LIGHT_GREY);
        }
    }

    /** Random spray: sideways speed up to ±spreadX, vertical speed between vyMin and vyMax. */
    private void burst(int count, int x, int y, double spreadX, double vyMin, double vyMax, double gravity,
                       double life, int size, Color a, Color b) {
        for (int i = 0; i < count; i++) {
            double vx = (random.nextDouble() * 2 - 1) * spreadX;
            double vy = vyMin + random.nextDouble() * (vyMax - vyMin);
            add(x, y, vx, vy, gravity, life * (0.7 + random.nextDouble() * 0.6), size, i % 2 == 0 ? a : b);
        }
    }

    private void add(double x, double y, double vx, double vy, double gravity, double life, int size, Color color) {
        Particle p = new Particle();
        p.x = x;
        p.y = y;
        p.vx = vx;
        p.vy = vy;
        p.gravity = gravity;
        p.life = life;
        p.size = size;
        p.color = color;
        live.add(p);
    }

    public void update(double dt) {
        for (Iterator<Particle> it = live.iterator(); it.hasNext(); ) {
            Particle p = it.next();
            p.life -= dt;
            if (p.life <= 0) {
                it.remove();
                continue;
            }
            p.vy += p.gravity * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
        }
    }

    public void render(Graphics2D g) {
        for (Particle p : live) {
            g.setColor(p.color);
            g.fillRect((int) Math.round(p.x), (int) Math.round(p.y), p.size, p.size);
        }
    }

    public int count() {
        return live.size();
    }
}
