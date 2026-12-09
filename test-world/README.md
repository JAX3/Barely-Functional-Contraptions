# Test world

`BFC-Test-World.zip` is a creative superflat world with every contraption in the mod set up and running. It's the
world the screenshot harness (`./gradlew runClient -PscreenshotHarness`) builds and saves, so it matches the
screenshots in [`docs/screenshots`](../docs/screenshots).

## Opening it

1. Unzip it into your Minecraft instance's `saves` folder, so you have `saves/BFC Test World/`.
2. Start Minecraft 26.3 with NeoForge and the mod's 26.3 jar (JEI and Jade optional), and open
   **Barely Functional Contraptions Test World** from the singleplayer list. It's a 26.3 world, so it can't be opened in
   Minecraft 26.2 or 26.1.

Cheats are on, so you can use `/tp` to jump between the scenes below. You start at the south edge of the platform,
facing it.

## What's where

Every scene stands on one platform of smooth stone, 146 blocks wide and 169 deep, floating at y = 34 above the sand.
It's split into a grid of cells by stone-brick lines, five across and seven deep, and the scenes fill it in the order
below, from the north-west corner: west to east, then the next row south. The Themed sheep take two cells. The last three
cells of the sixth row went to the Grass Seeder, the Herd Counter and the Machine Status Panel; the seventh row was
added for the Wool-Lined Crates, which have its first cell, and its other four are free. Each scene keeps its own floor
(grass, sculk, andesite and so on), and the ones without a label of their own have their name floating over their north
edge. You spawn at the middle of the south edge (73, 35, 190). Hostile mobs don't spawn (the `spawn_mobs` game rule is
off), so nothing gathers in the platform's shadow.

