# Changelog

Numbers are defaults and can be changed in the synced config. Full details are in the Contraptions Manual and
`docs/REFERENCE.md`.
1.5.38 to 1.5.47 (7 to 19 December 2026) are also summed up in one list in
[`docs/CHANGES-1.5.38-TO-1.5.47.md`](docs/CHANGES-1.5.38-TO-1.5.47.md).

## Unreleased

- **New: the Wool Sack.** Five wool of any colour round a String. Use it on a sheep to carry it, and on a block to
  let it out. The sheep comes out as it went in: its infusion and uses left, its stats, its colour and name, a Magnet
  sheep's pulled-in items and a Glitch sheep's state.
  - **Quirk:** the wool keeps growing while you carry it. After 20 minutes in your inventory the sack splits,
    dropping the sheep and 2 to 4 of its wool beside you, and the sack is gone. Time in a chest or crate doesn't
    count. A bar under the item and a *Fleece* line in its tooltip show how full it is.
  - New advancement *Sheep in a Sack*, a Contraptions Manual chapter (Logistics) and a JEI information page.
  - Config: `[wool_sack]` `splitMinutes` (20; 0 = never).
- Contraptions Manual: an *Ender Pearl farm* tip in Themed Sheep (a lone Glitch sheep under a Herd Counter, Automatic
  Shears and a Mechanical Separator), and a pointer to it from the Herd Counter chapter.
- Build: every jar build now checks the finished jar's tags (`checkJarTags`). A tag that names an item, block or tag
  the jar doesn't have fails the build. A stale 1.5.47 jar for 26.1 still named the Woollen Armour, cut in 1.5.17, in
  vanilla's armour tags, and new worlds crashed in FTB Evolution 2.
- Contraptions Manual: a *Copying a rare fleece* tip in Themed Sheep (let a Glitch sheep settle on a Diamond sheep's
  fleece, lead it away and count it in its own pen).

## 1.5.47 (19 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

- **New themed sheep: the Glitch sheep.** Infuse a sheep with an **Ender Pearl**, with 2 Popped Chorus Fruit and an
  Amethyst Shard at the altar (20,000 FE). Its fleece is violet flecked with cyan, and it shimmers.
  - It **glitches**: at random it jumps a few pixels, its head snaps round, its legs jerk, its body twists, it pops
    bigger or smaller or drops out of the frame, and magenta-and-black missing-texture patches flash on its fleece,
    face and legs. Much worse in the three seconds before it blinks; clean and still while a Herd Counter observes
    it. Only drawn that way: the sheep doesn't move. Client config `glitchSheepEffects` turns it off.
  - Every 30 to 90 seconds it **blinks out** for 5 to 20 seconds: invisible, untouchable and not counted. It comes
    back on safe ground within 8 blocks, fences or no fences, with violet sparks gathering a second before.
  - When it comes back its fleece **settles on the wool** of one of the plain resource sheep within 8 blocks, one
    chance per sheep. It never copies themed or legendary sheep.
  - Shearing it gives **half** the wool it settled on, or its own Glitch Wool with no sheep near. Glitch Wool
    separates into 1 Ender Pearl and 1 Amethyst Shard, with a 10% chance of a Chorus Fruit.
  - **Quirk:** it escapes pens. A **Herd Counter** that counts it observes it: it stops blinking and glitching, but
    its fleece stays what it was.
  - Jade shows what its fleece settled on, the odds of what it could settle on next and whether it's observed.
  - New advancement *Ewe Found a Glitch*; the wool challenge now needs 30 wools.
  - Config: `[glitch_sheep]` `jumpRadius` (8) and `countersObserve` (true).
- Mouse Tweaks is in the dev runs, to check its drags in machine windows (not a dependency).

## 1.5.46 (15 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

- **The I/O panel is on the generators that hold items too:** the Blaze Sheep Furnace (its boost), Sheep Treadmill
  (its food), Thermal Reaction Chamber (its hot and cold boosts) and Mycelial Generator (its mushrooms and containers).
  It works as on the processing machines, and covers items only: power and fluids go through every side as before.
  Generators without items (Glow Panels, the Static, Echo, Hume Field and Zero Point generators, the Tidal Basin)
  have no panel.
- The panel's cells are a little bigger, so a full block beside a side no longer hides that side's colour.

## 1.5.45 (15 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

- **I/O panel on every processing machine:** the Mechanical Separator, Wool Packer, Infusion Altar, Automatic Shears,
  Snow Sheep Chiller, Grass Seeder, Fleece Trawler and Implosion Chamber have a hopper tab on the left of their
  window. Open, it shows the machine's six sides as seen from its front, each with the block beside it, in its mode's
  colour.
  - Click a side to change what hoppers and pipes may do there; right-click goes back one. The modes are
    Input/Output (green), Input (blue), Output (orange) and Off (grey).
  - Every side starts as Input/Output, so nothing changes until you set one. The Mechanical Separator starts with the
    sides it always had: in through the top, back, left and right, out through the bottom, nothing through the front.
    It pushes its outputs into any side set to Output, not only the bottom.
  - A side only narrows what the machine allows: an input slot never gives up items, whatever its side says.
  - The settings stay with the machine when it's broken or picked up with the wrench.
