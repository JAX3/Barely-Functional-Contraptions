---
navigation:
  title: Snow Sheep Chiller
  parent: production/index.md
  icon: barelyfunctionalcontraptions:chiller
  position: 5
item_ids:
  - barelyfunctionalcontraptions:chiller
---

# Snow Sheep Chiller

The Blaze Sheep Furnace's icy opposite: it freezes water into Ice with the cold of Snow sheep standing in the 5x5 area around it, on its own level or on top of it. It needs no power.

<GameScene zoom="3" interactive={true}>
  <Block id="minecraft:snow_block" x="-3" y="0" z="-3" />
  <Block id="minecraft:snow_block" x="-3" y="0" z="-2" />
  <Block id="minecraft:snow_block" x="-3" y="0" z="-1" />
  <Block id="minecraft:snow_block" x="-3" y="0" z="0" />
  <Block id="minecraft:snow_block" x="-3" y="0" z="1" />
  <Block id="minecraft:snow_block" x="-3" y="0" z="2" />
  <Block id="minecraft:snow_block" x="-3" y="0" z="3" />
  <Block id="minecraft:snow_block" x="-2" y="0" z="-3" />
  <Block id="minecraft:snow_block" x="-2" y="0" z="-2" />
  <Block id="minecraft:snow_block" x="-2" y="0" z="-1" />
  <Block id="minecraft:snow_block" x="-2" y="0" z="0" />
  <Block id="minecraft:snow_block" x="-2" y="0" z="1" />
  <Block id="minecraft:snow_block" x="-2" y="0" z="2" />
  <Block id="minecraft:snow_block" x="-2" y="0" z="3" />
  <Block id="minecraft:snow_block" x="-1" y="0" z="-3" />
  <Block id="minecraft:snow_block" x="-1" y="0" z="-2" />
  <Block id="minecraft:snow_block" x="-1" y="0" z="-1" />
  <Block id="minecraft:snow_block" x="-1" y="0" z="0" />
  <Block id="minecraft:snow_block" x="-1" y="0" z="1" />
  <Block id="minecraft:snow_block" x="-1" y="0" z="2" />
  <Block id="minecraft:snow_block" x="-1" y="0" z="3" />
  <Block id="minecraft:snow_block" x="0" y="0" z="-3" />
  <Block id="minecraft:snow_block" x="0" y="0" z="-2" />
  <Block id="minecraft:snow_block" x="0" y="0" z="-1" />
  <Block id="minecraft:snow_block" x="0" y="0" z="0" />
  <Block id="minecraft:snow_block" x="0" y="0" z="1" />
  <Block id="minecraft:snow_block" x="0" y="0" z="2" />
  <Block id="minecraft:snow_block" x="0" y="0" z="3" />
  <Block id="minecraft:snow_block" x="1" y="0" z="-3" />
  <Block id="minecraft:snow_block" x="1" y="0" z="-2" />
  <Block id="minecraft:snow_block" x="1" y="0" z="-1" />
  <Block id="minecraft:snow_block" x="1" y="0" z="0" />
  <Block id="minecraft:snow_block" x="1" y="0" z="1" />
  <Block id="minecraft:snow_block" x="1" y="0" z="2" />
  <Block id="minecraft:snow_block" x="1" y="0" z="3" />
  <Block id="minecraft:snow_block" x="2" y="0" z="-3" />
  <Block id="minecraft:snow_block" x="2" y="0" z="-2" />
  <Block id="minecraft:snow_block" x="2" y="0" z="-1" />
  <Block id="minecraft:snow_block" x="2" y="0" z="0" />
  <Block id="minecraft:snow_block" x="2" y="0" z="1" />
  <Block id="minecraft:snow_block" x="2" y="0" z="2" />
  <Block id="minecraft:snow_block" x="2" y="0" z="3" />
  <Block id="minecraft:snow_block" x="3" y="0" z="-3" />
  <Block id="minecraft:snow_block" x="3" y="0" z="-2" />
  <Block id="minecraft:snow_block" x="3" y="0" z="-1" />
  <Block id="minecraft:snow_block" x="3" y="0" z="0" />
  <Block id="minecraft:snow_block" x="3" y="0" z="1" />
  <Block id="minecraft:snow_block" x="3" y="0" z="2" />
  <Block id="minecraft:snow_block" x="3" y="0" z="3" />
  <Block id="barelyfunctionalcontraptions:chiller" x="0" y="1" z="0" p:facing="south" p:active="true" />
  <Block id="barelyfunctionalcontraptions:fluid_reservoir" x="1" y="1" z="0" p:fill="4" />
  <Block id="minecraft:hopper" x="0" y="0" z="0" p:facing="south" />
  <Entity id="minecraft:sheep" x="-1.5" y="1" z="-0.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:snow',uses_remaining:100}},NoAI:1b}" />
  <Entity id="minecraft:sheep" x="1.5" y="1" z="-1.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:snow',uses_remaining:100}},NoAI:1b}" />
  <Entity id="minecraft:sheep" x="2.5" y="1" z="2.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:snow',uses_remaining:100}},NoAI:1b}" />
  <Entity id="minecraft:sheep" x="-0.5" y="1" z="2.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:snow',uses_remaining:100}},NoAI:1b}" />
  <BoxAnnotation min="-2 1 -2" max="3 3 3" color="#ff66ddff" thickness="0.05">
    The 5x5 area: up to four Snow sheep with their fleece on count.
  </BoxAnnotation>
</GameScene>

*Four Snow sheep round a Snow Sheep Chiller; a hopper under it takes the Ice.*

- One Snow sheep freezes a block of Ice every 5 seconds. Each extra one adds a little less: about 2.7, 1.9 and 1.5 seconds for two, three and four. It counts up to four.
- Only a grown sheep with its snowy fleece on counts; a sheared one or a lamb gives nothing until its wool grows back.
- Each Ice takes a bucket of water. Pour Water Buckets in, pipe water in, or place a Fluid Reservoir beside it. It holds 8 buckets.
- The Ice goes in its slot; a hopper or pipe can take it out of any side, and a comparator reads how full the slot is.
- With a Sheep Attractor fitted, its Snow sheep stay close: one that wanders up to 4 blocks out of the area walks back in while it has room for more.

Right-click it with an empty hand to open its window: the water gauge, the cold column with a pip for each Snow sheep, the freezing arrow and how long each Ice takes. Its spyglass button, or a sneak-right-click with an empty hand, outlines the area.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:chiller" fallbackText="" />
</Row>
