# Fry Maker: Design Doc

> A small pixel-art kitchen game: cut potatoes, fry them golden, season, box, and serve before customers lose patience.

**Version:** 0.1 (Phase 0)  **Engine:** Plain Java 21 + Swing/Java2D  **Build:** Gradle

---

## 1. Pitch

You run a one-person fry stand. Customers line up with orders. You run between stations, juggling fryer timers, so fries come out golden instead of soggy or burnt. Fast, correct orders earn tips. Slow ones leave angry.

## 2. Core Loop

```
Customer arrives -> Order bubble appears
        |
        v
Take potato -> Cut -> Fry (timing!) -> Salt? -> Box (S/M/L) -> Serve
        |                                                       |
        +------------------ Earn $ + tip <----------------------+
```

A **day** lasts 3 minutes. At the end you see earnings against the day's goal. Later phases add upgrades bought with your earnings between days.

## 3. Controls (mouse-first)

| Action | Input |
|---|---|
| Pick up / place item | Left click on a station |
| Chop at cutting board | Left click repeatedly (3 chops) |
| Drop held item in trash | Click the trash can |
| Pause | `Esc` / `P` |
| Debug overlay (FPS, mouse) | `F3` |

The player holds **one item at a time**. It follows the cursor.

## 4. Stations

| Station | Accepts | Does | Outputs |
|---|---|---|---|
| **Potato Bin** | nothing | infinite supply | Raw Potato |
| **Cutting Board** | Raw Potato | 3 clicks to chop | Cut Fries |
| **Fryer** (2 baskets) | Cut Fries | cooks over time (see §5) | Soggy / Golden / Burnt Fries |
| **Salt Shaker** | Golden Fries | 1 click | Salted Fries |
| **Box Rack** (S/M/L) | Fries (any) | places fries in chosen box | Boxed Order |
| **Counter** | Boxed Order | serve to the front customer | $ |
| **Trash Can** | anything | discards | nothing |

## 5. Item States & Fryer Timing

```
RAW_POTATO --chop x3--> CUT --fryer--> SOGGY --> GOLDEN --> BURNT
                                       0-6s      6-10s      >10s
GOLDEN --salt--> GOLDEN_SALTED
any fries --box--> BOXED(size, salted, cookState)
```

- Pulling fries out **early** (Soggy) or **late** (Burnt) is allowed, but customers reject them.
- The fryer shows a progress bar: grey while soggy, **green** in the golden window, red when burnt.
- At 8s a "ding" plus blinking warns you before they burn.

## 6. Customers & Orders

- **Order** = size (`S`, `M`, `L`) + salted (`yes`/`no`). Shown as a speech-bubble icon.
- **Patience:** 30s on day 1, shown as a shrinking bar above the head (green, yellow, red).
- **Queue:** max 3 customers. A new one spawns every 12–18s (random) while there is space.
- **Serving** the front customer:
  - Correct and golden: pay the price plus a tip.
  - Wrong size, wrong salt, soggy or burnt: the customer refuses, gets angry and leaves. No pay.
- **Patience runs out:** the customer leaves angry and you lose 1 reputation star (cosmetic in the MVP).

### Pricing

| Size | Price |
|---|---|
| S | $3 |
| M | $4 |
| L | $5 |

**Tip** = `round(2 * remainingPatience / maxPatience)`, so $0–$2.

**Day 1 goal:** $25.

## 6b. Days, Wallet & Upgrades

Each day's earnings go into a **wallet** that carries over. Reaching the goal moves you to the
next day; missing it means replaying the same day (you keep the money). Progress saves to
`~/.fry-maker/save.properties` after every day and every purchase.

### Difficulty per day (`DayRules`)

| | Day 1 | Each later day | Floor |
|---|---|---|---|
| Goal | $25 | +$8 | none |
| Patience | 30 s | -2 s | 18 s |
| Arrival gap | 12-18 s | -1 s / -1.5 s | 6-10 s |

### Shop (between days, each bought once)

