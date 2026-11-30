package com.frymaker.engine;

import java.util.function.DoubleConsumer;

/**
 * Fixed-timestep game loop on its own thread.
 *
 * Game logic always advances in identical steps (1/60 s), no matter how fast the
 * computer renders. Fryer timers and customer patience therefore behave the same
 * on every machine. Rendering happens once per loop and is capped to roughly the
 * update rate by sleeping, so the game doesn't max out a CPU core.
 */
public final class GameLoop implements Runnable {

    /** If the game stalls (debugger, window drag), don't try to "catch up" more than this. */
    private static final long MAX_FRAME_NANOS = 250_000_000L;

    private final long stepNanos;
    private final double stepSeconds;
    private final DoubleConsumer update;
    private final Runnable render;

    private volatile boolean running;
    private volatile int fps;
    private volatile int ups;

    public GameLoop(int updatesPerSecond, DoubleConsumer update, Runnable render) {
        this.stepNanos = 1_000_000_000L / updatesPerSecond;
        this.stepSeconds = 1.0 / updatesPerSecond;
        this.update = update;
        this.render = render;
    }

    public void start() {
        running = true;
        Thread thread = new Thread(this, "game-loop");
        thread.start();
    }

    public void stop() {
        running = false;
    }

    public int fps() {
        return fps;
    }

    public int ups() {
        return ups;
    }

    @Override
    public void run() {
        try {
            loop();
        } catch (Throwable t) {
            // During development, crash loudly instead of leaving a frozen window.
            t.printStackTrace();
            System.exit(1);
        }
    }

    private void loop() throws InterruptedException {
        long previous = System.nanoTime();
        long accumulator = 0;
        long counterStart = previous;
        int frames = 0;
        int updates = 0;

        while (running) {
            long now = System.nanoTime();
            accumulator += Math.min(now - previous, MAX_FRAME_NANOS);
            previous = now;

            while (accumulator >= stepNanos) {
                update.accept(stepSeconds);
                accumulator -= stepNanos;
                updates++;
            }

            render.run();
            frames++;

            if (now - counterStart >= 1_000_000_000L) {
                fps = frames;
                ups = updates;
                frames = 0;
                updates = 0;
                counterStart = now;
            }

            // Sleep until the next update is due.
            long untilNextStep = stepNanos - accumulator - (System.nanoTime() - now);
            if (untilNextStep > 1_000_000L) {
                Thread.sleep(untilNextStep / 1_000_000L);
            }
        }
    }
}
