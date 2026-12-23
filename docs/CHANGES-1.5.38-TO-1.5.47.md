# Changelog: 1.5.38 to 1.5.47 (7 to 19 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. Ten releases since 6 December, in one list. Numbers are defaults and
can be changed in the synced config. Full details are in the Contraptions Manual and `docs/REFERENCE.md`. Each release on its own is in `CHANGELOG.md`.

## New

- **New themed sheep: the Glitch sheep** (1.5.47). Infuse a sheep with an **Ender Pearl**, with 2 Popped Chorus Fruit
  and an Amethyst Shard at the altar (20,000 FE). Its fleece is violet flecked with cyan, and it shimmers.
  - It **glitches**: at random it jumps a few pixels, its head snaps round, its legs jerk, its body twists, it pops
    bigger or smaller or drops out of the frame, and magenta-and-black missing-texture patches flash on it. Much
    worse in the three seconds before it blinks. Only drawn that way: the sheep doesn't move. Client config
    `glitchSheepEffects` turns it off.
  - Every 30 to 90 seconds it **blinks out** for 5 to 20 seconds: invisible, untouchable and not counted. It comes
    back on safe ground within 8 blocks, fences or no fences.
  - When it comes back its fleece **settles on the wool** of one of the plain resource sheep within 8 blocks.
    Shearing it gives **half** that wool, or its own Glitch Wool with no sheep near. Glitch Wool separates into 1
    Ender Pearl and 1 Amethyst Shard, with a 10% chance of a Chorus Fruit.
  - **Quirk:** it escapes pens. A **Herd Counter** that counts it observes it: it stops blinking and glitching.
  - Jade shows what its fleece settled on, what it could settle on next and whether it's observed.
  - New advancement *Ewe Found a Glitch*; the wool challenge now needs 30 wools.
  - Config: `[glitch_sheep]` `jumpRadius` (8) and `countersObserve` (true).
- **New generator: the Tidal Basin** (1.5.39), between the mid and late tiers. Put it on the bank of a pool (the 7x7
  in front of it, down to 4 deep) with Tide sheep swimming in it.
  - Each sheep makes 625 FE/t on average, up to 4. A smaller pool makes less, down to half.
  - Its output follows the tide, high at noon and midnight and low at dawn and dusk: four sheep in a full pool make
    1,000 to 4,000 FE/t, 2,500 on average. The moon sets the swing: 250 to 4,750 at full moon, 1,750 to 3,250 at new
    moon.
  - It stores 200,000 FE and pushes up to 10,000 FE/t out of every face but its pool's.
  - **Quirk:** if its buffer is full near high tide it overflows, spilling a water source round its pool every 30
    seconds.
  - A window with the day's tide drawn as a wave, the moon, its sheep, pool and buffer; Jade, JEI, the Machine Status
    Panel (*Flowing*, *Overflowing*), and a comparator that reads the tide. Building one gets you *Making Waves*.
  - Config: `[tidal_basin]` (`meanPerSheep`, `swingPerSheep`, `overflowSeconds`).
  - A Tidal Basin chapter in the Contraptions Manual's Power tab, and one in the test world at cell (0, 3).
- **New item: the Tide Core** (1.5.40), the heart of a Tidal Basin. Craft it from four Nautilus Shells and four
  Prismarine Crystals round a Tide Wool Bale. The basin's recipe takes it where it took a Heart of the Sea, so you no
  longer need buried treasure to build one. The Heart of the Sea still can't be crafted, so Conduits stay as rare as
  before. Basins already built aren't affected.
- **I/O panel on every machine that holds items** (1.5.45 and 1.5.46): a hopper tab on the left of the window shows
  the machine's six sides as seen from its front, each with the block beside it, in its mode's colour.
  - Click a side to change what hoppers and pipes may do there; right-click goes back one. The modes are
    Input/Output (green), Input (blue), Output (orange) and Off (grey).
  - On the Mechanical Separator, Wool Packer, Infusion Altar, Automatic Shears, Snow Sheep Chiller, Grass Seeder,
    Fleece Trawler and Implosion Chamber, and on the Blaze Sheep Furnace, Sheep Treadmill, Thermal Reaction Chamber
    and Mycelial Generator. On generators it covers items only: power and fluids go through every side as before.
  - Every side starts as Input/Output, so nothing changes until you set one. The Mechanical Separator starts with the
    sides it always had, and now pushes its outputs into any side set to Output, not only the bottom.
  - A side only narrows what the machine allows: an input slot never gives up items, whatever its side says.
  - The settings stay with the machine when it's broken or picked up with the wrench.
- **The Fleece Trawler takes Range and Yield cards** (1.5.44), as well as Speed:
  - **Range:** its pool reaches 9 wide and 8 out (still 4 deep). A full 9x8 pool hauls about 23% faster than a full
    7x7.
  - **Yield:** each haul brings up one more of each catch that stacks: fish, junk or the lure's resource. An
    enchanted rod or book is still one.

## Changes

- **The Tide Core looks like one of the mod's parts** (1.5.41 and 1.5.42): a riveted blue-steel plate with gold pins,
  like the upgrade cards, with the Tidal Basin's brass ring round a glowing core of Tide water. The first round blue
  orb looked too much like a Heart of the Sea.
- **The I/O panel's cells are a little bigger** (1.5.46), so a full block beside a side no longer hides that side's
  colour.
- The separator config's `pipesTakeOutputsFromAnySide` now sets how its input sides start in the I/O panel (1.5.45).
- The Yield card's tooltip now reads "Outputs: +1 of each", since it's no longer only the separator's (1.5.44).
- **The reference guide reads as a guide** (1.5.38): notes like "(since 1.5.20)" and old config names are gone from
  `docs/REFERENCE.md` and `docs/CONFIGURATION.md`; that history is in the changelog.

## Fixes

- **Each upgrade card's "Goes in" line is read from the machines that take it** (1.5.43), so it can't go out of date.
  The old lines named the Powered Furnace, which is gone, and left out the Fleece Trawler, Implosion Chamber and
  Grass Seeder.
- **JEI shows which cards every card-taking machine takes** (1.5.43). It had pages for only five of the eight.
- **The Fleece Trawler, Implosion Chamber and Grass Seeder keep their cards when broken** (1.5.43), like the other
  five. Before, cards in them were lost.
- **Four unused translation lines removed** (1.5.38).

## For developers

- **GameTests: 242 to 261**, on all three versions. New ones cover the Tidal Basin (its tide, moon and pool maths,
  needing water and Tide sheep, following the tide and moon, overflowing), the Tide Core and basin recipes, every
  card-taking machine keeping its cards, the Fleece Trawler's Range and Yield cards, the I/O panel on every machine
  that holds items, and the Glitch sheep (blinking out and back, coming back only on safe ground, settling on nearby sheep, being
  saved while gone, and the Herd Counter).
- **New unit test, `LangKeysTest`** (1.5.38): fails if the code or a data file asks for a translation key, written
  out in full, that has no line in `en_us.json`. 28 unit tests in all.
- **New harness scenes:** `tidal_basin`, `io_panel`, `io_panel_generators`, `mouse_tweaks` and `glitch_sheep`.
- **Mouse Tweaks is in the dev runs** (after 1.5.46), to check its drags in machine windows. It isn't a dependency,
  and the released jar is unchanged.
- The GuideME page slug keeps "I/O" as `io`, so the I/O panel page stays `io_panel.md`.