- The separator config's `pipesTakeOutputsFromAnySide` now sets how its input sides start in the panel.

## 1.5.44 (14 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

- **The Fleece Trawler takes Range and Yield cards,** as well as Speed:
  - **Range:** its pool reaches a block further each side and a block further out, 9 wide and 8 out (still 4 deep).
    Water past the old 7x7 keeps adding speed: a full 9x8 pool hauls about 23% faster than a full 7x7.
  - **Yield:** each haul brings up one more of each catch that stacks: fish, junk or the lure's resource. An
    enchanted rod or book is still one.
- The Yield card's tooltip now reads "Outputs: +1 of each", since it's no longer only the separator's.

## 1.5.43 (14 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. Fixes to the upgrade cards; no change to what they do.

- **Each card's "Goes in" line is read from the machines that take it,** so it can't go out of date. The old lines
  were written by hand: they named the Powered Furnace, which is gone, and left out the Fleece Trawler, Implosion
  Chamber and Grass Seeder. The Range card said nothing about the Grass Seeder or Implosion Chamber, and the Speed card
  nothing about the trawler, which takes only Speed (a quicker haul).
- **JEI shows which cards every card-taking machine takes,** also read from the same lists. It had pages for only
  five of the eight.
- **The Fleece Trawler, Implosion Chamber and Grass Seeder keep their cards when broken,** like the other five. Before,
  cards in them were lost.

## 1.5.42 (14 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. A new look, no change in game.

- **The Tide Core looks like one of the mod's parts:** a riveted blue-steel plate with gold pins underneath, like the
  upgrade cards, and in the middle the Tidal Basin's brass ring round a glowing core of Tide water, recessed like the
  Functional Machine Block's. The glass capsule from 1.5.41 didn't match anything else in the mod.

## 1.5.41 (11 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. A new look, no change in game.

- **The Tide Core has a new look:** a sealed tide cell, a glass capsule with brass end caps, sea water in its lower
  chamber and a band of Tide wool round its middle. The old round blue orb looked too much like a Heart of the Sea.

## 1.5.40 (10 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

- **New item: the Tide Core**, the heart of a Tidal Basin. Craft it from four Nautilus Shells and four Prismarine
  Crystals round a Tide Wool Bale. The Tidal Basin's recipe takes it where it took a Heart of the Sea, so you no
  longer need buried treasure to build one. The Heart of the Sea itself still can't be crafted, so Conduits stay as
  rare as before. Basins already built aren't affected.

