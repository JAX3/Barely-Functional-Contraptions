# Design Rules

These rules decide what goes into Barely Functional Contraptions and what stays out. Check every new idea against
them before it is built. The aim is a mod where every feature matters, not a mod with the most features.

## The identity

> **Sheep are the power source and the factory.** Every machine needs sheep doing something sheep-like, and every
> machine works, but only barely: it has a quirk, a cost or a way to go wrong.

If an idea doesn't fit that sentence, it doesn't belong in this mod, however good it is.

### Support blocks are exempt
Storage, transport, display and helper blocks support the sheep machines rather than being machines themselves: the
Hume Energy Cube, Fluid Tank, Fluid Reservoir, Wool-Lined Crate, Crate Controller, Machine Status Panel, Energy Cable,
Energy Meter, Item and Fluid Pipes, and the Sheep Attractor. They don't need sheep (rule 1) or a quirk (rule 3). Instead they must pass one
test: **does it make a sheep machine easier to run?** A support block that only helps other mods' machines doesn't
belong. Rules 2 and 4 to 10 still apply to them.

## The rules

### 1. It must pass the identity test
A new machine needs sheep to work, or works on what sheep make. A new sheep has to *do* something, not just drop a
different item. Ideas that only copy another mod's feature (a capacitor, pipe tiers, a generic battery) aren't enough
on their own: they need a sheep-shaped reason to exist.

### 2. Name two things it improves
Before building anything, name two features already in the mod that it connects to or makes better. Good examples:
- the Implosion Chamber uses the Explosive sheep and feeds sand and gravel back into recipes;
- the Energy sheep drains Hume Energy Cubes and powers every machine;
- the Grass Seeder speeds up every sheep machine;
- the Magnet sheep feeds the Automatic Shears and tidies up after the Implosion Chamber.

If you can't name two, the feature only adds itself. Don't build it.

### 3. It must have a quirk
Every machine has one way it barely works: Static Generator combs oxidise and shock things, the Hume Field
Generator's output is random with no buffer, the Fleece Trawler's net tangles, the Crate bursts when overfilled.
Working sheep follow the same rule: the Magnet sheep's poles flip and throw out everything it pulled in. A
feature with no quirk is a plain utility, so it should be a card or a config option, not a machine.

### 4. Count the full cost
A machine is never just a block. It needs all of this, and every later rework touches all of it again:

| Part | Part |
|---|---|
| Block, model, textures | Window and screen |
| JEI page | Jade lines |
| Manual chapter | Status panel line |
| Config section | Recipe and advancement |
| GameTests | Test-world cell |
| README and REFERENCE | Changelog entry |

If the idea isn't worth all of that, make it smaller: an upgrade card, a new resource, a config option, or an extra on
an existing machine.

### 5. Deepen before you widen
Before adding something new, look at the "Extras for finished machines" list below. Deepening a machine already in
the mod costs a fraction of a new one and makes the mod feel more finished, not bigger.

### 6. Respect the built-in limits
These limits exist on purpose. When one is reached, merge or remove something rather than finding a way around it:
- **10 chapters per manual tab.** A full tab means the tab has enough.
- **One machine per test-world cell**, and the platform is full.
- **One line in the README** to explain a feature. If it needs a paragraph, it's too fiddly to play.
- **Two upgrade slots** per machine.
- **No new mod-wide systems** (a new energy type, a new kind of storage network) without removing or replacing one.

### 7. No carve-outs
If a feature needs exceptions in other features to work (special cases in recipes, configs or the machine frame), it
isn't settled. Rethink it before building it.

### 8. Cut something on purpose
Every release, ask "what would nobody miss?" and remove, merge or simplify at least one thing. Removing the wireless
power links was the right call, and so was cutting the Wool Burner, the Powered Furnace, the Woollen Armour and the
Mycelial networks; do
it again when something stops earning its place.

### 9. Ideas wait two weeks
New ideas go in **Parked ideas** below, with the date. Nothing is started until it has waited at least two weeks and
still passes rules 1 to 3. Most ideas look weaker after a cool-off. The ones that don't are worth building.

### 10. Every release has a scope
Decide what a release contains before starting it, and write it in **Current release** below. Once it's set, new
ideas go to Parked ideas, not into the release. A release has a short theme ("the logistics release") and at most
three new features. Bug fixes and polish don't count towards the three.

## Warning signs

