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

## 7. Screen Layout (320x180 virtual pixels)

```
+--------------------------------------------------------------+  y=0
| $ 12   Goal $25            DAY 1            02:14     * * *  |  HUD (16px)
+--------------------------------------------------------------+  y=16
|                                                              |
|   [cust3]   [cust2]   [cust1]  <- queue walks left to right  |  Customer area
|                                 (order bubble)               |  (~64px)
+==================== C O U N T E R ===========================+  y=80
|                                                              |
|  [BIN]  [BOARD]   [FRYER  ][FRYER  ]  [SALT]  [S][M][L] [TR] |  Kitchen
|  32x32   32x32     basket A basket B   16x32   box rack  can |  (~100px)
|                                                              |
+--------------------------------------------------------------+  y=180
```

## 8. Art Direction

| Spec | Value |
|---|---|
| Virtual resolution | **320x180**, integer-scaled (x4 = 1280x720 default) |
| Scaling | Nearest-neighbor only, never smoothed |
| Grid / tile size | **16x16** |
| Palette | **PICO-8 16-color** (`art/palette/fry-maker.gpl`) |
| Outlines | 1px, dark navy `#1D2B53` (not pure black) |
| Light source | Top-left |
| Anti-aliasing | None. Hand-place every pixel |
| Font | 8x8 bitmap pixel font (Phase 4) |

### Key palette uses

| Thing | Colors |
|---|---|
| Raw potato skin / flesh | `#AB5236` / `#FFCCAA` |
| Soggy fries | `#FFCCAA` |
| Golden fries | `#FFEC27` highlight, `#FFA300` shade |
| Burnt fries | `#AB5236`, `#5F574F` |
| Ketchup / fry box | `#FF004D` |
| Fryer metal | `#C2C3C7`, `#5F574F` |
| Oil | `#FFA300` with `#FFEC27` bubbles |

### Sprite sizes

| Asset | Size | Frames |
|---|---|---|
| Items (potato, fries states, boxes) | 16x16 | 1 each |
| Stations | 32x32 (salt 16x32) | fryer: 4-frame bubble loop |
| Customers | 24x40 | idle 2, happy 2, angry 2, walk 4 |
| UI icons (coin, star, bubble) | 8x8 / 16x16 | 1 |
| Kitchen background | 320x180 | 1 |

### File naming

`src/main/resources/sprites/<category>_<name>[_<anim>].png`. Animated sprites are horizontal strips with equal-width frames.

Examples: `item_fries_golden.png`, `station_fryer_bubble.png` (4 frames x 32px = 128x32), `customer_cat_walk.png`.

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

### Later (Phase 6+)

- Sauces (ketchup, mayo, cheese), curly or sweet-potato fries
- Multi-day progression and difficulty ramp
- Upgrade shop (3rd basket, faster chop, patience boost)
- Save/load, settings, tutorial

### Out of scope

Keyboard-only movement around the kitchen, multiplayer, mobile, and procedural levels.

## 11. Tools

- **Pixel art:** [Aseprite](https://www.aseprite.org/) (paid), [LibreSprite](https://libresprite.github.io/) (free), or [Piskel](https://www.piskelapp.com/) (free, browser). Import `art/palette/fry-maker.gpl` as the palette.
- **SFX:** [jsfxr](https://sfxr.me/) for retro sound effects (Phase 5).
- **IDE:** VS Code with the "Extension Pack for Java", or IntelliJ IDEA Community.