### For developers
- A new GameTest crafts the Tide Core (not from another wool's bale) and the basin from it, and checks a Heart of the
  Sea no longer makes one.

## 1.5.39 (9 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

- **New generator: the Tidal Basin**, between the mid and late tiers. Put it on the bank of a pool (the 7x7 in front of
  it, down to 4 deep) with Tide sheep swimming in it.
  - Each sheep makes 625 FE/t on average, up to 4. A smaller pool makes less, down to half.
  - Its output follows the tide: high at noon and midnight (+375 FE/t a sheep), low at dawn and dusk (−375). Four
    sheep in a full pool make 1,000 to 4,000 FE/t, 2,500 on average.
  - The moon sets the swing: half as big again at full moon (250 to 4,750), half as big at new moon (1,750 to 3,250).
  - It stores 200,000 FE and pushes up to 10,000 FE/t out of every face but its pool's.
  - **Quirk:** if its buffer is full near high tide it overflows, spilling a water source onto an empty block round its
    pool every 30 seconds.
  - A window with the day's tide drawn as a wave and the time marked, the moon, its sheep, pool and buffer; Jade, JEI,
    the Machine Status Panel (*Flowing*, *Overflowing*), and a comparator that reads the tide.
  - Crafted from Prismarine Bricks, a Heart of the Sea (a Tide Core since 1.5.40), Tide wool, a Functional Machine Block and a Hume Energy Cube.
    Building one gets you *Making Waves*.
  - Config: `[tidal_basin]` (`meanPerSheep`, `swingPerSheep`, `overflowSeconds`).
- **Contraptions Manual:** a Tidal Basin chapter in the Power tab, with a 3D diagram in the GuideME version.
- **Test world:** cell (0, 3), where the Wool Burners were, has a Tidal Basin on a full pool with four Tide sheep, an
  Energy Meter and two cubes; the Machine Status Panel shows it.

### For developers
- 4 new GameTests (the tide, moon and pool maths; it needs water and Tide sheep; it follows the tide and the moon; it
  overflows when full at high tide) and a `tidal_basin` harness scene.

## 1.5.38 (7 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. Tightening up: no change in game.

- **Four unused translation lines removed** (an old Mycelial Generator line, an old Zero Point pair line and two old
  pipe messages). Every other line is still used.
- **The reference guide reads as a guide:** notes like "(since 1.5.20)", "it was a crowbar before" and old config
  names are gone from `docs/REFERENCE.md` and `docs/CONFIGURATION.md`; that history is in this changelog. Notes on what
  still loads from old worlds (the old wrench ID, Vacuum sheep, the four old config files) stay.

### For developers
- **New unit test, `LangKeysTest`:** fails if the code or a data file asks for a translation key, written out in
  full, that has no line in `en_us.json`. Keys put together while the game runs aren't covered.

## 1.5.37 (5 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. Tightening up: no change in game.

### For developers
- **One set of packages:** the `sheep/` and `mycelial/` halves, left from when this was two mods, are merged into
  top-level packages (`block/`, `blockentity/`, `menu/`, `client/`, `network/`, `compat/` and so on; `sheep/blocks` and
  `mycelial/block` became `block`, `sheep/items` and `mycelial/item` became `item`, `mycelial/net` joined `network`). No
  class was renamed. Saved worlds aren't affected: nothing saved names a Java class.
- **The screenshot harness is split:** the 6,600-line `DevScreenshotHarness` is now `client/harness/`, with the entry
  point and a table of the 55 named scenes in `DevScreenshotHarness`, shared helpers in `HarnessActions`, and the
  scenes in `UiScenes`, `MachineScenes`, `PowerScenes`, `SheepScenes` and `WorldScenes`. One unused field went.
  It's still dev only and left out of the jar.

## 1.5.36 (5 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. Tightening up: no new features.

### Changed
- **Fluid Reservoir:** the block under a water source now has to have a full top face to hold it up (it used Minecraft's
  old "solid" test, which counted some blocks without one). Stone, dirt, glass and the like still work.

### For developers
- No deprecation warnings left on any of the three versions (there were 37 to 40). Most calls moved to the
  position-aware NeoForge versions (tool and drop checks, light, sounds, mining speed), entity tag checks use
  `typeHolder()`, the pipe filter's side is written with `Direction.STREAM_CODEC`, and JEI's fluid slot uses `add`.
  Ingredient items go through one helper, `util/IngredientItems`. Two deprecated calls have no replacement and are
  kept, marked: `forceSolidOff` on the cables and pipes, and the `removeComponentsFromTag` overrides.

## 1.5.35 (5 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. Tightening up: no new features.

### Fixed
- **The jars carried leftovers** of code removed long ago: 28 compiled classes in the 26.3 jar (the Wool Burner,
  Powered Furnace, woollen armour and others) and 14 in the 26.1 jar. They were never loaded, but they made the jars
  bigger than they needed to be. The build now deletes any compiled class whose source is gone, so it can't happen
  again; all three jars now hold the same classes.
- **Blaze Sheep Furnace boost:** a multiplier that rounds up to a whole number (1.999) showed as "x2." with a stray
  point; it now shows "x2".

### Changed
- **One JEI plugin and one Jade plugin** for the whole mod (there were two of each, from when it was two mods). JEI
  and Jade show exactly the same pages and lines as before.
- **Numbers are formatted the same way everywhere:** every window, tooltip and Jade line uses one set of formats.
  The visible difference: the Machine Status Panel and similar readouts write 1,000 to 9,999 with a comma
  ("4,200 FE/t"), as the windows already did.

### For developers
- A GameTest, `every_packet_is_registered`, finds every packet in the mod and fails if one isn't registered (the bug
  fixed in 1.5.34 would have failed it).
- Every GameTest is registered from one place (`sheep/gametest/ModGameTests`); the Mycelial tests are in
  `MycelialGameTests`. `ResourcefulSheepCommand` is now `BfcCommand`.

## 1.5.34 (5 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. A fix for a bug 1.5.32 brought in.

### Fixed
- **The Mycelial Generator's window showed nothing but zeros** in 1.5.32 and 1.5.33 (no energy, water, fuel or
  status), and JEI's button for moving mushrooms into it didn't work. Merging the two halves of the mod left out the
  registration of the generator's two network packets, so the server failed each time it tried to send the window
  its numbers. The generator itself kept running; only its window and the JEI button were affected.

## 1.5.33 (5 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. A fix.

### Fixed
- **Wool Bale straps flickered:** the strap bands on a placed bale z-fought with its sides, so parts of them came and
  went as you moved. The straps were one full-height face over sides made of two half-height faces; they are now two
  halves lying exactly on the sides' faces (the way vanilla draws the grass block's overlay), so they always show.

