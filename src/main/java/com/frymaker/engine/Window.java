package com.frymaker.engine;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * The OS window. Takes the finished low-resolution frame and blits it to the screen
 * with nearest-neighbor, whole-number scaling (see {@link Viewport}).
 *
 * Construct on the Swing Event Dispatch Thread; {@link #present} is called from the
 * game-loop thread (standard "active rendering" with a {@link BufferStrategy}).
 */
public final class Window {

    private static final Color LETTERBOX = Color.BLACK;

    private final int virtualWidth;
    private final int virtualHeight;
    private final Input input;
    private final JFrame frame;
    private final Canvas canvas;
    private final BufferStrategy strategy;
    private Viewport viewport;

    public Window(String title, int virtualWidth, int virtualHeight, int scale, Input input) {
        this.virtualWidth = virtualWidth;
        this.virtualHeight = virtualHeight;
        this.input = input;

        canvas = new Canvas();
        int s = Math.min(scale, largestScaleThatFits(virtualWidth, virtualHeight));
        canvas.setPreferredSize(new Dimension(virtualWidth * s, virtualHeight * s));
        canvas.setBackground(LETTERBOX);
        canvas.setIgnoreRepaint(true);
        canvas.setFocusTraversalKeysEnabled(false); // let the game receive Tab
        canvas.addKeyListener(input);
        canvas.addMouseListener(input);
        canvas.addMouseMotionListener(input);
        canvas.addFocusListener(input);

        frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setIgnoreRepaint(true);
        frame.add(canvas);
        frame.pack();
        frame.setMinimumSize(new Dimension(virtualWidth + 32, virtualHeight + 64));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        canvas.createBufferStrategy(2);
        strategy = canvas.getBufferStrategy();
        canvas.requestFocus();
    }

    /**
     * Resizes the window to {@code scale} times the virtual size (capped to what fits on
     * screen), keeping it centered where it was. Safe to call from any thread.
     */
    public void resize(int scale) {
        int s = Math.min(scale, largestScaleThatFits(virtualWidth, virtualHeight));
        SwingUtilities.invokeLater(() -> {
            var center = new java.awt.Point(frame.getX() + frame.getWidth() / 2, frame.getY() + frame.getHeight() / 2);
            canvas.setPreferredSize(new Dimension(virtualWidth * s, virtualHeight * s));
            frame.pack();
            frame.setLocation(center.x - frame.getWidth() / 2, center.y - frame.getHeight() / 2);
        });
    }

    /** The biggest whole-number scale whose window fits on the main screen (at least 1). */
    public static int largestScaleThatFits(int virtualWidth, int virtualHeight) {
        if (GraphicsEnvironment.isHeadless()) {
            return Integer.MAX_VALUE;
        }
        Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        // Leave room for the title bar.
        return Math.max(1, Math.min(usable.width / virtualWidth, (usable.height - 40) / virtualHeight));
    }

    /** Scales {@code screen} into the window and shows it. */
    public void present(BufferedImage screen) {
        int w = canvas.getWidth();
        int h = canvas.getHeight();
        if (w <= 0 || h <= 0) {
            return; // minimized
        }

        Viewport vp = Viewport.fit(w, h, virtualWidth, virtualHeight);
        if (!vp.equals(viewport)) {
            viewport = vp;
            input.setViewport(vp);
        }

        do {
            do {
                Graphics2D g = (Graphics2D) strategy.getDrawGraphics();
                try {
                    g.setColor(LETTERBOX);
                    g.fillRect(0, 0, w, h);
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                    g.drawImage(screen, vp.offsetX(), vp.offsetY(),
                            vp.scaledWidth(), vp.scaledHeight(), null);
                } finally {
                    g.dispose();
                }
            } while (strategy.contentsRestored());
            strategy.show();
        } while (strategy.contentsLost());

        Toolkit.getDefaultToolkit().sync(); // avoids stutter on some Linux setups
    }
}
