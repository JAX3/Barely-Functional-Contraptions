# Barely Functional Contraptions: test report

Environment for the results below: Minecraft 26.3, NeoForge 26.3.0.101, JEI 31.17.0.109, Jade 26.3.5, OpenJDK 25 on Linux (and, for the 26.2 rows, Minecraft 26.2, NeoForge 26.2.0.95, JEI 30.48.0.244, Jade 26.2.10; for the 26.1 rows, Minecraft 26.1.2, NeoForge 26.1.2.127, JEI 29.54.0.116, Jade 26.1.12). The client ran on Xvfb with Mesa lavapipe (software Vulkan).

## Dev setup: Mouse Tweaks in the dev runs (after 1.5.46, no release)

Mouse Tweaks 2.31 (`26.x-2.31-neoforge` from the Modrinth maven, one per Minecraft version in `versions/<mc>.properties`)
is now on the dev runs' classpath as `localRuntime`, like Jade and GuideME. No code uses it and the released jar is
unchanged, so the version stays 1.5.46.

| Check | Command | Result |
|---|---|---|
| Build, 26.3 / 26.2 / 26.1 | `./gradlew build -Pmc=<v>` | ✅ all three; each resolves its own Mouse Tweaks build |
| GameTests, 26.3 / 26.2 / 26.1 | `./gradlew runGameTestServer -Pmc=<v>` | ✅ 255 of 255 on each, with Mouse Tweaks loaded on the server |
| Dev client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=io_panel` | ✅ Mouse Tweaks 2.31 loads (its mixins apply), the Separator's window opens and a real click on its I/O panel still turns the left face to Input |

| Mouse Tweaks' drags in a machine window, 26.3 / 26.2 / 26.1 | `./gradlew runClient -Pmc=<v> -PscreenshotHarness -PharnessScene=mouse_tweaks` | ✅ the same on all three, with the real mouse in a Wool Packer's window (unpowered, survival), as the server saw it after each drag. **Right-button drag** holding 6 gold wool over the input, the output, a card slot and two empty slots: 1 into the input and each empty slot, none into the output or the card slot, 3 left held ([`133_mouse_tweaks_right_drag.png`](docs/screenshots/133_mouse_tweaks_right_drag.png)). **Left-button drag** from a press that picks the 3 up, on over those three slots: all 6 back on the cursor, the input included. **Shift and left-button drag** along 32 and 40 iron wool, cobblestone and Speed, Efficiency and Range cards: the input filled to 64 (8 left over to the hotbar), the Speed and Efficiency cards in the card slots, the cobblestone and the Range card (the packer doesn't take it) to the hotbar; then Shift and a click on the output: the 8 bales to the hotbar ([`133_mouse_tweaks_shift_drag.png`](docs/screenshots/133_mouse_tweaks_shift_drag.png)) |
| The dev client on 26.2 and 26.1 | as above | ✅ both start, which the harness hadn't done on those versions before. On 26.2, Mouse Tweaks' build raises a NeoForge loading warning (its `logoFile` property is deprecated), which stops at a "Proceed to main menu" screen; the harness now presses it, and a person running `runClient -Pmc=26.2` has to click it once each launch. 26.1 and 26.3 raise none |

Notes on the harness: Mouse Tweaks reads Shift from the keyboard, not from the click, so the scene holds it in SDL's key
state on 26.3 and with `xdotool` on the Xvfb display on 26.2 and 26.1 (installed into this container for the run).
The drag's moves are 8 ticks apart: closer together, software rendering's slow frames merged them and slots were
skipped. A first run pressed the left button while already holding wool, which is vanilla's even split, not Mouse
Tweaks' pick-up (that starts from a press that picks a stack up).

Not tested: the scroll wheel, the other machines' windows (they share the packer's window code; the Mycelial
Generator's own window is a vanilla container window too, but wasn't tried), and the I/O panel open during a drag.

## Jar tag check (after 1.5.47, unreleased)

A world crashed on creation in FTB Evolution 2 (26.1.2) with a 1.5.47 jar for 26.1 that still put the Woollen Armour
(cut in 1.5.17) in `minecraft:head_armor`, `chest_armor`, `leg_armor` and `foot_armor`. A jar built from the
1.5.47 commit (e03cd7c) has no armour tags, and the player reports that worlds start with it.

| Check | Command | Result |
|---|---|---|
| Builds pass the check, 26.3 / 26.2 / 26.1 | `./gradlew build -Pmc=<v>` | ✅ all three; each version's `reports/checkJarTags.txt` reads `ok` |
| It catches a leftover tag | `head_armor.json` naming `woollen_helmet` put in `build/resources/main`, then `./gradlew jar` | ✅ the build fails: *'barelyfunctionalcontraptions:woollen_helmet' isn't in the jar*. The planted file did reach the jar, so a leftover file in the build folder is how a stale jar is made |

Not tested: entries marked `"required": false` (skipped by the check, as Minecraft allows) and references to the
mod's own tags; neither is in the mod's data today.

## Copying a rare fleece tip in the manual (after 1.5.47, unreleased)

| Check | Command | Result |
|---|---|---|
| GameTests, 26.3 / 26.2 / 26.1 | `./gradlew runGameTestServer -Pmc=<v>` | ✅ 268 of 268 on each. The new one, `glitch_sheep_copies_a_rare_fleece`: with only a Diamond sheep near, its fleece settles on Diamond; on a lead and due to blink, it stays; moved to a pen of its own more than 8 blocks from the Diamond sheep and counted by a Herd Counter, due to blink, it stays on Diamond, and shearing it gives Diamond Wool. |
| Build, 26.3 | `./gradlew build -Pmc=26.3` | ✅ |
| GuideME pages | `python3 tools/guideme/build_guide.py --check` | ✅ 47 pages; Themed Sheep ends with *Copying a rare fleece* |

Not tested: leading it in the client (the test puts the lead on in code), and a walk on the lead longer than one tick.

## Ender Pearl farm tip in the manual (after 1.5.47, unreleased)

| Check | Command | Result |
|---|---|---|
| GameTests, 26.3 / 26.2 / 26.1 | `./gradlew runGameTestServer -Pmc=<v>` | ✅ 267 of 267 on each. The new one, `glitch_sheep_ender_pearl_farm`, builds the farm as the manual describes it: a Glitch sheep alone under a Herd Counter, kept due to blink every tick, never blinks out and settles on nothing; powered Automatic Shears shear its own Glitch Wool; the Mechanical Separator turns one wool into 1 Ender Pearl and an Amethyst Shard. Its first run failed: the sheep blinked on tick 1, before the counter's first count (it counts once a second), so the test now counts once before making it due. |
| Build, 26.3 | `./gradlew build -Pmc=26.3` | ✅ (with the manual's chapter tests). 26.2 and 26.1 weren't built separately; their GameTest runs compiled the same code. |
| GuideME pages | `python3 tools/guideme/build_guide.py --check` | ✅ 47 pages; Themed Sheep ends with *An Ender Pearl farm*, and Herd Counter points to it |

Not tested: the farm in the client, and a counter switched off in play letting the sheep blink out of the pen.

## Wool Sack (after 1.5.47, unreleased)

| Check | Command | Result |
|---|---|---|
| Build, 26.3 / 26.2 / 26.1 | `./gradlew build -Pmc=<v>` | ✅ all three (with the unit tests: every lang key used, the manual's chapters) |
| GameTests, 26.3 / 26.2 / 26.1 | `./gradlew runGameTestServer -Pmc=<v>` | ✅ 266 of 266 on each. The five new ones: `wool_sack_bags_and_releases_a_sheep` (a mock player's real use on an Iron sheep with stats 3/2/1 bags it: the sheep is gone and the sack knows its infusion and stats; a full sack leaves a second sheep alone; a use on the floor lets it out on that block with its infusion, uses left, stats and colour, a new UUID, and the sack empty), `wool_sack_keeps_a_magnet_sheeps_fleece` (7 amethyst shards still in its fleece), `wool_sack_no_room_and_only_sheep` (not inside stone, not on a post under a ceiling, where the sack keeps it; not a pig, not a sheep riding a pig), `wool_sack_splits_when_carried_too_long` (20 minutes by default; snug at 50%, tight past 55%; at the limit the sack is gone, the infused sheep beside the player with 2 to 4 pink wool) and `wool_sack_saved_with_the_item` (the item saved and loaded still lets the sheep out infused). A first 26.3 run failed to load the *Sheep in a Sack* advancement: its entity check is written differently on 26.3 than on 26.2 and 26.1, so the advancement now checks only the item (an empty sack only does something to a sheep). Then `wool_sack_bags_and_releases_a_sheep` failed: the test platform's floor isn't stone under every block, so the test lays its own |
| In the world (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=wool_sack` | ✅ With real clicks: the empty sack on an Iron sheep, *Success*, the sheep gone and the sack full ([`135_wool_sack_before.png`](docs/screenshots/135_wool_sack_before.png), [`135_wool_sack_bagged.png`](docs/screenshots/135_wool_sack_bagged.png)); then on the grass two blocks ahead, the sheep back there (log: *infused iron, stats 3/2/1, colour light_blue; sack empty true*; [`135_wool_sack_released.png`](docs/screenshots/135_wool_sack_released.png)). The three textures load: empty, full, and tight on the two carried ones, whose bars are yellow and red. Tooltips: empty ([`135_wool_sack_tooltip_empty.png`](docs/screenshots/135_wool_sack_tooltip_empty.png)), Gold at 60% *Getting tight* ([`135_wool_sack_tooltip_tight.png`](docs/screenshots/135_wool_sack_tooltip_tight.png)), Copper at 90% *About to split* ([`135_wool_sack_tooltip_split.png`](docs/screenshots/135_wool_sack_tooltip_split.png)); GuideME offers its page (*Hold [G] to open guide*) |
| GuideME pages | `python3 tools/guideme/build_guide.py --check` | ✅ 47 pages, the Wool Sack's with its recipe |
| Redrawn in the mod's colours (`tools/wool_sack_texture.py`) | the same harness scene | ✅ the three new textures load and the clicks still work (log: *bagged: sheep left 0, sack holds true*; *released: infused iron, stats 3/2/1*); the screenshots above are from this run. A first try at the tight sack's split seam looked like a pair of eyes in the hotbar; it's now one opening |