| Upgrade | Price | Effect |
|---|---|---|
| Sharp knife | $15 | 2 chops instead of 3 |
| Tip jar | $20 | max tip $3 instead of $2 |
| Hotter oil | $25 | fries cook 25% faster (same golden window, reached sooner) |
| Comfy line | $30 | patience x1.25 |
| Ketchup | $35 | adds a ketchup bottle on the counter; 40% of orders want ketchup (+$1) |

Ketchup goes on **after** boxing. A wrong ketchup choice is refused like wrong salt.

## 7. Screen Layout (320x180 virtual pixels)

A side view of the diner: dining room on the left, kitchen on the right, one floor line.

```
y=0   +----------------------------------------------------------------------------+
      | $12  GOAL $25  [II]           DAY 1                       * * *    2:14    |  HUD (16px)
y=16  +------------------------------+------+-------------------------------------+
      | mint tile wall    [MENU]  lamp| pass | cream tile wall              (clock) |
      |                               | wall | [ketchup] [S][M][L] [SALT]           |  wall shelf, y=72
      | [OPEN]                        |      |  FRYER   FRYER   BOARD   BIN         |  counter top, y=120
      | [door]  cust3  cust2  cust1 ->| bell |         chef walks here      [trash] |
y=140 +---------- checker floor ------+------+-------------------------------------+  floor
y=164 | Holding: ... / TIP: ...                                        ESC menu   |  status bar
y=180 +----------------------------------------------------------------------------+
        x=0                          x=132  x=158                            x=320
```

- **Customers** come in through the front door at the far left, line up at x = 104 / 72 / 40
  (front first, at the pass), and leave back out through the door. The door swings open
  while someone is in the doorway.
- **The chef** walks along the kitchen floor (x = 158..294). Clicking a station sends the chef
  there; the action happens on arrival, and the latest click wins. Whatever you're holding is
  carried in the chef's hands. Walking speed is 180 px/s, so the far end of the kitchen is
  under a second away.
- **Stations**: wall shelf (ketchup, S/M/L boxes, salt), counter (fryer, fryer, board, potato
  crate), floor (trash). SERVE is the bell on the pass.

## 8. Art Direction

| Spec | Value |
|---|---|
| Virtual resolution | **320x180**, integer-scaled (x4 = 1280x720 default) |
| Scaling | Nearest-neighbor only, never smoothed |
| Grid / tile size | **16x16** |
| Palette | **Diner 32**: 32 colors, `0-9a-v` (`art/palette/fry-maker.gpl`) |
| Style | 1950s diner: mint subway tile, chrome, cherry vinyl, black/cream checker, neon |
| Outlines | 1px, plum-black `#241A2E` (not pure black) |
| Light source | Top-left |
| Anti-aliasing | None. Hand-place every pixel |
| Font | 5x9 proportional bitmap font (`art/sprites/font.txt`), caps 7px tall |

### Key palette uses

| Thing | Colors |
|---|---|
| Diner wall | mint `j` tiles, light `i` edges, teal `k` grout |
| Wall trim | ink/cream checker band, chrome rail `l m n`, cherry vinyl `8 s` |
| Counter | chrome edge, cream `7` laminate with mint/pink flecks |
| Floor | charcoal `h` and cream `7` checker |
| Potato | wood light `u`, brown `4`, wood dark `t` |
| Golden fries | warm light `v`, yellow `a`, orange `9` |
| Burnt fries | wood light, brown, wood dark |
| Cartons | cherry `8` and cream `7` stripes |
| Chrome (fryer, bell, trash, shaker cap) | `l` highlight, `6` steel, `m`, `n` |
| Neon | pink `o` with `p` core; cyan `q` with `r` core |

### Sprite sizes

| Asset | Size | Frames |
|---|---|---|
| Items (potato, fries, salt) | 16x16 | 1 |
| Boxes, fries in box, salt on box | 16x16 | 3 (S, M, L) |
| Stations | bin 32x32, board 40x32, fryer 36x32, salt 20x32, trash 24x32, ketchup 16x24 | 1 |
| Fryer oil | 28x9 | 4 (calm + 3 bubbling) |
| Customer body | 24x38 | 3 (stand, walk A, walk B) |
| Customer faces | 12x7 | 4 (neutral, happy, worried, angry) |
| Customer hair | 16x12 | 4 (pompadour, ponytail, bob, paper hat) |
| Icons | star 7x7, salt 6x9 | 2 each |
| Room tiles | subway 32x10, wall trim 32x25, floor 32x32, counter 16x8 | 1 |
| Room props | menu board 64x52, wall lamp 24x40, neon OPEN 30x14 (lit, off), door 28x50 (closed, open) | 1-2 |
| Kitchen | tile 16x8, counter front 16x20, pass wall 26x84, pass counter 26x20, bell 20x12 | 1 |
| Chef | 24x44 | 3 (stand, walk A, walk B) |

