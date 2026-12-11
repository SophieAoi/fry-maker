# Fry Maker

A little pixel art game where you run a fry stand. Chop potatoes, fry them,
salt them, box them up and serve them before the timer runs out. Made this for fun to practice coding in Java and also having a little fun with the pixel art!

Made with plain Java (Swing/Java2D), no game engine.

## Running it

You need Java 21 or newer. Gradle comes with the project, so from the project folder just run:

```
./gradlew run
```

`./gradlew build` compiles and runs the tests, and `./gradlew jar` makes a jar in `build/libs/`.

## Making the app

To build a Mac app you can double-click (Java is bundled inside, so it runs on Macs
without Java installed):

```
./gradlew packageApp    # build/dist/Fry Maker.app
./gradlew packageDmg    # build/dist/Fry Maker-1.0.0.dmg, to share
```

The app isn't signed with an Apple developer account, so the first time someone opens
it macOS will say it can't check it. Right-click the app, choose Open, then Open again.
After that it opens normally.

On Windows or Linux, `./gradlew packageApp` builds that system's version instead.

## How to play

The first time you play, tips at the bottom and a yellow arrow walk you through
your first order (and nobody loses patience until you've served once).

You're the chef. Customers come in through the front door on the left and line up
at the pass; the kitchen is on the right. Click anything in the kitchen and the chef
walks over and uses it, carrying whatever you're holding.

Grab a potato from the bin and put it on the cutting board. Click the board
3 times to chop it, then once more to pick up the fries.

Drop them in one of the fryers and watch the bar above it. Take them out while
it's green. Too early and they're soggy, too late and they burn.

Customers line up at the counter with a bubble showing what they want: the box
size, and salt or no salt (a crossed-out shaker means no salt). Make it, then
click SERVE to hand it to whoever's at the front. Get it right and they pay,
plus a tip if they didn't wait long. Get it wrong and they leave without paying.
If something goes wrong, throw it in the trash.

Keep an eye on the bar under each order. If it runs out, the customer walks
out and you lose a star.

Every day the money you make goes into your wallet. Reach the day's goal to move
on to the next one (it gets busier and the goal goes up). Between days you can
spend your wallet in the shop on things like a sharper knife, hotter oil, or
ketchup as a new menu item. Your progress saves automatically.

Other keys:

- Esc, P or the II button in the top bar pauses. The game also pauses itself if you
  switch to another window
- M turns the music on or off, N does the same for sound effects
- F3 shows FPS and the mouse position

Volume and window size are in Settings: on the title screen, in the pause menu, and in
the shop between days.
Your save and settings live in `~/.fry-maker/`. Delete that folder to start completely fresh.

## Where things are

- `src/main/java/com/frymaker/` has the game code
- `src/main/resources/sprites/` has the sprite PNGs the game loads
- `art/sprites/` has the sprites drawn as text, one character per pixel.
  Run `./gradlew sprites` after editing them (more in `art/README.md`)
- `src/main/resources/sounds/` has the sound effects and music. They're made by
  `art/tools/BuildSounds.java`, run `./gradlew sounds` to rebuild them
- `packaging/` has the app icon, built from the sprites with `./gradlew appIcon`
- `docs/DESIGN.md` has the design notes (rules, timings, art specs)

## To do

- [x] Project setup and design doc
- [x] Window, game loop and pixel scaling
- [x] Stations and cooking
- [x] Customers with orders and patience
- [x] Real pixel art and animations
- [x] Sound and effects
- [x] More days, upgrades and new menu items
- [x] Polish and release