## 1.5.32 (5 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. Tightening up: no new features.

### Changed
- **Config pruned from 317 options to 146.** The ones nobody would realistically change (cooldowns, internal intervals,
  sound volumes, particle counts, tooltip details and the like) are now fixed at the defaults they always had, so
  nothing plays differently. Every power rate, buffer, main timing and chance is still in the config. Every option
  left is listed in the new `docs/CONFIGURATION.md`.
- **Four config files became two:** `barelyfunctionalcontraptions-synced.toml` (gameplay) and
  `barelyfunctionalcontraptions-client.toml` (looks and sounds). The Mycelial Generator's settings are now the
  `[mycelial_generator]`, `[mycelium]` and `[wrench]` sections of the synced file. **Your settings carry over:** the
  first time 1.5.32 loads, it copies them out of the old files beside the new ones and renames the old files to
  `<name>.migrated`. On 26.1 and 26.2 that happens in each world's `serverconfig/` when the world loads. On 26.3 a
  per-world override copy in `<world>/syncedconfig/` under an old name is not carried over: rename it, or set those
  values again.
- **The Mycelial Generator only takes water and only turns dirt into mycelium,** as its defaults always did; the
  options to change the fluid and the blocks are gone.
- **One mod inside:** the code still has its `sheep` and `mycelial` parts, but there is now one entry point, one set of
  registries and one way of building IDs. Block and item IDs are unchanged, so worlds load as before.

### Docs
- `docs/CONFIGURATION.md` and the two default config files in `docs/` are written from the code by
  `tools/config_docs.py`. The old per-half config docs and default files are gone, and the README's long config
  tables now point to it.
- The manual no longer promises options that became fixed values.
- `Custom block.txt`, an old ideas list, was removed.

## 1.5.31 (5 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. Tightening up: no new features.

### Changed
- **Mod description rewritten:** the mod list now says what the mod is about: sheep, sheep-fed power, machines and
  logistics, upgrade cards, the wrench and the manual.
- **Wrench advancement renamed** to *Formerly a Crowbar*. It shared the name *Some Assembly Required* with the
  upgrade-card advancement. Progress carries over; only the title changed.
- **Jade settings:** the Energy Meter, Glow Panel and Implosion Chamber now have proper names in Jade's plugin
  settings, and a leftover Fluid Pipe entry with nothing behind it is gone.
- **Example packs** (`examples/`) declare the right pack formats for 26.1 to 26.3.

### Docs
- New pictures of the machine fronts (with the new Mycelial Generator) and of upgrade cards in the Wool Packer, which
  replace pictures that still showed the old generator front and the removed Powered Furnace.
- 28 screenshots no longer used anywhere removed (about 12 MB).
- `TESTING.md` keeps 1.5.20 onwards; older results moved to `docs/TESTING-ARCHIVE.md`. The old porting notes for
  Mycelial Power were removed (they are in git history).

## 1.5.30 (4 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. The last item on the tidy-up list.

### Changed
- **New Mycelial Generator front:** a glass grow-box in a steel casing, with a red mushroom on a mycelium bed and a
  water pipe through the lid. Idle, the glass is dark; running, drops of water run down the glass and spores drift
  up past the mushroom. It used to be a pink picture of a mushroom in a purple frame, which looked a lot like the
  Creative Generator.
- **New Creative Generator look:** a gold infinity sign on a purple core with gold corners, on every side, with a
  glint running round the sign.

## 1.5.29 (4 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. The rest of the tidy-up (see `docs/plans/tidy-up.md`).

### Changed
- **The wrench's ID is now `barelyfunctionalcontraptions:wrench`** (it was `mycelium_wrench`, from when it belonged to
  the Mycelial Generator). Wrenches already in a world, in inventories, chests or machines, load as the renamed one.
  Its recipe and its *Some Assembly Required* advancement were renamed with it, so a world that already had them
  unlocks them again the next time a wrench is picked up. Data packs and commands that name the old ID should use
  the new one.
- **Unused textures removed:** 20 left over from the Powered Furnace, the Wool Burner, the knitted armour and its
  Muffled effect, and the Machine Status Panel's first front. The jar is smaller and nothing in game changes. The
  Snow and Magnet sheep fleeces stay: the survey had them down as unused, but both sheep still wear them.
- Under the hood: the GameTests are split from one 6,800-line file into one file per area, and the texture generator
  no longer draws the removed blocks and armour. No change in game.

## 1.5.28 (4 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. A tidy-up release (see `docs/plans/tidy-up.md`).

