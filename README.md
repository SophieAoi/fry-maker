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

## Controls

| Input | Action |
|---|---|
| Left click | Pick up / place item |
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
| 2 | Placeholder gameplay: stations, fryer timing, carry items | |
| 3 | Customers, orders, patience, money | |
| 4 | Pixel art & animation | |
| 5 | Game feel: sound, particles, screen shake | |
| 6 | Progression: days, upgrades, new menu items, saves | |
| 7 | Polish & release packaging | |

See [docs/DESIGN.md](docs/DESIGN.md) for the full spec.
