package com.frymaker.ui;

import com.frymaker.engine.Assets;
import com.frymaker.engine.Sprite;
import com.frymaker.entities.Doneness;
import java.awt.Color;
import java.util.EnumMap;
import java.util.Map;

/**
 * Every sprite the game draws, loaded once. Sources live in art/sprites/*.txt.
 *
 * Fries are drawn once in golden colors (yellow + orange) and recolored here for the
 * other stages, so a fry redraw in Aseprite updates raw, soggy, golden and burnt at once.
 */
public final class Art {

    // Items
    public static final Sprite POTATO = Assets.sprite("item_potato");
    public static final Sprite SALT_ON_FRIES = Assets.sprite("item_salt");
    /** Frames: S, M, L (same order as BoxSize). */
    public static final Sprite BOX = Assets.sprite("box");
    public static final Sprite SALT_ON_BOX = Assets.sprite("box_salt");
    /** Frames: S, M, L. */
    public static final Sprite KETCHUP_ON_BOX = Assets.sprite("box_ketchup");

    // Stations
    public static final Sprite BIN = Assets.sprite("station_bin");
    public static final Sprite BOARD = Assets.sprite("station_board");
    public static final Sprite FRYER = Assets.sprite("station_fryer");
    /** Same fryer with its outline turned yellow, flashed as a "hurry!" warning. */
    public static final Sprite FRYER_WARNING = FRYER.recolor(Map.of(Palette.DARK_NAVY, Palette.YELLOW));
    /** Frames: calm, then a 3-frame bubbling loop. */
    public static final Sprite FRYER_OIL = Assets.sprite("fryer_oil");
    public static final Sprite SALT_SHAKER = Assets.sprite("station_salt");
    public static final Sprite SHELF = Assets.sprite("shelf");
    public static final Sprite TRASH = Assets.sprite("station_trash");
    public static final Sprite BELL = Assets.sprite("station_bell");
    public static final Sprite KETCHUP = Assets.sprite("station_ketchup");

    // People
    /** Frames: stand, walk A, walk B. Key colors are swapped per customer (see CustomerArt). */
    public static final Sprite CUSTOMER = Assets.sprite("customer");
    /** Frames: neutral, happy, worried, angry. */
    public static final Sprite CUSTOMER_FACE = Assets.sprite("customer_face");
    /** Frames: pompadour, ponytail, bob, paper hat. Key color 0 is the hair. */
    public static final Sprite CUSTOMER_HAIR = Assets.sprite("customer_hair");
    /** The player. Frames: stand, walk A, walk B. */
    public static final Sprite CHEF = Assets.sprite("chef");

    // Room
    /** Mint subway tile, 32x10, repeats to fill any wall. */
    public static final Sprite SUBWAY = Assets.sprite("tile_subway");
    /** Checker band, chrome rail and cherry vinyl along the bottom of a wall (32x25). */
    public static final Sprite WALL_TRIM = Assets.sprite("tile_wall_trim");
    public static final Sprite KITCHEN_TILE = Assets.sprite("tile_kitchen");
    public static final Sprite KITCHEN_COUNTER = Assets.sprite("kitchen_counter");
    public static final Sprite PASS_COUNTER = Assets.sprite("pass_counter");
    public static final Sprite PASS_WALL = Assets.sprite("pass_wall");
    /** Frames: closed, open. */
    public static final Sprite DOOR = Assets.sprite("door");
    public static final Sprite WALL_LAMP = Assets.sprite("wall_lamp");
    /** Frames: lit, off. */
    public static final Sprite NEON_OPEN = Assets.sprite("neon_open");
    public static final Sprite FLOOR = Assets.sprite("tile_floor");
    public static final Sprite COUNTER = Assets.sprite("tile_counter");
    public static final Sprite MENU_BOARD = Assets.sprite("menu_board");

    // UI
    /** Frames: earned, lost. */
    public static final Sprite STAR = Assets.sprite("icon_star");
    /** Frames: salt, no salt. */
    public static final Sprite SALT_ICON = Assets.sprite("icon_salt");
    public static final Sprite FONT = Assets.sprite("font");

    // Fries in every cooking stage, made by recoloring the golden originals.
    private static final Sprite FRIES_GOLDEN = Assets.sprite("item_fries");
    private static final Sprite BOX_FRIES_GOLDEN = Assets.sprite("box_fries");
    private static final Sprite FRYER_FRIES_GOLDEN = Assets.sprite("fryer_fries");

    // Fries are drawn with three golden tones: WARM_LIGHT highlight, YELLOW body, ORANGE shade.
    private static final Map<Color, Color> RAW = Map.of(
            Palette.WARM_LIGHT, Palette.CHROME_LIGHT, Palette.YELLOW, Palette.WHITE, Palette.ORANGE, Palette.PEACH);
    public static final Sprite FRIES_RAW = FRIES_GOLDEN.recolor(RAW);
    private static final Map<Doneness, Sprite> FRIES = byDoneness(FRIES_GOLDEN);
    private static final Map<Doneness, Sprite> BOX_FRIES = byDoneness(BOX_FRIES_GOLDEN);
    private static final Map<Doneness, Sprite> FRYER_FRIES = byDoneness(FRYER_FRIES_GOLDEN);

    private Art() {}

    public static Sprite fries(Doneness d) {
        return FRIES.get(d);
    }

    /** Frames: S, M, L. */
    public static Sprite boxFries(Doneness d) {
        return BOX_FRIES.get(d);
    }

    public static Sprite fryerFries(Doneness d) {
        return FRYER_FRIES.get(d);
    }

    private static Map<Doneness, Sprite> byDoneness(Sprite golden) {
        Map<Doneness, Sprite> m = new EnumMap<>(Doneness.class);
        m.put(Doneness.SOGGY, golden.recolor(Map.of(
                Palette.WARM_LIGHT, Palette.WHITE, Palette.YELLOW, Palette.PEACH, Palette.ORANGE, Palette.LIGHT_GREY)));
        m.put(Doneness.GOLDEN, golden);
        m.put(Doneness.BURNT, golden.recolor(Map.of(
                Palette.WARM_LIGHT, Palette.WOOD_LIGHT, Palette.YELLOW, Palette.BROWN, Palette.ORANGE, Palette.WOOD_DARK)));
        return m;
    }
}