### Added
- **Comparators on the last three generators.** Every generator and energy store now gives a comparator signal:
  - **Glow Panel:** what it makes against its best rate, rounded up: 15 in the midday sun, 10 under a Glow Ink sheep,
    0 in the dark.
  - **Hume Field Generator:** each roll against the most a fully tuned field makes (1,200 FE/t), from any of its
    twelve blocks, so a circuit can follow its swings: up to 10 untuned, 8 to 15 with four Sculk sheep.
  - **Zero Point Energy Module:** the pair's gap in blocks (1 to 15) while its beam holds a Dragon sheep, 0 while it
    makes nothing, from either module.

### Changed
- The manual's Glow Panels, Zero Point Module and Hume Field Generator chapters (and their GuideME pages) mention
  their comparators.
- Under the hood: the JEI and Jade integrations of the sheep half moved to the same package layout as the rest
  (`sheep/compat/`), and the dev-only screenshot harness lost about 370 lines of scenes nothing runs. No change in
  game.
- `docs/REFERENCE.md` no longer names an old jar version; `docs/DESIGN-RULES.md`'s release sections are sorted out.

## 1.5.27 (4 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Changed
- **New Barely Functional Wrench icon** to go with the new manual: a ring spanner whose blue-steel ring holds the
  Functional Machine Block's purple window, with a gold collar and a purple grip, instead of the purple crowbar. Its
  tooltip now reads *Barely functional, formerly a crowbar.*

## 1.5.26 (4 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Changed
- **New Contraptions Manual icon** that matches the mod's other items: a manual bound in blue steel with the
  Functional Machine Block's rivets (one missing) and purple window on its cover, a purple spine, page edges and a
  gold bookmark, instead of the plain purple book. The GuideME guide item uses it too.

## 1.5.25 (4 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Added
- **GuideME support (optional).** With [GuideME](https://modrinth.com/mod/guideme) installed, the Contraptions Manual
  is also a GuideME guide: the same chapters under the same four tabs (Power, Logistics, Production, Utility), each
  with **a 3D diagram of its machine** built as you'd build it (the Echo Chamber's pen and dish, the Thermal Reaction
  Chamber's two pens, the Fleece Trawler's pool, the Zero Point pair with a Dragon sheep in its beam), with outlined
  working areas, plus each chapter's crafting recipes and a *Recipes* section. Open it by sneaking and right-clicking the Contraptions Manual, or with the *Contraptions Manual
  (GuideME)* item next to it in the creative tab. Without GuideME nothing changes.

