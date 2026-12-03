# Machine rework proposals

Written 2026-12-03, after checking every machine against the design rules' identity test (rule 1: *every machine
needs sheep doing something sheep-like*). Three generators run without sheep. This file proposes a rework for each.

**Status: all three shipped in 1.5.20 (2026-12-03).** The Hume Field and Mycelial Generators were built as proposed
below (untuned floor 0; burning wool worth exactly three mushrooms; grazing for Mushroom sheep only). The Zero Point
module was built to the owner's own design instead of the proposal: **the beam holds one Dragon sheep and shuttles
it back and forth between the modules**; while it does the pair makes 1,000 FE/t per block of gap, with `maxRange` 16
(15,000 FE/t at most), and nothing without one. No per-sheep count, no 3x3 for vertical beams, and no Sheep Attractor
(the beam catches a Dragon sheep that touches it). Neither Hume nor Zero Point takes a Sheep Attractor: neither has
the working-area system the attractor plugs into. The proposals are kept below as written.

| Machine | Problem | Size | Suggested release |
|---|---|---|---|
| Zero Point Energy Module | Needs no sheep, and out-produces every sheep generator | Major | The next release, on its own |
| Hume Field Generator | Needs no sheep; Sculk sheep change nothing it makes | Medium | The one after |
| Mycelial Generator | Burns mushrooms; no sheep involved | Light | Any polish release |

These are reworks of finished machines, so rule 5 applies ("deepen before you widen") and they don't need rule 9's
two-week wait. Each still gets its own release scope (rule 10), and each counts as one of that release's features.

Power, for comparison (default config):

| Generator | Output | Sheep |
|---|---|---|
| Blaze Sheep Furnace | 80–260 FE/t | Blaze sheep |
| Mycelial Generator | 200–250 FE/t | none |
| Static Generator | 600 FE/t (900 with Copper sheep) | any sheep |
| Hume Field Generator | 200–1,200 FE/t, 700 on average | none (Sculk sheep optional) |
| Thermal Reaction Chamber | about 10,100 FE/t | Blaze and Snow sheep |
| Echo Chamber | up to 20,000 FE/t | Warden sheep |
| **Zero Point Energy Module** | **up to 64,000 FE/t** a pair | **none** (Dragon sheep optional) |

---

## 1. Zero Point Energy Module (major)

### Today
- Two modules facing each other (floor and ceiling, or two walls) link with a beam and make **1,000 FE/t per block
  of gap** (`energyPerBlock`), up to **64 blocks** apart (`maxRange`): **64,000 FE/t** from one pair.
- Dragon sheep standing in the beam aren't burned and each adds **+25%** (`dragonBonus`), up to 4
  (`maxDragonSheep`). They're a bonus, never needed.
- Quirk: the beam burns anything else that touches it (4 damage, 5 seconds of fire).
- Recipe: a Beacon at the top, so it's late game. It makes 2 modules.

### The problems
1. **Identity (rule 1):** it needs no sheep.
2. **Balance:** at full range it makes three times the Echo Chamber's output, with no sheep and no upkeep. Once a
   player has one, no other generator is worth building.

### Proposal: Dragon sheep hold the beam open
- **No Dragon sheep, no power.** The modules still link, but with no Dragon sheep in the beam it *collapses*: a
  faint flicker that makes nothing and burns nothing. The status reads *Beam collapsed: needs a Dragon sheep*.
- **Power comes from the sheep.** Each Dragon sheep in the beam makes **250 FE/t for every block of gap**, with the
  gap counted up to **16 blocks** (`maxRange` 64 → 16), and up to **4** sheep:

  | Gap | 1 sheep | 2 sheep | 4 sheep |
  |---|---|---|---|
  | 4 blocks | 1,000 | 2,000 | 4,000 |
  | 8 blocks | 2,000 | 4,000 | 8,000 |
  | 16 blocks | 4,000 | 8,000 | **16,000** |

  At its best, 16,000 FE/t: above the Thermal Reaction Chamber (about 10,100) and below the Echo Chamber (20,000),
  which keeps the Echo Chamber as the hardest and strongest. The gap still matters, so the build is still about
  the space between the modules.
- **Where the sheep stand.** Today a sheep counts when it touches the beam. That suits a beam along the floor
  (wall-to-wall), which can hold four sheep, but a floor-to-ceiling beam is a single column with room for one.
  Proposal: for a vertical beam, sheep also count on the 3x3 of floor round the lower module, so both layouts can
  reach four.
- **Sheep Attractor.** Let the module take one (`takesAttractor()`), so it calls Dragon sheep back into the beam
  when they wander. This ties the rework to the attractor as well as the Dragon sheep (rule 2).
- **Quirk (rule 3), kept:** the beam burns anything that isn't a Dragon sheep, so the pen around it still needs
  care.

### Old worlds and config
- Pairs with no Dragon sheep **stop making power** after the update. The changelog must say so plainly.
- Config `[zero_point_energy_module]`: `energyPerBlock` becomes `powerPerSheepPerBlock` (250); `maxRange` defaults
  to 16; `dragonBonus` goes; `maxDragonSheep` stays (4). Like earlier renames, a changed old value isn't carried
  over.

### What it touches (rule 4)
The module's power calculation and beam state; its window and Jade lines (sheep count, *Beam collapsed*); the JEI
page (power by sheep and gap); the manual chapter; README line; REFERENCE section and config table; the config
section and labels; the Machine Status Panel line; GameTests (rewrite the pair-output tests, add *no sheep, no
power* and the vertical 3x3); the test-world pairs (add Dragon sheep); changelog. No new block, recipe or
advancement.

