---
navigation:
  title: Crate Controller
  parent: logistics/index.md
  icon: barelyfunctionalcontraptions:crate_controller
  position: 7
item_ids:
  - barelyfunctionalcontraptions:crate_controller
---

# Crate Controller

Links Wool-Lined Crates into one store, so pipes and hoppers can reach them all through one block. It needs no power.

<GameScene zoom="3" interactive={true}>
  <Block id="minecraft:spruce_planks" x="-2" y="0" z="-1" />
  <Block id="minecraft:spruce_planks" x="-2" y="0" z="0" />
  <Block id="minecraft:spruce_planks" x="-2" y="0" z="1" />
  <Block id="minecraft:spruce_planks" x="-1" y="0" z="-1" />
  <Block id="minecraft:spruce_planks" x="-1" y="0" z="0" />
  <Block id="minecraft:spruce_planks" x="-1" y="0" z="1" />
  <Block id="minecraft:spruce_planks" x="0" y="0" z="-1" />
  <Block id="minecraft:spruce_planks" x="0" y="0" z="0" />
  <Block id="minecraft:spruce_planks" x="0" y="0" z="1" />
  <Block id="minecraft:spruce_planks" x="1" y="0" z="-1" />
  <Block id="minecraft:spruce_planks" x="1" y="0" z="0" />
  <Block id="minecraft:spruce_planks" x="1" y="0" z="1" />
  <Block id="minecraft:spruce_planks" x="2" y="0" z="-1" />
  <Block id="minecraft:spruce_planks" x="2" y="0" z="0" />
  <Block id="minecraft:spruce_planks" x="2" y="0" z="1" />
  <Block id="barelyfunctionalcontraptions:wool_lined_crate" x="-2" y="1" z="0" p:facing="south" p:bulging="false" p:locked="false" p:strapped="false" p:tagged="true" />
  <Block id="barelyfunctionalcontraptions:wool_lined_crate" x="-2" y="2" z="0" p:facing="south" p:bulging="false" p:locked="false" p:strapped="false" p:tagged="true" />
  <Block id="barelyfunctionalcontraptions:wool_lined_crate" x="-2" y="3" z="0" p:facing="south" p:bulging="false" p:locked="false" p:strapped="false" p:tagged="true" />
  <Block id="barelyfunctionalcontraptions:wool_lined_crate" x="-1" y="1" z="0" p:facing="south" p:bulging="false" p:locked="false" p:strapped="false" p:tagged="true" />
  <Block id="barelyfunctionalcontraptions:wool_lined_crate" x="-1" y="2" z="0" p:facing="south" p:bulging="false" p:locked="false" p:strapped="false" p:tagged="true" />
  <Block id="barelyfunctionalcontraptions:wool_lined_crate" x="-1" y="3" z="0" p:facing="south" p:bulging="false" p:locked="false" p:strapped="false" p:tagged="true" />
  <Block id="barelyfunctionalcontraptions:wool_lined_crate" x="0" y="1" z="0" p:facing="south" p:bulging="false" p:locked="false" p:strapped="false" p:tagged="true" />
  <Block id="barelyfunctionalcontraptions:crate_controller" x="0" y="2" z="0" p:facing="south" />
  <Block id="barelyfunctionalcontraptions:wool_lined_crate" x="0" y="3" z="0" p:facing="south" p:bulging="false" p:locked="false" p:strapped="false" p:tagged="true" />
  <Block id="barelyfunctionalcontraptions:wool_lined_crate" x="1" y="1" z="0" p:facing="south" p:bulging="false" p:locked="false" p:strapped="false" p:tagged="true" />
  <Block id="barelyfunctionalcontraptions:wool_lined_crate" x="1" y="2" z="0" p:facing="south" p:bulging="false" p:locked="false" p:strapped="false" p:tagged="true" />
  <Block id="barelyfunctionalcontraptions:wool_lined_crate" x="1" y="3" z="0" p:facing="south" p:bulging="false" p:locked="false" p:strapped="false" p:tagged="true" />
  <Block id="barelyfunctionalcontraptions:wool_lined_crate" x="2" y="1" z="0" p:facing="south" p:bulging="false" p:locked="false" p:strapped="false" p:tagged="true" />
  <Block id="barelyfunctionalcontraptions:wool_lined_crate" x="2" y="2" z="0" p:facing="south" p:bulging="false" p:locked="false" p:strapped="false" p:tagged="true" />
  <Block id="barelyfunctionalcontraptions:wool_lined_crate" x="2" y="3" z="0" p:facing="south" p:bulging="false" p:locked="false" p:strapped="false" p:tagged="true" />
  <Block id="barelyfunctionalcontraptions:item_pipe" x="0" y="2" z="1" p:north="machine" p:south="none" p:east="none" p:west="none" p:up="none" p:down="cable" />
  <Block id="minecraft:hopper" x="0" y="1" z="1" p:facing="north" />
  <DiamondAnnotation pos="0.5 2.5 0.5" color="#ffc9a227">
    Crates touching it, or a crate already in its store, join by themselves.
  </DiamondAnnotation>
</GameScene>

*A Crate Controller built into a wall of crates (each wears a brass tag).*

- Crates touching it, or touching a crate already in its store, join by themselves. Build it into a wall of crates and it's done.
- For crates elsewhere, use the Barely Functional Wrench: click the controller (the wrench glows), then a crate (every crate touching it comes too), then the controller again to finish. Up to 200 blocks away.
- A store holds up to 64 crates. Crates in a store wear a little brass tag on their front, and a crate is only ever in one store.

## Pipes and hoppers

Items put into the controller go to a crate already holding them, then to an empty unlocked crate, and only then into crates whose lids are bulging. Pipes can take anything stored out of it.

If nothing fits anywhere, the fullest crate holding that item strains, and may burst, unless it's strapped.

## Keeping an eye on it

Its front shows how many crates are in its store and how full it all is: green, amber when it's nearly full or has no empty crates, red when a linked crate is missing or a full crate could burst. A comparator reads how full it all is.

Link it to a Machine Status Panel and the whole store takes one line there, and its problems set off the panel's alarm.

Right-click it with an empty hand for its window: every crate in its store, what each holds and how full it is, with locked, strapped and at-risk crates marked. Click a crate there to lock or unlock it.

## Config

Its range and how many crates it holds are in the [crate_controller] section of the server config.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:crate_controller" fallbackText="" />
</Row>
