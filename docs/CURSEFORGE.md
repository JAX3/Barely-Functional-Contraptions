<!-- CurseForge description: paste this whole file into the project description with the editor set to Markdown. Images load from the GitHub repository, so they show the latest pushed screenshots. -->

# Barely Functional Contraptions

![Barely Functional Contraptions](https://raw.githubusercontent.com/JAX3/Barely-Functional-Contraptions/main/docs/banner.png)

A NeoForge mod for **Minecraft 26.1, 26.2 and 26.3** about sheep and slightly questionable machinery.

**Infuse a sheep with a resource and its wool becomes that resource.** Shear it, separate the wool back into ingots, gems or mushrooms, and breed your best sheep for more. Power it all with generators that run on sheep, sunlight, mushrooms and noise.

**Found a bug?** [Report it on the bug report form](https://forms.gle/8xG9pMoQnTG6MVo1A).

![Every block in the mod on stepped rows, each with its name](https://raw.githubusercontent.com/JAX3/Barely-Functional-Contraptions/main/docs/screenshots/showcase_blocks.png)

## Sheep

- **Infusion Altar:** put a resource in the centre with 2 of its blocks and a rarity item, and the sheep beside it is infused for 100 shearings. Lambs are born infused.
- **Breeding:** every sheep has Yield, Growth and Endurance from 1 to 10, and lambs can beat their parents.
- **25 built-in sheep**, and 14 themed ones that look like their mob: a Dragon sheep with wings, a burning Blaze sheep, a Snow sheep that leaves snow behind, an Explosive sheep in a TNT fleece, a Warden sheep, and more. Each has its own advancement.

![The themed sheep, each labelled](https://raw.githubusercontent.com/JAX3/Barely-Functional-Contraptions/main/docs/screenshots/52_themed_sheep.png)

## Power

Everything runs on Forge Energy (FE).

| Tier | Generator | How it works |
|---|---|---|
| Early | **Glow Panel** | Sunlight or block light, up to 60 FE/t; a Glow Ink sheep on top powers it at night |
| Early | **Sheep Treadmill** | A sheep walks for wheat, 20 FE/t, and needs a rest now and then |
| Mid | **Blaze Sheep Furnace** | Heat from Blaze sheep standing round it, up to 260 FE/t |
| Mid | **Mycelial Generator** | Burns mushrooms and water for 200–250 FE/t, and spreads mycelium so you grow more |
| Mid | **Static Generator** | Sheep rub against Copper Combs, up to 900 FE/t; it shocks its pen if nothing takes the power |
| Mid–Late | **Tidal Basin** | Tide sheep swimming in its pool, 2,500 FE/t on average for four, swinging 1,000–4,000 with the tide (more at full moon); it overflows if nothing takes the power at high tide |
| Late | **Zero Point Module** | A beam carries a Dragon sheep between two modules, 1,000 FE/t for every block of gap |
| Late | **Thermal Reaction Chamber** | Blaze sheep on the hot side, Snow sheep on the cold side, up to about 10,000 FE/t; keep them even or it melts down or freezes |
| Late | **Echo Chamber** | Warden sheep listen to steady noise, up to 20,000 FE/t; too quiet and they sleep, too loud and the room shrieks |

**Hume Energy Cubes** store 1,000,000 FE each and join into bigger batteries when they touch.

![Two Zero Point Energy Modules joined by a beam coloured by stained glass](https://raw.githubusercontent.com/JAX3/Barely-Functional-Contraptions/main/docs/screenshots/34_zero_point_coloured_beam.png)

## Machines

- **Mechanical Separator:** turns resource wool back into its resource.
- **Automatic Shears:** shear every sheep in front of them.
- **Wool Packer:** presses 9 wool into a bale worth 12 in the separator.
- **Snow Sheep Chiller:** freezes water into Ice using Snow sheep, no power needed.
- **Grass Seeder:** keeps the pen green so sheared sheep regrow faster.
- **Fleece Trawler:** Tide sheep power a winch that fishes up resources with a wool lure.
- **Fluid Reservoir:** a bucket of water a second from an infinite source.
- **Sheep Attractor:** clips onto a machine and calls its sheep back when they wander.

## Logistics and storage

- **Cables and pipes** for energy, fluids and items. The wrench sets each pipe side to Normal, Pull, Push or Off, and each side has a filter.
- **Energy Meter** and **Fluid Tanks** (tanks join when they touch).
- **Wool-Lined Crates** hold 2,048 of one item and grow when you pack bales in. A **Crate Controller** joins them into one store.
- **Herd Counter** puts a count of your sheep on a comparator.
- **Machine Status Panel** shows every linked machine's status on one wall screen.

![A Machine Status Panel showing a Wool Packer working, a Grass Seeder out of fuel in red, a Hume Energy Cube and a Herd Counter](https://raw.githubusercontent.com/JAX3/Barely-Functional-Contraptions/main/docs/screenshots/110_status_panel_close.png)

## Getting started

Every contraption is built from **Blue Steel** (an Iron Ingot crafted with any wool) around a **Functional Machine Block**. Craft the **Contraptions Manual**, a book with a Functional Machine Block, for the in-game guide: every machine, sorted by tab, plus every recipe read straight from the game.

![The Contraptions Manual on its Power tab, with the Glow Panels chapter open](https://raw.githubusercontent.com/JAX3/Barely-Functional-Contraptions/main/docs/screenshots/83_guide_power_tab.png)

## Make it your own

- **Config:** two files (gameplay, and looks and sounds), editable in game.
- **Data packs:** add a sheep with a single JSON file. Furnace heat sources and separator recipes are data too.
- **Modpacks:** `/bfc generate` makes a sheep for every ore and material in the pack. KubeJS, Create and other mods' recipes can use resource wool.
- **Resource packs** can retexture any wool and translate the manual.
- **JEI and Jade** show recipes and machine status, but they're optional.

---

Requires NeoForge 26.1, 26.2 or 26.3 (download the jar for your Minecraft version) and Java 25. The full guide is in [docs/REFERENCE.md](https://github.com/JAX3/Barely-Functional-Contraptions/blob/main/docs/REFERENCE.md), and test results are in [TESTING.md](https://github.com/JAX3/Barely-Functional-Contraptions/blob/main/TESTING.md). MIT licensed. Source code: [GitHub](https://github.com/JAX3/Barely-Functional-Contraptions).

Automated test provided by Claude