### How sprites are made

Each sprite is a text file in `art/sprites/`, one character per pixel using the palette's
hex digits (`0`-`f`, `.` = transparent). `./gradlew sprites` converts them into PNG strips in
`src/main/resources/sprites/` plus an `index.properties` with frame sizes. See `art/README.md`.

Some art is recolored in code instead of drawn several times:

- **Fries** are drawn once in golden colors. Raw, soggy and burnt versions swap yellow/orange
  for other palette colors.
- **Customers** are drawn in key colors (shirt blue/lavender, skin peach/pink, hair black) that
  are swapped per customer: 6 shirts x 3 skin tones x 5 hair colors.
- **Fryer warning**: the fryer's navy outline is swapped to yellow and flashed.

## 9. Technical Decisions

| Decision | Choice | Why |
|---|---|---|
| Language | Java 21 (built with installed JDK 23) | Modern Java, no deps |
| Rendering | Java2D onto a 320x180 `BufferedImage`, scaled to window | Simple, pixel-perfect |
| Loop | Fixed timestep 60 updates/sec, render as fast as allowed | Deterministic timers |
| Audio | `javax.sound.sampled` (Phase 5) | Built-in |
| Build | Gradle wrapper (`./gradlew run`) | No global installs |
| Save data | Properties/JSON file in `saves/` (Phase 6) | Simple |

### Package layout (planned)

```
com.frymaker
  Main
  engine/    GameLoop, Window, Input, Scene, SceneManager, Assets, Animation
  game/      TitleScene, GameScene, EndOfDayScene
  entities/  Customer, Order, Item, ItemState
  stations/  Station, PotatoBin, CuttingBoard, Fryer, SaltShaker, BoxRack, Counter, TrashCan
  ui/        Hud, ProgressBar, PixelFont
```

## 10. Scope

### MVP (Phases 1–5) is done when

- [ ] One 3-minute day is playable from start to finish
- [ ] All stations in §4 work
- [ ] Customers queue, order, lose patience, pay and tip
- [ ] All placeholder rectangles are replaced with pixel art
- [ ] Basic SFX: sizzle, chop, ding, cash, angry

### Phase 6 (done)

- Multi-day progression and difficulty ramp (§6b)
- Upgrade shop: sharp knife, tip jar, hotter oil, comfy line
- Ketchup as a new menu item
- Save/load with continue and new game on the title screen

### Phase 7 (done)

- Settings screen: music and sound volume, window size (saved to `~/.fry-maker/settings.properties`)
- Pause menu with buttons; auto-pause when the window loses focus
- First-day tutorial: context-aware tips plus an arrow, and frozen patience until the first serve
- Version 1.0.0, app icon, and `packageApp` / `packageDmg` builds with Java bundled

### Ideas for later

- More sauces (mayo, cheese), curly or sweet-potato fries
- A third fryer basket (needs a layout change)
- Fullscreen mode, key rebinding
- A signed and notarized build so macOS doesn't warn on first open

### Out of scope

Keyboard-only movement around the kitchen, multiplayer, mobile, and procedural levels.

## 11. Tools

- **Pixel art:** [Aseprite](https://www.aseprite.org/) (paid), [LibreSprite](https://libresprite.github.io/) (free), or [Piskel](https://www.piskelapp.com/) (free, browser). Import `art/palette/fry-maker.gpl` as the palette.
- **SFX:** [jsfxr](https://sfxr.me/) for retro sound effects (Phase 5).
- **IDE:** VS Code with the "Extension Pack for Java", or IntelliJ IDEA Community.