Stop adding features and polish what's there when you notice any of these:
- Polish and bug reports pile up faster than features land.
- A decision is reversed soon after it was made.
- A feature needs its own config section *and* exceptions elsewhere.
- The changelog for a release needs more than a screen to read.
- You're adding something because another mod has it.

## Next release (in progress)

**Theme:** moving sheep (rule 10). So far one feature, the Wool Sack, from Parked ideas (parked as "Sheep transport"
on 2026-11-27, so past the two weeks of rule 9), picked over a Shepherd's Crook and a Glitch Pad from mock-ups.
- **Rule 1:** it only carries sheep, and its quirk is their wool growing.
- **Rule 2:** it makes every sheep machine easier to set up (a pen moves without walking it), and it carries
  infused, bred and themed sheep whole: Magnet and Glitch sheep keep their fleece state.
- **Rule 3:** it splits after 20 minutes carried, dropping the sheep wherever you are.
- **Rule 6:** one item, one README line, one config value, a chapter in Logistics (8 of 10).
- **Rule 8:** not yet decided: pick something to cut before this ships.

## Current release: 1.5.47

**Theme:** one sheep, the Glitch sheep (rule 10), from Parked ideas (parked as the Quantum Sheep on 2026-11-27, so past the two weeks of
rule 9). Infused with an Ender Pearl, it blinks out and back within 8 blocks, and its fleece settles on the wool of a
plain resource sheep near it; shearing gives half of that wool.
- **Rule 1:** it's a sheep, and it only works among other sheep: its wool is a copy of theirs.
- **Rule 2:** it gives the Herd Counter a second use: counting it observes it, so it stops blinking and its fleece
  stays fixed. A counted pen can hold one without losing it over the fence.
- **Rule 3:** its quirk is the one thing it does: it escapes pens. Shearing half yield is the price of copying.
  Its glitching is its look (chosen from four mock-ups), not a second quirk: it's only drawn, it warns of a blink, and
  a Herd Counter stills it, which shows the quirk's fix at a glance.
- **Rule 7:** no carve-outs: it never copies themed or legendary sheep, so it can't duplicate a Dragon or Wither fleece.
- **Rule 8:** cut on purpose: the parked "drops random resource wool" (the wool now follows what's near, not chance)
  and decoherence (no fleece decay while observed).

## Release 1.5.46

**Theme:** the I/O panel on the four generators that hold items (rule 10): an extension of 1.5.45's one feature, not a
new one. It uses the same frame module and window code; the Mycelial Generator, which has its own window and one
shared pipe view, calls the same panel code and wraps that view per face. Items only, as asked: no energy or fluid
sides.

## Release 1.5.45

**Theme:** one feature, the I/O panel (rule 10), asked for by a player: an Input/Output, Input, Output or Off setting
for each side of the eight processing machines, set from a tab on their window.
- **Rule 2:** it makes every processing machine and every hopper and Item Pipe line easier to set up. Two machines
  side by side no longer feed each other through faces they shouldn't.
- **Rule 6:** it's not a new system. It's one module on the machine frame, which the eight machines already share; the
  frame's face methods honour it, so no machine needs its own code for it.
- **Rule 7:** no carve-outs. The Separator's fixed item sides, the one machine that had its own, became the panel's
  starting sides.
- **Rule 8:** cut on purpose: the Separator's hard-wired sides and its "push only into the bottom".

## Release 1.5.44

**Theme:** one machine, two more cards (rule 10): the Fleece Trawler takes Range (a bigger pool, which hauls faster)
and Yield (one more of each catch that stacks). No new items, blocks or recipes; the trawler's quirk (its net tangles)
is unchanged.

## Release 1.5.43

**Theme:** fixes only (rule 10): the upgrade cards' "Goes in" lines and JEI pages are built from the `accepts_upgrade`
tags rather than written by hand, and the three machines that lost their cards when broken keep them. No card does
anything new; which machines take which cards is unchanged.

## Release 1.5.42

**Theme:** polish only (rule 10): the Tide Core redrawn in the house style, from the shared machine palette: the upgrade
cards' plate and pins, the machines' riveted steel, the basin's brass ring and the machine block's recessed core.

## Release 1.5.41

**Theme:** polish only (rule 10): a new texture for the Tide Core, which looked too much like the Heart of the Sea it
replaced. It now looks like one of the mod's parts: brass, glass, sea water and Tide wool.

## Release 1.5.40

**Theme:** a follow-up to the Tidal Basin, one small item (rule 10). Its recipe needed a Heart of the Sea, one per
buried treasure, so a player could be stuck without one. A crafted Tide Core takes its place, made from Tide wool
(rule 1) and things the sea gives up; the Heart of the Sea stays uncraftable, so Conduits aren't made cheap.

## Release 1.5.39

**Theme:** one new generator, the bridge from the mid tier to the late tier (rule 1: it needs sheep). The Tidal Basin
makes 1,000–4,000 FE/t from four Tide sheep, between the Static Generator's 900 and the Thermal Reaction Chamber's
10,000. It works with Tide sheep and the Fleece Trawler (the same sheep and the same kind of pool), with Hume Energy
Cubes (they take its swings) and with the Machine Status Panel (rule 2). Its quirk: full at high tide, it overflows,
spilling water round its pool (rule 3). The Power tab now has ten chapters, the most rule 9 allows.

## Release 1.5.38

**Theme:** tightening up, no new features (rule 10): unused translation lines removed with a unit test guarding the
rest, and version history moved out of the reference guide.

## Release 1.5.37

**Theme:** tightening up, no new features (rule 10): one set of packages instead of `sheep/` and `mycelial/`, and the
screenshot harness split into a class per theme.

## Release 1.5.36

**Theme:** tightening up, no new features (rule 10): no deprecation warnings on any of the three Minecraft versions.

## Release 1.5.35

**Theme:** tightening up, no new features (rule 10): a GameTest guarding the packet registration, one JEI and one
Jade plugin, one GameTest registry, one number formatter, and no stale classes in the jar.

## Release 1.5.34

**Theme:** a fix, no new features: the Mycelial Generator's window gets its numbers again (its packets weren't
registered after the 1.5.32 merge).

