# Tidy-up list (December 2026)

A survey of things to tidy in function, code, assets and docs (after 1.5.27). Nothing here is broken; each item says
whether it's done.

## Functionality

1. **Comparator output on the Zero Point Module, Hume Field Generator and Glow Panel.** Every other generator and
   storage block has one. *Done in 1.5.28.*
2. **Two generators still use the older furnace-style front**, so they look alike at a glance. Cosmetic; only if it
   bothers us. *Not started.*

## Code

3. **One package layout for mod integrations.** The mycelial half uses `mycelial/compat/jei` and `compat/jade`; the
   sheep half used `sheep/integration/jei` and `integration/jade`, and GuideME went into `sheep/compat/`. Move the
   sheep half's to `sheep/compat/`. *Done in 1.5.28.*
4. **Trim the screenshot harness** (`DevScreenshotHarness.java`, about 6,900 lines, dev-only, not in the jar) of
   scenes and helpers for removed features and code nothing calls. *Done in 1.5.28:* 6,893 to 6,521 lines. Gone: the three scenes
   nothing called, the one-off steps that patched the saved test world after each removal (applied to
   `test-world/BFC-Test-World.zip` before it was last saved), and a helper only they used. The builders of cells
   that still exist are kept, though nothing lists them now, so a lost test world can be rebuilt.
5. **Split `ModGameTests.java`** (about 6,800 lines) into a file per machine, for easier-to-read failures. No
   behaviour change. *Not started.*
6. **The wrench's ID is still `mycelium_wrench`**, from when it belonged to the Mycelial Generator. Renaming it needs
   a remap or wrenches in existing worlds break; leave it unless that's wanted. *Not started.*

## Assets

7. **19 unused textures:** the removed Powered Furnace, Wool Burner and knitted armour (Woollen Boots included),
   their GUI textures, and the snow and magnet fleece textures that only data-pack definitions name and the game no
   longer draws. The removals kept them on purpose; delete or move them out of the jar only if asked. *Not started.*

## Docs

8. **`docs/REFERENCE.md` names the 1.5.5 jar** in its version table, install steps and build notes. *Done in 1.5.28.*
9. **`docs/DESIGN-RULES.md` says "Current release: 1.5.20"**, with 1.5.21 to 1.5.27 tacked underneath as polish
   notes. *Done in 1.5.28.*