### Rules check
1 ✓ needs Dragon sheep · 2 ✓ Dragon sheep and the Sheep Attractor · 3 ✓ the beam burns · 6 ✓ no new system ·
7 ✓ no exceptions elsewhere.

### For the owner to decide
- The numbers: 250 FE/t a sheep a block, gap capped at 16, a 16,000 FE/t top. A lower top, nearer the Thermal
  Reaction Chamber, would make it a sidegrade rather than a step up.
- Whether vertical beams count the 3x3 round the lower module, or whether the rework should simply favour
  wall-to-wall beams.
- Whether a collapsed beam should still burn (a hazard while you set it up) or be harmless.

---

## 2. Hume Field Generator (medium)

### Today
- Every second it rolls a random output between 200 and 1,200 FE/t (700 on average), with **no buffer**: what its
  neighbours can't take is lost.
- Sculk sheep within 4 blocks narrow the range towards the middle, a fifth each, up to 4 (four give 600–800). The
  **average stays 700** with or without them.
- Quirk: no buffer, plus the random swings.
- Recipe: a Nether Star at the centre, so it's late game.

### The problem
Sheep change only how steady it is, never how much it makes. A player can ignore them, and it fails rule 1.

### Proposal: Sculk sheep tune the field
Without Sculk sheep the field is untuned: lower and wilder. Each Sculk sheep raises both ends of the range:

| Sculk sheep | Range (FE/t) | Average |
|---|---|---|
| 0 | 0–800 | 400 |
| 1 | 150–900 | 525 |
| 2 | 300–1,000 | 650 |
| 3 | 450–1,100 | 775 |
| 4 | 600–1,200 | **900** |

- With no sheep it still runs, at roughly half what it can do, and some seconds it makes nothing.
- With four it averages 900 (up from today's 700) in a narrower band, so the sheep pay for themselves.
- **Quirk, kept:** no buffer. A Hume Energy Cube against it still catches the swings.
- **Sheep Attractor:** let it take one to call Sculk sheep back within its 4 blocks (rule 2).

### Old worlds and config
- Generators with no Sculk sheep drop from 700 to about 400 FE/t on average.
- Config `[hume_field_generator]`: `minPerTick` and `maxPerTick` become `untunedMin` (0) and `untunedMax` (800),
  plus `minPerSheep` (150) and `maxPerSheep` (100); `sculkSteadyPerSheep` goes. `sculkRadius` (4) and `maxSculkSheep`
  (4) stay.

### What it touches (rule 4)
The roll; the window's field gauge and range text; Jade; JEI page; manual chapter; REFERENCE section and config table;
config labels; GameTests (range by sheep count); changelog. No new block, recipe or advancement.

### Rules check
1 ✓ the sheep set its output · 2 ✓ Sculk sheep and the Sheep Attractor (and Hume Energy Cubes, which catch it) ·
3 ✓ no buffer · 6 ✓ · 7 ✓.

### For the owner to decide
- Whether an untuned field should be allowed to roll 0 (dead seconds), or start at a small floor such as 100.
- The four-sheep top of 900 FE/t: it raises late-game output slightly above today's 700.

---

## 3. Mycelial Generator (light)

### Today
- Burns mushrooms with water: a Brown Mushroom gives 200 FE/t for 20 seconds (80,000 FE), a Red Mushroom 250 FE/t
  for 30 seconds (150,000 FE).
- Quirk: while it runs it spreads mycelium round it and grows huge mushrooms.
- It came from the merged Mycelial Power mod. Mushroom sheep make its fuel (their wool separates into 2–4
  mushrooms), so it loosely "works on what sheep make", but no sheep is part of running it.

### Proposal: let the Mushroom sheep into the loop
Two small changes, which can ship together or apart:
1. **Mushroom Wool burns.** Red and Brown Mushroom Wool go straight in as fuel, worth three of their mushrooms (the
   average a wool separates into), with no separator time or energy:
   - Brown Mushroom Wool: 200 FE/t for 60 seconds (240,000 FE).
   - Red Mushroom Wool: 250 FE/t for 90 seconds (450,000 FE).
2. **Mushroom sheep graze its mycelium.** A sheared Mushroom sheep eats mycelium the way a sheep eats grass, turning
   it back to dirt and regrowing its wool. The generator's quirk, spreading mycelium, becomes food for its own fuel
   sheep: a pen of Mushroom sheep next to a generator keeps the spread in check and itself fed.

The mushrooms still work as fuel, so early game doesn't change.

### What it touches (rule 4)
Fuel handling (resource wool is one item with the resource in a component, so the fuel list can't express it: it
needs code, not just a config entry); the sheep's grazing goal; JEI fuel page; manual; REFERENCE; GameTests (wool
burns for the right FE; a sheared Mushroom sheep regrows on mycelium); changelog. No new block, recipe or config
section.

### Rules check
1 ✓ (better: its best fuel is sheep wool, and its quirk feeds sheep) · 2 ✓ Mushroom sheep and the Mechanical
Separator it now competes with · 3 ✓ the mycelium spread, unchanged · 6 ✓ · 7: burning wool is a new fuel kind
for one machine, so keep it to the Mycelial Generator's own fuel code rather than special-casing the fuel list.

### For the owner to decide
- Whether burning wool should be worth exactly three mushrooms (no gain, just skips the separator) or a little
  more, to reward it.
- Whether grazing should be for Mushroom sheep only, or any sheep.