## Release 1.5.33

**Theme:** a fix, no new features: the Wool Bale's strap bands no longer z-fight with its sides.

## Release 1.5.32

**Theme:** tightening up, no new features (rule 10): the config pruned to the options people would change, its four
files merged into two with the old settings carried over, one entry point and one set of registries, and the old
ideas list removed.

## Release 1.5.31

**Theme:** tightening up, no new features (rule 10): the mod description, Jade setting names, the duplicate
advancement title, the example packs' formats, out-of-date pictures, unused screenshots and stale docs.

## Release 1.5.30

**Theme:** the last tidy-up item, polish only (rule 10). The Mycelial Generator gets a grow-box front (option A) and
the Creative Generator an infinity sign (option D), chosen from [plans/generator-fronts.png](plans/generator-fronts.png),
so the two no longer look alike. Drawn by `tools/generator_fronts_texture.py`. The tidy-up list is done.

## Release 1.5.29

**Theme:** the rest of the tidy-up, no new features. From [plans/tidy-up.md](plans/tidy-up.md):
- **Wrench ID:** `mycelium_wrench` became `wrench`, with a registry alias so wrenches in old worlds load as the new
  one.
- **Assets:** the textures of removed blocks, armour and effects are gone, and the generator no longer draws them.
- **Code:** the GameTests are one file per area; `ModGameTests` keeps the registration and the shared helpers.

## Release 1.5.28

**Theme:** tidy-up, no new features (rule 5: deepen before you widen). From the survey in
[plans/tidy-up.md](plans/tidy-up.md):
- **Comparators on the last three generators:** the Glow Panel and Hume Field Generator read what they make, the Zero
  Point pair reads its gap while it holds a Dragon sheep. Every generator and store now has one; no new system, the
  same comparator every other machine uses.
- **Code:** the sheep half's JEI and Jade integrations moved from `sheep/integration/` to `sheep/compat/`, the layout
  the mycelial half and GuideME already used; the screenshot harness lost the scenes and helpers nothing runs.
- **Docs:** the reference no longer names an old jar version; this file's release sections were sorted out.

## Releases 1.5.21 to 1.5.27: polish

None of these count towards a release's three features (rule 10): they change how things look or read, not what
they do.
- **1.5.21:** plain sheep's block fleeces reworked so the block reads as wool: no frame stripes, no seams, softer
  contrast, the fluff's shading over it. **1.5.22:** brought closer to the block again at the owner's request (more
  contrast, lighter shading).
- **1.5.23:** the same look carried to the plain resources' wool items and Wool Bales (item and placed block);
  **1.5.24:** and their spawn eggs.
- **1.5.25:** optional GuideME support: the manual's chapters as a GuideME guide with a 3D diagram of every machine
  (documentation; no new system, the pages are made from the book's chapters).
- **1.5.26:** a new manual icon in the machines' colours; **1.5.27:** a new wrench icon to match (a ring spanner; it
  was a crowbar).

