package com.frymaker.engine;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;

/**
 * Loads sprite sheets from {@code src/main/resources/sprites/}. Frame sizes come from
 * {@code index.properties}, which art/tools/BuildSprites.java writes next to the PNGs.
 *
 * Each sprite is loaded once and cached.
 */
public final class Assets {

    private static final String DIR = "/sprites/";
    private static final Map<String, Sprite> CACHE = new ConcurrentHashMap<>();
    private static final Properties INDEX = loadIndex();

    private Assets() {}

    public static Sprite sprite(String name) {
        return CACHE.computeIfAbsent(name, Assets::load);
    }

    /** Every sprite name listed in the index. */
    public static Set<String> names() {
        return new TreeSet<>(INDEX.stringPropertyNames());
    }

    private static Sprite load(String name) {
        String entry = INDEX.getProperty(name);
        if (entry == null) {
            throw new IllegalStateException("No sprite named '" + name + "' in sprites/index.properties."
                    + " Add art/sprites/" + name + ".txt and run ./gradlew sprites");
        }
        String[] parts = entry.split(",");
        try (InputStream in = Assets.class.getResourceAsStream(DIR + name + ".png")) {
            if (in == null) {
                throw new IllegalStateException("Missing " + DIR + name + ".png. Run ./gradlew sprites");
            }
            BufferedImage image = ImageIO.read(in);
            return new Sprite(image, Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
        } catch (IOException e) {
            throw new UncheckedIOException("Couldn't read sprite " + name, e);
        }
    }

    private static Properties loadIndex() {
        Properties p = new Properties();
        try (InputStream in = Assets.class.getResourceAsStream(DIR + "index.properties")) {
            if (in == null) {
                throw new IllegalStateException("Missing sprites/index.properties. Run ./gradlew sprites");
            }
            p.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return p;
    }
}
