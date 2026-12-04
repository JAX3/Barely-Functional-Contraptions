# Barely Functional Contraptions: test report

Environment for the results below: Minecraft 26.3, NeoForge 26.3.0.101, JEI 31.17.0.109, Jade 26.3.5, OpenJDK 25 on Linux (and, for the 26.2 rows, Minecraft 26.2, NeoForge 26.2.0.95, JEI 30.48.0.244, Jade 26.2.10; for the 26.1 rows, Minecraft 26.1.2, NeoForge 26.1.2.127, JEI 29.54.0.116, Jade 26.1.12). The client ran on Xvfb with Mesa lavapipe (software Vulkan).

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

## Results for 1.5.19

| Check | Command | Result |
|---|---|---|
| GameTests, all versions | `./gradlew runGameTestServer -Pmc=26.3` / `26.2` / `26.1` | ✅ **All 238 required tests passed** on each. New: `sheep_attractor_needs_magnet_wool`: both wool slots take Magnet Wool and refuse Iron Wool and plain wool, and the recipe makes two |
| Recipe in the real client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=attractor_recipe` | ✅ Laid out in a crafting table (Hay Bale, Magnet Wool, Blue Steel, Magnet Wool) it makes 2 Sheep Attractors, and JEI's page shows the same recipe with Magnet Wool ([`attractor_recipe.png`](docs/screenshots/attractor_recipe.png)) |

## Results for 1.5.18

| Check | Command | Result |
|---|---|---|
| GameTests, all versions | `./gradlew runGameTestServer -Pmc=26.3` / `26.2` / `26.1` | ✅ **All 237 required tests passed** on each. New: `sheep_attractor_clicks_onto_a_machine` posts the right-click event as the game does: holding an attractor, a Blaze Sheep Furnace's side and top and a Static Generator's upper half place it (the machine's own click is skipped); plain stone, or the furnace with a stick in hand, are left alone |
| Real clicks in the client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=attractor_sides` (right-clicks, not sneaking, on the south side and the top of each of the five machines) | ✅ Before the fix (run with it switched off): all ten clicks opened the machine's window and placed nothing. With it: all ten placed an attractor (on the Echo Chamber, on its back wall and its roof) and no window opened |

## Results for 1.5.17

| Check | Command | Result |
|---|---|---|
| GameTests, all versions | `./gradlew runGameTestServer -Pmc=26.3` / `26.2` / `26.1` | ✅ **All 236 required tests passed** on each (two fewer: `woollen_armor_takes_the_wool_colour` and `woollen_boots_muffle_the_wearer` went with the boots). The shock test is now `static_generator_shocks_knock_back_but_spare_its_sheep`: an armour stand in the pen is knocked away from the dome, and the generator's sheep stays put. The first runs failed to load vanilla enchantments because deleted tag files were still in the build output folders; with those cleared, nothing refers to the boots |
| Build, all versions | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ BUILD SUCCESSFUL on each |
| Test world | `extend_world -PharnessExtendOnly="cut woollen boots"` on *BFC Test World* | ✅ Cell (0, 4) cleared: the four armour stands and their label (5 entities); the saved entities hold no `woollen_boots` |

| Muffler recipe in the real client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=muffler_recipe` | ✅ In a crafting table, Upgrade Base + Red Wool + Light Blue Wool + Black Wool scattered over the grid (shapeless) make 1 Muffler Upgrade; with one of the plain wools taken out the result slot is empty. JEI's page for the card shows the one crafting recipe: Upgrade Base, two wool slots marked as a tag (any colour, cycling) and Black Wool |

## Results for 1.5.16

| Check | Command | Result |
|---|---|---|
| GameTests, all versions | `./gradlew runGameTestServer -Pmc=26.3` / `26.2` / `26.1` | ✅ **All 238 required tests passed** on each. `separator_output_rolls_two_to_four` now checks the rule rather than an exception: every wool whose main output is in `barelyfunctionalcontraptions:whole_items` gives exactly 1 (label "1", 100 rolls), so the Magnet sheep's Compass; every other wool still rolls 2, 3 and 4 |
| Build, all versions | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ BUILD SUCCESSFUL on each |

Not checked in a real client: the Magnet wool's JEI page showing 1 Compass.

## Results for 1.5.15

| Check | Command | Result |
|---|---|---|
| Config labels | `./gradlew runClient -PscreenshotHarness -PharnessScene=config_audit` (walks every entry of the four config files as the config screen labels it, writes `run/config_audit.json`, then shoots eight config screens) | ✅ Before: 145 of 365 entries untranslated and 14 key names shared between sections. After: all 365 translated, each with its own key, no label repeated on a screen, and none wider than fits (150 px for options, 140 for sections, measured with the game font). Screens checked by eye: the main list, Sheep Stats, Snow Sheep Chiller, Thermal Reaction Chamber, Wild Wood and Stone Sheep, Magnet Sheep, Mycelium Spreading and the client file |
| GameTests, all versions | `./gradlew runGameTestServer -Pmc=26.3` / `26.2` / `26.1` | ✅ **All 238 required tests passed** on each |
| Build, all versions | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ BUILD SUCCESSFUL on each |

## Results for 1.5.14

| Check | Command | Result |
|---|---|---|
| Build, all versions | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ BUILD SUCCESSFUL on each |
| GameTests, all versions | `./gradlew runGameTestServer -Pmc=26.3` / `26.2` / `26.1` | ✅ **All 238 required tests passed** on each. New: `wood_sheep_spawn_in_forests` (forest and taiga sheep under the chance are Wood sheep; plains and egg sheep never) and `stone_sheep_spawn_in_caves` (a stone floor under a roof is a cave spot, open sky and grass aren't; one Stone sheep spawns with its full shearings, then the crowd limit stops more). The cave test once failed on 26.2 by checking before the light under its roof had settled; it now waits for it, and passed on all three |
| In a freshly generated world (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=wild_sheep` (normal terrain, seed 42) | ✅ In a dark forest, 15 sheep generated with the world, 3 of them Wood sheep. In a cave below dripstone caves, with tries sped up to one a second for a minute, 4 Stone sheep appeared, all on deepslate (one later walked onto sulfur) with no sky; the sheep on the surface above were plain or Wood. Shot of one: [`wild_stone_sheep.png`](docs/screenshots/wild_stone_sheep.png) |
| Magnet wool's new outputs | `separator_output_rolls_two_to_four` | ✅ Now names the Magnet sheep as its one exception: 1 or 2 Compasses over 1,000 rolls; every other wool still gives 2 to 4 |

## Results for 1.5.13

| Check | Command | Result |
|---|---|---|
| GameTests, all versions | `./gradlew runGameTestServer -Pmc=26.3` / `26.2` / `26.1` | ✅ **All 236 required tests passed** on each. `magnet_sheep_pulls_in_loose_items` now also checks that a Lodestone is the Magnet sheep's feeding item; `separator_output_rolls_two_to_four` covers its new 2 to 4 Iron Nuggets |
| Build, all versions | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ BUILD SUCCESSFUL on each |

Not checked in a real client: the new altar and separator pages in JEI.

## Results for 1.5.12

| Check | Command | Result |
|---|---|---|
| GameTests, all versions | `./gradlew runGameTestServer -Pmc=26.3` / `26.2` / `26.1` | ✅ **All 236 required tests passed** on each |
| Magnet items in the real client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=magnet_sheep` (its last shot, `119_magnet_sheep_items`) | ✅ Magnet Wool, a Magnet Wool Bale and the Magnet spawn egg show red and blue in the hotbar and in the hand; placed Magnet bales on the Y, X and Z axes are red at one end and blue at the other; the Iron wool, bale and egg beside them look as before |

## Results for 1.5.11

| Check | Command | Result |
|---|---|---|
| Build, all versions | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ BUILD SUCCESSFUL on each, unit tests included |
| GameTests, all versions | `./gradlew runGameTestServer -Pmc=26.3` / `26.2` / `26.1` | ✅ **All 236 required tests passed** on each |
| Magnet sheep GameTests | `magnet_sheep_pulls_in_loose_items`, `magnet_sheep_shearing_empties_its_fleece`, `magnet_sheep_flips_when_full`, `magnet_sheep_drops_its_fleece_when_it_dies` | ✅ The Vacuum sheep's tests, renamed: it still pulls, empties when sheared, throws everything out when its poles flip, and drops its fleece when killed |
| Old Vacuum sheep load as Magnet sheep | GameTest `vacuum_sheep_load_as_magnet_sheep` | ✅ A saved infusion of `vacuum` loads as `magnet` with its 40 uses; the old id finds the Magnet sheep; a sheep still holding the old id is a Magnet sheep; a saved Vacuum spawn egg loads as a Magnet one |
| Magnet sheep in the real client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=magnet_sheep` | ✅ Red head end and blue rump split across the middle of the body, steel legs, no snout and no sparkle dots; red and blue sparks run between the poles, a few on the empty one and many on the nearly full one; Jade reads *Infused: Magnet*, *Fleece: 320 items, 5 / 9 stacks* in red ([`119_magnet_sheep_close.png`](docs/screenshots/119_magnet_sheep_close.png)) |
| Old test world in the real client | `magnet_world_check` on an unzipped copy of the 1.5.10 *BFC Test World* | ✅ Its Vacuum sheep loaded as a Magnet sheep (red and blue, Jade *Infused: Magnet*) and took in the wool the lit Explosive sheep popped off: 1 Explosive Wool in its fleece, none left on the floor |
| Test world | `extend_world -PharnessExtendOnly="magnet sheep"` on *BFC Test World* | ✅ Its sheep and labels replaced; the saved world holds one `magnet` sheep, the *Magnet sheep* label and no `vacuum` ids |

Not checked in a real client: the pole flip's sparks and sound, and the dust on items being pulled in; the flip itself is covered by the GameTests.

## Results for 1.5.9

| Check | Command | Result |
|---|---|---|
| Build, all versions | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ BUILD SUCCESSFUL on each, unit tests included |
| GameTests, all versions | `./gradlew runGameTestServer -Pmc=26.3` / `26.2` / `26.1` | ✅ **All 234 required tests passed** on each |
| Vacuum sheep GameTests | `vacuum_sheep_pulls_in_loose_items`, `vacuum_sheep_shearing_empties_its_fleece`, `vacuum_sheep_sneezes_when_full`, `vacuum_sheep_drops_its_fleece_when_it_dies` | ✅ It takes in 5 loose amethyst shards from two blocks away and leaves dirt that can't be picked up yet. Shearing (through `IShearable`, as Automatic Shears do) gives its 70 cobblestone with its wool and empties its fleece. With a full fleece, one more item makes it sneeze everything out (all 577 on the ground) and rest. Killed, it drops its 12 redstone. The themed-sheep and advancement tests now include it (29 wools in the challenge) |
| Vacuum sheep in the real client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=vacuum_sheep` | ✅ Three sheep: the empty one pulls in a ring of loose items (all taken within about 4 seconds), the half-full and nearly-full ones puffed up to match; the funnel snout and the swirl show, and Jade reads *Fleece: 320 items, 5 / 9 stacks* ([`119_vacuum_sheep_pulling.png`](docs/screenshots/119_vacuum_sheep_pulling.png)) |

| Vacuum sheep in the test world | `extend_world -PharnessExtendOnly="vacuum sheep"` on *BFC Test World*, then `vacuum_world_check` on a copy | ✅ It stands in cell (4, 6) between the two Explosive sheep lit by hand, 2.9 blocks from them. Lighting one, it popped its fleece and the Vacuum sheep took the wool in: its fleece held 1 Explosive Wool and none was left on the floor; Jade read *Fleece: 1 items, 1 / 9 stacks* ([`119_vacuum_sheep_world_pop.png`](docs/screenshots/119_vacuum_sheep_world_pop.png)) |
| Blaze Sheep Furnace recipe | `./gradlew runGameTestServer` | ✅ It takes 2 Blaze Wool (and 2 Blue Steel) where it took Blaze Rods (and Nether Bricks), and loads with no errors |

Not checked in a real client: the sneeze (sound, gust and knockback) and shearing it with Automatic Shears; both are covered by the GameTests.

## Results for 1.5.8

| Check | Command | Result |
|---|---|---|
| Build, all versions | `./gradlew build -Pmc=26.3` / `26.2` / `26.1` | ✅ BUILD SUCCESSFUL on each, unit tests included (25/25 on each), producing the three `1.5.8` jars |
| GameTests, all versions | `./gradlew runGameTestServer -Pmc=26.3` / `26.2` / `26.1` | ✅ **All 230 required tests passed** on each |
| New GameTests | `infusion_altar_ritual_fizzles`, `wool_packer_packs_loose_bales`, `glow_panel_gathers_dust_a_brush_cleans`, `crate_controller_window_lists_and_locks_crates`, `implosion_chamber_spills_on_the_floor`, `implosion_chamber_hopper_under_it_stops_spills` | ✅ A certain fizzle uses exactly one catalyst, keeps the Nether Stars, doesn't infuse the sheep and drops progress to half. A certain loose bale takes 10 wool, but never with exactly 9 in. A fully dusty panel makes its reduced rate, a Brush cleans it (one use) and it makes the full rate again. The controller's window lists both crates with the right counts, and clicking a crate locks it. A certain spill leaves 6 of 8 Gravel in the chamber and puts 2 on the floor beside it; with a hopper under it nothing spills |
| Crate Controller window in the real client (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=crate_controller` | ✅ Opened with an empty hand on the controller: 7 of 64 crates, 34% full, each crate's item, count and fill bar, the full unstrapped crate outlined red, the locked emerald crate marked, and "1 may burst"; hovering a crate shows its count, position and the lock hint ([`112_crate_controller_window.png`](docs/screenshots/112_crate_controller_window.png)) |
| Show all infusions button (26.3) | `./gradlew runClient -PscreenshotHarness -PharnessScene=altar` | ✅ The button shows next to the area button with its tooltip, and pressing it opens JEI's Infusion Altar page (28 infusions) |

