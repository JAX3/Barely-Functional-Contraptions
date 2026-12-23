# Changelog: 1.5.38 to 1.5.47 (7 to 19 December 2026)

For Minecraft 26.3, 26.2 and 26.1 on NeoForge. Each release in full is in `CHANGELOG.md`.

## New

- **Glitch sheep** (1.5.47): infused with an Ender Pearl. It glitches on screen, blinks out every 30 to 90 seconds and
  comes back within 8 blocks with its fleece settled on a nearby resource sheep's wool; shearing gives half that
  wool. **Quirk:** it escapes pens, unless a Herd Counter observes it.
- **Tidal Basin** (1.5.39): a generator between the mid and late tiers, run by Tide sheep in a pool. 2,500 FE/t on
  average with four sheep, rising and falling with the tide and the moon. **Quirk:** it overflows when full at high
  tide.
- **Tide Core** (1.5.40): crafted from Nautilus Shells, Prismarine Crystals and a Tide Wool Bale; it replaces the
  Heart of the Sea in the Tidal Basin's recipe.
- **I/O panel** (1.5.45, 1.5.46): set each side of a machine to Input/Output, Input, Output or Off, on every
  processing machine and every generator that holds items.
- **Fleece Trawler** (1.5.44): now takes Range (a 9x8 pool) and Yield (+1 of each catch) cards.

## Changes and fixes

- The Tide Core was redrawn to match the mod's other parts (1.5.41, 1.5.42).
- Upgrade cards list the right machines, JEI shows every card-taking machine, and three more machines keep their
  cards when broken (1.5.43).
- Unused translation lines removed and version notes moved out of the reference guide (1.5.38).

## For developers

- GameTests went from 242 to 261, plus a new `LangKeysTest` unit test.
- New harness scenes: `tidal_basin`, `io_panel`, `io_panel_generators`, `mouse_tweaks` and `glitch_sheep`.
- Mouse Tweaks is in the dev runs (not a dependency).
