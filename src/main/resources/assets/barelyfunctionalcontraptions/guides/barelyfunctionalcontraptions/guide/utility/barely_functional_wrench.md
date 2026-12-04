---
navigation:
  title: Barely Functional Wrench
  parent: utility/index.md
  icon: barelyfunctionalcontraptions:mycelium_wrench
  position: 2
item_ids:
  - barelyfunctionalcontraptions:mycelium_wrench
---

# Barely Functional Wrench

The Barely Functional Wrench is the tool for the mod's blocks.

<GameScene zoom="4" interactive={true}>
  <Block id="minecraft:stone" x="-2" y="0" z="-1" />
  <Block id="minecraft:stone" x="-2" y="0" z="0" />
  <Block id="minecraft:stone" x="-2" y="0" z="1" />
  <Block id="minecraft:stone" x="-1" y="0" z="-1" />
  <Block id="minecraft:stone" x="-1" y="0" z="0" />
  <Block id="minecraft:stone" x="-1" y="0" z="1" />
  <Block id="minecraft:stone" x="0" y="0" z="-1" />
  <Block id="minecraft:stone" x="0" y="0" z="0" />
  <Block id="minecraft:stone" x="0" y="0" z="1" />
  <Block id="minecraft:stone" x="1" y="0" z="-1" />
  <Block id="minecraft:stone" x="1" y="0" z="0" />
  <Block id="minecraft:stone" x="1" y="0" z="1" />
  <Block id="minecraft:stone" x="2" y="0" z="-1" />
  <Block id="minecraft:stone" x="2" y="0" z="0" />
  <Block id="minecraft:stone" x="2" y="0" z="1" />
  <Block id="barelyfunctionalcontraptions:blaze_furnace" x="-1" y="1" z="0" p:facing="south" />
  <Block id="barelyfunctionalcontraptions:item_pipe" x="0" y="1" z="0" p:north="none" p:south="none" p:east="push" p:west="pull" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:wool_packer" x="1" y="1" z="0" p:facing="south" />
  <DiamondAnnotation pos="0.5 1.5 0.5" color="#ffff9933">
    Right-click a pipe's plug with the wrench to cycle its mode.
  </DiamondAnnotation>
</GameScene>

*The wrench sets pipe sides, links panels and crates, and picks machines up.*

- Link machines to a Machine Status Panel, and crates to a Crate Controller: see those chapters.
- Set each side of a Fluid or Item Pipe: see Pipe Sides.
- Turn an Energy Meter (sneak to turn it the other way).
- Right-click an Energy sheep to pause it; sneak and right-click it to see its reach.
- Hold it to see every nearby machine's working area.

## Dismantling

Hit any contraption with the wrench to pick it up at once. It goes straight into your inventory with whatever was inside it, such as fuel, wool or what it made. What doesn't fit drops on the ground.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:mycelium_wrench" fallbackText="" />
</Row>
