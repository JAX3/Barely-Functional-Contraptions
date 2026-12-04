---
navigation:
  title: Blaze Furnace
  parent: power/index.md
  icon: barelyfunctionalcontraptions:blaze_furnace
  position: 3
item_ids:
  - barelyfunctionalcontraptions:blaze_furnace
---

# Blaze Furnace

*Mid Game*

The Blaze Sheep Furnace makes power from the heat of Blaze sheep standing in the 5x5 area around it (the config's radius), on its own level or on top of it.

<GameScene zoom="3" interactive={true}>
  <Block id="minecraft:grass_block" x="-3" y="0" z="-3" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="0" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="1" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="2" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="3" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="-3" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="0" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="1" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="2" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="3" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="-3" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="0" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="1" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="2" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="3" />
  <Block id="minecraft:grass_block" x="0" y="0" z="-3" />
  <Block id="minecraft:grass_block" x="0" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="0" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="0" y="0" z="0" />
  <Block id="minecraft:grass_block" x="0" y="0" z="1" />
  <Block id="minecraft:grass_block" x="0" y="0" z="2" />
  <Block id="minecraft:grass_block" x="0" y="0" z="3" />
  <Block id="minecraft:grass_block" x="1" y="0" z="-3" />
  <Block id="minecraft:grass_block" x="1" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="1" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="1" y="0" z="0" />
  <Block id="minecraft:grass_block" x="1" y="0" z="1" />
  <Block id="minecraft:grass_block" x="1" y="0" z="2" />
  <Block id="minecraft:grass_block" x="1" y="0" z="3" />
  <Block id="minecraft:grass_block" x="2" y="0" z="-3" />
  <Block id="minecraft:grass_block" x="2" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="2" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="2" y="0" z="0" />
  <Block id="minecraft:grass_block" x="2" y="0" z="1" />
  <Block id="minecraft:grass_block" x="2" y="0" z="2" />
  <Block id="minecraft:grass_block" x="2" y="0" z="3" />
  <Block id="minecraft:grass_block" x="3" y="0" z="-3" />
  <Block id="minecraft:grass_block" x="3" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="3" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="3" y="0" z="0" />
  <Block id="minecraft:grass_block" x="3" y="0" z="1" />
  <Block id="minecraft:grass_block" x="3" y="0" z="2" />
  <Block id="minecraft:grass_block" x="3" y="0" z="3" />
  <Block id="barelyfunctionalcontraptions:blaze_furnace" x="0" y="1" z="0" p:facing="south" p:lit="true" />
  <Entity id="minecraft:sheep" x="-1.5" y="1" z="-0.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:blaze',uses_remaining:100}},NoAI:1b}" />
  <Entity id="minecraft:sheep" x="1.5" y="1" z="-1.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:blaze',uses_remaining:100}},NoAI:1b}" />
  <Entity id="minecraft:sheep" x="2.5" y="1" z="1.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:blaze',uses_remaining:100}},NoAI:1b}" />
  <Entity id="minecraft:sheep" x="-0.5" y="1" z="2.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:blaze',uses_remaining:100}},NoAI:1b}" />
  <BoxAnnotation min="-2 1 -2" max="3 3 3" color="#ffff6633" thickness="0.05">
    The 5x5 area, on the furnace's level or on top of it: up to four Blaze sheep count.
  </BoxAnnotation>
</GameScene>

*Four Blaze sheep round a Blaze Sheep Furnace.*

- One Blaze sheep gives 80 FE/t. Each extra one adds a little less: 150, 210 and 260 FE/t for two, three and four. It counts up to four.
- Only a sheep showing its blazing fleece counts. A sheared sheep or a lamb gives nothing until its wool grows back.
- In rain or water a sheep gives half.
- Right-click with a Blaze Rod to load it, or put rods in the boost slot in its window: each rod doubles the output for 30 seconds. Hoppers and pipes can fill it too.
- With a Sheep Attractor fitted, its Blaze sheep stay close: one that wanders up to 4 blocks out of the area walks back in while the furnace has room for more. The outline shows this as a faint dashed box.

Shear the sheep for Blaze Rods, or leave the fleece on for power: that's the trade-off.

It pushes its energy into every block around it, and a comparator reads one level per 20 FE/t.

Right-click it with an empty hand to open its window. The fire in the middle column rises with the heat; each line is one more heat source, and its pip lights while that source is in use.

## Showing the area

Click the spyglass button in the furnace's, the Automatic Shears' or the Infusion Altar's window, or sneak-right-click any of them with an empty hand, to show or hide its working area.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:blaze_furnace" fallbackText="" />
</Row>
