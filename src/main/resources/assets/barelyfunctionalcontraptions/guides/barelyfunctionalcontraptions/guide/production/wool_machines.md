---
navigation:
  title: Wool Machines
  parent: production/index.md
  icon: barelyfunctionalcontraptions:mechanical_separator
  position: 8
item_ids:
  - barelyfunctionalcontraptions:mechanical_separator
  - barelyfunctionalcontraptions:automatic_shears
---

# Wool Machines

## Mechanical Separator

Put resource wool in and supply FE. Each wool gives 2 to 4 of its resource, 2 string and sometimes a bonus. Iron wool takes 20,000 FE over 2.5 seconds.

<GameScene zoom="3" interactive={true}>
  <Block id="minecraft:grass_block" x="-3" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="0" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="1" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="2" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="3" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="4" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="0" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="1" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="2" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="3" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="4" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="0" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="1" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="2" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="3" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="4" />
  <Block id="minecraft:grass_block" x="0" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="0" y="0" z="0" />
  <Block id="minecraft:grass_block" x="0" y="0" z="1" />
  <Block id="minecraft:grass_block" x="0" y="0" z="2" />
  <Block id="minecraft:grass_block" x="0" y="0" z="3" />
  <Block id="minecraft:grass_block" x="0" y="0" z="4" />
  <Block id="minecraft:grass_block" x="1" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="1" y="0" z="0" />
  <Block id="minecraft:grass_block" x="1" y="0" z="1" />
  <Block id="minecraft:grass_block" x="1" y="0" z="2" />
  <Block id="minecraft:grass_block" x="1" y="0" z="3" />
  <Block id="minecraft:grass_block" x="1" y="0" z="4" />
  <Block id="minecraft:grass_block" x="2" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="2" y="0" z="0" />
  <Block id="minecraft:grass_block" x="2" y="0" z="1" />
  <Block id="minecraft:grass_block" x="2" y="0" z="2" />
  <Block id="minecraft:grass_block" x="2" y="0" z="3" />
  <Block id="minecraft:grass_block" x="2" y="0" z="4" />
  <Block id="minecraft:grass_block" x="3" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="3" y="0" z="0" />
  <Block id="minecraft:grass_block" x="3" y="0" z="1" />
  <Block id="minecraft:grass_block" x="3" y="0" z="2" />
  <Block id="minecraft:grass_block" x="3" y="0" z="3" />
  <Block id="minecraft:grass_block" x="3" y="0" z="4" />
  <Block id="barelyfunctionalcontraptions:automatic_shears" x="0" y="1" z="0" p:facing="south" p:active="true" />
  <Block id="barelyfunctionalcontraptions:item_pipe" x="0" y="0" z="0" p:north="none" p:south="none" p:east="none" p:west="cable" p:up="pull" p:down="none" />
  <Block id="barelyfunctionalcontraptions:item_pipe" x="-1" y="0" z="0" p:north="none" p:south="none" p:east="cable" p:west="none" p:up="cable" p:down="none" />
  <Block id="barelyfunctionalcontraptions:item_pipe" x="-1" y="1" z="0" p:north="none" p:south="none" p:east="none" p:west="machine" p:up="none" p:down="cable" />
  <Block id="barelyfunctionalcontraptions:mechanical_separator" x="-2" y="1" z="0" p:facing="south" p:active="true" />
  <Block id="barelyfunctionalcontraptions:energy_cable" x="1" y="1" z="0" p:north="none" p:south="none" p:east="cable" p:west="machine" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:glow_panel" x="2" y="1" z="0" p:glow="3" />
  <Entity id="minecraft:sheep" x="-0.5" y="1" z="2.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:iron',uses_remaining:100}},NoAI:1b}" />
  <Entity id="minecraft:sheep" x="1.5" y="1" z="3.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:iron',uses_remaining:100}},NoAI:1b}" />
  <Entity id="minecraft:sheep" x="0.5" y="1" z="2.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:gold',uses_remaining:100}},NoAI:1b}" />
  <BoxAnnotation min="-1 1 1" max="2 3 4" color="#ff66ccff" thickness="0.05">
    The Automatic Shears shear every sheep in the 3x3 in front of their blades.
  </BoxAnnotation>
</GameScene>

*Automatic Shears shearing a pen; a pipe carries the wool to a Mechanical Separator.*

Its redstone button sets whether redstone turns it on or off. Hoppers and pipes can feed it and empty it.

It also separates Wool Bales from the Wool Packer, for more resources (see Wool Packer under Logistics). Bales use more power a tick, so it takes power in faster for them: a Wither Wool Bale needs about 3,333 FE/t.

## Automatic Shears

Shears every sheep in the 3x3 area in front of its blades, using 2,000 FE per sheep, and keeps the wool in 9 slots. Put a hopper or pipe under it to collect the wool.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:mechanical_separator" fallbackText="" />
  <RecipesFor id="barelyfunctionalcontraptions:automatic_shears" fallbackText="" />
</Row>
