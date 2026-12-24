# Barely Functional Contraptions

![Barely Functional Contraptions](docs/banner.png)

A NeoForge mod for **Minecraft 26.1, 26.2 and 26.3** about sheep and slightly questionable machinery.

**Found a bug?** [Report it on the bug report form](https://forms.gle/8xG9pMoQnTG6MVo1A).

**Infuse a sheep with an ingot, a gem or a block at the Infusion Altar and its wool takes on that resource.** Shear it for resource wool, and turn the wool back into the resource in a **Mechanical Separator**. Breed your best sheep to raise their Yield, Growth and Endurance. Every sheep is infused at a powered **Infusion Altar**: the resource, two of its blocks and an item for its rarity. The legendary Wither, Dragon and Warden sheep take more.

Everything runs on Forge Energy. You can make it from mushrooms in **Mycelial Generators**, from sunlight on **Glow Panels**, from Blaze sheep warming a **Blaze Sheep Furnace**, or from sheep walking a treadmill. Store it in **Hume Energy Cubes** and move it, along with fluids and items, through cables and pipes. **Automatic Shears**, **Wool Packers** and hoppers can run a whole farm without you.

### Make it your own

- **Config:** two config files (gameplay, and looks and sounds), editable in game from *Mods → Barely Functional Contraptions → Config*. Power rates, buffers, main timings and chances can be changed, and a world can have its own copy.
- **Data packs:**
  - **Add sheep:** a new sheep needs only a JSON file. It sets the feeding item, the colours, the separator's outputs, its tier and altar catalysts, and extra looks such as wings, extra heads, glowing or a bigger size.
  - **More data:** furnace heat sources and boost items, and separator recipes are data too.
  - **For other mods:** the `resource_wool` ingredient lets KubeJS, Create and other mods' recipes use resource wool.
- **Modpacks:** `/bfc generate` makes a sheep for every ore and material in the modpack.
- **Resource packs:** they can retexture any wool and rewrite or translate the in-game manual.
- **Optional mods:** JEI and Jade show every recipe and machine status, and GuideME turns the manual into a guide with 3D diagrams of every machine, but the mod runs without them.

### Blue Steel

Every contraption is built from **Blue Steel**: an Iron Ingot crafted with any wool. The mod's recipes take it wherever they'd take an Iron Ingot, and a Block of Blue Steel wherever they'd take a Block of Iron, so your wool has somewhere to go from the very first machine.

## The Contraptions Manual

Craft a book with a Functional Machine Block for the in-game guide: **Power**, **Logistics**, **Production** and **Utility** tabs, plus a **Recipes** tab read from the game itself.

| Power | Production |
|---|---|
| ![The Contraptions Manual on its Power tab, with the Glow Panels chapter open](docs/screenshots/83_guide_power_tab.png) | ![The Production tab: Infusing Sheep, Themed Sheep, Infusion Altar, Breeding Sheep, Wool Machines and Fluid Reservoir](docs/screenshots/84_guide_production_tab.png) |

![Every block in the mod on stepped rows, each with its name](docs/screenshots/showcase_blocks.png)

Every machine needs sheep, and every one barely works: each has one quirk, in *italics* below. The full details are in [docs/REFERENCE.md](docs/REFERENCE.md).

## Power

- **Glow Panel:** up to 60 FE/t from sunlight, or 40 FE/t from a Glow Ink sheep standing on it; *it gathers dust until rain or a Brush cleans it*.
- **Sheep Treadmill:** a sheep walks the belt for wheat and makes 20 FE/t; *it tires after 2 minutes and rests*.
- **Blaze Sheep Furnace:** 80–260 FE/t from the heat of Blaze sheep standing round it; *their sparks can set wood and wool alight*.
- **Mycelial Generator:** burns mushrooms or Mushroom Wool and water for 200–250 FE/t; *it spreads mycelium, which sheared Mushroom sheep graze*.
- **Static Generator:** sheep rubbing Copper Combs make 100 FE/t each, up to 600; *the combs oxidise, and a full dome shocks things nearby*.
- **Tidal Basin:** Tide sheep swimming in its pool make 625 FE/t each on average, rising and falling with the tide and the moon (1,000–4,000 for four); *full at high tide, it overflows round its pool*.
- **Zero Point Module:** two facing modules shuttle a Dragon sheep along their beam for 1,000 FE/t per block of gap; *the beam burns anything else*.
- **Thermal Reaction Chamber:** Blaze and Snow sheep in balance make up to about 10,100 FE/t; *uneven herds melt it down or freeze it*.
- **Echo Chamber:** Warden sheep turn steady noise into up to 20,000 FE/t; *too quiet and they sleep, too loud and it shrieks*.
- **Hume Field Generator:** a random 0–800 FE/t each second, up to 600–1,200 tuned by Sculk sheep; *it has no buffer, so what its neighbours can't take is lost*.
- **Energy Sheep:** drains Hume Energy Cubes and charges machines and players' items wirelessly, glowing as brightly as its charge.

| | |
|---|---|
| ![Glow Panels in the sun](docs/screenshots/55_glow_panels.png) | ![A Static Generator with sheep rubbing its Copper Combs](docs/screenshots/107_static_generator.png) |
| ![A Thermal Reaction Chamber between its Blaze and Snow sheep pens](docs/screenshots/105_thermal_reaction_chamber.png) | ![A Hume Field Generator pulsing](docs/screenshots/hume_field_pulse.png) |

## Logistics

- **Hume Energy Cube:** holds 1,000,000 FE; touching cubes join into one battery, and a broken cube keeps its charge.
- **Energy Cable and Energy Meter:** cables carry 100,000 FE/t, and the meter shows the FE/t passing through it on a comparator.
- **Fluid Tank and pipes:** tanks hold 16 buckets and join when touching; Fluid and Item Pipes have per-side modes and filters set with the wrench.
- **Wool Packer:** presses 9 resource wool into a Wool Bale worth 12 in the separator; *now and then it packs one loose and loses a wool*.
- **Wool-Lined Crate:** stores 2,048 of one item, more with Wool Bales; *overfill it and it bursts, unless strapped*.
- **Crate Controller:** links up to 64 crates into one store for pipes and hoppers, with a window to see and lock every crate.
- **Wool Sack:** carries one sheep with its infusion and stats; *carry it too long and its wool splits the sack*.

## Production

- **Infusion Altar:** infuses a sheep with a resource, two of its blocks and a rarity item, and grows resource wool; *now and then a ritual fizzles*.
- **Wild sheep:** Wood sheep turn up among forest sheep, and Stone sheep wander cave floors, already infused.
- **Themed sheep:** sixteen resources make little mob sheep, from Dragon wings to the Explosive sheep's TNT fleece.
- **Magnet Sheep:** a red and blue magnet that pulls loose items into its fleece for shears to collect; *when full its poles flip and it throws them all back out*.
- **Glitch Sheep:** jumps about, flashes missing textures and blinks out and back, its fleece settling on the wool of a sheep near it; *a Herd Counter that counts it pins it in place*.
- **Breeding:** lambs inherit Yield, Growth and Endurance, so breeding your best sheep raises a line toward 10.
- **Mechanical Separator:** turns resource wool back into 2–4 of its resource (1 of a whole item, like a Compass) and string; *it jams when you switch wools*.
- **Automatic Shears:** shear every sheep in front of them for 2,000 FE each; *now and then they nick a sheep*.
- **Snow Sheep Chiller:** Snow sheep freeze water into Ice with no power; *left full, it frosts over*.
- **Grass Seeder:** keeps a pen green so sheared sheep regrow four times sooner; *left running, it overgrows*.
- **Fleece Trawler:** Tide sheep power a winch that fishes up the resource of its wool lure; *its net tangles*.
- **Implosion Chamber:** Explosive sheep's blasts crack Cobblestone into Gravel and Gravel into Sand; *now and then a blast spills some onto the floor, unless a hopper is under it*.
- **Fluid Reservoir:** draws a bucket of water a second from an infinite source.

| | |
|---|---|
| ![All 25 built-in sheep](docs/screenshots/showcase_sheep.png) | ![The Infusion Altar infusing a sheep](docs/screenshots/94_altar_infusing.png) |
| ![The Implosion Chamber with Explosive sheep](docs/screenshots/117_implosion_chamber.png) | ![A Crate Controller in a wall of crates](docs/screenshots/112_crate_controller_linked.png) |

## Utility

- **Sheep Attractor:** a half-slab that clips onto a sheep machine so it calls its wandering sheep back.
- **Herd Counter:** counts the sheep in a pen onto a comparator; *now and then it miscounts*.
- **Machine Status Panel:** a wall screen showing up to 36 linked machines' status, with a comparator for problems.
- **Upgrade cards:** Speed, Efficiency, Capacity, Range, Yield and Muffler, two to a machine.
- **I/O panel:** a tab on every processing machine's and item-holding generator's window sets each side to Input/Output, Input, Output or Off for hoppers and pipes.
- **Barely Functional Wrench:** links machines and crates, sets pipe sides, and picks up any contraption with its contents.

---

Requires NeoForge 26.1, 26.2 or 26.3 (download the jar for your Minecraft version) and Java 25; JEI, Jade and GuideME are optional. The full guide to every block, setting and data-pack format is in [docs/REFERENCE.md](docs/REFERENCE.md). Test results are in [TESTING.md](TESTING.md). Report bugs on the [bug report form](https://forms.gle/8xG9pMoQnTG6MVo1A). MIT licensed.

Automated test provided by Claude
