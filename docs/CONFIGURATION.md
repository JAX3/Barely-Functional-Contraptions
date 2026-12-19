# Barely Functional Contraptions: configuration

Written by `tools/config_docs.py` from `ModConfigs.java`; don't edit by hand.

The mod has two config files, both editable in game from *Mods → Barely Functional Contraptions → Config*:

| File | Where | What |
|---|---|---|
| `barelyfunctionalcontraptions-synced.toml` | `config/` (on 26.3 a copy in `<world>/syncedconfig/` overrides it for that world; on 26.1 and 26.2 it's in `<world>/serverconfig/`) | Gameplay and balance. Synced to every client on join, so windows and JEI show the server's numbers. |
| `barelyfunctionalcontraptions-client.toml` | `config/` | Looks and sounds, for each player. |

NeoForge reloads a file when it's saved, and the values are read live, so no restart is needed (JEI shows the values from when you joined: rejoin to refresh it). Out-of-range values are put back to the default, with a warning in the log. Copies with every option at its default: [synced](barelyfunctionalcontraptions-synced.toml), [client](barelyfunctionalcontraptions-client.toml).

**Older config files** (`-sheep-synced`, `-mycelial-synced`, `-sheep-client` and `-mycelial-client`) are read once: every setting the two files above still have is copied out of them, and the old files are renamed to `<name>.migrated`. Rarely changed numbers are fixed values rather than options; they're listed in `config/Tuning.java`.

## `barelyfunctionalcontraptions-synced.toml`

### Sheep Infusion (`[sheep]`)

Resource infusion of sheep. Per-resource settings live in data/<namespace>/barelyfunctionalcontraptions/sheep_resources/*.json

| Option | In game | Default | What it does |
|---|---|---|---|
| `feedingEnabled` | Infuse by Feeding | `true` | Allow players to infuse sheep by right-clicking them with a resource. |
| `allowBabies` | Allow Infusing Lambs | `false` | Allow lambs to be infused (their wool is only dropped once grown). |
| `breedingKeepsInfusion` | Lambs Inherit Infusion | `true` | Lambs bred from infused sheep are born infused with a parent's resource, with a full set of shearings. Two parents with different resources pass on one of the two at random. |
| `breedingNeedsBothParents` | Needs Both Parents Infused | `false` | Only pass the infusion on when both parents are infused (otherwise one infused parent is enough). |
| `allowReplacingInfusion` | Allow Replacing an Infusion | `false` | Allow feeding a different resource to an already-infused sheep, replacing the old infusion (the old one is lost). |
| `infusionConsumedByShearing` | Shearing Uses Infusion | `true` | If true, each shearing uses up one 'use' of the infusion; when none remain the sheep returns to normal. If false, infusions are PERMANENT (turns sheep into an unlimited generator - not recommended for survival packs). |
| `infusionUsesOverride` | Shearings per Infusion | `100` | Shearings every infusion lasts, for every wool type (built-in, generated and data-pack ones). -1 uses each resource definition's own 'infusion_uses' (9 for blocks, 1 for gems...). The multiplier below still applies. Range -1 to 1000000. |
| `killDropsEnabled` | Kills Drop Resource Wool | `true` | Killing an infused sheep that still has its wool drops its resource wool and the resource itself, a little more than shearing it. |

### Wild Wood and Stone Sheep (`[natural_spawns]`)

Wood and Stone sheep found in the wild, already infused for their full shearings.

| Option | In game | Default | What it does |
|---|---|---|---|
| `woodSheepChance` | Forest Wood Sheep (0-1) | `0.2` | Chance (0-1) that a sheep spawning naturally in a forest or taiga (biome tag barelyfunctionalcontraptions:wood_sheep_spawn_in) is a Wood sheep. 0 = never. Range 0.0 to 1.0. |
| `caveSheepSeconds` | Stone Sheep Every (s) | `30` | Every this many seconds each player gets one try at Stone sheep appearing on a stone cave floor 24 to 48 blocks away (biome tag barelyfunctionalcontraptions:stone_sheep_spawn_in). 0 = never. Range 0 to 3600. |
| `caveSheepMaxNearby` | Most Stone Sheep Nearby | `3` | No more Stone sheep appear where this many are already within 48 blocks. Range 1 to 32. |

### Sheep Attractors (`[sheep_attraction]`)

Sheep attraction: a Blaze Sheep Furnace, Snow Sheep Chiller, Thermal Reaction Chamber, Echo Chamber or Static Generator with a Sheep Attractor fitted calls its sheep back into its working area when one wanders a little way out

| Option | In game | Default | What it does |
|---|---|---|---|
| `range` | Call-Back Range (blocks) | `4` | How far outside the working area, in blocks, a sheep is still called back. The area outline shows it faintly. Range 0 to 16. |

### Mechanical Separator (`[separator]`)

Mechanical Separator machine

| Option | In game | Default | What it does |
|---|---|---|---|
| `energyCapacity` | Energy Buffer (FE) | `100000` | Internal FE buffer size. Range 1 to 2147483647. |
| `maxEnergyInput` | Max Energy Input (FE/t) | `1000` | Maximum FE accepted per tick (per insertion call). Range 1 to 2147483647. |
| `defaultEnergyCost` | Default Energy (FE) | `20000` | Total FE to separate one wool when a resource/recipe does not specify 'energy_cost'. Range 0 to 2147483647. |
| `primaryOutputMultiplier` | Resource Output Multiplier | `1.0` | Multiplier on the primary (resource) output. Fractions are applied as a chance for one extra item. Range 0.0 to 64.0. |
| `energyCostMultiplier` | Energy Cost Multiplier | `1.0` | Efficiency multiplier on total energy cost. 0.5 = half the FE per operation. Range 0.0 to 100.0. |
| `processingSpeedMultiplier` | Speed Multiplier | `2.0` | Speed multiplier. 2.0 = operations take half as many ticks as each wool's processing_ticks (total energy is unchanged). Range 0.01 to 100.0. |
| `jamChance` | Jam Chance (0-1) | `0.1` | Chance (0-1) that the separator jams when it starts on a different wool from the last one: lint from the old wool clogs it. 0 = it never jams. Range 0.0 to 1.0. |
| `pipesTakeOutputsFromAnySide` | Pipes Pull From Any Side | `true` | Whether pipes (and other mods' item handlers) may take outputs from its input sides too, like the Automatic Shears: how those sides start in its I/O panel (Input/Output, or Input when off). A side set in the panel keeps its setting. |

### Creative Generator (`[creative_generator]`)

Creative Generator (creative-only infinite FE source for testing)

| Option | In game | Default | What it does |
|---|---|---|---|
| `creativeGeneratorOutput` | Output to Each Side (FE/t) | `1000000` | FE pushed into each adjacent energy receiver per tick (receivers still apply their own input limits). 0 disables pushing. Range 0 to 2147483647. |

### Glow Panel (`[glow_panel]`)

Glow Panel (makes FE from sunlight, or from block light or a Glow Ink sheep over it)

| Option | In game | Default | What it does |
|---|---|---|---|
| `sunRate` | Full Sunlight (FE/t) | `60` | FE/t in full sunlight. Scales down with the sky light (time of day, weather, shade). Range 0 to 1000000. |
| `lightRate` | Block Light 15 (FE/t) | `40` | FE/t under block light 15 (glowstone, or a Glow Ink sheep over it). Scales with the light level; the panel uses whichever of sun or block light gives more. Range 0 to 1000000. |
| `dustMinutes` | Fully Dusty After (min) | `30` | Minutes for a panel to gather a full coat of dust. Rain on it washes it clean, and so does a Brush. 0 = no dust. Range 0 to 100000. |

### Hume Field Generator (`[hume_field_generator]`)

Hume Field Generator (late game, 2x2x3). Every ticksPerRoll ticks its field rolls a random amount of FE per tick and pushes that much each tick straight into whatever touches it. It has no buffer: whatever isn't taken that tick is lost. Sculk sheep near it tune the field: with none it rolls between untunedMin and untunedMax, and each Sculk sheep raises the low end by minPerSheep and the high end by maxPerSheep. Every pulseInterval ticks its field pulses (just for show).

| Option | In game | Default | What it does |
|---|---|---|---|
| `untunedMin` | Least Untuned (FE/t) | `0` | Least FE it makes in a tick with no Sculk sheep. Range 0 to 1000000. |
| `untunedMax` | Most Untuned (FE/t) | `800` | Most FE it makes in a tick with no Sculk sheep (if it's below untunedMin, the two are swapped). Range 0 to 1000000. |
| `minPerSheep` | Low End per Sheep (FE/t) | `150` | How much each Sculk sheep raises the least it makes in a tick (FE/t). Range 0 to 1000000. |
| `maxPerSheep` | High End per Sheep (FE/t) | `100` | How much each Sculk sheep raises the most it makes in a tick (FE/t). Raising the low end more than the high end steadies it. Range 0 to 1000000. |
| `ticksPerRoll` | Reroll Output Every (ticks) | `20` | Ticks each random amount lasts before its field rolls a new one (20 = a second; 1 = a new one every tick). Range 1 to 72000. |
| `pulseInterval` | Pulse Every (ticks) | `100` | Ticks between its field's pulses, a burst of sparks and a hum (20 = a second). 0: it never pulses. Range 0 to 72000. |
| `maxSculkSheep` | Most Sculk Sheep Counted | `4` | Most Sculk sheep that count. 0: sheep don't tune it. Range 0 to 16. |

### Sheep Stats (`[sheep_stats]`)

Sheep stats from breeding: Yield, Growth and Endurance, each 1 (wild) to maxStat. A lamb gets its parents' average, with a chance of one more.

| Option | In game | Default | What it does |
|---|---|---|---|
| `enabled` | Bred Stats Work | `true` | Whether bred stats are passed on and have any effect. Off: every sheep acts like a wild one (stats already bred are kept). |
| `maxStat` | Highest Stat | `10` | Highest a stat can reach. Range 1 to 100. |
| `increaseChance` | Stat Goes Up (0-1) | `0.25` | Chance (0-1) that each of a lamb's stats comes out one higher than its parents' average. Range 0.0 to 1.0. |
| `decreaseChance` | Stat Goes Down (0-1) | `0.05` | Chance (0-1) that each of a lamb's stats comes out one lower than its parents' average. Range 0.0 to 1.0. |
| `yieldPerPoint` | Yield: Extra Wool per Point | `0.15` | Yield: extra wool per shearing for each point above 1, as a share of the normal amount. 0.15 = Yield 10 shears 2.35 times as much (fractions are a chance of one more). Range 0.0 to 10.0. |
| `growthPerPoint` | Growth: Regrow per Point | `0.01` | Growth: chance per second, for each point above 1, that a sheared sheep regrows its wool on its own without eating grass. 0.01 = Growth 10 regrows in about 11 seconds on average. Range 0.0 to 1.0. |
| `endurancePerPoint` | Endurance: Uses per Point | `0.1` | Endurance: extra shearings an infusion lasts for each point above 1, as a share of its normal uses. 0.1 = Endurance 10 lasts 1.9 times as long. Range 0.0 to 10.0. |

### Infusion Altar (`[infusion_altar]`)

Infusion Altar (FE-powered; infuses the sheep beside it, with catalysts for the higher tiers; each resource's tier and catalysts are in its definition's 'altar' block)

| Option | In game | Default | What it does |
|---|---|---|---|
| `handFeedingMaxTier` | Hand Feeding Up to Tier | `0` | The highest tier of sheep that can still be fed by hand; everything above it is infused at an Infusion Altar. Most sheep are tier 1; the Wither, Dragon and Warden sheep are tier 2. 0 = every sheep needs the altar (the default). 1 = tier 1 sheep can be fed by hand again, as before. 3 = every sheep can be fed by hand. Range 0 to 3. |
| `baseEnergy` | Tier 1 Energy (FE) | `20000` | FE a tier 1 infusion takes at the altar, when its definition doesn't say. Range 0 to 2147483647. |
| `highTierEnergy` | Tier 2+ Energy (FE) | `200000` | FE a tier 2 or 3 infusion takes, when its definition doesn't say. Range 0 to 2147483647. |
| `ticks` | Time per Infusion (ticks) | `50` | Ticks one infusion takes at the altar (the energy is spread over them). Range 1 to 72000. |
| `fizzleChance` | Fizzle Chance (0-1) | `0.1` | Chance (0-1) that a finished infusion fizzles instead of taking: one of its catalysts is used up, the resource isn't, the sheep isn't infused, and progress falls back to half. 0 = it never fizzles. Range 0.0 to 1.0. |

### Wool Packer and Bales (`[wool_packer]`)

Wool Packer (FE-powered; presses 9 of the same resource wool into a Wool Bale) and Wool Bales in the Mechanical Separator

| Option | In game | Default | What it does |
|---|---|---|---|
| `energyPerBale` | Energy per Bale (FE) | `1000` | FE to press one bale. 0 = the packer needs no power. Range 0 to 2147483647. |
| `ticksPerBale` | Time per Bale (ticks) | `20` | Ticks to press one bale (20 = one second). Range 1 to 72000. |
| `looseChance` | Loose Bale Chance (0-1) | `0.05` | Chance (0-1) that a bale is packed loose: one more wool goes into it and puffs away as fluff (only when there are 10 or more wool in). 0 = it never packs loose. Range 0.0 to 1.0. |
| `baleYield` | Bale Yield (wools' worth) | `12.0` | What separating one bale gives, in pieces of wool's worth of outputs. One bale holds 9 wool, so above 9 is the reward for baling: 12 = a third more of every output. Counts are capped at a stack so a bale never jams the separator. Range 1.0 to 64.0. |

### Blaze Sheep Furnace (`[blaze_furnace]`)

Blaze Sheep Furnace (makes FE from the heat of Blaze sheep in the area around and above it; heat sources are data-driven, see furnace_heat)

| Option | In game | Default | What it does |
|---|---|---|---|
| `radius` | Heating Radius (blocks) | `2` | How far out the heating area reaches from the furnace, in blocks: 1 = the 3x3 columns around it, 2 = 5x5 (default), and so on. It always covers the furnace's own level and the block above. The area outline follows it. Range 0 to 8. |
| `maxHeatSources` | Most Blaze Sheep Counted | `4` | Most heat sources (sheep) one furnace counts; the hottest are used. Range 1 to 64. |
| `fireChance` | Fire Chance (0-1) | `0.02` | Chance (0-1), every half second while Blaze sheep heat it, that a spark lights a fire beside a flammable block (wood, wool, leaves...) near it. 0 = it never does. Keep it in stone. Range 0.0 to 1.0. |

### Sheep Treadmill (`[sheep_treadmill]`)

Sheep Treadmill (a sheep walks its belt for wheat and makes FE)

| Option | In game | Default | What it does |
|---|---|---|---|
| `power` | Power While Walking (FE/t) | `20` | FE/t while a sheep walks it, before the bonuses below. Range 0 to 1000000. |
| `ticksPerWheat` | Walking per Wheat (ticks) | `600` | Ticks of walking one Wheat feeds (600 = 30 seconds). A Hay Bale feeds nine times as long. Range 1 to 72000. |
| `walkTicks` | Walk Before Tiring (ticks) | `2400` | Ticks a sheep walks before it's worn out and needs a rest (2400 = 2 minutes), for a sheep with 1 Endurance. Range 1 to 720000. |
| `restTicks` | Rest Time (ticks) | `600` | Ticks a worn-out sheep rests before it will walk again (600 = 30 seconds). Range 0 to 720000. |

### Thermal Reaction Chamber (`[thermal_reaction_chamber]`)

Thermal Reaction Chamber (late-game generator: Blaze sheep against its hot side, Snow sheep against its cold side, water through the middle)

| Option | In game | Default | What it does |
|---|---|---|---|
| `powerPerPair` | Power per Sheep Pair (FE/t) | `2500` | FE/t from the first pair (a Blaze sheep matched by a Snow sheep). Each pair after it adds less, see falloff. Range 0 to 1000000. |
| `maxPairs` | Most Pairs Counted | `6` | Most pairs one chamber counts. Range 1 to 64. |
| `waterPerTick` | Water Used (mB/t) | `250` | mB of water it uses each tick while it reacts. Without water it stops and vents scalding steam out of its front. Range 0 to 100000. |
| `unstableTicks` | Meltdown After (ticks) | `600` | Ticks it can run hot or cold before it melts down or freezes solid (600 = 30 seconds). Running balanced counts it back down. Range 20 to 72000. |
| `meltdownExplodes` | Meltdowns Explode | `true` | Whether a meltdown explodes. If false it only singes the hot side's sheep and shuts down until it cools. |
| `meltdownPower` | Meltdown Explosion Size | `4.0` | Size of the meltdown explosion (TNT is 4). Range 0.0 to 16.0. |
| `fatigueTicks` | Sheep Fleece Lasts (ticks) | `72000` | Ticks a sheep can react before its fleece is spent and it must be re-infused (72000 = an hour). 0 = never. Range 0 to 2147483647. |
| `hotSources` | Hot Sheep Resources | `["barelyfunctionalcontraptions:blaze"]` | Sheep resources whose sheep heat its hot side (with their fleece on). |
| `coldSources` | Cold Sheep Resources | `["barelyfunctionalcontraptions:snow"]` | Sheep resources whose sheep chill its cold side (with their fleece on). |

### Echo Chamber (`[echo_chamber]`)

Echo Chamber (late-game generator, 3x3x3: Warden sheep in front of its dish turn the vibrations they hear into power)

| Option | In game | Default | What it does |
|---|---|---|---|
| `powerPerSheep` | Power per Sheep (FE/t) | `8000` | FE/t from the first Warden sheep, with the noise in the sweet spot and perfectly steady. Each sheep after it adds less, see falloff. Range 0 to 1000000. |
| `maxSheep` | Most Warden Sheep Counted | `4` | Most Warden sheep one chamber counts. Range 1 to 64. |
| `quietBelow` | Too Quiet Below (noise level) | `5` | Noise levels below this are too quiet: the output falls away towards nothing in silence. Range 1 to 15. |
| `loudAbove` | Too Loud Above (noise level) | `10` | Noise levels above this are too loud: the output falls by a fifth for each level over, to nothing five levels above. Range 1 to 15. |
| `sleepTicks` | Sleeps After (ticks) | `600` | Ticks of noise below the sweet spot before its Warden sheep fall asleep and it stops (600 = 30 seconds). Back in the sweet spot, the drowsiness wears off twice as fast. Range 20 to 72000. |
| `wakeTicks` | Settling After Waking (ticks) | `100` | Ticks the Warden sheep take to settle after the noise wakes them, making nothing (100 = 5 seconds). Range 0 to 6000. |
| `shriekTicks` | Shrieks After (ticks) | `200` | Ticks of noise above the sweet spot before the room shrieks (200 = 10 seconds). Below it, the shriek meter drains again. Range 20 to 72000. |
| `shriekCooldown` | Shriek Cooldown (ticks) | `1200` | Ticks it stops for after it shrieks (1200 = a minute). Range 0 to 72000. |
| `shriekRadius` | Darkness Range (blocks) | `16` | How far from its dish players get Darkness when it shrieks, in blocks. 0 = no Darkness. Range 0 to 64. |
| `sources` | Listening Sheep Resources | `["barelyfunctionalcontraptions:warden"]` | Sheep resources whose sheep listen for it (with their fleece on). |

### Static Generator (`[static_generator]`)

Static Generator (mid-game generator: sheep rubbing against Copper Combs in its pen build static, which its dome arcs into power)

| Option | In game | Default | What it does |
|---|---|---|---|
| `powerPerSheep` | Power per Sheep (FE/t) | `100` | FE/t of charge from a sheep against a fresh comb, unless sheepPower lists its resource: six plain sheep make 600 FE/t. Range 0 to 1000000. |
| `maxSheep` | Most Sheep Counted | `6` | Most sheep one generator counts. Range 1 to 64. |
| `sheepPower` | Power by Sheep Resource | `["barelyfunctionalcontraptions:copper=150", "barelyfuncti…` | FE/t of charge from sheep of particular resources, as "resource=power". |
| `shockStrength` | Shock Strength | `1.2` | How hard a shock knocks things back. Range 0.0 to 10.0. |
| `wearTicks` | Comb Oxidises Every (ticks) | `24000` | Ticks a comb can be worked before it oxidises a stage (24000 = 20 minutes). Waxed combs don't age. Range 1 to 2147483647. |

### Machine Status Panel (`[status_panel]`)

Machine Status Panel (a wall screen showing how the machines linked to it with the Barely Functional Wrench are doing)

| Option | In game | Default | What it does |
|---|---|---|---|
| `range` | Link Range (blocks) | `200` | How far from the panel a machine can be, in blocks. Range 1 to 356. |

### Wool-Lined Crate (`[crate]`)

Wool-Lined Crate (holds lots of one kind of item and shows it on its front; bulges when nearly full, and may burst)

| Option | In game | Default | What it does |
|---|---|---|---|
| `stacks` | Stacks Held | `32` | Stacks of its item a crate holds (32 = 2,048 of an item that stacks to 64). Range 1 to 1024. |
| `bursting` | Full Crates Can Burst | `true` | Whether a full crate pushed for more can burst. |

### Fleece Trawler (`[fleece_trawler]`)

Fleece Trawler (fishes the pool in front of it, powered by Tide sheep swimming in it)

| Option | In game | Default | What it does |
|---|---|---|---|
| `haulTicks` | Time per Haul (ticks) | `600` | Ticks one haul takes with one Tide sheep in a full-size pool (600 = 30 seconds); more sheep, a bigger pool, ocean or river water and rain make it quicker. Range 20 to 72000. |
| `lureChance` | Lure Catch Chance (0-1) | `0.3` | Chance a haul with resource wool in its lure slot brings up that resource instead of fish. Range 0.0 to 1.0. |
| `tangleChance` | Net Tangle Chance (0-1) | `0.04` | Chance a haul tangles its net (it stops until it's cut free with shears). Range 0.0 to 1.0. |

### Tidal Basin (`[tidal_basin]`)

Tidal Basin (makes FE from a tide that Tide sheep swimming in the pool in front of it raise; high at noon and midnight)

| Option | In game | Default | What it does |
|---|---|---|---|
| `meanPerSheep` | Average per Sheep (FE/t) | `625` | Average FE/t for each Tide sheep swimming in a full-size pool (up to 4 count). A smaller pool makes less, down to half at the least it needs. Range 0 to 1000000. |
| `swingPerSheep` | Tide Swing per Sheep (FE/t) | `375` | FE/t the tide swings either side of the average, for each sheep: added at high tide, taken off at low tide. A full moon makes the swing 1.5 times this, a new moon half. Range 0 to 1000000. |
| `overflowSeconds` | Overflow Every (s, 0 = never) | `30` | Seconds between the water sources it spills round its pool while it overflows (near high tide with its buffer full). 0 = it never overflows. Range 0 to 3600. |

### Implosion Chamber (`[implosion_chamber]`)

Implosion Chamber (cracks cobblestone into gravel and gravel into sand with the blasts of Explosive sheep in its pen)

| Option | In game | Default | What it does |
|---|---|---|---|
| `sparkInterval` | Spark Every (ticks) | `100` | Ticks between the sparks it lights an Explosive sheep's fuse with (100 = 5 seconds). Range 20 to 12000. |
| `sparkEnergy` | Energy per Spark (FE) | `1000` | FE each spark takes. 0 = runs without power. Range 0 to 1000000. |
| `batch` | Items Cracked per Blast | `8` | Items one blast cracks a step: cobblestone into gravel, and gravel into sand. Range 1 to 64. |
| `spillChance` | Spill Chance (0-1) | `0.25` | Chance (0-1) that a blast spills some of what it cracked onto the floor of its pen. Nothing spills while a hopper or pipe is right under it. 0 = it never spills. Range 0.0 to 1.0. |
| `explosiveRegrowSeconds` | Sheep Regrow Time (s) | `20` | About how many seconds a popped (or sheared) Explosive sheep takes to regrow its wool on its own, without grass. 0 = only by grazing, like any sheep. Range 0 to 3600. |

### Energy Sheep (`[energy_sheep]`)

Energy sheep (infused with a Hume Energy Cube: drains cubes near it and charges machines and powered tools round it, wirelessly)

| Option | In game | Default | What it does |
|---|---|---|---|
| `capacity` | Fleece Charge (FE) | `100000` | FE its fleece holds. Range 1 to 100000000. |
| `chargePerTick` | Charging Rate (FE/t) | `2000` | Most FE a tick it shares out, between everything it charges. Range 0 to 1000000. |

### Magnet Sheep (`[magnet_sheep]`)

Magnet sheep (infused with a Lodestone: pulls loose items round it into its fleece; shearing empties it)

| Option | In game | Default | What it does |
|---|---|---|---|
| `radius` | Pull Range (blocks) | `4` | How far from it the loose items it pulls in can be, in blocks. Range 1 to 8. |
| `flipChance` | Pole Flip Chance (0-1) | `0.05` | Chance (0-1) its poles flip anyway, throwing out what it holds, each time it pulls something in. 0 = only when full. Range 0.0 to 1.0. |
| `pullsPlayerDrops` | Pulls Items Players Threw | `true` | Whether it pulls in items a player threw (once they can be picked up). False keeps it off players' drops on servers. |

### Glitch Sheep (`[glitch_sheep]`)

Glitch sheep (infused with an Ender Pearl: blinks out and back in somewhere near, its fleece settling on the wool of a resource sheep round it)

| Option | In game | Default | What it does |
|---|---|---|---|
| `jumpRadius` | Jump Range (blocks) | `8` | How far from where it vanished it can come back, in blocks. Fences and walls don't stop it. Range 1 to 16. |
| `countersObserve` | Herd Counters Observe It | `true` | Whether a Herd Counter observes the sheep in its area: an observed Glitch sheep doesn't blink, and its fleece stays as it is. |

### Crate Controller (`[crate_controller]`)

Crate Controller (links Wool-Lined Crates into one store: crates touching it join by themselves, others with the wrench)

| Option | In game | Default | What it does |
|---|---|---|---|
| `range` | Wrench Link Range (blocks) | `200` | How far from the controller a crate linked with the wrench can be, in blocks. Range 1 to 356. |
| `maxCrates` | Most Crates per Controller | `64` | Most crates one controller's store holds. Range 1 to 1024. |

### Upgrades (`[upgrades]`)

Upgrade cards: two slots in the Mechanical Separator, Wool Packer, Powered Furnace, Infusion Altar, Automatic Shears and Snow Sheep Chiller. Speed and Efficiency multiply a job's time and its total FE; Capacity the energy buffer; Range grows the working area; Yield adds to a separation's outputs; Muffler silences a machine.

| Option | In game | Default | What it does |
|---|---|---|---|
| `speedTime` | Speed Card: Time | `0.6` | Speed card: its job time (0.6 = 60% of the time). Range 0.05 to 10.0. |
| `speedEnergy` | Speed Card: Power | `1.5` | Speed card: its FE a job (1.5 = half as much again). Range 0.0 to 100.0. |
| `efficiencyTime` | Efficiency Card: Time | `1.15` | Efficiency card: its job time (1.15 = 15% longer). Range 0.05 to 10.0. |
| `efficiencyEnergy` | Efficiency Card: Power | `0.75` | Efficiency card: its FE a job (0.75 = three quarters). Range 0.0 to 100.0. |

### Herd Counter (`[herd_counter]`)

Herd Counter (counts the sheep in a pen in front of its screen, and puts any count on a comparator; needs no power)

| Option | In game | Default | What it does |
|---|---|---|---|
| `doubleCount` | Sometimes Counts Twice | `true` | Whether it's barely functional: a sheep dashing past its screen (running, or knocked back) is now and then counted twice for a moment. Steady, in its window, smooths it out. |

### Grass Seeder (`[grass_seeder]`)

Grass Seeder (turns the dirt its sheep have eaten back to grass, grows short grass, and gets sheared sheep grazing sooner)

| Option | In game | Default | What it does |
|---|---|---|---|
| `radius` | Tending Radius (blocks) | `2` | How far out its area reaches: 2 = the 5x5 around it (default). It tends the ground it stands on. Range 1 to 8. |
| `energyPerTick` | Energy per Tick (FE/t) | `20` | FE a tick while it tends, instead of Bone Meal (with water): taken for each block it tends, so 20 x 40 = 800 FE a block. Range 0 to 1000000. |
| `grazeMultiplier` | Grazing Speed-Up | `4.0` | How much sooner sheared sheep in its area graze (and so regrow their wool) than on plain grass: 4 = four times as often. 1 = no boost. Range 1.0 to 100.0. |
| `overgrowth` | Grass Overgrows | `true` | Whether it overgrows: with nothing to tend and Trim off, its short grass shoots up into tall grass, which sheep can't eat and Automatic Shears can't see them in. Trim, in its window, keeps it short. |

### Snow Sheep Chiller (`[chiller]`)

Snow Sheep Chiller (freezes water into Ice with the cold of Snow sheep in the area around and above it; needs no power)

| Option | In game | Default | What it does |
|---|---|---|---|
| `ticksPerIce` | Ticks per Ice (one sheep) | `100` | Ticks to freeze one Ice with one Snow sheep (100 = 5 seconds). More sheep freeze faster. Range 1 to 72000. |
| `waterPerIce` | Water per Ice (mB) | `1000` | mB of water each Ice takes (1000 = a bucket). Range 0 to 1000000. |
| `coldSources` | Cold Sheep Resources | `["barelyfunctionalcontraptions:snow"]` | Sheep resources whose sheep chill it (with their fleece on). |
| `frostSeconds` | Frosts Over After (s) | `60` | Seconds its Snow sheep can keep chilling it with the Ice slot full before it frosts over. 0 = it never does. Range 0 to 72000. |

### Automatic Shears (`[automatic_shears]`)

Automatic Shears (FE-powered; shears sheep in the 3x3 area in front of it into its inventory)

| Option | In game | Default | What it does |
|---|---|---|---|
| `shearInterval` | Sweep Interval (ticks) | `10` | Ticks between shearing sweeps (10 = half a second). Each sweep shears every ready sheep in the area. Range 1 to 72000. |
| `energyPerShear` | Energy per Sheep (FE) | `2000` | FE used for each sheep sheared. 0 = runs without power. Range 0 to 2147483647. |
| `nickChance` | Nick Chance (0-1) | `0.05` | Chance (0-1) that the blades nick a sheep as they shear it: half a heart, never enough to kill it. 0 = they never slip. Range 0.0 to 1.0. |

### Fluid Reservoir (`[fluid_reservoir]`)

Fluid Reservoir (makes water while placed directly on top of an infinite water source)

| Option | In game | Default | What it does |
|---|---|---|---|
| `waterPerSecond` | Water Made per Second (mB) | `1000` | mB of water made per second (1000 = one bucket a second). Range 1 to 1000000. |
| `capacity` | Tank Size (mB) | `10000` | Internal tank size in mB (10000 = 10 buckets). Range 1000 to 1000000. |
| `requireInfiniteSource` | Needs Infinite Water | `true` | Only make water over an infinite source: a water source with at least two neighbouring water sources and something solid (or more water) under it, i.e. one that refills itself. false = any water source works. |

### Hume Energy Cube (`[energy_cube]`)

Hume Energy Cube (FE storage; touching cubes join into one battery)

| Option | In game | Default | What it does |
|---|---|---|---|
| `capacityPerCube` | Energy Buffer per Cube (FE) | `1000000` | FE each cube adds to its group's buffer. Range 1000 to 2147483647. |
| `transferPerCube` | Rate per Cube (FE/t) | `10000` | FE/t each cube adds to its group's transfer rate (in, out and pushing). Range 1 to 2147483647. |
| `maxGroupSize` | Max Cubes per Group | `64` | Most cubes that join one group. Cubes beyond this form another group. Range 1 to 4096. |

### Fluid Tank (`[fluid_tank]`)

Fluid Tank (stores one fluid; touching tanks join into one tank)

| Option | In game | Default | What it does |
|---|---|---|---|
| `capacityPerTank` | Capacity per Tank (mB) | `16000` | mB each tank adds to its group's capacity (16000 = 16 buckets). Range 1000 to 100000000. |
| `transferPerTank` | Rate per Tank (mB/t) | `1000` | mB/t each tank adds to its group's transfer rate (in, out and pushing). 1000 = a bucket a tick. Range 1 to 1000000. |

### Zero Point Energy Module (`[zero_point_energy_module]`)

Zero Point Energy Module (two modules facing each other link with a beam; a Dragon sheep sent back and forth along it makes FE)

| Option | In game | Default | What it does |
|---|---|---|---|
| `energyPerBlock` | FE/t per Block of Gap | `1000` | FE/t a linked pair makes for every block of open space between the modules, while its beam holds a Dragon sheep. With no Dragon sheep it makes nothing. The two modules share one pool, so all of it can be taken from either module. Default: a 10-block gap makes 10,000 FE/t. Range 0 to 1000000. |
| `maxRange` | Most Distance Apart (blocks) | `16` | Furthest apart (in blocks) two modules can be and still link. Range 2 to 384. |
| `energyCapacity` | Buffer per Module (FE) | `50000` | FE each module adds to the pair's shared buffer (a linked pair holds twice this). Range 1 to 2147483647. |
| `maxOutput` | Max Output (FE/t) | `100000` | Most FE/t each module pushes into the machines and cables touching it (and that they can pull). A linked module can always give out at least its pair's whole output, even when that is more than this, so all of the pair's power can be taken from either module. Range 1 to 2147483647. |
| `beamDamage` | Beam Damage (2 = One Heart) | `4.0` | Damage the beam does to anything living that touches it (2 = one heart), at most twice a second while it stays in the beam (the usual hurt cooldown). 0 = the beam is harmless and doesn't burn. Range 0.0 to 1000.0. |

### Energy Cable (`[energy_cable]`)

Energy Cable (touching cables form one network that carries FE between generators, cubes and machines)

| Option | In game | Default | What it does |
|---|---|---|---|
| `transferRate` | Network Rate (FE/t) | `100000` | Most FE/t one cable network carries in total, however many cables and blocks are on it. Range 1 to 2147483647. |

### Fluid Pipe (`[fluid_pipe]`)

Fluid Pipe (touching pipes form one network that carries fluids between tanks)

| Option | In game | Default | What it does |
|---|---|---|---|
| `transferRate` | Network Rate (mB/t) | `4000` | Most mB per tick one pipe network carries in total, however many pipes and blocks are on it. Range 1 to 2147483647. |

### Item Pipe (`[item_pipe]`)

Item Pipe (touching pipes form one network that carries items between inventories)

| Option | In game | Default | What it does |
|---|---|---|---|
| `transferRate` | Network Rate (items/t) | `16` | Most items per tick one pipe network carries in total, however many pipes and blocks are on it. Range 1 to 2147483647. |

### Mycelial Generator (`[mycelial_generator]`)

Mycelial Generator: burns mushrooms with water for FE

| Option | In game | Default | What it does |
|---|---|---|---|
| `baseGeneration` | Base Generation (FE/t) | `200.0` | FE/t produced by one running generator, before its fuel's energy multiplier. Range 0.0 to 1000000.0. |
| `maxEnergyStorage` | Energy Buffer (FE) | `100000` | Internal energy buffer of each generator, in FE. Range 1 to 2147483647. |
| `outputTransferRate` | Output Rate (FE/t) | `4000` | Maximum FE per tick each generator pushes to (or lets be pulled by) neighbouring blocks. Range 0 to 2147483647. |
| `tankCapacity` | Water Tank (mB) | `8000` | Water tank capacity of each generator in mB. Lowering it discards water above the new capacity. Range 1000 to 1000000. |
| `consumptionAmount` | Water Used per Second (mB) | `10` | mB of water a running generator uses each second (before fuel multipliers). Range 0 to 100000. |
| `fuels` | Mushroom Fuels | `["minecraft:brown_mushroom;burn=400;energy=1.0;water=1.0;…` | Accepted mushroom fuels. Each entry is "<item id or #tag>;burn=<ticks>;energy=<x>;water=<x>;mycelium=<x>":   burn     (required) ticks of generation per item, 1-1000000   energy   multiplier on the base FE/t (default 1.0)   water    multiplier on water use (default 1.0)   mycelium multiplier on the mycelium chance increase per failed attempt (default 1.0) Exact item entries take priority over tag entries. Example for another mod: "#c:mushrooms;burn=400" |

### Mycelium Spreading (`[mycelium]`)

Mycelium spreading: while running, a generator now and then turns a nearby dirt block into mycelium. Each attempt that finds dirt but fails raises the chance, so one always succeeds in the end.

| Option | In game | Default | What it does |
|---|---|---|---|
| `enabled` | Mycelium Spreads | `true` | Enable mycelium conversion. |
| `searchRadius` | Search Radius (blocks) | `4` | Radius (in blocks, on every axis) of the cube searched for dirt. Range 0 to 8. |
| `hugeMushroomChance` | Huge Mushroom Chance | `0.05` | Chance that each converted block sprouts a huge mushroom (0.05 = 5%). 0 = never. The mushroom only grows if it has room and every chunk it would touch is loaded. Range 0.0 to 1.0. |
| `firePlaceEvents` | Check Protection Mods | `true` | If true, each conversion fires a block place event as a fake player so protection mods (claims, regions) can cancel it. |

### Barely Functional Wrench (`[wrench]`)

The Barely Functional Wrench

| Option | In game | Default | What it does |
|---|---|---|---|
| `dismantle_blocks` | Wrench Breaks Instantly | `true` | Hitting any of this mod's blocks with the wrench breaks it at once and puts it, and anything that spills out of it, straight into the player's inventory. Dismantling doesn't use up the wrench. |

### Wool Type Generator (`[generator]`)

Which items /bfc generate may turn into wool types (feeding items and separator outputs). Applies to generate, generate all, preview, material, item and hand. Existing definitions are not touched.

| Option | In game | Default | What it does |
|---|---|---|---|
| `allowedCreativeTabs` | Allowed Creative Tabs | `["minecraft:building_blocks", "minecraft:ingredients", "m…` | Creative tabs an item must appear in. Default: Building Blocks, Ingredients and Food & Drinks. Modded items count when their mod adds them to one of these tabs. Empty = any creative tab. |

## `barelyfunctionalcontraptions-client.toml`

| Option | In game | Default | What it does |
|---|---|---|---|
| `ambientParticles` | Infused Sheep Particles | `true` | Occasionally emit resource-coloured particles from infused sheep. |
| `showResourceGrowths` | Resource Growths | `true` | Render small blocks of the infused resource growing out of the sheep's fleece (fewer as the infusion is used up). |
| `blockTexturedWool` | Block-Textured Fleece | `true` | Infused sheep wear a fleece made from their resource's block (Block of Redstone, Oak Log...; not the themed sheep, which keep their own designs); off, a plain fleece in the resource's colour. |
| `glitchSheepEffects` | Glitch Sheep Effects | `true` | Glitch sheep effects: they jump about, snap their heads round and flash magenta-and-black missing-texture patches. Off, they keep still (they still blink out and back). |
| `detailedWoolTooltips` | Detailed Wool Tooltips | `false` | Show separation output, energy and time in resource wool tooltips (otherwise only while holding Shift). |
| `generatorParticles` | Spore Particles | `true` | Show spore particles around running Mycelial Generators. |
| `generatorSounds` | Running Sound | `true` | Play the Mycelial Generator's running sound. |