## 1.5.24 (4 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Changed
- **Spawn eggs of plain sheep are made of their block too.** The woolly part of the egg (round the sheep's face) is
  the block worked into wool, the same way as the fleece, the wool and the Wool Bales since 1.5.23: cobblestone on the
  Stone sheep's egg, oak bark on the Wood sheep's, the cap and its spots on the Mushroom sheep's. Themed sheep's
  eggs (Magnet, Hay, Snow, the mob sheep) and data-pack sheep's keep the tinted egg.

## 1.5.23 (4 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Changed
- **Resource wool and Wool Bales of plain sheep are made of their block, like the fleeces.** A ball of Iron Wool is
  Block of Iron worked into wool; a Bale of Redstone Wool has Block of Redstone in its bands and end spiral, in the
  inventory and placed in the world (on every axis). That's Stone, Coal, Iron, Copper, Gold, Redstone, Lapis, Diamond,
  Emerald, Quartz, Netherite, Wood and both Mushroom sheep; Red and Brown Mushroom Wool only had the tinted ball
  before. They're made when textures load, from the block textures in use, so resource packs carry through. Themed
  wool (Magnet, Hay, Snow, the mob sheep) and wool from data-pack sheep keep their own look. The old hand-drawn wool
  textures stay in the jar, unused.

## 1.5.22 (4 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Changed
- **Plain sheep's fleeces are closer to their block again.** They keep almost all of the block's own pattern and
  contrast (the diamond's shine, the copper's grain, the emerald's rings), with lighter wool shading over it. The
  frame stripes and seams that 1.5.21 removed stay gone.

## 1.5.21 (4 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Changed
- **Plain sheep's fleeces look like wool made of their block, not the block pasted on.** The block's frame (the
  outer ring of a Block of Iron, Gold, Copper, Diamond or Emerald) no longer shows as stripes and panels across the
  sheep; each part of the fleece shows the middle of the block, with no seams where it repeated; the block's contrast
  is softened a little, and the wool's own light and shade shows through. Themed sheep (and the Explosive sheep's TNT)
  are unchanged. It's made from whatever block textures are loaded, so modded and data-pack sheep get it too.

## 1.5.20 (3 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

**The three generators that ran without sheep now need them.** Old worlds: read the Zero Point and Hume notes.

### Changed
- **Zero Point Energy Module: Dragon sheep power the beam.** Walk a Dragon sheep into a linked pair's beam and the
  beam catches it, floats it and carries it from one module to the other and back (3 blocks a second). While it holds
  one, the pair makes 1,000 FE/t for every block of gap; **with no Dragon sheep it makes nothing**. One sheep per pair.
  Breaking a module or blocking the beam lets the sheep go, with gravity and its AI back as they were. The beam still
  burns everything else.
  - **Old worlds:** pairs without a Dragon sheep in the beam stop making power. Pairs further apart than 16 blocks
    no longer link (`maxRange` default 64 → 16), so the top is 15,000 FE/t a pair (it was 63,000, or more with the
    Dragon sheep bonus).
  - Config `[zero_point_energy_module]`: `maxDragonSheep` and `dragonBonus` are gone; new `shuttleSpeed` (3.0).
- **Hume Field Generator: Sculk sheep tune the field.** Untuned it rolls 0–800 FE/t (400 on average, and some
  seconds nothing). Each Sculk sheep within 4 blocks, up to four, raises the low end by 150 and the high end by 100:
  four give 600–1,200 FE/t, 900 on average. Before, they only narrowed the range round 700.
  - **Old worlds:** a generator with no Sculk sheep drops from 700 to about 400 FE/t on average.
  - Config `[hume_field_generator]`: `minPerTick`, `maxPerTick` and `sculkSteadyPerSheep` replaced by `untunedMin`
    (0), `untunedMax` (800), `minPerSheep` (150) and `maxPerSheep` (100). Changed old values aren't carried over.

### Added
- **Mycelial Generator: Mushroom Wool burns.** Red and Brown Mushroom Wool go straight in as fuel, worth three of
  their mushrooms: Brown 200 FE/t for 60 seconds, Red 250 FE/t for 90 seconds. Mushrooms still work. JEI lists them.
- **Mushroom sheep graze mycelium.** A sheared Mushroom sheep on mycelium eats it back to dirt now and then and
  regrows its wool, like a sheep on grass. With `mobGriefing` off they regrow but leave the mycelium.

## 1.5.19 (2 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Changed
- **Sheep Attractor recipe:** a Hay Bale above Blue Steel between two **Magnet Wool** (it took any wool). Still makes two.

## 1.5.18 (2 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Fixed
- **Sheep Attractor:** right-clicking a Blaze Sheep Furnace, Snow Sheep Chiller, Static Generator, Thermal Reaction
  Chamber or Echo Chamber with one now fits it to the face you clicked, top or side, instead of opening the machine's
  window. Before, it only went on while sneaking.

## 1.5.17 (2 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Removed
- **Woollen Boots**, and the **Muffled** effect they gave. They were the last of the Woollen Armour. Boots in existing
  worlds disappear when the world loads.

### Changed
- **Muffler Upgrade** recipe: Upgrade Base, 2 wool of any colour and Black Wool (it took Woollen Boots).
- **Static Generator:** its shock is no longer halved by Woollen Boots. Its own sheep are still never shocked.
- Config: the `[woollen_armor]` section is gone.

## 1.5.16 (2 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Changed
- **Whole items come out 1 a wool.** Wool separates into 2 to 4 of a material, but a whole item (one listed in the
  new item tag `barelyfunctionalcontraptions:whole_items`) comes out exactly 1. So far that's the Magnet sheep's
  Compass: its wool now gives 1 Compass (was 1 or 2). A data pack can add items to the tag.
- Design rules brought up to date: release history for 1.5.9 to 1.5.16, the Magnet sheep, and two parked ideas cut.

## 1.5.15 (1 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Changed
- **Config screen labels tidied.** Every option in Mods > Config now has its own readable name: 145 showed their raw
  key name (whole sections such as the Echo Chamber, Static Generator, Treadmill and Fleece Trawler, and the newer
  quirk and spawn options), and options that shared a key name shared one label, so the Magnet sheep's pull range
  read "Heating Radius" and the Glow Panel's FE output read "mB/t". Labels now follow one style (Title Case, units
  in brackets, chances marked 0-1) and all fit without being cut off. The config files themselves are unchanged.

## 1.5.14 (1 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### New
- **Wood and Stone sheep in the wild.** A sheep that spawns naturally in a forest or taiga is a Wood sheep 20% of the
  time. Stone sheep turn up on stone cave floors: every 30 seconds each player gets one try at a spot 24 to 48 blocks
  away, and one or two appear unless 3 are already within 48 blocks. Both come infused for their full shearings.
  Config: `[natural_spawns]` (`woodSheepChance`, `caveSheepSeconds`, `caveSheepMaxNearby`); biome tags
  `wood_sheep_spawn_in` and `stone_sheep_spawn_in`.

### Changed
- **Magnet sheep wool** separates into 1 or 2 Compasses and a Redstone Dust, with a 10% chance of an Iron Nugget
  (was 2 to 4 Iron Nuggets and a 5% chance of a Compass).

