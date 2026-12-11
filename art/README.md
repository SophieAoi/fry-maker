# Art

All the game's sprites are drawn as text in `art/sprites/`. Each character is one pixel,
using the 32-color "Diner" palette in `palette/fry-maker.gpl` (import it into Aseprite):

```
0 black        8 cherry red    g ink (black tiles)   o neon pink
1 plum-black   9 orange        h charcoal            p neon pink core
  (outlines)   a butter yellow i mint light          q neon cyan
2 dark cherry  b green         j mint (wall)         r neon cyan core
3 deep teal    c turquoise     k teal (grout)        s cherry dark
4 brown        d lavender      l chrome light        t wood dark
5 dark grey    e pink          m chrome              u wood light
6 steel        f peach         n chrome dark         v warm light
7 cream
. transparent
```

The art style: 1950s diner. Mint tile, chrome, cherry vinyl, black-and-cream checker,
neon. Light comes from the top-left; every sprite has a 1px plum-black outline.

A sprite file looks like this:

```
size 16x16
// comments start with //
@frame idle
....11111111....
..11199994441...
................ *3      <- "*3" repeats a row 3 times
```

Frames are laid out left to right in the PNG, in the order they appear in the file.

After changing a `.txt` file, run:

```
./gradlew sprites
```

That rebuilds the PNGs in `src/main/resources/sprites/`, which is what the game loads.

## Editing in Aseprite / LibreSprite instead

You can also open the PNGs in `src/main/resources/sprites/` and paint on them directly.
Keep the image size the same, since frame sizes are read from `index.properties`. If you do,
delete the matching `.txt` file, or `./gradlew sprites` will overwrite your changes.

## Things the game recolors

- Fries (`item_fries`, `box_fries`, `fryer_fries`) are drawn golden in three tones: warm light `v`,
  yellow `a` and orange `9`. The game swaps those colors to make raw, soggy and burnt fries.
- The customer is drawn with key colors: shirt `c` + `d`, skin `f` + `e`. Hairstyles are a separate
  sheet (`customer_hair`: pompadour, ponytail, bob, paper hat) drawn with key color `0` for the hair.
  Each customer gets their own shirt, skin, hairstyle and hair color.

## The font

`sprites/font.txt` uses a different format, one character per line:

```
A .###./#...#/#...#/#####/#...#/#...#/#...#
```

Rows are separated by `/`, `#` is ink. Cells are 5x9 and empty columns are trimmed,
so narrow letters like `i` take less space.

## Sounds

The sound effects and music aren't recorded. They're built by `tools/BuildSounds.java`
from simple old-console voices (square, triangle, sine, saw and noise) with pitch slides
and fades. To change one, edit its numbers in `main()` and run:

```
./gradlew sounds
```

The music is an 8-bar loop written out as notes in `music()`, so you can rewrite the tune there.

You can also drop in your own `.wav` (for example from [jsfxr](https://sfxr.me/)) with the same
file name in `src/main/resources/sounds/`. Running `./gradlew sounds` again would overwrite it.
