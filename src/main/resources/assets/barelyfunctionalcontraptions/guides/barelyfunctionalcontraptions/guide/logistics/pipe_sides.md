---
navigation:
  title: Pipe Sides
  parent: logistics/index.md
  icon: barelyfunctionalcontraptions:item_pipe
  position: 4
---

# Pipe Sides

Each side where a Fluid or Item Pipe meets a block can be set up on its own with the Barely Functional Wrench.

<GameScene zoom="3" interactive={true}>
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
  <Block id="minecraft:chest" x="-2" y="1" z="0" p:facing="south" />
  <Block id="barelyfunctionalcontraptions:item_pipe" x="-1" y="1" z="0" p:north="none" p:south="none" p:east="cable" p:west="pull" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:item_pipe" x="0" y="1" z="0" p:north="none" p:south="none" p:east="cable" p:west="cable" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:item_pipe" x="1" y="1" z="0" p:north="none" p:south="none" p:east="push" p:west="cable" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:wool_packer" x="2" y="1" z="0" p:facing="south" />
  <DiamondAnnotation pos="-0.5 1.5 0.5" color="#ffff9933">
    Pull (orange): empties the chest.
  </DiamondAnnotation>
  <DiamondAnnotation pos="1.5 1.5 0.5" color="#ff66cc33">
    Push (green): only fills the packer, never takes from it.
  </DiamondAnnotation>
</GameScene>

*A pipe pulling wool out of a chest and pushing it into a Wool Packer.*

## Modes

Right-click the plug with the wrench to cycle it:

- Normal: fills the block, and only takes from pure sources such as the Automatic Shears.
- Pull (orange): empties the block, chests and tanks included.
- Push (green): only fills the block, never takes from it.
- Off: no connection. Wrench the face of the pipe's core to turn it back on.

## Filters

Sneak and right-click the plug with the wrench to open its filter: a 3x3 grid. Click a slot holding an item, or a bucket of a fluid, to filter it there; click with nothing to remove it. Only filtered things pass that side. The grid also has a mode button and a Clear button.

Shortcut: hold an item in your other hand and right-click the plug with the wrench to add it to the filter, or remove it again.