## 1.5.13 (1 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Changed
- **Magnet sheep recipe:** it's infused with a **Lodestone** (was a Breeze Rod), with 2 Compasses and a Block of Iron
  round it at the altar (were 2 Hoppers and a Golden Apple). Its wool separates into 2 to 4 Iron Nuggets and a
  Redstone Dust, with a 5% chance of a Compass (were Breeze Rods and Wind Charges). Magnet sheep you already have
  keep working; a Breeze Rod no longer makes one.

## 1.5.12 (1 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Changed
- **Magnet sheep items** match the sheep: Magnet Wool and the Magnet Sheep Spawn Egg are red and blue, split corner
  to corner, and Magnet Wool Bales are red at one end and blue at the other (in the hand and placed). Its name in chat,
  Jade and tooltips is red where it was white.
- Data packs: a resource's `appearance` can set `second_wool_color` for a two-coloured fleece (see the reference).

## 1.5.11 (1 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Changed
- **The Vacuum sheep is now the Magnet sheep.** It looks like a bar magnet: a red north pole at its head end and a
  blue south pole at its rump, with red and blue sparks running along field lines between them. More lines light up
  as its fleece fills, and all of them, crackling, when it's full. The funnel snout is gone, and Lodestones grow on
  its back instead of Hoppers. It works as before (still infused with a Breeze Rod); its quirk is now a pole flip
  that throws everything it holds back out. New advancement name: *Animal Magnetism*.
- Config: the `[vacuum_sheep]` section is now `[magnet_sheep]`, and `sneezeChance` is `flipChance`. Old values
  aren't carried over, so set them again if you changed them.
- Vacuum sheep, wool and spawn eggs in existing worlds load as Magnet ones.

## 1.5.10 (1 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### Fixed
- **Grass Seeder:** its window's ground map was blank once its area was bigger than 7x7 (a Range card, or a bigger
  radius). It now shows any size: a square a block up to 15x15, and on a bigger area each square shares a few blocks
  and shows the one that most needs tending. The grass line switches to a percentage when "174/181 grass" won't fit.

## 1.5.9 (30 November 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### New
- **Vacuum sheep:** infused with a Breeze Rod (2 Hoppers and a Golden Apple at the altar). It pulls loose items within
  4 blocks into its fleece (9 stacks), which puffs up as it fills; shearing it, or Automatic Shears, gives them back
  with its wool. When full, and now and then anyway, it sneezes everything out and rests for 30 seconds. Its wool
  separates into Breeze Rods and Wind Charges.

### Changed
- The **Blaze Sheep Furnace** recipe takes 2 Blaze Wool where it took 2 Blaze Rods, and 2 Blue Steel where it took 2
  Nether Bricks.

## 1.5.8 (27–29 November 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. Theme: finishing and polish.

### Changed
- **Sheep Attractor:** calling sheep back is now a half-slab you clip onto a machine. The Blaze Sheep Furnace, Snow
  Sheep Chiller, Static Generator, Thermal Reaction Chamber and Echo Chamber only call their sheep back with one fitted.
- **Every machine now has a quirk:** an Infusion Altar ritual sometimes fizzles (a catalyst is lost, the sheep isn't
  infused); the Wool Packer sometimes packs a bale loose and loses a wool; Glow Panels gather dust until rain or a
  Brush cleans them; an Implosion Chamber blast sometimes spills a couple of items onto the floor, unless a hopper is
  under it.
- **Crate Controller window:** right-click it to see every crate in its store, and click one to lock or unlock it.
- **Infusion Altar:** with JEI installed, a *Show all infusions* button opens every infusion recipe.
- JEI pages for the Blaze Sheep Furnace, Snow Sheep Chiller, Automatic Shears, Glow Panel, Sheep Treadmill, Zero Point
  Module and Fluid Reservoir; Jade lines for the Sheep Treadmill and Fluid Reservoir; a Chiller advancement,
  *Cool, Calm and Collected*.
- The manual's WIP tab is gone (it described ideas that aren't decided yet), and the README is down to a line a feature.

## 1.5.7 (20–26 November 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge.

### New
- **Wool-Lined Crate:** stores 2,048 of one item and shows it on its front. Its lining takes the item's colour; lock
  it, pack it with Wool Bales (up to 160 stacks), and strap it, or it may burst when overfilled.
- **Crate Controller:** links up to 64 crates into one store that pipes and hoppers can use.
- **Fleece Trawler and Tide sheep:** a winch that fishes the pool in front of it, driven by Tide sheep (Prismarine
  Crystals) swimming there. Resource wool lures haul up that resource; now and then its net tangles.
- **Explosive sheep:** infused with TNT. Light its fuse and it pops its fleece off as wool, breaking nothing. Regrows
  in about 20 s.
- **Implosion Chamber:** lights the Explosive sheep in its pen and uses their blasts to crack Cobblestone into Gravel
  and Gravel into Sand, 8 a blast. It catches the wool they blow off.