Not checked in a real client this release: the fizzle, loose-bale, dust and spill effects (particles and sounds), the new JEI info pages and the two new Jade lines. They are covered by the GameTests above and compile on every version.

## Results for the merged mod

| Check | Command | Result |
|---|---|---|
| Build | `./gradlew build` | ✅ BUILD SUCCESSFUL, produces `build/libs/barelyfunctionalcontraptions-1.5.5-mc26.3.jar` |
| Build for 26.2 | `./gradlew build -Pmc=26.2` | ✅ BUILD SUCCESSFUL (unit tests included), produces `build/mc26.2/libs/barelyfunctionalcontraptions-1.5.5-mc26.2.jar` |
| GameTests on 26.2 | `./gradlew runGameTestServer -Pmc=26.2` | ✅ **All 170 required tests passed**, with no data files failing to load |
| Real client on 26.2 | `./gradlew runClient -Pmc=26.2 -PscreenshotHarness -PharnessScene=thermal_reaction_chamber` | ✅ Loads with JEI and Jade and no errors from the mod; the chamber, its window, the JEI page and Jade look the same as on 26.3 |
| Build for 26.1 | `./gradlew build -Pmc=26.1` | ✅ BUILD SUCCESSFUL (unit tests included), produces `build/mc26.1/libs/barelyfunctionalcontraptions-1.5.5-mc26.1.jar` |
| GameTests on 26.1 | `./gradlew runGameTestServer -Pmc=26.1` | ✅ **All 170 required tests passed**, with no data files failing to load and no warnings |
| Real client on 26.1 | `./gradlew runClient -Pmc=26.1 -PscreenshotHarness -PharnessScene=thermal_reaction_chamber` and `-PharnessScene=creative_sections` | ✅ Loads with JEI and Jade and no errors from the mod; the chamber, its window, the JEI page, Jade and the folding creative-tab sections look the same as on 26.3 |
| Unit tests | `./gradlew test` | ✅ 39/39 passed |
| In-world GameTests | `./gradlew runGameTestServer` | ✅ **All 170 required tests passed** on a dedicated-server GameTest server: 15 Mycelial Power, 135 Resourceful Sheep, 19 integration, 1 NeoForge built-in |
| Real client | `./gradlew runClient -PscreenshotHarness` | ✅ Loads with JEI and Jade, with no errors or warnings from the mod in the log. The 51 screenshots and 12 crafting-table recipe shots are in [`docs/screenshots/`](docs/screenshots) |

