# Fry Maker

A pixel-art Java game about preparing and serving fries.

## Requirements

- JDK 21 or newer (no global Gradle needed; the wrapper downloads it)

## Run

```sh
./gradlew run       # launch the game
./gradlew build     # compile + test
./gradlew jar       # build/libs/fry-maker-0.1.0.jar
```

## How to play

1. Click the **BIN** to grab a potato, then click the **BOARD** to place it.
2. Click the board 3 more times to chop it, then once more to pick up the cut fries.
3. Drop them in a **FRYER**. Watch the bar: pull them out while it's **green** (6-10 s).
4. Optional: click **SALT** while holding golden fries.
5. Click a box size (**S / M / L**), then click **SERVE** on the counter to get paid.
6. Messed up? Click **TRASH**.

## Controls

| Input | Action |
|---|---|
| Left click | Use a station (what happens depends on what you're holding) |
| `Esc` / `P` | Pause (then `Q` quit to title, `E` end day) |
| `F3` | Debug overlay (FPS, UPS, mouse position) |

Resize the window freely: the game scales by whole numbers and letterboxes so pixels stay crisp.

## Project layout

```
src/main/java/com/frymaker/   game code
src/main/resources/sprites/   exported PNG sprites (loaded at runtime)
src/main/resources/sounds/    .wav sound effects
src/main/resources/fonts/     bitmap font sheets
art/                          source art files (.aseprite) + palette
docs/DESIGN.md                game design doc: rules, timings, art specs
```

## Roadmap

| Phase | Goal | Status |
|---|---|---|
| 0 | Setup & design doc | done |
| 1 | Engine skeleton: window, game loop, pixel scaling, input, scenes | done |
| 2 | Placeholder gameplay: stations, fryer timing, carry items | done |
| 3 | Customers, orders, patience, money | |
| 4 | Pixel art & animation | |
| 5 | Game feel: sound, particles, screen shake | |
| 6 | Progression: days, upgrades, new menu items, saves | |
| 7 | Polish & release packaging | |

See [docs/DESIGN.md](docs/DESIGN.md) for the full spec.