- **Static Generator (mid game):** sheep rubbing Copper Combs make 100 FE/t each, up to 600. Combs oxidise; left full,
  it shocks things nearby.
- **Hume Field Generator (late game):** makes a random 200–1,200 FE/t each second, with no buffer: what its neighbours
  can't take is lost.
- **Energy sheep:** infused with a Hume Energy Cube. Drains cubes within 3 blocks and charges machines and players'
  powered items within 8, wirelessly. It lights up its surroundings like a Glow Ink sheep, as brightly as its charge.
- **Machine Status Panel:** a wall screen (up to 3x3) showing up to 36 linked machines' status, with a comparator for
  problems.
- **Upgrade cards:** Speed, Efficiency, Capacity, Range, Yield and Muffler, in two slots on the processing machines.
- **Blue Steel:** an Iron Ingot and wool. It replaces Iron Ingots in the mod's recipes.

### Changed
- Recipes take **Copper Wool** (or bales, for later machines) instead of Copper Ingots; the Functional Machine Block,
  Energy Cable and Infusion Altar keep their ingots so a new world can start.
- The **Echo Chamber** is recoloured to the machines' blue steel and purple, with a new recipe.
- Infused sheep wear their **resource's block** as fleece (client config `blockTexturedWool`).
- Processing machines are **about half as fast again** for the same power.
- The command is now **`/bfc`**.
- **Wireless power links** from the wrench are gone: use cables, or an Energy sheep.
- **Quirks:** the Mechanical Separator may jam when you change wools (shears clear it); the Automatic Shears now and
  then nick a sheep; a Snow Sheep Chiller left full frosts over; a Blaze Sheep Furnace's sparks can light flammable
  blocks near it.
- **The Glow Lamp is gone:** a Glow Ink sheep standing on Glow Panels gives them full glow power instead. Placed lamps
  disappear from worlds.
- **Cut to keep the mod focused** (see `docs/DESIGN-RULES.md`): the **Wool Burner**, the **Powered Furnace**, and
  the Woollen Beanie, Jumper and Leggings (**Woollen Boots** stay, and now halve a Static Generator's shock). Placed
  blocks and held items disappear from worlds.
- **Mycelial Generators work alone:** no more networks, exponential boost or wrench links; each makes 200–250 FE/t.
  The wrench keeps its other jobs.
- **Zero Point beam** kills no longer get Looting or count as player kills.
- **Sheep in every generator:** Dragon sheep standing in a Zero Point beam don't burn and add +25% each (up to 4).
  Sculk sheep near a Hume Field Generator steady its random output towards the average.
- Every machine now runs on one shared machine frame; worlds load as before.
- **Quality of life:** holding the wrench shows every nearby machine's working area. Upgrade cards also fit the Grass
  Seeder (Range), Fleece Trawler (Speed) and Implosion Chamber (Speed, Range, Muffler). The wrench pauses an Energy
  sheep, or (sneaking) shows its reach. The Implosion Chamber's switch shows Sand or Gravel, and its status panel line
  counts what it has cracked.

### Fixed
- An Item Pipe on a Mechanical Separator's top can take its outputs.
- The Machine Status Panel fits long names, links a Static Generator's dome, reaches 200 blocks, and shows *No water*
  for a dry Chiller.
- The Static Generator's charge bar no longer flashes while overcharged.

### Test world
- A seventh row of cells with the new machines and sheep; the status panel shows 25 machines.
- Rebuilding the world no longer wipes the seventh row's floor.

## 1.5.5 (17–19 November 2026)

### New
- **Minecraft 26.2 and 26.1.2** support, a jar for each version.
- **Herd Counter:** counts the sheep in a pen onto a comparator, by mode and resource.
- **Grass Seeder:** keeps a pen green so sheared sheep regrow sooner; runs on Bone Meal or power and water.
- **Echo Chamber:** Warden sheep turn steady noise into up to 20,000 FE/t; too quiet and they sleep, too loud and it
  shrieks.
- **Thermal Reaction Chamber:** Blaze and Snow sheep in balance make up to about 10,100 FE/t; uneven herds melt it
  down or freeze it.
- **Sheep Treadmill:** a sheep walks a belt for wheat, making 20 FE/t.
- **Woollen Armour:** Woollen Boots make you silent to sculk and Wardens.

### Changed
- Machines are about a quarter faster for the same power.
- Machines call back sheep that wander out of their area.
- The wrench dismantles machines straight into your inventory.
- Creative tabs are split into folding sections.

### Fixed
- The Sheep Treadmill dropped two of itself on 26.3.
- The Mechanical Separator couldn't take power fast enough for the costliest bales.
- Job costs no longer round up.
- A full Thermal Reaction Chamber stopped tracking its herds.
