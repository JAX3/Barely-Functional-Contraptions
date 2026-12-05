---
navigation:
  title: Data Packs
  parent: utility/index.md
  icon: minecraft:command_block
  position: 3
---

# Data Packs

Sheep resources are data: `data/<namespace>/barelyfunctionalcontraptions/sheep_resources/<name>.json`. They reload with /reload.

An appearance block gives any resource wings, extra heads, glowing, a bigger size, its own sounds and more.

Furnace heat sources are data too: `data/<namespace>/barelyfunctionalcontraptions/furnace_heat/<name>.json` names a sheep, an entity or a look such as on_fire, and its power. Boost items are the blaze_furnace_boost data map.

A separating recipe whose ingredient matches a Wool Bale (barelyfunctionalcontraptions:wool_bale with its sheep_resource component) gives that bale its own outputs instead of the scaled-up wool ones.

## Commands

- /bfc list: every loaded resource.
- /bfc generate: a resource for every material in the modpack.
- /bfc generate item `<item>:` a resource fed with any item.

The main numbers (power, buffers, speeds and chances) can be changed in the config, from the mod list's Config button.