## Release 1.5.20

**Theme:** every generator needs sheep (rule 1). Three features, the most rule 10 allows; all three are reworks of
finished machines (rule 5), proposed in [plans/machine-reworks.md](plans/machine-reworks.md).
- **Zero Point Energy Module:** the beam catches one Dragon sheep and shuttles it between the modules; no Dragon
  sheep, no power. `maxRange` 64 → 16, so the top is 15,000 FE/t a pair, below the Echo Chamber's 20,000. Built to
  the owner's design rather than the proposal's per-sheep count. Rule 2: the Dragon sheep, and the beam's burn.
  Quirk (rule 3) kept: the beam burns everything else.
- **Hume Field Generator:** Sculk sheep tune the field (0–800 FE/t untuned, 600–1,200 with four). Rule 2: Sculk
  sheep, and the Hume Energy Cubes that catch its swings. Quirk kept: no buffer.
- **Mycelial Generator:** Mushroom Wool burns (worth three mushrooms) and sheared Mushroom sheep graze its mycelium.
  Rule 2: Mushroom sheep, and the Mechanical Separator it now competes with. Rule 7: wool fuel lives in the
  generator's own fuel code (any wool whose separator output is a fuel), not as an entry in the fuel list.
- Rule 8 (cut something): the Zero Point's Dragon sheep bonus and its two config options, and the Hume's
  `sculkSteadyPerSheep`, are gone.
- Not done: the proposal's Sheep Attractor for Hume and Zero Point. Neither machine has the working-area system the
  attractor plugs into, and adding one would be a new system for two machines (rule 6).

## Release 1.5.17

**Theme:** a real cut (rule 8).
- **Woollen Boots cut, and the Muffled effect with them.** The question was cut them or turn them into an enchantment.
  An enchantment fails rule 1 (it needs no sheep), adds a new kind of thing to the mod (rule 6), and would keep the
  last of the Woollen Armour that rule 8 already started cutting. So they're cut. What depended on them: the Muffler
  card's recipe now takes two of any wool instead (Upgrade Base, 2 wool, Black Wool), and the Static Generator's shock
  is no longer halved by them (its sheep are still never shocked). Textures are kept.