| Scene | Teleport |
|---|---|
| Infused sheep, Mechanical Separators and Automatic Shears | `/tp @s 15 35 47` |
| Fluid Reservoir on its pool | `/tp @s 71 35 43` |
| Hume Energy Cubes: groups, towers, an L, a ring, steps | `/tp @s 43 37 43` |
| Mycelial Generator cabled to a separator and shears (it powered them wirelessly with the Barely Functional Wrench until that was removed) | `/tp @s 95 37 45` |
| Creative Generator | `/tp @s 111 37 45` |
| Zero Point Energy Modules (floor and ceiling pair, coloured beam), with a **Dragon sheep** standing in the beam on the floor module. Since 1.5.20 the beam catches it on load and shuttles it up and down; a 5-block gap makes 5,000 FE/t, and nothing without the sheep | `/tp @s 129 36 47` |
| Energy Cables: a generator feeding a cube, a separator and shears | `/tp @s 15 37 68` |
| Fluid Pipes: a reservoir watering two generators | `/tp @s 44 37 68` |
| Item Pipes: shears to separator to chest | `/tp @s 73 37 68` |
| Zero Point modules on walls (sideways beams); two **Dragon sheep** on purpur blocks stand in the lower beam. Since 1.5.20 the beam catches one and shuttles it wall to wall (5,000 FE/t); the other stands by, unburned. A beam with no Dragon sheep makes nothing | `/tp @s 102 40 71` |
| Bred lambs that kept their parents' infusion | `/tp @s 130 38 67` |
| Fluid Tanks: water, lava, a single tank and an L | `/tp @s 18 39 93` |
| New blocks: Glow Panels and a Glow Ink sheep on one, an Energy Meter, Item and Fluid Pipes with Pull and Push sides | `/tp @s 46 38 94.5` |
| Themed sheep: hay, wither, dragon, glow ink, skeleton, wither skeleton, spider, sculk, blaze, ghast | `/tp @s 87.5 37 95.5` |
| Blaze Sheep Furnace with four Blaze sheep, and Automatic Shears, both with their working area shown | `/tp @s 131.5 40 90.5` |
| Tidal Basin: a full 7x7 pool, four deep, sunk through the platform in a prismarine-brick basin with a prismarine wall round it, four Tide sheep swimming in it; the basin on its south rim, an Energy Meter beside it into two Hume Energy Cubes. Its output follows the tide (high at noon and midnight) and the moon; once the cubes fill, at high tide it reads *Overflowing* (its rim is all brick, so it has nowhere to spill). The Machine Status Panel shows it | `/tp @s 17.5 40 112.5 180 32` |
| Wool Packers fed by hoppers, a separator working a bale, and placed Wool Bales of every wool | `/tp @s 45.5 37 115.5 180 30` |
| Infusion Altar that has made a Wither sheep (powered by a Creative Generator), and a bred sheep with high stats | `/tp @s 72.5 37 112.5 180 25` |
| Snow Sheep Chiller with three Snow sheep, a hopper and chest under it, and its area shown | `/tp @s 101.5 37 114.5 180 30` |
| Sheep Attractors: one on each machine that calls its sheep back (the Blaze Sheep Furnace, the Snow Sheep Chiller, the Thermal Reaction Chamber and the Echo Chamber on their tops, the Static Generator on its dome) | (on those machines) |
| Sheep Treadmills in a fenced pen: a sheep walking one, a sheared sheep another, one empty and one turned east, all fed Hay Bales | `/tp @s 43.5 36.2 134.5 205 28` |
| Ore processing line: six Iron sheep in the Automatic Shears' pen, pipes over the top to a Mechanical Separator, a pipe trench under the row to a chest (filtered to ingots, nuggets and String; with the furnaces that smelted its Raw Iron cut, the Raw Iron now backs up in the separator), powered by a Mycelial Generator on a Fluid Reservoir | `/tp @s 73.5 40 139 180 34` |
| Thermal Reaction Chamber: three Blaze sheep in its hot pen and three Snow sheep in its cold pen (standing still, so it stays balanced), 16 Blaze Rods and Blue Ice to burn, pens outlined, six Fluid Reservoirs on a pool piping in its water, and an Energy Meter into a bank of eight Hume Energy Cubes | `/tp @s 101.5 41.5 140.5 180 32` |
| Echo Chamber on a sculk floor: four Warden sheep standing still in its fenced listening pen (outlined), a repeater clock beside it striking two note blocks for a steady noise in its sweet spot, and an Energy Meter behind its power port into a bank of eight Hume Energy Cubes | `/tp @s 129.5 40.5 143.5 180 28` |
| Static Generator on grass: six sheep standing still at four fresh Copper Combs in its fenced pen (outlined, a gate at the front), making 600 FE/t through an Energy Meter into a bank of eight Hume Energy Cubes | `/tp @s 17.5 40 163.5 180 32` |
| Grass Seeder in a fenced pen of grass eaten into patches of dirt (outlined, a gate at the front), with 64 Bone Meal and Trim on (so it never overgrows); four sheep free to graze, and Automatic Shears in the back fence (powered by a Creative Generator) shearing the ones that wander in front of them: the pen runs itself | `/tp @s 73.5 41 163.5 180 38` |
| Herd Counter: a fenced pen of eight sheep free to wander (Iron, Gold, Copper and plain, one sheared, one a lamb); a counter on the west side in Full at 8, lighting a lamp through a comparator while the whole herd is in, and one on the north side counting the Iron sheep ready to shear, with Steady on | `/tp @s 101.5 41 163.5 180 38` |
| Machine Status Panel: nine panels joined into a 3x3 screen on a stone-brick wall, showing 26 of the machines on the platform (the nearest of each kind, right across the platform, the overfilled Wool-Lined Crate, the Crate Controller, the Fleece Trawler and the Tidal Basin: the Echo Chamber and its cubes and meter, the Thermal Reaction Chamber, a Herd Counter, the Grass Seeder, the Chiller, a Mycelial Generator, the Static Generator and more), with a comparator lighting a lamp while any has a problem | `/tp @s 129.5 38 162.5 180 12` |
| Wool-Lined Crates on a spruce floor: a storeroom wall of fourteen crates in two rows, each lined the colour of what it holds (cobblestone, oak logs bulging, wheat, iron and emerald locked, redstone and string packed with bales, coal, copper, gold, diamonds, bone meal and glass); in front, a chest and hopper overfilling a full crate of redstone (it bursts now and then, and gets you *Bursting at the Seams*), beside one strapped shut that never does. On top of the wall, a Crate Controller (all the wall's crates join it by touch, so it reads 15 crates) beside an empty crate, fed by a hopper under a chest: cobblestone, coal and wheat go into their crates, and bread into the empty one. The Machine Status Panel shows the overfilled crate and the controller's whole store | `/tp @s 17.5 38.5 187.5 180 18` |
| Upgrade cards: three Mechanical Separators in a row on the same Iron Wool, each with a Creative Generator behind it, a chest and hopper feeding it and a chest in the floor under it for its outputs: one plain, one with a Speed Upgrade (it gets through its wool first, on more power) and one with an Efficiency Upgrade (last, on less) | `/tp @s 73.5 39 185.5 180 22` |
| Fleece Trawler: a full 7x7 pool, four deep, sunk through the platform in a dark prismarine basin and fenced, with three Tide sheep swimming in it; the trawler on its south rim (lured with 16 Iron Wool, so now and then it hauls up Raw Iron and gets you *Reel Ewe In*) and a hopper under it into a chest set in the floor. Now and then its net tangles: cut it free with shears. The Machine Status Panel shows it | `/tp @s 45.5 40 184.5 180 32` |
| Hume Field Generators: three in a row, one for each state: two Hume Energy Cubes against the first (*Delivering*), a Wool Packer packing Iron Wool against the second (*Wasting power*), and the third alone (*Not connected*). All three are on the Machine Status Panel. Beside the first one's cubes, an **Energy sheep** in a little pen drains them and powers a Wool Packer a few blocks south of it, wirelessly (packing Iron Wool from a chest above into bales in a chest in the floor). North of the first generator, three **Sculk sheep** in a little pen tune its field: since 1.5.20 its window shows a range of 450-1,100 (it was 500-900 when they only steadied it); the other two, untuned, roll 0-800 | `/tp @s 101.5 39 186.5 180 22` |
| Implosion Chamber: in a fenced 5x5 grass pen with three Explosive sheep, cracking Cobblestone from a chest above it into Sand, which a hopper under it sends into a chest in the floor; a Creative Generator beside it pays for its sparks. Its sheep pop their fleece off as it lights them and regrow it in about 20 seconds. Outside the pen, two more Explosive sheep beside a flint and steel in an item frame: light one to watch it hiss and pop. Between them stands a **Magnet sheep**, which sweeps the wool they pop off into its fleece (shear it to get it back). The Machine Status Panel shows it | `/tp @s 126.5 39 185.5 180 24` |
| A row of running machines: two Mycelial Generators (one fuelled and watered), two Mechanical Separators (one fed wool and powered by a Creative Generator) and two Automatic Shears (one charged) | `/tp @s 45.5 38 161 180 25` |

The scenes used to stand in a long row of separate platforms; `-PharnessScene=square_world` moved them all onto the
square platform, with their sheep and labels. New scenes go into the free cells with
`./gradlew runClient -PscreenshotHarness -PharnessScene=extend_world "-PharnessWorld=BFC Test World"` (unzip this
world into `run/saves` first). This file is updated whenever a new contraption is added.

The Thermal Reaction Chamber is saved with its buffer and cube bank empty, and it only runs while you're near it, so
it reacts for about 45 seconds after you arrive (the meter shows about 13,000 FE/t) and then waits as *Buffer full*.
Take power out of the cubes, with cables to machines, to keep it making power. Even while it's full, its needle and danger bar keep following the herds, so adding or removing a sheep still runs it hot or cold. Its sheep can't wander, so it never runs hot or
cold on its own; to see a meltdown or a freeze, add or remove a sheep yourself (back up the world first).

The Echo Chamber is saved the same way, empty, and only runs while you're near it. Its clock keeps the noise at about
level 6, so after about 10 seconds it starts listening (about 18,000 FE/t, and players nearby get *Good Vibrations*);
its buffer and cube bank fill in about half a minute, and then it waits as *Buffer full*. Walking around near it adds
noise of your own. To see it shriek, put another note block on the clock; to see
its sheep fall asleep, break a repeater.

The overfilled crate's chest holds 27 stacks of redstone, so it keeps pushing for a long time: each second it's pushed
while full is a 2% chance it bursts, so about once a minute while you're nearby. The scattered redstone lies on the floor
until you pick it up (or it despawns), and the hopper fills the crate back up.

The Static Generator is saved empty too, and runs while you're near it: 600 FE/t from its six sheep, in bursts as its
dome arcs every 3 seconds. Its combs oxidise a stage for every 20 minutes they're worked, so scrape them with an axe or
wax them with Honeycomb. After about 12 minutes its cube bank and buffer are full, its dome overcharges, and stepping
through the gate into its pen in survival throws you back out (and gets you *Shocking!*). Take power out of the cubes
to keep it charging safely.

When you first open the world, Minecraft warns that it uses experimental settings, because it's a superflat test world.
Choose **I Know What I'm Doing!**. The warning won't show again for this world.
