import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import javax.imageio.ImageIO;

/**
 * Builds the app icon from the game's own sprites: a big golden, salted box of fries on a
 * mint rounded square. The 16x16 pixel design is scaled up by whole numbers (so every
 * pixel stays crisp) to each size an icon needs.
 *
 * Run with:  ./gradlew appIcon
 *   or:      java art/tools/BuildIcon.java src/main/resources/sprites packaging
 *
 * Writes packaging/icon.png (1024x1024) and, on macOS, packaging/FryMaker.icns.
 */
public class BuildIcon {

    private static final int BASE = 16;
    private static final int SKY = 0xFF77D6C3;   // palette 'j', diner mint
    private static final int LARGE_BOX = 2;      // frame index for size L

    public static void main(String[] args) throws Exception {
        Path sprites = Path.of(args[0]);
        Path out = Path.of(args[1]);
        Files.createDirectories(out);

        BufferedImage base = new BufferedImage(BASE, BASE, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < BASE; y++) {
            for (int x = 0; x < BASE; x++) {
                if (!isCorner(x, y)) {
                    base.setRGB(x, y, SKY);
                }
            }
        }
        Graphics2D g = base.createGraphics();
        drawFrame(g, sprites.resolve("box_fries.png"), LARGE_BOX);
        drawFrame(g, sprites.resolve("box_salt.png"), LARGE_BOX);
        drawFrame(g, sprites.resolve("box.png"), LARGE_BOX);
        g.dispose();

        ImageIO.write(scale(base, 1024), "png", out.resolve("icon.png").toFile());

        if (System.getProperty("os.name").toLowerCase().contains("mac")) {
            Path iconset = Files.createTempDirectory("FryMaker").resolve("FryMaker.iconset");
            Files.createDirectories(iconset);
            for (int size : new int[] {16, 32, 128, 256, 512}) {
                ImageIO.write(scale(base, size), "png", iconset.resolve("icon_" + size + "x" + size + ".png").toFile());
                ImageIO.write(scale(base, size * 2), "png",
                        iconset.resolve("icon_" + size + "x" + size + "@2x.png").toFile());
            }
            Process p = new ProcessBuilder("iconutil", "-c", "icns", iconset.toString(),
                    "-o", out.resolve("FryMaker.icns").toString()).inheritIO().start();
            if (p.waitFor() != 0) {
                throw new IOException("iconutil failed");
            }
            try (Stream<Path> files = Files.walk(iconset.getParent())) {
                files.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
            }
        }
        System.out.println("Built app icon into " + out);
    }

    /** Knock out two pixels at each corner for a rounded square. */
    private static boolean isCorner(int x, int y) {
        int cx = Math.min(x, BASE - 1 - x);
        int cy = Math.min(y, BASE - 1 - y);
        return cx + cy < 2;
    }

    private static void drawFrame(Graphics2D g, Path sheet, int frame) throws IOException {
        BufferedImage img = ImageIO.read(sheet.toFile());
        int w = BASE;
        g.drawImage(img, 0, 0, w, BASE, frame * w, 0, (frame + 1) * w, BASE, null);
    }

    private static BufferedImage scale(BufferedImage src, int size) {
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(src, 0, 0, size, size, null);
        g.dispose();
        return out;
    }
}
