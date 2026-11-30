package com.frymaker.engine;

/**
 * Where the virtual screen sits inside the real window.
 *
 * The game always draws at a fixed virtual resolution (e.g. 320x180). This picks the
 * largest whole-number scale that fits the window and centers the result, leaving black
 * bars (letterboxing) around it. Whole-number scaling keeps every pixel the same size,
 * which is what makes pixel art look crisp.
 */
public record Viewport(int scale, int offsetX, int offsetY, int virtualWidth, int virtualHeight) {

    public static Viewport fit(int windowWidth, int windowHeight, int virtualWidth, int virtualHeight) {
        int scale = Math.max(1, Math.min(windowWidth / virtualWidth, windowHeight / virtualHeight));
        int offsetX = (windowWidth - virtualWidth * scale) / 2;
        int offsetY = (windowHeight - virtualHeight * scale) / 2;
        return new Viewport(scale, offsetX, offsetY, virtualWidth, virtualHeight);
    }

    /** Window pixel X -> virtual pixel X. May fall outside [0, virtualWidth) in the bars. */
    public int toVirtualX(int windowX) {
        return Math.floorDiv(windowX - offsetX, scale);
    }

    /** Window pixel Y -> virtual pixel Y. May fall outside [0, virtualHeight) in the bars. */
    public int toVirtualY(int windowY) {
        return Math.floorDiv(windowY - offsetY, scale);
    }

    public boolean containsVirtual(int x, int y) {
        return x >= 0 && y >= 0 && x < virtualWidth && y < virtualHeight;
    }

    public int scaledWidth() {
        return virtualWidth * scale;
    }

    public int scaledHeight() {
        return virtualHeight * scale;
    }
}