Not tested: a real split in the client (the GameTest makes it happen at once), the client on 26.2 and 26.1, the JEI
page, the advancement toast, the `splitMinutes` option changed, and a sack in a chest or crate keeping its count (the
code only counts in a player's inventory).

## Results for 1.5.47

| Check | Command | Result |
|---|---|---|
| Build, 26.3 / 26.2 / 26.1 | `./gradlew build -Pmc=<v>` | ✅ all three |
| GameTests, 26.3 / 26.2 / 26.1 | `./gradlew runGameTestServer -Pmc=<v>` | ✅ 261 of 261 on each. The six new ones: `glitch_sheep_blinks_out_and_back` (gone: invisible, unshearable, can't be hurt; it lands 2 to 4 blocks away on the floor; back: visible, wool and AI as they were, shearable, its next blink 30 to 90 s away), `glitch_sheep_comes_back_only_on_safe_ground` (not on magma, into water, on a fence or under a slab; with nowhere safe it stays put; the one stone spot is the only place it picks), `glitch_sheep_settles_on_nearby_resource_sheep` (beside 3 Iron sheep and a Gold sheep: over 200 returns only Iron or Gold, Iron 121 to 184 times; shearing one settled on Iron gives about half an Iron sheep's wool and none of its own; alone, it gives Glitch wool), `glitch_sheep_held_by_a_herd_counter` (counted, it's observed: due to blink it stays and keeps its Iron fleece; unwatched it blinks out, and a counter doesn't count it while it's gone), `glitch_sheep_saved_while_gone` (saved and loaded mid-blink, it's still gone, hidden again as it joins the world, and comes back as it was) and `glitch_sheep_not_infused_any_more_comes_back` (a gone sheep whose infusion is cleared comes back, with no Glitch state left). A first 26.3 run failed two: `separator_output_rolls_two_to_four` (Ender Pearl wasn't a whole item; added to the tag) and `glitch_sheep_saved_while_gone` (invisibility isn't saved; it's now hidden again when it loads) |
| In the world (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=glitch_sheep` | ✅ A pen of 3 Iron and 1 Gold sheep with three Glitch sheep in front: its own violet fleece, one settled on Iron, one on Gold ([`134_glitch_sheep.png`](docs/screenshots/134_glitch_sheep.png), [`134_glitch_sheep_close.png`](docs/screenshots/134_glitch_sheep_close.png)). A fourth blinked out (log: *blinked out: true*; [`134_glitch_sheep_blink.png`](docs/screenshots/134_glitch_sheep_blink.png)), violet sparks gathered where it came back ([`134_glitch_sheep_gathering.png`](docs/screenshots/134_glitch_sheep_gathering.png)) and it came back visible, settled on Iron ([`134_glitch_sheep_back.png`](docs/screenshots/134_glitch_sheep_back.png)). Jade on the one in a Herd Counter's area: settled on Iron, could settle on Iron 75%, Gold 25%, observed ([`134_glitch_sheep_jade.png`](docs/screenshots/134_glitch_sheep_jade.png)) |
| Glitch look (26.3), after the build, GameTests and screenshots above | the same three builds, GameTests and harness scene | ✅ builds on all three, 261 of 261 GameTests on each (`glitch_sheep_held_by_a_herd_counter` now also checks clients are told it's observed). In the client the Gold one glitches: jolted out of place with magenta-and-black patches on its legs and side ([`134_glitch_sheep_glitching.png`](docs/screenshots/134_glitch_sheep_glitching.png)); with its blink 20 ticks off, its legs are flung out and patches cover its face and legs ([`134_glitch_sheep_glitching_hard.png`](docs/screenshots/134_glitch_sheep_glitching_hard.png)); the one in the Herd Counter's area is drawn clean (log: *middle looks observed: true, gold looks observed: false*; [`134_glitch_sheep_observed.png`](docs/screenshots/134_glitch_sheep_observed.png)). A first run caught a dropped frame that left the sheep's shadow behind; dropped frames now hide the shadow too |
| Renamed to the Glitch sheep (ids, classes, textures, config, advancement *Ewe Found a Glitch*) | the same three builds, GameTests and harness scene (`-PharnessScene=glitch_sheep`) | ✅ builds on all three, 261 of 261 GameTests on each; `glitch_sheep_blinks_out_and_back` also checks the old id `quantum` finds the Glitch sheep. In the client its textures load, Jade reads *Infused: Glitch* ([`134_glitch_sheep_jade.png`](docs/screenshots/134_glitch_sheep_jade.png)) and the observed one is still drawn clean (log: *middle looks observed: true, gold looks observed: false*). The screenshots above are from this run |
| GuideME pages | `python3 tools/guideme/build_guide.py --check` | ✅ 46 pages. The page slug now keeps "I/O" as `io`, so the I/O panel page stays `io_panel.md` (it had become `i_o_panel.md`) |

Not tested: the Glitch sheep (and its glitch) in the client on 26.2 and 26.1, the `glitchSheepEffects` option switched off, shearing it by hand in the client, and the
Contraptions Manual's chapter in game (its text and the GuideME page are built from the same file).

## Results for 1.5.46

| Check | Command | Result |
|---|---|---|
| Build, 26.3 / 26.2 / 26.1 | `./gradlew build -Pmc=<v>` | ✅ all three |
| GameTests, 26.3 / 26.2 / 26.1 | `./gradlew runGameTestServer -Pmc=<v>` | ✅ 255 of 255 on 26.3 and 26.2. ⚠️ then ✅ on 26.1: one run had `explosive_sheep_pops_its_fleece_off` fail again (as on 26.3 in 1.5.45), the rerun passed all 255; still flaky, not fixed here. New: `io_panel_on_the_generators_that_hold_items` (all four have the panel, at Input/Output; Off on top hides their items from pipes; each one's update tag, read as that generator reads one on a client, carries it) and `io_panel_mycelial_generator_modes` (each mode on its top: Input takes a mushroom but gives up no empty bucket, Output the other way round, Off nothing) |
| Windows (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=io_panel_generators` | ✅ The Blaze Sheep Furnace's panel: hopper on top at Input, sand below at Off ([`132_io_panel_blaze_furnace.png`](docs/screenshots/132_io_panel_blaze_furnace.png)). The Mycelial Generator's own window draws the same panel, and a real click on its top face turned it to Input on the server (log: *top INPUT, pipes on top see IoFilteredHandler*) and in the panel ([`132_io_panel_mycelial_generator.png`](docs/screenshots/132_io_panel_mycelial_generator.png)). A first run showed a full block (sand) hiding its cell's colour; the cells grew from 18 to 20 px so a 2 px border shows |
| Processing machines' panel after the change (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=io_panel` | ✅ as in 1.5.45, with the bigger cells: a real click on the Separator's left face still turns it to Input ([`131_io_panel.png`](docs/screenshots/131_io_panel.png)) |

Not tested in the client: the Sheep Treadmill's and Thermal Reaction Chamber's windows (they share the Blaze Sheep
Furnace's window code), and 26.2 and 26.1.

## Results for 1.5.45

| Check | Command | Result |
|---|---|---|
| Build, 26.3 / 26.2 / 26.1 | `./gradlew build -Pmc=<v>` | ✅ all three |
| GameTests, 26.3 / 26.2 / 26.1 | `./gradlew runGameTestServer -Pmc=<v>` | ✅ 253 of 253 on 26.2 and 26.1. ⚠️ then ✅ on 26.3: one run had `explosive_sheep_pops_its_fleece_off` fail ("it popped its fleece off"). Nothing in this release touches sheep, and the two 26.3 runs before it and the one after passed all 253, so it looks like a rare flaky test (not fixed here). The four new tests: `io_panel_on_every_processing_machine` (all eight have it; Off hides a side from pipes; each machine's update tag, read as that machine reads one on a client, carries the panel), `io_panel_modes_limit_hoppers_and_pipes` (each mode on the trawler's top, through pipes and hoppers alike), `io_panel_buttons_and_kept_on_item` (the window's buttons, right-click back, saved as `.XO...`, kept on the item, nothing kept at the defaults) and `io_panel_separator_starts_from_config_and_pushes_to_outputs` (front Off, bottom Output; pushes into a chest behind it once the back is set to Output) |
| Update-tag check catches the bug it was written for | the Separator put back to reading only its cards from update packets | ✅ `io_panel_on_every_processing_machine` fails ("its update tag carries its panel to clients, got BOTH"); the fix restored, it passes |
| Window (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=io_panel` | ✅ The Separator's panel shows its sides with the chest, hopper and barrel beside them, in their modes' colours, with the face tooltip ([`131_io_panel.png`](docs/screenshots/131_io_panel.png)). A real click on its left face turned it from Input/Output to Input on the server (log: *left INPUT, top INPUT, right OFF, bottom OUTPUT, pipes on the right see null*) and in the panel. Closed, it's a hopper tab ([`131_io_tab.png`](docs/screenshots/131_io_tab.png)). The first run showed the panel out of step with the server: the Separator and Infusion Altar read only their cards from update packets. Fixed, and the GameTest above now checks it |

Not tested: the panel on the other seven machines' windows in the client (the same code draws it on all eight), and
on 26.2 and 26.1 in the client. The client ran on software Vulkan (Mesa lavapipe), installed into this container for
the run, with the dev run's early loading window turned off (Xvfb offers no GLX visual).

## Results for 1.5.44

| Check | Command | Result |
|---|---|---|
| Build, 26.3 / 26.2 / 26.1 | `./gradlew build -Pmc=<v>` | ✅ all three |
| GameTests, 26.3 / 26.2 / 26.1 | `./gradlew runGameTestServer -Pmc=<v>` | ✅ 249 of 249 on each, with the new `fleece_trawler_range_and_yield_cards`: a Range card makes its pool 9x8 (no deeper), a 9x8x4 pool hauls more than 1.2 times as fast as a full 7x7, and with a Yield card 8 lured hauls bring up 16 to 24 Raw Iron. `every_card_machine_keeps_its_cards_when_broken` now checks the Range card's "Goes in" line names the trawler and the Efficiency card's doesn't |

Not tested: the client. The trawler's window, its wider outline and the tooltips weren't looked at in game.

## Results for 1.5.43

| Check | Command | Result |
|---|---|---|
| Build, 26.3 / 26.2 / 26.1 | `./gradlew build -Pmc=<v>` | ✅ all three |
| GameTests, 26.3 / 26.2 / 26.1 | `./gradlew runGameTestServer -Pmc=<v>` | ✅ 248 of 248 on each, with the new `every_card_machine_keeps_its_cards_when_broken`: all eight machines in the card tags keep a card on their item when broken, and the Speed card's "Goes in" line names the Fleece Trawler while the Range card's doesn't, with no Powered Furnace in either |

Not tested: the client. The tooltip and JEI pages weren't looked at in game; the tooltip text is checked by the
GameTest above, and the JEI pages are built from the same lists.

## Results for 1.5.42

| Check | Command | Result |
|---|---|---|
| Tide Core texture | `generate_tide_core()` in `tools/sheep/generate_textures.py` | ✅ writes the same 16x16 image as the approved draft, drawn from the shared `CARTOON` palette; checked beside the upgrade cards, the Functional Machine Block, the Tidal Basin's top and the wrench, at 6x and in a slot ([`130_tide_core_family.png`](docs/screenshots/130_tide_core_family.png)) |

Not tested: builds, GameTests and the client. Only the texture, its generator and documents changed; every other file
is as in 1.5.40, which passed all three builds and 247 GameTests on each version.

## Results for 1.5.41

| Check | Command | Result |
|---|---|---|
| Tide Core texture | `generate_tide_core()` in `tools/sheep/generate_textures.py` | ✅ writes the same 16x16 image as the approved draft; checked at 1x, 2x and in a slot ([`129_tide_core.png`](docs/screenshots/129_tide_core.png)) |

Not tested: builds, GameTests and the client. Only the texture, its generator and documents changed; the item model and
every other file are as in 1.5.40, which passed all three builds and 247 GameTests on each version.

## Results for 1.5.40

| Check | Command | Result |
|---|---|---|
| Builds and unit tests | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.40-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar`, no warnings; 28 unit tests, 0 failed (`LangKeysTest` finds the Tide Core's keys) |
| GameTests | `./gradlew runGameTestServer -Pmc=26.3` / `26.2` / `26.1` | ✅ All 247 required tests passed on each, including the new `tidal_basin_and_tide_core_recipes`: four Nautilus Shells and four Prismarine Crystals round a Tide Wool Bale make one Tide Core, an Iron Wool Bale doesn't, the basin crafts from the core, and a Heart of the Sea no longer makes one |
| Manual | `python3 tools/guideme/build_guide.py --check` | ✅ 45 pages up to date; the Tide Core is on the Tidal Basin page and in Parts and Tools |

Not tested: the client (the Tide Core's texture was checked as an image, not in game), and the item in JEI or the
creative tab.

## Results for 1.5.39

| Check | Command | Result |
|---|---|---|
| Builds and unit tests | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.39-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar`, no warnings; 28 unit tests, 0 failed (`LangKeysTest` finds every Tidal Basin key) |
| GameTests | `./gradlew runGameTestServer -Pmc=26.3` / `26.2` / `26.1` | ✅ All 246 required tests passed on each, including the 4 new ones: the tide, moon and pool maths (4 sheep in a full pool: 1,000 / 2,500 / 4,000 FE/t at a quarter moon, 250–4,750 at full moon, 1,750–3,250 at new moon); No water, No sheep with a plain sheep, then Flowing with a Tide sheep; more at high tide than low, the comparator 15 and 1, the full moon widening the swing and the new moon narrowing it; full at dusk *Buffer full*, full at noon *Overflowing*, a spill landing on the open rim |
| Window, Jade and JEI (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=tidal_basin` | ✅ Four Tide sheep in a full pool at noon on a full moon: 4,750 FE/t, pool 196, comparator 15. Its window draws the tide wave with the marker at noon, ×1.5 moon, 4 / 4 sheep, Flowing ([`128_tidal_basin_gui.png`](docs/screenshots/128_tidal_basin_gui.png)); the chart's tooltip; Jade reads *High tide: on the turn*; JEI's page fits its lines (a first run cut two off; shortened) |
| Test world (26.3) | `extend_world -PharnessExtendOnly="tidal basin"` on *BFC Test World* | ✅ Cell (0, 3): the basin at 17 35 108 on a full pool with four Tide sheep, an Energy Meter and two cubes; linked to the Machine Status Panel (*LINKED*); the world saved and zipped |
| Manual and config docs | `python3 tools/guideme/build_guide.py --check`, `python3 tools/config_docs.py` | ✅ 45 pages, 32 diagrams, up to date; `[tidal_basin]` in CONFIGURATION.md |

Not tested: the overflow on its 30-second timer in game (the GameTest calls the spill directly, as quirks are off in
GameTests), a tour of the test world after the change, and the client on 26.2 or 26.1 (built and GameTested only).

## Results for 1.5.38

| Check | Command | Result |
|---|---|---|
| Builds and unit tests | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.38-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar`, no warnings; 28 unit tests, 0 failed, including the new `LangKeysTest` |
| `LangKeysTest` catches a missing key | removed `tooltip.barelyfunctionalcontraptions.wool.no_resource` from `en_us.json`, ran the test, put it back | ✅ failed and named the key and the three files that use it |
| GameTests (26.3) | `./gradlew runGameTestServer -Pmc=26.3` | ✅ All 242 required tests passed |

Not tested: GameTests on 26.2 and 26.1, and the client (only translation lines nothing used and documents changed).

## Results for 1.5.37

| Check | Command | Result |
|---|---|---|
| Builds and unit tests | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.37-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar`, no warnings; 574 classes each, as in 1.5.36, and none of them in `sheep/`, `mycelial/` or the harness |
| GameTests (26.3) | `./gradlew runGameTestServer -Pmc=26.3` | ✅ All 242 required tests passed (`every_packet_is_registered` found the packets in their new package) |
| Harness, one scene per scene class (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=status_panel` / `mycelial_window` / `themed_sheep` / `creative_sections` / `list_command` | ✅ each ran to the end and took all its screenshots (6, 1, 17, 5 and 1), the windows and sheep as in earlier runs; no errors beyond the usual missing OpenGL visual and OpenAL device |

Not tested: the other 50 named scenes and the default scene (moved by script; they compile, but weren't run), and the
client on 26.2 or 26.1 (built only).

## Results for 1.5.36

| Check | Command | Result |
|---|---|---|
| Deprecation warnings | `./gradlew compileJava compileTestJava -Pmc=26.3` / `26.2` / `26.1 --rerun-tasks` | ✅ 0 on each (before: 40 on 26.3, 37 on 26.2 and 26.1) |
| GameTests (26.3) | `./gradlew runGameTestServer -Pmc=26.3` | ✅ All 242 required tests passed (including the reservoir, Glow Panel light, wrench mining speed, iron sounds and Echo Chamber / Hume Field / Static Generator drop tests that cover the changed calls) |
| Pipe filter window, new packet encoding (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=new_blocks` | ✅ opens on the right pipe and side ("Item Pipe: West side") with its five filter items. The log's "Block-attached entity at invalid position: null" also appears with 1.5.35's code (checked), so it isn't from this change |
| Builds and unit tests | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.36-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar`, 574 classes each, no warnings |

Not tested: GameTests on 26.2 and 26.1, the client on 26.2 or 26.1 (built only), and JEI's Thermal page in game (its
water slot now uses `add`).

## Results for 1.5.35

| Check | Command | Result |
|---|---|---|
| Packet guard catches a missing registration (26.3) | `./gradlew runGameTestServer -Pmc=26.3` with the `FuelTransferPayload` line taken out of `ModNetwork` | ❌ as expected: `every_packet_is_registered` failed, "packets not registered in ModNetwork: [FuelTransferPayload]" |
| GameTests (26.3) | `./gradlew runGameTestServer -Pmc=26.3`, line restored | ✅ All 242 required tests passed (the Mycelial and integration tests now come from the one registry) |
| Stale classes | jar contents compared across versions | Found: the 26.3 jars since the package moves shipped 28 classes whose sources were gone, and the 26.1 jar 14 stale nested classes; a stale `NumberFormattingTest` still ran in the 26.1 unit tests. The build now deletes them after compiling. ✅ All three 1.5.35 jars have the same 573 classes |
| Builds and unit tests | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.35-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar`; unit tests pass on all three |
| Client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=status_panel` / `blaze_furnace` / `mycelial_window` / `crate_controller` | ✅ status panel numbers grouped (1,000 to 9,999 now with a comma); Blaze Furnace "Boost x2: 19s" (was "x2."); Mycelial Generator window numbers as in 1.5.34; crate cells 900 / 1k / 2k / 200 / 412 / 64 / 37 |

Not tested: JEI and Jade in game (the merged plugins built and registered, but no JEI or Jade screen was opened), and
the client on 26.2 or 26.1 (built only).

## Results for 1.5.34

| Check | Command | Result |
|---|---|---|
| Bug reproduced on the old code (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=mycelial_window` (new scene: a running generator, its window opened the way a click does) with 1.5.33's `ModNetwork` | ❌ as expected: "Payload barelyfunctionalcontraptions:generator_sync may not be sent to the client!" in the server log; the window's numbers all 0 (energy capacity 1, not running, no fluid) |
| Fixed (26.3) | the same scene with the fix | ✅ no error; the window shows the server's numbers ([`127_mycelial_window_fixed.png`](docs/screenshots/127_mycelial_window_fixed.png)): Running, +250 FE/t, 7,960 / 8,000 mB of water, a Red Mushroom with 25.7s left |
| Builds | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.34-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar` |
| GameTests (26.3) | `./gradlew runGameTestServer -Pmc=26.3` | ✅ All 241 required tests passed (they never send these packets, which is why they missed the bug) |

Not tested: JEI's move-fuel button (it uses the other packet, registered by the same line of the fix, but wasn't
clicked), and the client on 26.2 or 26.1 (built only).

## Test fix after 1.5.33 (no release: GameTests aren't in the jar)

`hume_field_generator_window_recipe_and_drop` failed now and then (seen once in the 1.5.32 runs). Cause: it counted the
trace's bars and expected 2 or 3, but a bar's height is the roll rounded to 1/255 of the top of the range, so an
untuned roll of 0 to 2 FE (out of 0 to 800) draws no bar; the lone generator's status check failed the same way on a
roll of 0 (IDLE, not NOTHING_CONNECTED). The test now watches each roll as it happens and checks every trace slot
against the roll it should show (empty slots included), and accepts IDLE for the lone one when it rolled 0.

| Check | Command | Result |
|---|---|---|
| Old test, 300 extra copies (26.3) | `./gradlew runGameTestServer -Pmc=26.3` with the copies registered temporarily | ❌ as expected: 2 of 301 failed, "a bar for each roll so far, the one now last: 1" |
| New test, 300 extra copies, twice (26.3) | the same | ✅ All 541 required tests passed, both runs (602 runs of the new test, none failed) |
| Normal run, copies removed (26.3) | `./gradlew runGameTestServer -Pmc=26.3` | ✅ All 241 required tests passed |

Not checked: whether any of those 602 runs actually rolled 0 to 2 FE (expected in roughly 1 in 100; nothing logged it).

## Results for 1.5.33

| Check | Command | Result |
|---|---|---|
| Builds | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.33-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar` |
| Bale straps in the real client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=wool_items`, run once on the old models and once on the new | ✅ [`126_bale_straps_fixed.png`](docs/screenshots/126_bale_straps_fixed.png): before (top), the lower strap of the Coal and Copper bales breaks up; after (bottom), every strap is whole. One camera angle only, in a still picture; not watched while moving |

Not run: GameTests (two model files changed, no code), and the client on 26.2 or 26.1.

## Results for 1.5.32

| Check | Command | Result |
|---|---|---|
| Builds | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.32-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar` |
| GameTests (26.3) | `./gradlew runGameTestServer -Pmc=26.3` | ⚠️ then ✅ The first run after the last edits had 1 of 241 fail: `hume_field_generator_window_recipe_and_drop` counted 1 bar in the trace where it expects 2 or 3. That machine's code and settings didn't change in this release. The test counts only rolls above 0, and an untuned field can roll 0, so it looks like a rare flaky test (not fixed here). The next two runs: **All 241 required tests passed**, including the new `old_config_files_carry_over` |
| Old config files carried over (real run, 26.3) | `runGameTestServer` with the dev run's old four files in `run/config/` | ✅ Log: "Carried 140 settings over from the old config files into barelyfunctionalcontraptions-synced.toml"; the old files were renamed to `.migrated`. A script compared every kept setting with the old files: all equal (including the dev run's own non-defaults, such as `blaze_furnace.radius = 1`) |
| Client config carried over, config screens (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=config_audit` | ✅ 6 client settings carried over. All 184 options and sections on the config screens have English names (none show a raw key); the screen titles read *Barely Functional Contraptions: Gameplay* and *…: Client*. New pictures [`43`](docs/screenshots/43_config_sections.png), [`44`](docs/screenshots/44_config_zero_point.png) (its 64 is the dev run's own value) and [`45`](docs/screenshots/45_config_mycelium.png) |
| Config docs match the code | `python3 tools/config_docs.py`, then the defaults file parsed and compared with the real synced file | ✅ same 140 keys; the values differ only where the dev run had changed them |
| GuideME pages | `python3 tools/guideme/build_guide.py --check` | ✅ up to date (44 pages, 31 diagrams) after three manual lines were corrected |

Not tested: GameTests and the client on 26.2 and 26.1 (built only), so the carry-over into a world's `serverconfig/`
there was not seen running. A 26.3 world's `syncedconfig/` copy under an old name is not carried over (see the
changelog).

## Results for 1.5.31

| Check | Command | Result |
|---|---|---|
| Builds | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.31-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar`; the 26.3 jar's `neoforge.mods.toml` carries the new description |
| GameTests (26.3) | `./gradlew runGameTestServer -Pmc=26.3` | ✅ All 241 required tests passed |
| GuideME pages | `python3 tools/guideme/build_guide.py --check` | ✅ up to date (44 pages, 31 diagrams) |
| Lang and example packs parse | `json.load` on `en_us.json` and both `pack.mcmeta` files | ✅ |
| Doc links | a script resolving every relative link in README, CHANGELOG, TESTING, the archive and REFERENCE | ✅ none broken after the screenshot cleanup |
| Machine fronts picture (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=generator_fronts` | ✅ [`14_machine_fronts.png`](docs/screenshots/14_machine_fronts.png) re-shot with the new Mycelial Generator front |
| Upgrades in the Wool Packer (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=upgrades` | ✅ [`116_upgrades_packer.png`](docs/screenshots/116_upgrades_packer.png): two Speed cards, 188 FE/t, 0.5s a bale |

Not checked: the renamed advancement and the new Jade setting names were not looked at in the client (they are
lang changes only), and the example packs were not loaded into a world.

## Results for 1.5.30

| Check | Command | Result |
|---|---|---|
| Builds | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.30-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar` |
| New fronts in the real client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=generator_fronts` | ✅ A Mycelial Generator idle and one running, beside the Creative Generator ([`125_generator_fronts.png`](docs/screenshots/125_generator_fronts.png)): the grow-box shows in both, dark glass idle and a green bed running, and the Creative Generator's infinity sign shows on every side. Both items in the hotbar ([`125_generator_fronts_hotbar.png`](docs/screenshots/125_generator_fronts_hotbar.png)). The animations (drip, spores, glint) were checked frame by frame in the texture files, not watched moving in the game. Textures only, so no GameTest covers it and none were run; not run in the client on 26.2 or 26.1 (built only) |

## Results for 1.5.29

| Check | Command | Result |
|---|---|---|
| GameTests | `./gradlew runGameTestServer -Pmc=26.3` | ✅ **All 241 required tests passed** after the wrench rename, the texture removal and the test split. The new `wrench_old_id_still_loads` looks up `mycelium_wrench` in the item registry and loads a stack saved under it, and both give the renamed wrench. The other 240 tests, now in 15 files, run under the same names as before |
| Builds | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.29-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar` |
| GuideME pages | `python3 tools/guideme/build_guide.py --check` | ✅ up to date after the wrench's ID changed in the pages' icons and recipes |
| Not tested | | A world saved with the old wrench, opened in the client (the GameTest covers the remap on the server); the renamed wrench's icon and recipe in the client and in JEI; GameTests on 26.2 or 26.1 (built only) |

## Results for 1.5.28

| Check | Command | Result |
|---|---|---|
| GameTests | `./gradlew runGameTestServer -Pmc=26.3` | ✅ **All 240 required tests passed**, after every change below. New checks in three tests: a Glow Panel under a Glow Ink sheep reads 10 on a comparator and a covered one 0 (`glow_panel_runs_on_glow_ink_sheep`); a Hume Field Generator gives the same signal as its roll from three of its blocks (`hume_field_generator_makes_random_power_with_no_buffer`); a Zero Point pair 4 blocks apart holding a Dragon sheep reads 4, and a pair with only a plain sheep 0 (`zero_point_beam_shuttles_a_dragon_sheep`) |
| Builds | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.28-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar` |
| JEI and Jade after the package move (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=wool_items` | ✅ The client log shows Jade loading `sheep.compat.jade.ResourcefulSheepJadePlugin` and JEI adding the mod's recipe types (infusion, altar, separation, thermal and the rest); no errors from either. The JEI pages and Jade lines weren't looked at on screen, and the comparators weren't tried in the client (GameTests only); GameTests not run on 26.2 or 26.1 (built only) |
| GuideME pages | `python3 tools/guideme/build_guide.py --check` | ✅ up to date after the three chapters' new comparator lines |

## Results for 1.5.27

| Check | Command | Result |
|---|---|---|
| Builds | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.27-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar` |
| Wrench icon in the real client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=wool_items` | ✅ The new wrench in the hotbar between the Contraptions Manual and Blue Steel, and held in first person ([`124_wrench.png`](docs/screenshots/124_wrench.png)): the ring and its purple window read at item size and in hand. The new tooltip line (*formerly a crowbar*) wasn't looked at in the client. Texture and tooltip only, so no GameTest covers it; not run in the client on 26.2 or 26.1 (built only) |

## Results for 1.5.26

| Check | Command | Result |
|---|---|---|
| Builds | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.26-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar` |
| Manual icon in the real client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=wool_items` | ✅ The new icon in the hotbar next to the wrench, Blue Steel, an Upgrade Base, a Speed card and a Functional Machine Block, on the GuideME guide item (top-left of the inventory), and held in first person ([`123_contraptions_manual.png`](docs/screenshots/123_contraptions_manual.png)): it reads at item size, with the steel cover, purple spine and window and gold bookmark. Texture only, so no GameTest covers it; not run in the client on 26.2 or 26.1 (built only) |

## Results for 1.5.25

| Check | Command | Result |
|---|---|---|
| Builds | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.25-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar`; each holds the 44 GuideME pages and lists GuideME as an optional dependency for its Minecraft version |
| Pages up to date | `python3 tools/guideme/build_guide.py --check` | ✅ 44 pages, 31 diagrams, matching `guide/en_us.json` |
| GuideME guide in the real client (26.3, GuideME 26.3.7-alpha) | `./gradlew runClient -PscreenshotHarness -PharnessScene=guideme` | ✅ Every page opened and shot (44): the four tabs and the recipe pages list their chapters, each chapter's text and crafting recipes show, and every one of the 31 diagrams renders its blocks (multiblocks such as the Echo Chamber and Hume Field Generator in one piece, cables and pipes joined), its infused sheep in their fleeces, and its outlined areas and markers ([Thermal Reaction Chamber](docs/screenshots/122_guideme_thermal_reaction_chamber.png), [Sheep Attractor](docs/screenshots/122_guideme_sheep_attractor.png)). Two diagrams fixed after the first pass: the lamb on *Breeding Sheep* was hidden behind its parents, and the Zero Point's ceiling pillar hid its beam. Not checked: opening the guide by sneak-right-clicking the manual or from its creative-tab item (the harness opens pages directly), hovering over diagrams, GuideME on 26.2 or 26.1 (built only), or the game without GuideME installed (the dev runs always have it) |

## Results for 1.5.24

| Check | Command | Result |
|---|---|---|
| Builds | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.24-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar` |
| Spawn eggs in the real client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=wool_items` | ✅ The 14 plain resources' eggs on the hotbar and the third row, under their wool ([`spawn_eggs_inventory.png`](docs/screenshots/spawn_eggs_inventory.png)): each egg's wool shows its block (cobblestone, the redstone and mushroom spots, oak bark, the emerald's rings), with the egg's rim a darker shade of it and the face drawn over it unchanged; Hay's egg, last, keeps the tinted egg. Client-only, so no GameTest covers it; not run in the client on 26.2 or 26.1 (built only) |

## Results for 1.5.23

| Check | Command | Result |
|---|---|---|
| Builds | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.23-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar` |
| Wool and bales in the real client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=wool_items` | ✅ Bales of the 14 plain resources placed on all three axes, each with its wool floating over it ([`wool_items_world.png`](docs/screenshots/wool_items_world.png)), and the same wool and bales in the inventory ([`wool_items_inventory.png`](docs/screenshots/wool_items_inventory.png)): each shows its block (cobblestone, coal, iron, copper, gold, redstone, lapis, diamond, emerald, quartz, ancient debris, oak bark, both mushroom caps) worked into the wool ball and the bale's bands and end spiral, with the straps on top. Hay, not a plain resource, keeps its old wool and tinted bale. Client-only, so no GameTest covers it; not run in the client on 26.2 or 26.1 (built only) |

## Results for 1.5.22

| Check | Command | Result |
|---|---|---|
| Builds | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.22-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar` |
| Plain sheep fleeces in the real client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=block_wool` | ✅ The block's contrast went from 0.7 to 0.95 and the fluff shading from 1.0 to 0.55. Side by side with 1.5.20 and 1.5.21 ([`block_wool_closer.png`](docs/screenshots/block_wool_closer.png)): the Diamond sheep shows its diagonal shine, the Copper sheep its grain, the Emerald sheep its rings and the Lapis sheep its flecks, about as strong as on the block; the frame stripes and seams stay gone. Client-only, so no GameTest covers it |

## Results for 1.5.21

| Check | Command | Result |
|---|---|---|
| GameTests | `./gradlew runGameTestServer -Pmc=26.3` | ✅ **All 240 required tests passed** (the change is client-only: the fleece is made on the client, which GameTests don't draw) |
| Builds | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.21-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar` |
| Plain sheep fleeces in the real client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=block_wool` | ✅ Before and after, same scene ([`block_wool_before_after.png`](docs/screenshots/block_wool_before_after.png)): the Iron, Gold, Copper, Diamond and Emerald sheep no longer have their block's frame drawn as lines and boxes across the body, legs and head; Coal, Lapis, Redstone and the rest keep their block's look, a little softer, with the fluff's grain over it. The themed sheep in the back rows (Glow Ink, Wither Skeleton, Blaze, Ghast, Spider and so on) and the Explosive sheep look as before. Worked out first offline with the real block textures, old and new side by side, which showed contrast 0.6 washed the Iron and Emerald sheep out; 0.7 shipped |

## Results for 1.5.20

| Check | Command | Result |
|---|---|---|
| GameTests, all versions | `./gradlew runGameTestServer -Pmc=26.3` / `26.2` / `26.1` | ✅ **All 240 required tests passed** on each. New: `zero_point_beam_shuttles_a_dragon_sheep` (replaces `zero_point_beam_is_boosted_by_dragon_sheep`), `integration_mushroom_wool_burns_in_the_generator`, `integration_mushroom_sheep_graze_mycelium`; `hume_field_generator_is_steadied_by_sculk_sheep` is renamed `..._is_tuned_by_sculk_sheep` |
| Builds | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ `barelyfunctionalcontraptions-1.5.20-mc26.3.jar`, `-mc26.2.jar` and `-mc26.1.jar` |
| Zero Point shuttle in the real client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=reworks` | ✅ A sideways pair 10 blocks apart catches a Dragon sheep walking in its beam and carries it wall to wall (the log reads it at x 7.6, then 13.9, then 10.5 between modules at 5 and 16) at 10,000 FE/t, standing on the floor with the beam through its legs ([`zpe_shuttle_sideways.png`](docs/screenshots/zpe_shuttle_sideways.png)); a vertical pair 4 blocks apart floats one up and down (feet at 5.0, 5.3, 5.9, 6.35) at 4,000 FE/t ([`zpe_shuttle_vertical.png`](docs/screenshots/zpe_shuttle_vertical.png)). The window reads *+10,000 FE/t* and *Dragon sheep held* ([`zpe_shuttle_gui.png`](docs/screenshots/zpe_shuttle_gui.png)). The first try put the sheep a block from the beam, where it stood idle and was never caught: a sheep has to actually touch the beam. The first window text, *Shuttling a Dragon sheep*, ran out of the panel and was shortened |
| Hume Field Generator tuned (26.3) | same scene | ✅ With four Warden (Sculk) sheep beside it the window reads *Field: 885 FE/t*, *Avg 819*, inside the tuned 600–1,200 ([`hume_field_tuned_gui.png`](docs/screenshots/hume_field_tuned_gui.png)) |
| Mushroom Wool in JEI (26.3) | same scene | ✅ JEI opens the uses of Brown Mushroom Wool with four tabs. The fuel tab itself wasn't opened |

### Zero Point Energy Module: the shuttle (`zero_point_beam_shuttles_a_dragon_sheep`)

A sideways pair 5 apart (4-block gap) on a stone floor, with two Dragon sheep standing in the beam (one with its AI on,
one off), and a vertical pair with a plain sheep in its beam. After 10 ticks the beam holds one of the Dragon sheep;
both modules report holding it; the pair makes 4 × `energyPerBlock`, split between the modules; the window's menu
shows it. The plain sheep isn't caught and its pair makes nothing. At 120 ticks the held sheep floats with its AI
stopped, the other Dragon sheep isn't tagged (one per pair), neither is hurt or burning, and (when it's the walking one)
it has been from one end to the other. Breaking the **partner** module (not the one holding it) releases it at once:
gravity back, AI as it was before (on for the walker, off for the other), tag cleared, and the lone module makes
nothing. The first run failed here: only the lead module let go, and only on its next link check. Now either module
does, as it's removed.

Also changed: `zero_point_modules_generate_across_a_gap` and `zero_point_modules_link_sideways` check that a pair with
no Dragon sheep makes 0, and the formula with one; the cube and pool parts put a Dragon sheep in each beam.
`energy_cable_carries_zero_point_power` puts one in its beam.

### Hume Field Generator: tuning (`hume_field_generator_is_tuned_by_sculk_sheep`)

No Sculk sheep: 0–800. Four: 600–1,200. Six (more than `maxSculkSheep`): still 600–1,200. Three: 450–1,100.

### Mycelial Generator (`integration_mushroom_wool_burns_in_the_generator`, `integration_mushroom_sheep_graze_mycelium`)

Brown Mushroom Wool burns 3 × a Brown Mushroom's ticks at its energy, and Red likewise; Iron Wool isn't fuel; a
generator fed Mushroom Wool runs and has about 1,200 ticks left. A sheared Mushroom sheep on mycelium grazes it to dirt
and regrows its wool.

Older results (1.5.19 and earlier, the merged mod's first report, and the Resourceful Sheep standalone report) are in [docs/TESTING-ARCHIVE.md](docs/TESTING-ARCHIVE.md).

## Not verified here
* Dedicated multiplayer with two real clients. The networking code is unchanged from the standalone mods, but only the payload ids were renamed.
* Running without JEI (`-Puse_jei_runtime=false`). Both modules load JEI code only through `@JeiPlugin`, as before.
* The manual Barely Functional Wrench checklist below, which is interactive.

---

# Mycelial Power module: manual test plan


There are three layers of tests. Run them in this order after any change.

### 1. Unit tests (no Minecraft needed)

```bash
./gradlew test
```

These cover the pure logic: energy rounding, the mycelium chance table, the fuel config parser, number formatting. That's 31 tests in `src/test/java`.

### 2. Automated in-game tests (GameTests)

```bash
./gradlew runGameTestServer
```

This starts a headless server, runs every `@GameTest` in `GeneratorGameTests`, then exits. A non-zero exit code means a failure; the log names the failing test. The tests assume the **default server config**.

The GameTests, their test structures and the screenshot harness only exist in dev runs. The released jar leaves them out (see the `jar` block in `build.gradle`), so players' games don't load them.

| GameTest | Checks |
|---|---|
| `singleGeneratorProducesEnergy` | A generator burns one mushroom, uses water and produces 250 FE/t on red mushrooms |
| `touchingGeneratorsStandAlone` | Three touching generators on brown mushrooms each make the base 200 FE/t: they don't boost each other |
| `generatorWithoutWaterStops` | No water: state NO_WATER, no FE, the mushroom is kept |
| `myceliumConvertsDirt` | A 100% chance converts dirt with air above into mycelium |
| `convertedBlockSproutsHugeMushroom` | With a 100% chance, dirt 4 blocks away turns into mycelium and grows a huge mushroom (uses the taller `tall_empty` structure) |
| `stateSurvivesSaveAndLoad` | Energy, burn progress, water, chance and inventory survive a save/load |

### 3. Manual checks in the dev client

Run `./gradlew runClient` and create a **creative, superflat** world with cheats on. Items are in the **Mycelial Power** creative tab.

#### Generator basics
1. Place a generator, right-click it with a water bucket, and put red mushrooms in the top slot. The lamp turns green and the GUI shows **+250 FE/t**.
2. Connect a Mekanism cable or machine. Energy flows out, and the GUI's *out* value rises to match.
3. Place 3 touching generators, all fed. Each GUI shows **+200 FE/t** on brown mushrooms (250 on red): touching generators don't boost each other.
4. Fill a generator's energy buffer (no cable attached), then connect a slow consumer. The front window and light stay on steadily, with no flicker, while the lamp switches between green (running) and yellow (energy full). The glow only goes out with no fuel or no water.
5. Hover the orange burn box. You should see one clean tooltip. With JEI installed, clicking it opens the fuel list.

#### Huge mushrooms
1. Set `hugeMushroomChance = 1.0` in the server config (it applies while the world runs).
2. Clear a 9×9 area around a running generator, leaving dirt with air above at least 3 blocks away from it.
3. Each conversion now grows a huge red or brown mushroom, with spore particles. The GUI's last line counts them.
4. Dirt within 2 blocks of the generator turns into mycelium but never sprouts one.
5. Put a stone ceiling 3 blocks above some dirt. Those blocks convert, but no mushroom grows (no room).

#### Barely Functional Wrench
The wrench no longer links generators. Its other uses (status panel and crate linking, pipe sides, meters, Energy sheep, dismantling) are covered in the Resourceful Sheep module's checks in [docs/TESTING-ARCHIVE.md](docs/TESTING-ARCHIVE.md).

#### Without JEI
Run `./gradlew runClient -Puse_jei_runtime=false`. The game loads, and the generator and wrench work. Only JEI's recipe pages are missing.