### Themed sheep (the ideas in `Custom block.txt`)
| Check | Result |
|---|---|
| GameTest `themed_sheep_have_their_features` | ✅ All ten themed resources load with their features; Hay uses the hay-bale fleece; a Nether Star makes a Wither sheep, whose wool separates into nether stars; the original 14 resources have no extra features |
| GameTest `glowing_sheep_lights_the_block_it_stands_in` | ✅ A Glow Ink sheep puts a light-level-12 light where it stands; once it's sheared the light goes out on its next check. The test waits up to 3 seconds for the light, because the light engine works on its own thread and can fall a little behind on a busy test server |
| GameTest `echo_chamber_is_three_by_three` | ✅ The Echo Chamber fills the 3x3x3 space behind and above where it's placed, all 27 blocks facing the player; breaking one removes the lot, and it won't place where any of the space is taken |
| GameTest `echo_chamber_counts_its_warden_sheep` | ✅ It counts the grown, fleeced Warden sheep in its listening pen, and not an Iron sheep, a sheared or baby Warden sheep, or one outside the pen |
| GameTest `echo_chamber_power_follows_the_noise` | ✅ 8,000 / 14,000 / 18,000 / 20,000 FE/t for one to four sheep, none in silence or far too loud, less too quiet or too loud, half for an erratic noise; two sheep hearing a steady level 10 make 14,000 FE/t, and a comparator reads 10 |
| GameTest `echo_chamber_hears_vibrations_but_not_through_wool` | ✅ It hears a note block 4 blocks out and another sheep's steps, but not its own Warden sheep's steps or a note block boxed in wool |
| GameTest `echo_chamber_pushes_power_out_of_its_port` | ✅ Only the back face of its power port offers power, and it fills a Hume Energy Cube placed behind it |
| GameTest `echo_chamber_falls_asleep_in_silence` | ✅ Silence sends its Warden sheep to sleep and it stops; noise back in the sweet spot wakes them, they settle making nothing, then it listens and makes power again |
| GameTest `echo_chamber_shrieks_when_too_loud` | ✅ Far too loud for long enough, it shrieks and stops with its shriek meter emptied, and stays stopped through its cooldown even once it's calm |
| GameTest `echo_chamber_recipe_and_drop` | ✅ Its recipe (Blocks of Blue Steel, three Sculk Wool Bales round an Echo Shard, Blocks of Blue Steel in the corners and a Functional Machine Block) makes an Echo Chamber (an Iron Wool Bale in a bale's place won't, nor the old layout); breaking one of its blocks drops one Echo Chamber, not 27; a survival player mining it with a pickaxe gets one, and by hand none |
| GameTest `copper_wool_replaces_copper_ingots` | ✅ Copper Wool makes 8 Item Pipes and a Copper Ingot or Iron Wool doesn't; the Zero Point Energy Module takes Copper Wool Bales, not single wool; the Functional Machine Block still takes Copper Ingots |
| GameTest `explosive_sheep_pops_its_fleece_off` | ✅ Flint and steel lights an Explosive sheep; after its fuse it pops its fleece off as Explosive Wool (one infusion use), breaking no blocks and not hurt |
| GameTest `explosive_sheep_lit_by_fire_not_when_sheared` | ✅ Fire lights it and the pop puts the fire out; a sheared one can't be lit |
| GameTest `explosive_sheep_regrow_their_wool_quickly` | ✅ A sheared Explosive sheep regrows its wool on its own; a sheared Iron sheep on stone doesn't |
| GameTest `implosion_chamber_cracks_cobble_to_gravel_to_sand` | ✅ It lights its sheep (paying its spark's FE); two blasts crack 8 Cobblestone to Gravel and that Gravel to 8 Sand |
| GameTest `implosion_chamber_can_stop_at_gravel` | ✅ Set to stop at Gravel, one blast sends 8 Gravel out and it won't take Gravel in |
| GameTest `implosion_chamber_needs_sheep_power_and_stone` | ✅ No Explosive sheep, no power, or nothing to crack: no spark, and its status says why |
| GameTest `implosion_chamber_on_the_status_panel` | ✅ Its status panel line: No sheep as a problem, then Cracking with "8 Gravel" |
| GameTest `energy_sheep_drains_cubes_and_charges_machines` | ✅ An Energy sheep drains the cube beside it and charges a Wool Packer 5 blocks away, not one 12 away, and never another cube |
| GameTest `energy_sheep_does_nothing_sheared` | ✅ Sheared, it neither drains nor charges, and keeps its charge |
| Echo Chamber in the real client | `./gradlew runClient -PscreenshotHarness -PharnessScene=echo_chamber` | ✅ With three Warden sheep and a note block struck once a second beside it, it hears noise level 5-6 and makes about 15,000-18,000 FE/t; its window shows the herd, output, noise meter and steadiness, and its pen outline shows. Made far too loud, it shrieks: shriek rings rise off its roof, the survival player nearby gets Darkness, and its window reads *Shrieked: back in 57s*. Jade shows it from its front block (redirected to the middle one), and JEI shows its page and its recipe |
| GameTest `static_generator_counts_sheep_at_its_combs` | ✅ It counts grown sheep with their fleece on next to a comb in its pen (a Copper sheep at 150, a plain one at 100, so 250 FE/t), and not a sheared sheep or one nowhere near a comb |
| GameTest `static_generator_combs_oxidise_and_wax` | ✅ Comb stages give 100/75/50/25%, waxed 85%; Honeycomb waxes a comb, an axe takes the wax off and then scrapes a stage back; a worked comb wears and a waxed one beside it doesn't |
| GameTest `static_generator_arcs_into_its_buffer` | ✅ A Copper sheep at a comb makes 150 FE/t, and its dome's arcs fill a Hume Energy Cube beside its base |
| GameTest `static_generator_shocks_knock_back_unless_insulated` | ✅ Overcharged, it knocks an armor stand in its pen away from the dome; one in Woollen Boots is pushed less (they take half off) |
| Test world on one square platform | `square_world` then `extend_world` on *BFC Test World*, then `survey_world` and `world_tour` on copies | ✅ All 26 scenes moved off their separate platforms onto one 146x146 platform at y = 34, in a 5x6 grid, with their 63 sheep, labels, armour stands and item frame, and both wireless power links re-pointed. Nothing is left in the old row, no hostile mobs remain, and after the move the Static Generator still makes 600 FE/t into its cubes and the Echo Chamber's clock still keeps its noise in the sweet spot. The world is saved with those generators, the Thermal Reaction Chamber and their cube banks empty |
| GameTests `grass_seeder_*` (4) | ✅ With no fuel it leaves eaten dirt bare; one Bone Meal regrasses three patches with 5 of its 8 blocks left. With FE and water it uses 800 FE and 10 mB a block and keeps its Bone Meal. On all-grass ground it grows short grass on 10 of 24 blocks, then rests. A sheared sheep in its area grazes and regrows its wool; one with its fleece on is left alone |
| GameTests `grass_seeder_overgrows_unless_trimmed`, `automatic_shears_cant_see_sheep_in_tall_grass` | ✅ Left green with Trim off, it overgrows (more than 10 tall grass, both halves in the world, status *Overgrown*); with Trim on it cuts it all back and reads *All green*. Automatic Shears don't shear a sheep standing in tall grass, and do once it's cut |
| Grass Seeder overgrown, and Keep Off the Grass, in the real client | `-PharnessScene=grass_seeder` | ✅ The pen overgrows to 24 tall grass (its window shows the map all tall, *Overgrown*); with Trim on and the pen eaten bare twice it cuts and regrasses to 132 blocks tended, and the player nearby gets ⭐ *Keep Off the Grass* |
| GameTests `herd_counter_*` (2) | ✅ Of a pen of 5 (two Iron, one sheared Iron, a plain lamb, a Gold sheep with one shearing left) and a sheep behind its screen, it counts 5: 1 lamb, 1 sheared, 3 ready, 1 low on infusion, Iron the most. Count reads 5; filtered to Iron 3; Ready Iron 2; Sheared Iron 1; Lambs 1 (plain only too); Low 1. Full with a target of 3 reads 0 at 2 sheep and 15 at 3, and so does a comparator |
| GameTest `herd_counter_double_counts_dashing_sheep_unless_steady` | ✅ Over 60 counts a dashing sheep reads 1 and now and then 2; standing still, 1; with Steady on, between 1 and 2 while it dashes and exactly 1 once it stops |
| GameTest `status_panel_shows_its_linked_machines` | ✅ A Wool Packer, a Grass Seeder on bare dirt with no fuel and a Hume Energy Cube link; stone doesn't. Rows: the packer *Idle*, the seeder *No fuel* (a problem), the cube *0%*; the comparator reads 1. Broken, the furnace reads *Missing* (2). A second click unlinks it, and the panel holds 4 |
| GameTest `status_panels_join_into_one_screen_up_to_3x3` | ✅ Nine panels in a 3x3 join (the middle one joined on every side); its top-left panel holds the screen, shows 36 and takes a link another panel had (6 links, 6 rows; the others draw nothing); every panel gives the screen's comparator reading. Broken, the top-left panel's links go next door and the L left stops joining; 3x3 again joins; four across don't |
| GameTest `status_panel_window_names_orders_and_alerts` | ✅ Moving a machine reorders its links; a name (trimmed) shows instead of its block's; its alert off takes the seeder's problem off the comparator (1 to 0); Problems first puts the seeder on top (still link 2); Working counts the running furnace (1); names, order and settings survive a save and load; an empty name goes back to the block's |
| Mission Control in the real client | `-PharnessScene=status_panel` | ✅ Linking the tenth machine with the wrench's own clicks: *Clown95x has reached the goal [Mission Control]* |
| Machine Status Panel in the test world | `extend_world` on *BFC Test World*, then `world_tour` on a copy | ✅ The 3x3 screen in cell (4, 5) linked the nearest of each kind within range: 20 machines (the Echo Chamber, its meter and cubes, a Herd Counter, the Thermal Reaction Chamber, a Fluid Reservoir, a Powered Furnace, the Snow Sheep Chiller, a Mycelial Generator, Automatic Shears, the Grass Seeder, a Wool Burner, a Mechanical Separator, the Blaze Sheep Furnace, the Infusion Altar, the Sheep Treadmill, a Zero Point Energy Module, the Wool Packer, a Glow Panel and the Static Generator, 111 blocks away). On the tour they read live (Echo Chamber listening at 18.1k FE/t, the chamber reacting, the seeder all green) and the lamp is lit for the chiller, out of water |
| Wool-Lined Crates in the test world | `extend_world` on *BFC Test World*, then `world_tour` on a copy | ✅ The platform grew a seventh row of cells (to z = 192, spawn 73 35 190) and cell (0, 6) has the storeroom: fourteen crates, each lined the colour of its item (coal dark, copper orange, gold yellow, diamonds cyan, lapis blue, emeralds green, redstone red), with their items and counts, the bulging oak logs, the locked ones with padlocks; the hopper-fed redstone crate burst during the tour (its redstone on the floor) and was filled back to 2,048; the strapped one stayed full and locked. The status panel shows 21 machines, the crate among them |
| Wool-Lined Crate JEI and Jade | `-PharnessScene=crate` | ✅ Jade on the locked lime crate: *Lime Wool: 900 / 6,144 (14%)*, *Locked to it*, *2 / 4 Wool Bales: 96 stacks*, *Lined: Blue*. JEI's page shows the item into the crate, the comparator, the three sneak-click upgrades with their labels and the burst warning |
| Tide sheep and the Fleece Trawler in the real client | `./gradlew runClient -PscreenshotHarness -PharnessScene=fleece_trawler` | ✅ A trawler on a dock over a 7x7, 3-deep pool (147 water) with three Tide sheep swimming in it (fins, gills, bubbles, prismarine growing from their fleece): *Hauling* at 72%. Six hauls (three on its Iron Wool lure) brought up 5 Raw Iron and 3 Cod and used one of its four lures. GameTests cover its pool and sheep, the fishing and lure hauls (one wool lasting 8), tangles cut free with shears, hauling on its own with four sheep, and the Tide sheep breathing underwater |
| Blue Steel | GameTest `blue_steel_replaces_iron_in_every_recipe`, then `-PharnessScene=blue_steel` | ✅ An Iron Ingot and lime wool craft Blue Steel, nine make a Block of Blue Steel and it gives nine back; none of the mod's crafting recipes takes an Iron Ingot or Block of Iron any more. In the client the block places (and sounds like iron), and JEI shows Blue Steel's recipes and the Functional Machine Block taking it in its corners |
| Infused sheep wear their blocks | `./gradlew runClient -PscreenshotHarness -PharnessScene=block_wool` | ✅ One sheep of each of the 25 built-in resources. The plain ones wear a fleece of their block: Stone (cobblestone), Coal, Iron, Copper, Gold, Redstone, Lapis, Diamond, Emerald and Quartz blocks, ancient debris on Netherite, oak bark on Wood, and the mushroom blocks, with no sparkle over them. The themed sheep keep their own designs (the Ghast white with its tentacles, Spider, Wither, Dragon, Blaze, Warden, Glow Ink, Skeleton, Wither Skeleton), and Hay and Snow their hand-drawn fleeces |
| Fleece Trawler in the test world | `extend_world` on *BFC Test World*, then `world_tour` on a copy | ✅ Cell (1, 6): a full pool (196 water) in a fenced dark prismarine basin, three Tide sheep in it, the trawler *Hauling*; during the tour it made 5 hauls, its hopper moved 3 Cod, a Pufferfish and 2 Raw Iron (from its Iron Wool lure, 15 left) into the chest in the floor. The status panel shows 23 machines, the trawler among them (*Hauling 26%*) |
| Fleece Trawler window, JEI and Jade | `-PharnessScene=fleece_trawler` | ✅ Its window (opened as a real menu): the lure with *5 hauls left*, the winch at 71%, *2 / 4* sheep pips, the pool bar at 147, *Hauling*, its catch of Raw Iron and Cod. Jade: *Hauling*, *3 / 4 Tide sheep*, *Pool: 147 water*, the winch, *Lure: 4 Iron Wool*, hauls so far. JEI's page: a Tide sheep into the trawler, fish and junk out, the haul time and pool size; one page per resource wool as a lure |
| Crate Controller in the test world | `extend_world` on *BFC Test World*, then `world_tour` on a copy | ✅ On top of the storeroom wall it took in all 15 crates by touch; its hopper fed the chest's cobblestone into the cobblestone crate (+137 during the tour) and 64 bread into its empty crate, so it reads *No empty crates* (amber) at 36%. The status panel shows 22 machines, the controller among them |
| Crate Controller JEI and Jade | `-PharnessScene=crate_controller` | ✅ Jade: *Crates: 7 / 64*, *4,948 / 14,336 items (34%)*, *Empty crates: 0*, *Full, could burst: 1*, *Bulging: 1*, *Signal 5*, and Jade's list of every item in the store; on a crate, *In a Crate Controller's store*. JEI's page shows the crate and hopper/pipe in, the comparator and panel out, the three steps and the strain warning |
| Crate Controller in the real client | `./gradlew runClient -PscreenshotHarness -PharnessScene=crate_controller` | ✅ Built into a wall of five crates, it took them in by touch (brass tags on all five); real wrench clicks (controller, a crate across the room, controller) linked that crate and the one on top of it: 7 crates. 200 wheat put in through it went to the empty far crate; the full redstone crate made it read *Could burst* (red on its front, and on the status panel's report); its front reads *7 crates* and *34%* |
| Wool-Lined Crate in the real client | `./gradlew runClient -PscreenshotHarness -PharnessScene=crate` | ✅ Seven crates, each lined to match its item (cobblestone grey, redstone red, lime wool green, the diamond sword teal, wheat, oak logs; the empty strapped one dyed orange), show their item and count; the full ones bulge, the strapped one has its band, the locked one its padlock. A real right-click put 64 cobblestone in, a real left-click took the stack back; a real sneak-click with blue wool relined a crate; a burst threw out 8 redstone in a puff of red wool and awarded *Bursting at the Seams* |
| Machine Status Panel in the real client | `./gradlew runClient -PscreenshotHarness -PharnessScene=status_panel` | ✅ A 3x3 screen of nine panels on a wall shows ten machines in two columns with no seams between the panels: a running Powered Furnace (*Working*), a Grass Seeder out of fuel and Automatic Shears with no power (red), a half-full Hume Energy Cube (*Stored 50%*), a separator, a burner, a meter and a Herd Counter (*Counting 3*, linked through the wrench's own clicks: panel, machine, panel). The comparator in front of it reads 2 and lights a lamp. Its window lists the ten machines (two named, in gold) with their buttons, the name box and *Your order*, *Green*, *Signal: problems*; the screen then shows the names in green; Jade shows *10 / 36 machines*, *Screen 3 x 3* and the two problems by name; JEI shows its page |
| Herd Counter in the test world | `extend_world` on *BFC Test World*, then `world_tour` on a copy | ✅ The scene in cell (3, 5): the west counter reads Full 8 of 8 with its lamp lit; the north one reads 3 ready Iron sheep, Steady, its lamp on |
| Herd Counter in the real client | `./gradlew runClient -PscreenshotHarness -PharnessScene=herd_counter` | ✅ A counter facing east beside a pen of 8 mixed sheep reads *8 SHEEP*; Ready filtered to Iron reads 3; Full at 7 reads *8/7*, and the comparator behind it lights a redstone lamp. Its window shows *3 READY* filtered to Iron, the signal pips, rows for Iron x3 and Gold x2 with ready bars, +2 more, the filter and Full at 7; Jade shows what it's counting, its filter, the herd and its biggest resources; JEI shows its page |
| Grass Seeder in the test world | `extend_world` on *BFC Test World*, then `world_tour` on a copy | ✅ The scene in cell (2, 5): after half a minute its pen is all green with short grass on 10 blocks (24 tended), the Automatic Shears hold 6 wool, and a shorn sheep is grazing |
| Grass Seeder in the real client | `./gradlew runClient -PscreenshotHarness -PharnessScene=grass_seeder` | ✅ A pen eaten into patches of dirt goes all green with short grass on 10 blocks; three of four sheared sheep grazed and regrew their wool. Its window shows the bare map, then all grass with 10 tufts and *All green*; Jade shows its status, grass, open Bone Meal, Bone Meal, water and FE; JEI shows its page and recipe |
| Static Generator in the test world | `extend_world` on *BFC Test World*, then `world_tour` on a copy | ✅ The scene (now at cell 0, 5): six plain sheep standing still at four fresh combs in its fenced pen make 600 FE/t, and its arcs fill the cube bank behind it (431,000 FE after half a minute). The world is saved with the generator and cubes empty |
| Static Generator in the real client | `./gradlew runClient -PscreenshotHarness -PharnessScene=static_generator` | ✅ Five sheep (two Copper, a Redstone and two plain) at four combs at different stages make 439 FE/t; its window shows the herd, output, dome charge and a chip per comb (the waxed one with its sheen). Overcharged, the window reads *Overcharged: keep clear!* and the dome sparks. Jade shows its status, herd, dome charge and combs; JEI shows its page and recipe. A survival player stepping into the overcharged pen is thrown back out and gets *Shocking!* |
| Echo Chamber in the test world | `extend_world` on *BFC Test World*, then `world_tour` on a copy | ✅ The scene (now at cell 4, 4): four Warden sheep in its fenced pen and a repeater clock striking two note blocks. After half a minute it hears noise level 6, about 80% steady, and has filled its buffer and its 8,000,000 FE cube bank; the player standing nearby (not spectating) gets ⭐ *Good Vibrations*. The world is saved with the chamber and cubes empty and command feedback on |
| GameTest `ghast_sheep_screams_like_a_ghast` | ✅ A Ghast sheep's bleat becomes the ghast's scream, and its hurt and death sounds the ghast's, even when sheared; a plain sheep still bleats; the `screaming` feature on its own gives the screaming goat's sounds |
| GameTest `ghast_sheep_is_twice_the_size` | ✅ A Ghast sheep's `minecraft:scale` becomes 2 and its hitbox doubles; shearing doesn't change it, and once the infusion is gone it's back to 1 with the modifier removed |
| GameTest `energy_meter_measures_what_passes_through` | ✅ Pushes from the back reach the block in front, pulls from the front draw from behind, nothing goes backwards, only the back and front connect, rolled-back transfers aren't counted, the reading matches the 10,000 FE/t the cube takes, and the comparator gives 10 |
| GameTest `glow_panel_runs_on_glow_ink_sheep` | ✅ A panel with a Glow Ink sheep on it (with a roof, so no sun) makes the full 40 FE/t, a plain sheep doesn't count, lights up and charges the cube beside it; a panel covered by stone makes nothing; nothing can be pushed into a panel |
| Glow Panel brightness (GameTest `glow_panel_runs_on_glow_ink_sheep` and `-PharnessScene=power_blocks`) | ✅ The cells have four brightness levels set by the share of the best 60 FE/t: 60 → full, 40 → half, 20 → dim, 1 → dim, 0 → dark. A panel under a Glow Ink sheep is half lit and gives off light 2, and a covered panel stays dark. In the client the log reads `generating=60 source=SUN glow=3` at noon, `generating=20 source=SUN glow=1` at sunset (time 12300) and `generating=40 source=GLOW glow=2` under lamps. The sunset shot (`91_glow_panels_dusk.png`) shows the open-sky panels a dimmer teal than at noon |
| Real client, power blocks (`-PharnessScene=power_blocks`) | ✅ Panel cells light up, meter screens show 60 FE/t from a panel by day; at midnight sunlight gives 0 (checked in the log) while panels lit by a Glow Ink sheep keep running |
| GameTest `item_pipe_pull_side_drains_a_chest_through_a_filter` | ✅ A Pull side with an iron filter empties all 10 iron from a chest into another chest and leaves the gold; it shows a pull plug, and the mode and filter are saved |
| GameTest `item_pipe_side_modes_and_destination_filters` | ✅ Wool from Automatic Shears skips a chest whose side only lets diamonds in; a Push side is never pulled from; an Off side has no plug and no connection; clicks on a plug and on the core map to the right sides |
| Real client, pipe modes (`58_pipe_modes.png`) | ✅ Orange Pull and green Push plugs, visible from above as well as head-on |
| Unit tests (`./gradlew test`) | ✅ The guide's `en_us.json` parses, has 10-12 chapters (what fits the screen) and every chapter has a title, an icon id and text; pipe filters toggle, fill up at 9 and the modes cycle; the Energy Meter's signal scale |
| GameTest `recipe_support_wool_ingredient_and_fuel_data_map` | ✅ The `resource_wool` ingredient matches only Iron Wool by resource, every gem wool by category, any resource wool (not plain wool) with no filter, and works inside a separating recipe; Crimson and Warped Fungus are fuels from the data map with its numbers, the config's Red Mushroom is unchanged and data map fuels are listed for JEI |
| Not tested | The KubeJS script and the Create crushing example pack in `examples/` (neither mod was installed); they are examples, not loaded by default |
| GameTest `wrench_sets_pipe_modes_and_filters` | ✅ Wrench clicks cycle a side Normal → Pull (orange plug) → Push → Off, also through the wrench item's own right-click; an item in the other hand is added to and removed from the filter without changing the mode; the filter grid (sneak + wrench) shows the filter and mode, takes a carried item into the clicked slot without using it up, lists an item only once, adds a shift-clicked inventory item (which stays put), removes an entry when clicked with nothing, and its mode and Clear buttons work and update the plug; an empty hand or a held item no longer changes anything; a side with nothing to plug into is left alone |
| Real client, filter grid (`62_pipe_filter.png`) | ✅ Opens for an Item Pipe side: mode button in the mode's colour, Clear button, the five filter entries in the 3x3 grid, the player's inventory below |
| GameTest `energy_meter_faces_the_right_way_when_placed` | ✅ Placed on the floor between a generator and a cube it points at the cube; between a charged and an empty cube it takes from the charged one; placed against a cube it takes from that cube; the wrench flips it and sneak-wrench turns it; the screen faces the placing player (south, north, or the nearer side when standing at a port's end), stays put when flipped, and never ends up on a port |
| Real client, real clicks (`-PharnessScene=interactions`) | ✅ Placing a meter by clicking the floor between a running Mycelial Generator and a cube: it faces east, reads 250 FE/t and the cube charges (before the fix it faced where the player looked and read 0). Sneak-clicking the middle of an Item Pipe with the wrench opens the filter grid (before the fix, a click on a side with nothing to plug into only showed a message) |
| Real client, Blaze Sheep Furnace (`-PharnessScene=blaze_furnace`) | ✅ Four Blaze sheep (beside, behind and on top) plus a plain one: the log reads `generating=520 heat=260 heaters=4`, boosted x2 by a loaded Blaze Rod with 4 rods waiting, lit. Its front is lit with animated fire and flames drift from the sheep into it; the orange 3x3 outline and the shears' blue outline (with its grid drawn on the ground, since the shears' area starts a block underground) both show. The shears' window shows the spyglass area button framed in blue while the area is shown, and the guide's new Blaze Furnace chapter fits its button. The furnace's window (`67_blaze_furnace_gui.png`) shows a full heat column with four pips at 520 FE/t; with one sheep sheared (`68_...`) the column drops to three pips at 420 FE/t. Real left clicks on the area button in each window log `shown=false` then `shown=true` on both the server and the client, and after closing the furnace's window its orange box is gone while the shears' blue box stays (`69_furnace_area_hidden_by_button.png`). A real left click on the shears' redstone button cycles it to *Active with Signal*. (In 26.3 the left mouse button is numbered 1, not 0: the hand-drawn buttons checked for 0, so real clicks missed them while the harness's fake button-0 clicks passed. The harness now clicks with `MOUSE_BUTTON_LEFT`.) |
| GameTest `wool_packer_presses_nine_wool_into_a_bale` | ✅ 20 Iron Wool make two Iron Wool Bales, one every 40 ticks, using exactly 1,000 FE each (18,000 of 20,000 left), and 2 wool wait with the status *Waiting for wool*; 8 Gold Wool make nothing; plain wool can't go in and nothing goes into the bale slot; the press runs while pressing and stops after |
| GameTest `wool_packer_pauses_and_works_with_hoppers` | ✅ Without power it waits (*No energy*); with 64 bales, or a bale of another wool, in the bale slot it stops (*Output full*) with its 9 wool kept; a hopper above feeds it 12 Iron Wool and keeps a dirt; the hopper below takes the bale but never the wool, and the 3 left over wait in the packer |
| GameTest `wool_bale_separates_for_more` | ✅ An Iron Wool Bale separates into 24-48 raw iron, 24 string and a 10% chance of 36 nuggets, for 300,600 FE (334 FE/t, rounded up) over 900 ticks; a bale with no wool doesn't separate; a bale of a wool whose outputs stack to 16 gives at most 16 |
| GameTest `separator_separates_a_whole_bale` | ✅ A real Mechanical Separator turns one Iron Wool Bale into 24-48 raw iron and 24 string and uses it up (this test gets 1,200 ticks; a bale takes 900) |
| GameTest `wool_bale_block_keeps_its_wool` | ✅ A placed bale stores its wool from the item, drops the same Iron Wool Bale when broken, gives it on pick-block, and is mined fastest with a hoe |
| GameTest `wool_bale_unpacks_into_nine_wool` | ✅ An Iron Wool Bale alone in a 3x3 grid crafts into 9 Iron Wool, and a Gold Wool Bale in a corner into 9 Gold Wool; two bales at once, or a bale with no wool, don't match |
| Real client, unpacking (`90_unpack_wool_bale.png`) | ✅ 3 Diamond Wool Bales in the survival inventory's 2x2 grid show 9 Diamond Wool in the result slot (the log reads `UNPACK result=9 barelyfunctionalcontraptions:resource_wool`) |
| GameTest `cube_and_tank_keep_contents_through_a_player` | ✅ Broken the way a player's game mode does it, with an iron pickaxe: a cube with 300,000 FE and a tank with 5,000 mB of lava drop items that keep them; placed back by a player's click beside an empty cube and tank, the groups hold 300,000 FE and 5,000 mB. Broken by a creative player: a cube with 50,000 FE and a tank with 2,000 mB drop themselves with them, and an empty cube drops nothing (before the fix the creative ones were lost) |
| Real client, JEI altar page (`-PharnessScene=altar`) | ✅ JEI has an Infusion Altar page with the Dragon, Warden and Wither infusions (the log reads `altar recipes=[dragon, warden, wither], by hand=21 (wither by hand: false)`), laid out as a cross of catalysts round the feeding item with *Tier 2 · 200,000 FE* (`98_jei_altar.png`); the uses of Soul Sand include an Infusion Altar tab |
| Real client, creative breaking (`-PharnessScene=keep_contents`) | ✅ Real creative left clicks on a charged cube and a lava tank: the log reads `hume_energy_cube energy=750000` and `fluid_tank fluid=1000 Lava`, and the items' tooltips read *Holds 750,000 FE* and *Holds 1,000 mB of Lava* (`97_*.png`) |
| GameTest `sheep_stats_are_bred` | ✅ With no luck, two wild sheep make a wild lamb and parents of 4 and 7 make 5s or 6s; with the chance always coming up, wild parents make 2s and two 10s stay 10; with it always going down, nothing drops below 1. Real breeding of two 7s makes an 8 lamb, saved on it, and inspecting it shows *Yield 8* |
| GameTest `sheep_stats_yield_endurance_growth` | ✅ Yield 10 shears 2-3 Iron Wool (1 normally) and more plain wool; Endurance 10 makes a 100-shearing infusion last 190; Growth 10 is a 9% chance a second, Growth 1 none; a wild sheared sheep with no grass stays sheared, and a Growth 2 sheep regrows on its own once the chance is 100% |
| GameTest `bred_lambs_keep_the_infusion` (updated) | ✅ The lamb's full set of shearings now includes its own Endurance |
| GameTest `infusion_altar_infuses_a_wither_sheep` | ✅ A Nether Star fed by hand does nothing and isn't used; at a powered altar with 2 stars, 5 Soul Sand, 2 Bone Blocks and a Wither Rose, the sheep beside it becomes a Wither sheep using one star, 4 Soul Sand, the bone blocks, the rose and exactly 200,000 FE |
| GameTest `infusion_altar_waits_for_what_it_needs` | ✅ Without the Wither Rose it waits (*Missing catalysts*) and uses nothing; without a sheep (*No sheep*); without power (*No energy*); tier 1 Iron needs no catalysts, skips a sheep already infused with Gold for a plain one, gives it 190 shearings for its Endurance 10, and then waits with 2 ingots left; dirt isn't a feeding item and Soul Sand is a catalyst |
| Real client, altar and stats (`-PharnessScene=altar`) | ✅ With only a Nether Star and Soul Sand the window shows the Bone Block and Wither Rose faded in the empty slots and lists them in red; with all four in, it shows *Infusing*, Tier 2, 2,000 FE/t and the bar filling; the log reads `status=INFUSING progress=57/100`, then the sheep's `infusion=wither, usesRemaining=100`. The nearby player got *Wool You Look at That* and *Three Heads Are Better Than One*. A bred Gold sheep shows *Yield 7 · Growth 4 · Endurance 9* in Jade and when sneak-inspected, with 180 shearings (100 raised by Endurance 9). The manual's new Infusion Altar and Breeding Sheep chapters are on the Production tab |
| Real client, Wool Packer (`-PharnessScene=wool_packer`) | ✅ Two packers fed by hoppers from chests: the log reads `status=PROCESSING progress=7/40`, and the separator beside them works an Iron Wool Bale at `334` FE/t over `900` ticks. 14 placed bales of the built-in wools each show their own wool colour; the log shows the client knew each bale's wool. The window shows nine lit pips, the arrow filling and *Pressing a bale*; hovering the pips shows *Wool: 8 of 9*. The bale's tooltip shows in the separator, and the manual's new Wool Packer chapter is on the Logistics tab. The creative test checks the Resource Wool tab has a bale of every wool |
| Real client, meter set-ups (`-PharnessScene=meter_setups`) | ✅ Meters placed by real floor clicks in six set-ups read: generator→meter→separator 250 FE/t; generator→cable→meter→cable→separator 250 FE/t; cube→meter→separator 1,000 FE/t; Glow Panel→meter→cable→cube 60 FE/t; creative generator→cables→meter→cables→cube 1,000,000 FE moved then 0 once the cube was full; a lone meter beside a generator shows NO OUTPUT in red. The number is readable on the top face from the front |
| Generator GameTests | ✅ Updated: Wheat and Bone Meal are no longer generated (the Hay and Skeleton sheep cover them), and a generated copy of either is flagged as a duplicate |
| Real client (`-PharnessScene=themed_sheep`) | ✅ Each sheep photographed side-on (`52_themed_sheep.png`): Wither Skeleton Skulls either side of the Wither sheep's head, using the game's skull texture (front view `53_themed_wither_front.png`), Dragon wings, spider legs, ghast tentacles, Skeleton and Wither Skeleton Skull faces (front views `53_themed_skeleton_front.png`, `53_themed_wither_skeleton_front.png`) and bony legs, sculk tendrils with glowing strands, on-fire flames, hay fleece. At night (`53_themed_sheep_night.png`) the Glow Ink sheep is fully bright and lights the grass, and glowing eyes and sculk strands stay lit. No errors from the mod in the log. |
| Not yet checked in the client | The replaced sounds are only covered by the GameTest, not listened to in game (the client loads the definitions with no errors) |

### Upgrade cards

| Test | What it checks |
|---|---|
| `upgrade_cards_change_time_and_power` | Speed: 60% time, 150% FE; Efficiency 115%, 75%; two Speed cards 48% / 187.5% (the second at half strength); Speed and Efficiency together 69% / 112.5%. A 50-tick job in 30 for 30,000 FE, a 20-tick one in 23 for 750; the furnace's 31 FE/t becomes 78; the shears cost 1.5x per sheep and sweep every 6 ticks |
| `speed_upgrade_separates_sooner_for_more_power` | Two separators on Iron Wool: with a Speed card done by 40 ticks for exactly 30,000 FE; without, not yet, then done by 60 for 20,000 |
| `efficiency_upgrade_packs_for_less_power` | A packer with an Efficiency card isn't done at 21 ticks, has a bale by 30, for exactly 750 FE |
| `upgrade_slots_in_the_window` | The furnace's window has the slots; shift-clicking a stack of three cards puts one in per click, the third stays with the player; dirt doesn't go in; shift-clicking a card takes it out; the chiller's block takes no cards; pipes still see the furnace's 2 slots |
| `capacity_upgrade_holds_and_takes_in_more` | Capacity x4, x10 with two, nothing else; a separator with one holds 4x its buffer, fills past the usual one and takes 4x a tick; without it, what's over is lost; shears picked up with 3x their usual energy and the card keep it all when placed again; the chiller takes no Capacity card |
| `range_upgrade_grows_working_areas` | One block a card, two with two; the shears' 3x3 becomes 5x5, still starting a block in front, and they shear a sheep 4 blocks out that plain shears don't reach; the altar reaches 7x7, the chiller grows a block each way; the separator takes no Range card, the chiller does |
| `yield_upgrade_adds_to_each_output` | Yield +1, +1.5 with two (most 2), nothing else; the separator takes it, the packer doesn't; Iron Wool gives 3-5 Raw Iron and exactly 3 String with the card; a separator with room for 4 more Raw Iron but not 5 waits (*Output full*) instead of overfilling |
| `muffler_upgrade_silences_and_syncs` | It mutes; the separator, packer, furnace, altar and chiller take it, the shears don't; a separator's update tag tells clients it isn't muffled, then with the card that it is |
| `machine_keeps_its_upgrades_when_broken` | A furnace broken with two cards drops itself with both on its item; placed again from that item it has them back; they're saved with it |

In the real client (`-PharnessScene=upgrades`): the separator's window with its panel on the right, a Speed card in the top slot and an empty slot with a faint card outline below (`116_upgrades_gui.png`); JEI's item list moved over to clear the panel. The Speed card's tooltip (`116_upgrade_tooltip.png`): *Time a job: 60%* in green, *Power a job: 150%* in red, what it does and where it goes. A furnace with two Speed cards shows them in its panel (`116_upgrades_furnace.png`). Two Automatic Shears with their areas shown (`116_range_upgrade_areas.png`): a plain one's 3x3 and one with a Range card's 5x5, whose outline is a different shade in each of two shots taken half a second apart (the wobble). The Snow Sheep Chiller's window has the panel too, with a Range card in it (`116_upgrades_chiller.png`). Jade on the separator with its Speed card (`116_upgrades_jade.png`): *Upgrades: Speed Upgrade*, *Time 60%, Power 150%*, using 1,000 FE/t. JEI's information page for the Speed card (`116_upgrades_jei.png`). The player standing by got *Some Assembly Required* when the first card went in and *Maximum Overdrive* when two Speed cards went in the furnace (the log reads *Some Assembly Required true, Maximum Overdrive true*); the advancement tab test checks both load with the right parents. The chat is cleared before each shot. In the test world (cell 2, 6), after the tour's half-minute the three separators had put out 66 Raw Iron (plain), 104 (Speed) and 51 (Efficiency) (`116_upgrades_world.png`). A Muffler put in the separator while its window was open reached the client (the log reads *client sees the separator muffled: true*), and shows in the panel under the Speed card. 211 pass on 26.1, 26.2 and 26.3.

### Hume Field Generator

| Test | Checks |
|---|---|
| `hume_field_generator_is_two_by_two` | Placing it fills the 2x2x3 space east, south and above it; it won't place where a corner is taken; breaking any block removes all twelve |
| `hume_field_generator_makes_random_power_with_no_buffer` | Each generator's amount stays within `minPerTick`-`maxPerTick`; it rolls a new one at least three times in 70 ticks, each held for exactly `ticksPerRoll` ticks (but the first, cut by when the test started looking); a Hume Energy Cube against its west side gets exactly what it delivered; none of a lone generator's twelve blocks offers energy on any face, and it delivers nothing (what it makes is lost) |
| `hume_field_generator_window_recipe_and_drop` | Its recipe makes one, and not without the Nether Star; after 40 ticks its window shows the block entity's output, what was taken, its range and an average within it, *Delivering* with one block (a cube) taking its power, and a trace bar for each of its two or three rolls so far (the one now last), each within its range and all taken; a lone one's trace is all lost and it reads *Nothing to take it*; broken from a top corner it drops one generator and is gone |
| `hume_field_generator_pulses_on_its_own` | A pulse is counted; it's in the creative tab's Power section; on its own it counts down and pulses again in `pulseInterval` ticks. (Its pulse no longer gives Nausea; the code for that is gone.) |
| `status_panel_shows_the_hume_field_generator` | A Machine Status Panel links one from a top corner and another from the middle of its side, both by their cores; after 30 ticks the one with a cube against it reads *delivering*, working, with its average FE/t, and the lone one *nothing_connected*, a problem the comparator counts (signal 1); clicking the first one's core next unlinks it |

In the real client (`-PharnessScene=hume_field`), the redesigned model from the front, from above and close up (`wip_hume_field_front.png`, `wip_hume_field_above.png`, `wip_hume_field_close.png`): the steel plinth and lid with purple-lit bands, corner pillars with purple strips, a trim-framed purple window in each wall with the core and coils glowing through, and the emitter on the lid. With a Hume Energy Cube against its east side, it delivered everything (the log reads *HUME DELIVERING: made 443, taken 443 by 1 blocks*). Jade on its front (`hume_field_jade.png`): *Delivering all it makes*, its output and range, what was taken, its average and *No buffer*. Its window (`hume_field_gui.png`): the field gauge with the average marked, *Taken* and *Lost 0*, a trace of 28 purple bars between the dashed ends of its range, *Avg* and *200-1,200*, and the green lamp. JEI's page for it (`hume_field_jei.png`) and its crafting recipe (`hume_field_jei_recipe.png`). The recipe, loot table, recipe unlock and pickaxe tag loaded without errors. Its chapter in the manual's Power tab, under Late Game after the Echo Chamber (`hume_field_guide.png`). The window counts down to the next pulse by its title (*Pulse 2s*). In the test world, cell (3, 6) (built by `extend_world`, toured on a copy): after the tour's half-minute the generator with two Hume Energy Cubes against it read *DELIVERING* and had put 709,815 FE into them; the one with a Powered Furnace smelting cobblestone read *WASTING*, the furnace taking 31 FE of 813 that tick; the lone one read *NOTHING_CONNECTED* with nothing delivered; each had pulsed 10 times (`hume_field_world.png`). The test world's status panel now shows 26 machines: the three Hume Field Generators were linked to it (`extend_world`, "hume field on the panel"), and its window, scrolled to the end, reads them *Delivering* (green), *Wasting power* (amber) and *Not connected* (red), each with its average FE/t; its alarm signal went from 4 to 5 for the lone one (`hume_field_status_panel.png`). A pulse from a few blocks away in survival (`hume_field_pulse.png`): a burst of purple sparks from its core and emitter, and no Nausea (the log reads *HUME pulsed; the player's nausea: null*). With a new amount each second, its window's trace fills a bar a second, each bar steady until the next roll (`hume_field_gui.png`), and the test world's cell was rebuilt with its Nausea warning replaced by *A new amount every second* (`hume_field_world.png`).

### Machine frame

Every machine and generator now extends `MachineFrame` with energy, fluid, upgrade, inventory and name modules ([docs/MACHINE-FRAME.md](docs/MACHINE-FRAME.md)). The whole suite passing unchanged is the main check that they behave as before; two tests check the frame itself:

| Test | Checks |
|---|---|
| `machine_frame_saves_like_before_and_offers_its_modules` | A Wool Packer saves `energy`, `input`, `output`, `upgrades` and `progress` as before, and a copy loaded from that tag has the same items, energy and card; the furnace offers power and items but no fluid, the chiller water and items but no power, and the chiller has three modules; the Automatic Shears take no power through their front but do at the back; a Fluid Reservoir given a named item is titled with the name and drops itself with it |
| `generators_on_the_machine_frame_save_like_before` | The Glow Panel offers only power and saves `energy`; the Thermal Reaction Chamber refuses Blue Ice in its hot slot, offers power, boosts and water and saves `tank`, `energy` and `hot_boost`; the Mycelial Generator offers all three and keeps its own `Inventory`, `Tank` and `Energy` keys |

In the real client, the test world from before the frame (a fresh copy of `BFC-Test-World.zip`, toured with `-PharnessScene=world_tour`) loaded with every machine as it was. After half a minute, the three upgrade separators had put out 67 (plain), 118 (Speed) and 53 (Efficiency) Raw Iron. The cabled Mycelial Generator was full at 100,000 FE, its separator at 100,000 FE and the shears at 50,000 FE holding 16 wool. The Fluid Reservoir was full at 10,000 mB, and the Fleece Trawler was hauling with its lure. The status panel read all 23 machines. The `upgrades` scene's windows, cards, Jade, JEI, advancements and Muffler sync all worked as before. 213 pass on 26.1, 26.2 and 26.3.


### Item Pipe on a separator's top (`item_pipe_on_a_separators_top_empties_it_into_a_crate_controller`)

From a reported build: a separator full of Tide outputs (*Output Full*) with an Item Pipe on its top running to a Crate Controller. The test copies it (40 Raw Iron and 20 String in the separator, 8 bales waiting, a pipe from its top over to a controller with a raw-iron crate and an empty one). Before the fix it failed exactly like the build: nothing moved in 400 ticks, because the separator's top only took wool in. Now the raw iron joins the iron crate (50), the string fills the empty crate (20), and the bales stay in the separator. `separator_automation_sides` now checks the top gives up outputs, and that with `pipesTakeOutputsFromAnySide = false` it doesn't (but still takes wool).

Adding the test changed which tests ran side by side, and `energy_cable_respects_transfer_rate` and `item_pipe_respects_transfer_rate` failed: `old_config_gets_faster_machine_timings` saved the config file, which NeoForge reloads a moment later, undoing the low transfer rates those tests had just set. The migration test now checks the passes without saving (`ModConfigs.applyTimingPasses()`); only a real config load saves. 202 pass on 26.1, 26.2 and 26.3.

### Faster processing machines (`old_config_gets_faster_machine_timings`)

The separator, Wool Packer, Infusion Altar, Snow Sheep Chiller and Automatic Shears got new, faster defaults (timing revision 2). The test makes a config like a file from revision 1: every setting at its old default except the shears' interval, set to 12 by hand. After `migrate()` the old defaults have moved to the new ones (speed 2.0, 20, 50, 0.35 with 31 FE/t, 100), the hand-set 12 is kept, and the file reads revision 2; a file from before revision 1 gets both passes (speed 1.0 to 2.0, interval 20 to 10). The machine tests were retimed to match: iron wool 50 ticks, 12 ticks of progress on 5,000 FE, an Iron Wool Bale 450 ticks, a bale pressed in 20 ticks, Raw Iron smelted in 70 ticks (about 48 with two Blaze sheep) at 31 FE/t. All 201 pass on 26.1, 26.2 and 26.3.

`infusion_altar_waits_for_what_it_needs` had failed now and then: its hand-fed sheep stood two blocks from the altar meant to have *No sheep*, inside its reach, so that altar could infuse it. The faster altar made that more likely; the sheep now stands out of reach of every altar that could infuse it.

### Integration GameTests (`com.jax3.barelyfunctionalcontraptions.gametest.IntegrationGameTests`)

| Test | Verifies |
|---|---|
| `integration_mycelial_generator_powers_separator` | A Mycelial Generator placed against a Mechanical Separator's energy face, with no cables, powers it. The separator turns Iron Wool into Raw Iron + String on mycelial power alone. |
| `integration_mushroom_infuses_sheep` | The built-in `red_mushroom` and `brown_mushroom` sheep resources load. Feeding a Red Mushroom infuses a sheep with Red Mushroom and consumes exactly one. |
| `integration_mushroom_wool_fuels_generator` | The whole loop: Red Mushroom Wool goes through a separator powered by a Mycelial Generator, the 2–4 Red Mushrooms that come out are valid generator fuel, and a second generator fed with them starts running. |

### Automatic Shears
| Test | Verifies |
|---|---|
| `automatic_shears_shear_sheep_in_front` | With the shears facing south: an iron-infused sheep, a plain sheep and a sheep in the far corner of the 3×3 are all sheared. A sheep 5 blocks out and one a column too far to the side are not. The inventory holds 1 Iron Wool plus the white wool, nothing lands on the ground, the iron sheep has 8 uses left, and a comparator reads a signal. (Checked that this test fails if the area is made one block wider.) |
| `automatic_shears_stop_when_full` | With all 9 slots full it doesn't shear. After one slot is emptied, it shears and stores the wool. |
| `automatic_shears_redstone_modes` | In *Active without Signal* mode a redstone block pauses it (status *Disabled by Redstone*), and removing the redstone block lets it shear. In *Disabled* mode it never shears. |
| `automatic_shears_need_power` | With no FE it doesn't shear (status *No Energy*). The front face takes no FE; the back face does. With exactly one shear's worth (2,000 FE) it shears one of the two sheep, ends with 0 FE, and the second sheep waits until more FE arrives. |
| `automatic_shears_now_and_then_nick_a_sheep` | With its nick odds at 1 it nicks the sheep it shears for half a heart and counts it; a sheep with a heart or less left is spared |
| `integration_mycelial_generator_powers_automatic_shears` | An unpowered Automatic Shears with a running Mycelial Generator against its back shears the sheep in front and stores the wool. |
| `automatic_shears_hopper_output_only_sheep` | A hopper below pulls the wool out. Neither the item capability (for pipes) nor hoppers can insert anything. A mooshroom in the area is not sheared into a cow. |

In the real client (`14_machine_fronts.png`): the generator, separator and shears stand side by side, each idle and running. All three have the same raised glass window. The idle separator shows a dim wool block and the idle shears show dim shears on dark glass. The running separator (wool inside, Creative Generator behind) glows violet, and the powered shears glow pink like the running generator. `automatic_shears_need_power` also checks that the shears' `active` state (which lights the window) is off without FE and turns on once it has enough to shear.

In the real client (`12_automatic_shears_gui.png`, `13_automatic_shears.png`): the block renders with the shears in its front window, and the three sheep in front of it (gold, diamond and plain) are sheared bald. Its slate-style screen shows the energy gauge and readout (24,000 of 50,000 FE: it started with 30,000 and sheared 3 sheep at 2,000 each), the *Waiting for Sheep* status, the redstone button, and the Gold Wool, Diamond Wool and 2 White Wool it collected.

### Hume Energy Cube

| Test | What it checks |
|---|---|
| `energy_cube_single` | Every face has the energy capability. One cube holds 1,000,000 FE, takes 10,000 FE per transfer and gives 10,000 FE out from another side. |
| `energy_cube_group_scales` | Three cubes in a row are one group of 3 with a 3,000,000 FE buffer. They take 30,000 FE in at one end, which can be seen and taken out at the other end at 30,000 FE. A fourth cube placed on top joins (4,000,000 FE). A cube two blocks away stays a group of 1. (Checked that this test fails if the rate does not scale.) |
| `energy_cube_break_splits_group` | With 100k/200k/300k FE in a row of three (600k total), the middle cube's item would keep its 200,000 FE. Breaking it leaves two single cubes with 100,000 and 300,000 FE. |
| `energy_cube_pushes_into_machines` | A charged cube pushes FE into Automatic Shears touching it, and the total is conserved (what left the cubes is exactly what the shears hold). |
| `energy_cube_max_group_size` | With `maxGroupSize = 2`, three cubes form groups of 2 and 1, and the group of 2 moves 20,000 FE/t. |
| `energy_cube_window_shows_charge` | Separate cubes holding 0, 1,000, 250,000, 500,000, 990,000 and 1,000,000 FE show window levels 0, 1, 2, 4, 7 and 8. Any energy shows at least one row, and only a completely full group shows all 8. |
| `energy_cube_gui_values` | Read through a real menu on two cubes: 2 cubes, a 2,000,000 FE buffer, 20,000 FE/t, and the stored amount matching the group. With 5,000 FE put in every tick it shows *In: 5,000 FE/t*, *Out: 0* and *Charging*. With 3,000 FE taken out every tick it shows *In: 0*, *Out: 3,000 FE/t* and *Discharging*. |
| `energy_cube_stack_fills_bottom_up` | In a 2x2x2 group, each cube's connection properties match its neighbours (up and east connected, west not, and so on). At 75% the bottom layer shows level 8 and the top layer 4; at 25% the bottom shows 4 and the top 0. Removing a cube clears the connection on the cube below. |
| `integration_generator_charges_energy_cube` | A running Mycelial Generator charges two cubes, and a separator on their far side finishes iron wool on that power. |

In the real client (`21_energy_cubes.png`, `23_energy_cubes_below.png`): the 2x2x2 group renders as one large cube with a single window and one plain top plate, with no repeating ports. A 3-high tower at 60% shows the energy level running on from the bottom cube into the middle one. A floating 3x2 slab seen from below is one plain plate with its frame only around the outside, so the bottom faces are oriented correctly. The group's GUI (`22_energy_cube_gui.png`) still reads *x8 · 80,000 FE/t*. No missing-model warnings in the log. `24_energy_cube_corners.png`: an L of seven cubes and a 3x3 ring with no middle, seen from above. Every inside corner is a continuous turn of the frame (outline, purple rim, steel) instead of the strips stopping short at the corner cube. The diagonal neighbour this needs isn't in the block state, so a dynamic model part looks it up when the chunk is built; this is checked visually only, since GameTests run without a renderer. `25_energy_cube_folds.png`: a 2x2 base with a wall on its back row, and a three-step staircase. The base's top plate is framed along the foot of the wall, and the wall's window has a frame along its bottom instead of running into the plate. The staircase side is one stepped window with its corners turned, and each step top is framed (and shows the port, since no cube top continues beside it).

### The Barely Functional Wrench and machines

Wireless power to machines was removed: the wrench now only links generators to generators (and machines to a Machine Status Panel, crates to a Crate Controller).

| Test | What it checks |
|---|---|

In the test world, the scene that showed wireless power (cell 3, 0) now has Energy Cable from its generator to the separator and shears (`17_cabled_generator_world.png`). During the tour the separator was full (100,000 FE) and had turned its wool into 46 Raw Iron, and the shears were charged (50,000 FE). The generator's window (`11_generator_gui.png`) no longer has the wireless button under its *Running* lamp.

### Fluid Reservoir

| Test | What it checks |
|---|---|
| `fluid_reservoir_fills_over_infinite_source` | On a 2x2 pool it holds 10,000 mB, has 1,500–2,500 mB after 2 seconds (status *Filling*), fills to exactly 10,000 mB and stops there (status *Full*, windows at fill 4). The water source below is still a source. |
| `fluid_reservoir_needs_infinite_source` | No water is made over a lone source or over two sources in a line (each has only one source neighbour); both report *Source Not Infinite*. One on stone reports *No Water Source*. (Checked that this test fails if one neighbouring source is accepted.) |
| `fluid_reservoir_buckets_and_pipes` | Two empty buckets in the input slot: one becomes a water bucket in the output slot, using 1,000 mB. Dirt is refused. The fluid capability refuses water poured in but lets 500 mB be taken out. Right-clicking with an empty bucket gives a water bucket and takes another 1,000 mB. |
| `fluid_reservoir_config_rate_and_size` | With `waterPerSecond = 4000` and `capacity = 2000`, a placed reservoir makes exactly 1,000 mB in 5 ticks and stops at 2,000 mB (*Full*). Lowering `capacity` to 1,000 shrinks the tank to 1,000 mB. The old values are restored afterwards. |
| `integration_fluid_reservoir_waters_generator` | A reservoir on a 2x2 pool fills a dry Mycelial Generator beside it with at least 2,000 mB of water. |

In the real client (`15_fluid_reservoir.png`, `16_fluid_reservoir_gui.png`): the reservoir on its pool shows water in its side windows next to a running generator, and a second one on dry stone is half full. The GUI shows the water gauge with bucket marks, *8,610 mB of 10,000 mB*, *8.6 buckets*, *+1,000 mB/s*, the *Filling* lamp, and an empty bucket in the top slot already turned into a water bucket in the bottom slot.

### Zero Point Energy Module (`zero_point_modules_generate_across_a_gap`)

A module pointing up on the floor and one pointing down three blocks above it link at distance 3, and report `LINKED`. Their GUI menus receive the link, distance, facing, generation, pair output and the pooled buffer size (both modules' buffers). Their output is 2 x `energyPerBlock` (a 2-block gap), and the two modules' shares add up to it. Both blockstates switch to `linked=true`. Glass in the gap keeps the link. Stained glass colours the beam, mixing like a beacon's: red glass then a yellow pane give sections *blue from the emitter, red from 1 block up, the average of red and yellow from 2 up*, and the whole beam is drawn in that mixed colour. Two reds in a row are one red section, a lone pane higher up still colours the whole beam, and with no glass the beam is blue. Only the floor module (which draws the beam) keeps the sections, and the power doesn't change. Stone in the gap breaks it: both modules go back to `linked=false` and make nothing, and the floor module reports `BLOCKED` 2 blocks up. Two modules both pointing up don't link (`WRONG_FACING`, and the top one reports `NO_MODULE`), and nor do two touching modules (`TOO_CLOSE`). A Hume Energy Cube beside only the floor module receives the pair's full output: the ceiling module's half is drawn through the floor module, so its own buffer never builds up. In a second pair with nothing attached, the ceiling module's energy capability reports both buffers together, and one extraction from it takes the whole pool. Inserting FE into a module is refused. Each module's output limit is `maxOutput` (100,000 FE/t by default), raised to the pair's whole output when that is bigger: an unlinked module's limit is `maxOutput`, a pair making `maxOutput + 12,345` FE/t can give all of it out of one module, and a linked module's limit always covers its pair's output.

In the real client (`29_zero_point_modules.png`, `30_zero_point_jade.png`, `recipe_zero_point_energy_module.png`):
- a floor module and a ceiling module under a stone overhang, 6 blocks apart, are joined by the blue beam, with both emitters lit. Looking up from underneath (`33_zero_point_beam_top.png`), the beam runs right into the ceiling module's emitter: it goes from the floor emitter's tip, half a block up, to the ceiling emitter's tip, half a block into its block, so it is exactly as long as the distance between the modules (it used to stop a block short). With red stained glass 2 blocks up and yellow 4 up (`34_zero_point_coloured_beam.png`), the whole beam, from the floor module to the ceiling module, is orange (it used to stay blue below the glass, like a beacon beam);
- Jade on the floor module reads *Linked to the module above (5 block gap)* and *+5,000 FE/t, from either module*, with a 100 kFE pooled buffer that stays nearly empty because the floor module pushes the whole pool into the Hume Energy Cube next to it;
- the recipe makes 2;
- the GUI (`31_zero_point_gui.png`) shows the beam diagram with both modules lit and the beam between them, *of 100,000 FE*, *+5,000 FE/t*, *Shared pool*, *Out: 5,000 FE/t* (the full output, through the floor module alone) and a green *Linked: 5 block gap*;
- after a stone block is put in the gap (`32_zero_point_gui_blocked.png`), the GUI shows the blocking block on a dotted line above the module, *+0 FE/t* and a red *Beam blocked 3 above*.

### Advancements (`integration_advancements`)

All 15 advancements in the *Barely Functional Contraptions* tab load, each shows in the tab, and each has the right parent (the root has none). The three special ones are earned through the real code paths, with a server player that never logs in (so it sends no network traffic):
- **Don't Cross the Streams:** a death by ordinary fire doesn't grant it; a death by the Zero Point beam's damage type does.
- **Shear Genius:** powered Automatic Shears shear a sheep while the player stands next to them (the player is added to the level's player list just for that shearing run), which grants it. Another player 40 blocks away who watches a second sheep being sheared doesn't get it.

In the real client (`36_advancements.png`), after `/advancement grant … from …contraptions/root` (with the hidden death advancement revoked again), the advancement screen shows the mod's tab: a dim blue-steel background, the Functional Machine Block as the root and the machines' icons with gold "done" frames. Hovering over one shows *Shear Genius: Watch Automatic Shears shear a sheep for you*.

### Energy Cables

| Test | What it checks |
|---|---|
| `energy_cable_connects_to_cables_and_machines` | A cable beside a Hume Energy Cube plugs into it, joins the cable next to it and ignores stone and air. The two cables are one network with one block plugged in. A separator placed next to the end later plugs in and the network sees it; removing the cube unplugs that side and the network forgets it. |
| `energy_cable_carries_generator_power` | Creative Generator → 3 cables → Hume Energy Cube: the cube charges past 200,000 FE, the network has 3 cables and 2 blocks plugged in, the cables hold no energy and the network reports the FE/t it moves. |
| `energy_cable_carries_zero_point_power` | A linked Zero Point pair charges a cube through two cables. |
| `integration_mycelial_generator_powers_separator_through_cables` | A running Mycelial Generator three cables away from a Mechanical Separator powers it, and the separator turns Iron Wool into Raw Iron. |
| `energy_cable_cube_powers_machines_not_cubes` | A charged cube on a network with Automatic Shears and a second, empty cube charges the shears, the second cube stays empty, and no energy is made or lost. |
| `energy_cable_respects_transfer_rate` | With `transferRate = 1000`, a Creative Generator (1,000,000 FE/t) moves at most 10,000 FE through a cable in 10 ticks. |
| `energy_cable_break_splits_network` | Breaking the middle of three cables splits the network into two, and the cube at the far end stops charging. |

In the real client (`37_energy_cables.png`), a running Mycelial Generator feeds 8 cables: a straight run into a Hume Energy Cube, a branch turning off to a Mechanical Separator and a riser up into Automatic Shears. The arms join at each corner and T-junction, and a plug plate shows on every machine side. Jade on a cable (`38_energy_cable_jade.png`) reads *Network: 8 cables, 4 blocks plugged in* and *Moving 250 / 100,000 FE/t*: the generator's 250 FE/t passing through. `recipe_energy_cable.png` shows the recipe in a crafting table, making 8. The creative tab (`28_creative_tab_main.png`) lists the cable after the Zero Point Energy Module, and the advancement tab (`36_advancements.png`) shows *Plugged In*.

### Fluid Pipes

| Test | What it checks |
|---|---|
| `fluid_pipe_connects_to_pipes_and_tanks` | A pipe beside a Fluid Reservoir plugs into it and joins the next pipe. It ignores a Hume Energy Cube (no fluid connection) and doesn't join an Energy Cable beside it, and the cable doesn't join the pipe either. A Mycelial Generator placed later plugs in, and the network sees it. |
| `fluid_pipe_reservoir_waters_two_generators` | A reservoir on a 2x2 pool fills two dry Mycelial Generators through a branching run of 5 pipes, at least 1,000 mB each. |
| `fluid_pipe_respects_transfer_rate` | With `transferRate = 100`, at most 1,000 mB reaches the generator in 10 ticks. |
| `fluid_pipe_break_splits_network` | Breaking the middle of three pipes splits the network, and the generator at the far end stops filling. |

In the real client (`39_fluid_pipes.png`), a reservoir on a pool feeds 9 blue pipes: a straight run to one generator and a branch up a riser to a second one on a ledge. Jade on a pipe (`40_fluid_pipe_jade.png`) reads *Network: 9 pipes, 3 blocks plugged in* and *Moving 50 / 4,000 mB/t* (the reservoir's 1,000 mB a second). Jade shows no tank for the pipe, since it holds nothing. `recipe_fluid_pipe.png` shows the recipe making 8.

### Item Pipes

Fluid and Item Pipes share one network implementation (`PipeNetwork`), so the fluid pipe tests above cover it as well.

| Test | What it checks |
|---|---|
| `item_pipe_connects_to_pipes_and_inventories` | A pipe beside a chest plugs into it and joins the next item pipe. It ignores stone and doesn't join an Energy Cable or a Fluid Pipe. Automatic Shears placed later plug in, and the network sees them. |
| `item_pipe_shears_to_separator_to_chest` | Automatic Shears holding 4 Iron Wool → pipes → the side of a powered Mechanical Separator, whose bottom output is on the same network as a chest. The pipes empty the shears (an output-only inventory, so the network pulls from it), and at least 2 Raw Iron reach the chest. |
| `item_pipe_hopper_pushes_but_chests_are_not_drained` | A hopper pushes 5 cobblestone down into a pipe and all 5 reach the two chests on the network. 10 diamonds already in one chest stay put: the pipes never move items from one chest to another. (The first version of this test caught two bugs: hoppers wouldn't push into a pipe that reported no room, and the shears' output-only slots, which report no room for wool, were taken for full and never pulled from.) |
| `item_pipe_respects_transfer_rate` | With `transferRate = 1`, at most 10 wool leaves a stack of 64 in the shears in 10 ticks. |

In the real client (`41_item_pipes.png`), yellow pipes run from Automatic Shears full of Iron Wool up into the side of a separator powered by a Creative Generator, and from its bottom along to a chest. Jade on a pipe (`42_item_pipe_jade.png`) reads *Network: 3 pipes, 2 blocks plugged in*. The shears' wool had already moved into the separator by then, so it reads *Moving 0 / 16 items/t*. `recipe_item_pipe.png` shows the recipe making 8.

### Config screen labels

A check run from the data script found every option and section in all four config files with a label in `en_us.json`. Options whose `.toml` name is used in more than one section get their own label key through `.translation()`: `enabled`, `autoOutput`, `energyCapacity`, `maxEnergyInput`, `transferRate` and `maxNetworkSize`. So the Mycelial Generator's network size reads *Max Generators per Network* rather than a cable label, and each pipe's rate shows its own unit. Labels are at most 27 characters. In the real client the harness opens the config screens the way *Mods → Config* does:
- `43_config_sections.png`: the sheep/machines file with its named sections;
- `44_config_zero_point.png`: the Zero Point section;
- `45_config_mycelium.png`: the Mycelial Generator's *Mycelium Spreading* section.

Every label is shown in full, with none cut off. The `.toml` keys are unchanged, so existing settings still load. All 95 GameTests still pass.

### Zero Point hum (real client, recorded)

The screenshot run normally has no audio device. For this check, OpenAL Soft's *wave* output (`ALSOFT_DRIVERS=wave` and an `alsoft.conf` naming the file) recorded everything the game played to a WAV file. The game loads the sound with no missing-sound warnings, and the recording is analysed against the screenshot times in the log:
- Before the Zero Point scene: no hum.
- When the linked pair (6 blocks apart) appears: the hum starts. Its strongest frequencies are 49, 98, 147, 196 and 245 Hz, which is the deep hum's 55 / 110 / 165 / 220 / 275 Hz at the expected pitch of 0.89 for that gap.
- An earlier recording, made with the first, higher version of the hum, also showed the beam-break behaviour: when stone broke the beam, the hum faded out while sliding down in pitch, and it came back when the beam relinked.

The loop itself is checked for clicks: the jump from its last sample to its first (0.017) is no bigger than the largest step anywhere inside it (0.018).

### Fluid Tank

| Test | What it checks |
|---|---|
| `fluid_tank_single` | One tank has a fluid capability on every face. One transfer moves at most 1,000 mB, and the tank holds 16,000 mB. Lava is refused while it holds water. Water comes back out, but asking for lava gives nothing. |
| `fluid_tank_group_fills_bottom_up` | Two tanks side by side with a third on top are one group of 3 (48,000 mB at 3,000 mB/t). 20,000 mB poured in through the top tank settles into the bottom layer, 10,000 mB each. Another 20,000 fills the bottom layer (16,000 each) and puts 8,000 on top. Nothing is made or lost. |
| `fluid_tank_different_fluids_stay_apart` | A water tank and a lava tank with an empty one between them: water and lava never share a group, and the empty tank joins exactly one of them. |
| `fluid_tank_keeps_its_share_when_broken` | A tank with 7,000 mB of lava is broken for real (`destroyBlock`). It drops itself with 7,000 mB of lava in the item, and placing that item again puts the lava back. |
| `fluid_tank_buckets` | A mock player right-clicks with a water bucket (through the block's own `useItemOn`): 1,000 mB goes in and the player is left with an empty bucket. Clicking again with the empty bucket takes the water back out. |
| `integration_fluid_tank_waters_generator` | A tank of water pushes at least 2,000 mB into a Mycelial Generator beside it. |
| `integration_fluid_tank_with_pipes` | A reservoir pipes water to a generator and an empty tank on the same network: both fill. A full tank on that network keeps all 16,000 mB, because pipes never move fluid from one tank to another. |

The machine recipe test now also checks that the Fluid Tank takes exactly one Functional Machine Block.

In the real client (`49_fluid_tanks.png`, `50_fluid_tanks_close.png`), the scene has a 2x2x2 water group, a 3-high lava tower two thirds full, a single tank a quarter full and an L of three tanks half full. The casings join up like the cube's: one window per side of the 2x2x2, the L turning its inside corner, and one top plate. The lone tank has the blue valve. The fluid shows behind the glass at the right levels, the lava at two thirds of the tower. Water is see-through, and at first was hard to make out behind the glass, so the fluid's faces are now drawn from both sides: through the window you see the near and the far side of the water. Looking through the glass first showed straight out the other side, because the far walls were only drawn facing outwards. Each casing face now also has a copy facing into the tank, so the window shows the inside of the opposite walls: their frame and glass, with the fluid in front. The GUI (`51_fluid_tank_gui.png`) shows the gauge filled with water to 70,000 / 128,000 mB, *x8 · 8,000 mB/t*, and *Idle*. `recipe_fluid_tank.png` shows the recipe.

The Hume Energy Cube now shares its connected-casing model with the tank. The cube's own tests still pass, and its screenshots look the same.

### Breeding keeps the infusion

| Test | What it checks |
|---|---|
| `bred_lambs_keep_the_infusion` | Real vanilla breeding (`spawnChildFromBreeding`). Two Iron sheep, each with one shearing used, have an Iron lamb with a full set of shearings. An Iron sheep and a plain one have an Iron lamb. Two plain sheep have a plain lamb. |
| `breeding_inheritance_rules` | Iron and Gold parents pass on both resources over 40 lambs, at random. With `breedingNeedsBothParents`, Iron + plain passes nothing on but Iron + Gold still does. With `breedingKeepsInfusion` off, two Iron parents pass nothing on. |

In the real client (`48_bred_lambs.png`), three pairs are bred the vanilla way: Iron + Iron, Gold + plain white, and Diamond + Emerald. Their lambs are grey (Iron), yellow (Gold) and cyan (Diamond). Lambs used to be skipped by the infused-wool layer, so an infused lamb looked white. Now its fleece uses vanilla's baby wool model and texture, tinted with the resource's colour. The sparkle and resource blocks appear once it grows up.

### Sideways Zero Point pairs (`zero_point_modules_link_sideways`)

- **Placement:** placing a module against each of the six faces of a block (through the block's own placement code) makes it point out of that face.
- **Linking:** an east-pointing module and a west-pointing one 5 blocks apart link both ways, with 4 blocks of gap making 4 × `energyPerBlock` FE/t between them. The east-pointing one leads, the way the floor module does in a vertical pair: it keeps the odd FE, draws the beam and colours it.
- **Glass and GUI:** red stained glass in the gap turns the beam red, and the GUI menu reports the module pointing east, with its partner *ahead*.
- **Wrong way:** turning the far module to point east too gives *partner faces the wrong way*.
- **Damage:** a pig standing in the sideways beam is hurt and set on fire.

In the real client (`46_zero_point_sideways.png`), an east–west pair on two walls draws an orange beam (red glass, then a yellow pane) along the room, and a north–south pair on pillars draws a blue one above it. The rotated models sit flat against their walls. The east module's GUI (`47_zero_point_sideways_gui.png`) shows *+5,000 FE/t* for its 5-block gap and *Linked: buffer full*. The vertical tests are unchanged and still pass.

The block state property changed from `vertical_direction` (up/down) to `facing` (all six directions). Modules placed in a world before this change come back pointing up, so ceiling modules need placing again.

### Zero Point beam damage (`zero_point_beam_burns_what_touches_it`)

An iron golem with no AI stands on the floor module of a linked pair, inside the beam, and a pig stands two blocks away. The golem's health drops, its last damage is the beam's own `barelyfunctionalcontraptions:zero_point_beam` damage type, and it is set on fire. The pig keeps full health and isn't burning. The golem's last attacking player is the beam's fake player, *[Zero Point Beam]*. A cow in a second beam burns to death and drops experience orbs, which only player kills do. A blaze credited to the beam's fake player drops blaze rods, which are player-only loot, over 40 rolls of its loot, and none without the player credit. In the real client (`35_zero_point_beam_burns.png`), a pig placed in the beam is on fire and flashing red a few ticks later.

### Block sounds (`all_blocks_use_iron_block_sounds`)

Every block in the mod (the Functional Machine Block, all six machines and the Creative Generator) uses the vanilla Iron Block's sound type, so placing, breaking, stepping on and hitting them sound like an Iron Block. The test checks every registered block in the mod's namespace against `Blocks.IRON_BLOCK`.

### Functional Machine Block (`machines_are_built_from_functional_machine_block`)

The Functional Machine Block has a shaped recipe and is mined with a pickaxe, and each of the six machine recipes (generator, separator, shears, reservoir, energy cube, Zero Point Energy Module) takes exactly one. In the real client (`recipe_functional_machine_block.png` and the other `recipe_*.png` shots) each recipe is laid out in a crafting table and its result slot shows the item, so the recipes load and match.

### Creative tabs (`creative_tabs_split_wool`)

The machines and tools are in the *Barely Functional Contraptions* tab, and every resource wool type is in its own *Resource Wool* tab right after it. The test rebuilds the creative tabs and checks that the main tab has no resource wool but does have the machines, and that the wool tab holds only resource wool, at least every built-in type. In the real client (`28_creative_tab_main.png`, `27_creative_tab_wool.png`) the main tab shows the Functional Machine Block and the eight machines and tools, and the wool tab shows all 15 wool types, including the three made by the harness's generate commands.

### Resource sheep spawn eggs (`resource_spawn_eggs_spawn_infused_sheep`)

The *Resource Wool* tab ends with a spawn egg for every sheep, after the wools and the Wool Bales; the creative-tab test checks there is one egg per wool and none in the main tab. This test uses a Diamond Sheep Spawn Egg on the ground: one sheep spawns, already infused with Diamond for its full shearings, and one egg is used. Used on that sheep it gives a lamb, also infused with Diamond. In the real client the eggs show in each sheep's wool colour with their names and tooltips, and JEI lists each one separately:

![The Resource Wool creative tab scrolled to its end: Wool Bales, then a spawn egg in each sheep's wool colour, with the Redstone Sheep Spawn Egg's tooltip](docs/screenshots/showcase_tab_eggs.png)

### JEI: no tag pages for this mod's own tags

JEI shows every tag as a page in its *Block Tags* / *Item Tags* tabs, so looking up a machine used to show this mod's internal tags, such as `#barelyfunctionalcontraptions:wireless_power_receivers`. The JEI plugin now hides the pages of every tag in this mod's namespace. In the real client the harness logs `own tag pages visible=[]`, and the Mechanical Separator's tag pages are only the vanilla mining tags: `mineable/pickaxe`, `needs_stone_tool`, `incorrect_for_gold_tool` and `incorrect_for_wooden_tool`. Those are shared by every pickaxe block, so they stay; JEI's own `showTagRecipesEnabled` setting turns all tag pages off.

### JEI: Mechanical Separation lists every wool type
In the real client, the harness compares JEI with the loaded wool types: `wool types loaded=15, resource wool in JEI list=15, separation recipes=16 (with resource wool input=15), missing from JEI list=[]`. That's the 14 built-in types plus the Amethyst type the harness generates, and the extra recipe is plain wool → string. The category now uses one compact row per wool type, sorted by name, with explicit recipes last. In the 1280×720 test client that's 4 per page (4 pages) instead of 1 per page (16 pages); see `06_jei_separation.png`.

### JEI pages in the machine style
The Mechanical Separation and Resource Infusion pages draw slate panels with recessed slots, the separator's purple arrow (filling over the processing time) and light text, matching the machine GUIs and the Mycelial Generator's JEI page. Checked in the real client (`05_jei_infusion.png`, `06_jei_separation.png`): no clipped text, and every slot and arrow is aligned.

### Feeding items (your "Infusion recipes" change)
Built-in wool types are fed single items: Iron/Gold/Copper Ingot, Coal, Redstone Dust, Lapis Lazuli and Red/Brown Mushroom. Tests that fed storage blocks now feed those items, and `definitions_loaded` checks that an Iron Ingot maps to iron and an Iron Block no longer does. `tools/sheep/generate_data.py` writes the same feeding items, so regenerating keeps them.

### Shift-placing (`shift_placing_faces_machines_away`)
The Mycelial Generator, Mechanical Separator and Automatic Shears are each placed twice, through the real block-item placement, by a player looking south. Placed normally they face north (towards the player). Placed while sneaking they face south (away). I checked that the test fails if sneaking is ignored. The "Hold Shift while placing…" tooltip line was not checked in the game client.

### 100 shearings per feeding by default (`infusionUsesOverride = 100`)
Feeding an Iron Ingot gives 100 uses, and shearing counts down from there (99, 98…), including through eating grass and the Automatic Shears. `infusion_runs_out_after_uses` switches the override to `-1` while it runs: an Iron Ingot then gives iron's own 9 uses, and a Diamond (1 use) runs out after one shearing.

### Generated wool types keep their sheep (`generated_resource_keeps_infusion`, `unloaded_infusion_is_kept_but_replaceable`)
This runs the real commands in their own test batch, because they reload data packs:
* `generate material slime` adds Slime. A sheep fed a Slime Block is infused with it (9 uses). The infusion survives saving and loading the sheep, a shearing (it drops Slime Wool and has 8 uses left), regrowing, and `/reload`. It shears Slime Wool again after that.
* `generate item minecraft:amethyst_block` adds Amethyst, and a sheep is infused with it. Then a plain `generate` runs. Amethyst is still loaded, the sheep is still infused, and it shears Amethyst Wool. **This failed before the fix:** `generate` deleted every generated file it didn't plan itself, so Amethyst vanished and the sheep lost its infusion at the next shearing. I checked that the test fails with the old behaviour restored.
* A sheep infused with a wool type that isn't loaded drops normal wool, keeps the infusion unchanged, and can still be fed Iron.

### Infusion survives eating grass (`infusion_survives_eating_grass`)
An iron-infused sheep (9 uses) is sheared: it drops Iron Wool and has 8 uses left. Then the sheep's own vanilla grass-eating goal (`EatBlockGoal`) runs on a real grass block: the grass turns to dirt and the wool regrows. The sheep is still infused with iron with 8 uses left. Shearing it again drops Iron Wool (no normal wool), and it has 7 uses left.

### Generator filter (`generator_filter_limits_tabs_and_stacking`)
With the default `[generator]` config: Stone Bricks, Raw Iron and Bread are allowed outputs, while the Redstone Torch (wrong tab) and Mushroom Stew (doesn't stack) are not. Diamond Swords and Water Buckets are refused as feeding items. Every definition from `generate all` passes the filter and parses. In vanilla it keeps 13 materials (iron, gold, copper, coal, diamond, emerald, lapis, redstone, netherite, slime → slime ball, wheat, bone meal, dried kelp) and drops resin. An empty tab list allows any tab but still blacklists non-stacking items.

### What the real client run showed
* One mod entry, **Barely Functional Contraptions 1.5.5**, with one config button that lists all four config files.
* One creative tab that holds the generator, wrench, separator, creative generator and every wool type, including the two mushroom wools.
* Infused sheep grow a cluster of small blocks of their resource in the fleece again (the mooshroom-style flat items were reverted): Blocks of Iron, Gold and Diamond, and Red Mushroom Blocks (`01_world_sheep.png`, `07_sheep_closeup.png`). `infused_sheep_grow_resource_blocks` checks the block each built-in resource grows (Iron Ingot → Block of Iron, Lapis Lazuli → Block of Lapis, Redstone → Block of Redstone rather than the wire, Netherite → Ancient Debris, Cobblestone and Oak Log as themselves), and that no loaded resource grows a flat item when a block form exists.
* The Mycelial Generator GUI shows **+250 FE/t generated, 200 FE/t out**: it is feeding the separator next to it (`11_generator_gui.png`).
* JEI shows the generator fuel category plus the infusion and separation categories, which now include the mushroom resources. Jade shows sheep and separator info (`09`, `10`).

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
The wrench no longer links generators. Its other uses (status panel and crate linking, pipe sides, meters, Energy sheep, dismantling) are covered in the Resourceful Sheep module's checks below.

#### Without JEI
Run `./gradlew runClient -Puse_jei_runtime=false`. The game loads, and the generator and wrench work. Only JEI's recipe pages are missing.

---

# Resourceful Sheep module: report from the standalone mod

> Recorded before the merge, when the mod id was `resourcefulsheep`. Commands are now `/bfc …` and the jar is `barelyfunctionalcontraptions-1.5.5-mc26.3.jar` (or `-mc26.2.jar`). The test counts above are the current ones.


Environment:
- Minecraft 26.3 + NeoForge 26.3.0.101, JEI 31.17.0.109
- OpenJDK 25 on Linux
- Client rendering through Mesa lavapipe (software Vulkan) on Xvfb

### Build ✅
- `./gradlew build`: **BUILD SUCCESSFUL**.
  - All dependencies resolve: NeoForge, JEI API, plus JEI and its config library at runtime.
  - Produces `build/libs/barelyfunctionalcontraptions-1.0.0.jar`.

### Unit tests ✅ (`./gradlew test`): 5/5 passed
Relative side mapping for every facing, side-name parsing, redstone modes, infusion countdown and cooldown, and permanent infusions.

### In-world game tests ✅ (`./gradlew runGameTestServer`): all 24 required tests passed
These run on a **dedicated-server** game test server, which also confirms the mod loads with no client classes present.

| Test | Verifies |
|---|---|
| `definitions_loaded` | All 12 built-in definitions load. Iron Block → iron; Iron Ingot is not a feeding item. Iron separates to 1 Raw Iron + 2 String at 20,000 FE / 100 ticks. |
| `feed_iron_block_infuses_sheep` | Feeding an Iron Block infuses the sheep (9 uses), consumes exactly 1 block and keeps the dye colour. Re-feeding at full uses consumes nothing. |
| `unrecognised_item_is_ignored` | Dirt neither infuses nor is consumed. |
| `shearing_infused_sheep_drops_resource_wool` | Exactly 1 Iron Wool and no white wool. Uses go 9 → 8. A sheared sheep can't be sheared again (no duplication). |
| `killing_infused_sheep_drops_more_than_shearing` | Runs the sheep's real death loot table as a player kill. An iron-infused sheep with its wool drops 2 Iron Wool (one more than shearing), 2–4 Raw Iron, mutton, and no white wool; the infusion is cleared. A sheared infused sheep drops neither Iron Wool nor Raw Iron, so shearing and then killing doesn't pay twice. A plain sheep still drops its white wool. |
| `shearing_plain_sheep_drops_normal_wool` | Uninfused sheep still drop white wool. |
| `infusion_runs_out_after_uses` | A Diamond infusion (1 use) clears after shearing, and the next shearing gives normal wool. |
| `dispenser_shears_infused_sheep` | A powered dispenser with shears drops Gold Wool and no plain wool. |
| `infusion_survives_save_and_load` | The attachment round-trips through entity save/load. |
| `replacing_infusion_is_refused_by_default` | Gold can't overwrite iron, and the refused feeding consumes nothing. |
| `separator_produces_raw_iron_and_string` | Iron Wool → Raw Iron + 2 String, using exactly 20,000 FE. |
| `separator_halts_without_energy` | Progress pauses at 25/100 with 5,000 FE, status is NO_ENERGY and the block goes inactive. It resumes and finishes once powered. |
| `separator_automation_sides` | Top accepts wool and rejects dirt. Bottom is extract-only. Front has no item capability. Energy is accepted on the back but not the front. Insert rate is limited. The machine never outputs energy. |
| `separator_hopper_chain` | Hopper → separator → hopper → chest delivers 2 Coal + 4 String. |
| `separator_never_overfills_output` | With 63 string already in the slot, the machine reports OUTPUT_FULL and uses no energy or input. |
| `separator_state_survives_save_and_load` | Energy, progress and inventory round-trip through block entity save/load. |
| `separator_jams_when_the_wool_changes` | With its jam odds at 1, two Iron Wool in a row never jam it, but Gold Wool after them does (status *Jammed*, no progress); shears clear it, wearing by one, and it then separates the gold |
| `sheep_attractor_turns_attraction_on` | Without a Sheep Attractor a chiller leaves a stray Snow sheep where it is; one fitted to the next block (facing away) doesn't count; one on a Static Generator's upper half counts for the whole machine, and Jade-side lookup finds the machine it's on. `chiller_calls_a_stray_snow_sheep_back` and `thermal_reaction_chamber_calls_a_stray_back_to_even_its_herds` now fit one first |
| `chiller_frosts_over_when_left_full` | Left full for 1 s (its frost time set low) with a Snow sheep chilling it, it frosts over; emptied, it still waits to thaw, until a Blaze sheep in its area thaws it at once; then it freezes Ice again |
| `blaze_furnace_sparks_light_fires` | With its fire odds at 1 and a Blaze sheep heating it, it lights a fire beside the oak planks near it |

The machines' random quirks (jams, nicks, sparks, frost) are off on the GameTest server (`-Dbarelyfunctionalcontraptions.quirksOff=true` in `build.gradle`), so the other tests stay steady; each quirk test turns its own machine's odds on.
| `separating_recipe_handles_plain_wool` | The custom recipe type matches `#minecraft:wool` → 3 String. Dirt is not separable. |
| `config_multipliers_affect_values` | Speed ×2 → 50 ticks and energy ×0.5 → 10,000 FE. Restored afterwards. |
| `creative_generator_powers_separator` | Generator placed behind a separator pushes FE in, and the separator processes Iron Wool on that power alone. Any face allows unlimited extraction (5,000,000 FE pulled in one call). |
| `generator_creates_valid_definitions` | `/bfc generate` logic: discovers slime, wheat and bone meal; skips already-defined iron, diamond and netherite and the raw ore blocks; slime block → 9 slime balls. Every generated JSON parses through the real codec, and writing produces one file per resource plus `pack.mcmeta`. |
| `generator_dedupe_removes_duplicate_wool` | After `generate all`: iron, gold, copper, redstone, lapis, coal, diamond, emerald and netherite are flagged as duplicates. Slime, wheat and bone meal are kept, and built-ins are never flagged. Only the duplicate files are deleted. |
| `generator_pick_and_choose` | Material suggestions list slime but not raw ore blocks. An unknown material is rejected. `material slime` uses the storage tag ×9. `item amethyst_block` is fed directly, gives amethyst shard ×1 and parses. `item iron_block` uses the iron tag and is reported as already covered by the built-in. `writeOne` keeps the existing files. |
| `separator_output_rolls_two_to_four` | Every resource's separator output is labelled 2-4 and the machine reserves room for 4. 1,000 rolls per resource stay within 2-4 and produce all of 2, 3 and 4. A plain number still means a fixed count, and min > max is rejected. |
| `custom_definition_with_tag_parses` | A definition using a `#c:storage_blocks/iron` tag, a display name, hex and `[r,g,b]` colours and a custom separator block parses and behaves correctly. Missing items are reported as errors. |

### Real client run ✅ (`./gradlew runClient -PscreenshotHarness`)
The harness creates a world, stages the scene and saves screenshots to `run/screenshots/`. It confirmed:
- Infused sheep render resource-coloured fleece with accent strands on the vanilla model, including dye blending (light-blue + diamond). Plain sheep are unchanged.
- All 12 wool item icons and the separator block/item render with no missing-texture pattern. The log has no model or texture warnings.
- The separator GUI works: energy bar and text, progress arrow, status line, redstone button, slots, and outputs including a bonus roll.
- JEI shows both categories (12 infusion and 13 separation recipes) with catalysts, energy and time.
- Client definitions are synced from the integrated server (12 received).

#### Generator, end to end in the real client
The harness ran `/bfc generate` in a live world:
- The command wrote 5 definitions and reloaded automatically.
- The server went from 12 to 17 loaded definitions, and all 17 synced to the client.
- JEI showed 17 infusion recipes, including the generated Bone Meal resource with auto-tinted wool.

In a live world, the pick-and-choose commands ran in sequence:
- `generate material slime` added Slime.
- `generate item minecraft:amethyst_block` added Amethyst.
- `iron_block` and `emerald_block` were refused as already covered.
- `generate hand` (holding a Honey Block) added Honey.
- `generate remove slime` removed Slime.

Each step reloaded live: 12 → 13 → 14 → 15 → 14 definitions, all synced to the client.

Earlier, also in a live world, `generate all` followed by `generate dedupe` went from 26 wool types back to 17. It removed the 9 copies of built-ins and listed the reason for each.

This run also caught and fixed a bug: tag-based definitions crashed a live `/reload`, because the empty-tag check ran before Minecraft had bound the new tags.

#### Jade integration (real client + dedicated server)
- Jade 26.3.5 loads the Resourceful Sheep plugin on both the game-test server and the client, and all 24 game tests still pass with Jade installed.
- In the client, looking at a diamond-infused sheep showed "Infused: Diamond" and "9 shearing(s) left".
- Looking at a running separator showed "Status: Processing", "Usage: 200 FE/t", its contents, Jade's energy bar and a progress bar.
- The first client run failed: Jade 26.3 rejects one provider class that does both server data and tooltip. Splitting it into separate server and client providers fixed it. The dedicated-server test alone would not have caught this.

### Not tested / known limitations
- **Real multiplayer** with two separate machines was not run. Instead:
  - Every sync path ran in the integrated server, including definitions, recipes, attachment sync and menu data.
  - The game-test server confirmed dedicated-server loading.
- **Third-party energy cables and item pipes** (Mekanism, Thermal, etc.) were not installed. Compatibility is through the standard NeoForge capabilities, which the tests exercise directly and through vanilla hoppers.
- **Modded sheep:** the infusion visuals only apply to renderers that extend the vanilla `SheepRenderer`. Shearing support requires the mod to use a `shearing/...` loot table.
- **Tag-based example definitions** (`examples/`) for tin, lead and others are guarded by `mod_loaded` and `tag_empty` conditions. With the target mods absent they are skipped, as intended. Parsing with a real tag is covered by `custom_definition_with_tag_parses`.
- **Rendering backend:** screenshots came from software Vulkan, because Xvfb offered no matching GLX visual for OpenGL. The textures and models are backend-independent.
- **Sounds:** sound playback wasn't verified, because the container has no audio device.