- **1.5.18, a fix (it doesn't count towards the three features):** a plain right-click with a Sheep Attractor on a
  machine opened the machine's window instead of fitting the attractor, so it only went on while sneaking. Now the
  click fits it to the face clicked, top or side.
- **1.5.19, a recipe change:** the Sheep Attractor takes Magnet Wool instead of any wool, which ties the Magnet sheep
  to one more feature (rule 2).

## Release 1.5.16

**Theme:** catching up with the rules.
- Design rules brought up to date with what shipped in 1.5.10 to 1.5.15 (below).
- Rule 7 fix: the Magnet sheep's Compass was an exception to "every wool gives 2 to 4". It's now a rule instead:
  **whole items** (the item tag `barelyfunctionalcontraptions:whole_items`, so far only the Compass) come back
  exactly 1 a wool, and materials 2 to 4. The separator test checks both, with no named exceptions.
- Rule 8: Pipe tiers and the Capacitor item cut from Parked ideas. Neither was built; both failed rule 1. Nothing in
  the mod itself was removed this release; 1.5.17 makes the real cut.

## Releases 1.5.9 to 1.5.15

These shipped on 30 November and 1 December without a scope written first, which broke rule 10. They're recorded
here with their themes after the fact.
- **1.5.9, one new sheep:** the Vacuum sheep. Built a day after it was parked; rule 9's two-week wait was skipped at
  the owner's request.
- **1.5.10, fix:** the Grass Seeder's ground map on areas bigger than 7x7.
- **1.5.11 to 1.5.13, Magnet sheep rework:** the Vacuum sheep became the **Magnet sheep**: a red and blue bar-magnet
  fleece with field-line sparks, no snout, and a pole flip as its quirk (was the sneeze). Then its wool, bale and egg
  to match (1.5.12), and a magnetic recipe: a Lodestone, with 2 Compasses and a Block of Iron at the altar (1.5.13).
  Still passes rules 1 to 3: it pulls loose items in; it improves the Automatic Shears and tidies up after the
  Implosion Chamber and hand shearing; and its quirk is the pole flip. The rework counts against the warning sign "a
  decision is reversed soon after it was made": the Vacuum sheep was a day old, and the recipe changed twice in a day.
- **1.5.14, wild sheep:** Wood sheep spawn among forest sheep and Stone sheep on cave floors. Built the day it was
  asked for, skipping rule 9 like the Vacuum sheep. It passes rule 2: it gets early-game players their first infused
  sheep before the Infusion Altar, and Stone sheep feed cobblestone to the Implosion Chamber. It adds no machine, so
  rule 3 doesn't apply.
- **1.5.15, polish:** every config option got its own readable label.

## Release 1.5.8
## Parked ideas

Not to be started until they have waited two weeks and pass rules 1 to 3. Ideas that fail are deleted, not kept.
The ideas below can be started from 2026-12-11. Pipe tiers and the Capacitor item were deleted on 2026-12-02: neither
had a sheep-shaped reason to exist.

| Idea | Parked | Notes |
|---|---|---|
| Fluid sheep | 2026-11-27 | Buckets of lava, water or honey for the Fluid Tank. |
| Lightning Array | 2026-11-27 | A copper mast that catches lightning into Hume Energy Cubes; oxidises. Needs a sheep to pass rule 1. |
| Fleece Fusion | 2026-11-27 | Fuses two resource wools into power; clear the lint with shears. |
| Backpack Sheep | 2026-11-27 | No design yet. |
| Resource mutations | 2026-11-27 | Breeding two resources makes a new one. |
| Sheep Feeder | 2026-11-27 | Infuses and re-feeds sheep in range so a pen runs on its own. |
| Auto-breeder and lamb sorter | 2026-11-27 | Similar to Industrial Foregoing's; check rule 1. |
| Blue Steel from Iron Wool | 2026-12-02 | Blue Steel takes Iron Wool instead of any wool, tying the Iron sheep to every machine (rule 2). Check first that Iron Wool is reachable without Blue Steel: if Iron sheep can only be infused at the Infusion Altar and the altar needs Blue Steel, players are locked out. (A Blue Steel sheep was considered and rejected: it fails rule 1, as it only drops a different item.) |
| Glitch Pad | 2026-12-24 | Two linked pads: a sheep on one blinks to the other, powered by a Glitch sheep. Quirk: sometimes a different sheep arrives, or one with its colour or infusion scrambled. Builds on the Wool Sack (Next release). Not before 2027-01-07. |
| Glitch Reactor | 2026-12-27 | A pod beside a 5x5 pen of up to 4 Glitch sheep. While a sheep is blinked out it makes 20,000 FE/t from it (about 13,800 FE/t average for 4), and a caught sheep comes back inside the pen. Each caught blink costs the sheep 1 infusion use (100 last about 2 hours). Quirk: output only in bursts, and with its 10,000,000 FE buffer full a blink isn't caught, so the sheep can land outside. A Herd Counter on the pen is its off switch (rule 2). Rule 6: the Power tab is full at 10 chapters and the test-world platform is full, so a generator must be merged or cut first. Mock-up: the Glitch sheep ideas canvas. Not before 2027-01-10. |

## Extras for finished machines

Small ways to deepen what's already there (rule 5). These don't need the two-week wait.

### Needs a quirk (rule 3)
Every machine has one now. The Infusion Altar's rituals fizzle, the Wool Packer packs loose bales, the Glow Panel
gathers dust and the Implosion Chamber spills (1.5.8); before them the Mechanical Separator jams, the Automatic Shears nick, the Snow Sheep Chiller
frosts over and the Blaze Sheep Furnace throws sparks. Cut instead (rule 8): the Wool Burner, the Powered Furnace and
all of the Woollen Armour (the Beanie, Jumper and Leggings, then the Boots and their Muffled effect); the Mycelial Generator's networks and wrench links, and the Zero Point beam's
looting and player kills.

### Reworks for rule 1 gaps
Done in 1.5.20 (see Current release): every generator now needs sheep. The proposals are in
[plans/machine-reworks.md](plans/machine-reworks.md).

### Other extras
- **Echo Chamber:** catalysts, an Echo Shard boost, fatigue.
- **Upgrade cards:** coloured plates on a machine for its cards; its cards on the Machine Status Panel; a better
  processing step (wool into fibre, giving 4–6 resource instead of 2–4).
- **Wool-Lined Crate:** its window; the Wool Index terminal.
- **Machine Status Panel:** burn-in and a Degauss button.
- **Herd Counter:** falling asleep in an empty pen.
