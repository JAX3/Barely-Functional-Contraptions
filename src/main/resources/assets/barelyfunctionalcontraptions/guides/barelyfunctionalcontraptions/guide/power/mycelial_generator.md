---
navigation:
  title: Mycelial Generator
  parent: power/index.md
  icon: barelyfunctionalcontraptions:mycelial_generator
  position: 4
item_ids:
  - barelyfunctionalcontraptions:mycelial_generator
---

# Mycelial Generator

*Mid Game*

Burns red or brown mushrooms and water to make FE: 200 FE/t from brown mushrooms, 250 FE/t from red ones. Mushroom Wool burns too, as long as three mushrooms, with no separator needed.

<GameScene zoom="3" interactive={true}>
  <Block id="minecraft:mycelium" x="-3" y="0" z="-3" />
  <Block id="minecraft:mycelium" x="-3" y="0" z="-2" />
  <Block id="minecraft:mycelium" x="-3" y="0" z="-1" />
  <Block id="minecraft:mycelium" x="-3" y="0" z="0" />
  <Block id="minecraft:mycelium" x="-3" y="0" z="1" />
  <Block id="minecraft:mycelium" x="-3" y="0" z="2" />
  <Block id="minecraft:mycelium" x="-3" y="0" z="3" />
  <Block id="minecraft:mycelium" x="-2" y="0" z="-3" />
  <Block id="minecraft:mycelium" x="-2" y="0" z="-2" />
  <Block id="minecraft:mycelium" x="-2" y="0" z="-1" />
  <Block id="minecraft:mycelium" x="-2" y="0" z="0" />
  <Block id="minecraft:mycelium" x="-2" y="0" z="1" />
  <Block id="minecraft:mycelium" x="-2" y="0" z="2" />
  <Block id="minecraft:mycelium" x="-2" y="0" z="3" />
  <Block id="minecraft:mycelium" x="-1" y="0" z="-3" />
  <Block id="minecraft:mycelium" x="-1" y="0" z="-2" />
  <Block id="minecraft:mycelium" x="-1" y="0" z="-1" />
  <Block id="minecraft:mycelium" x="-1" y="0" z="0" />
  <Block id="minecraft:mycelium" x="-1" y="0" z="1" />
  <Block id="minecraft:mycelium" x="-1" y="0" z="2" />
  <Block id="minecraft:mycelium" x="-1" y="0" z="3" />
  <Block id="minecraft:mycelium" x="0" y="0" z="-3" />
  <Block id="minecraft:mycelium" x="0" y="0" z="-2" />
  <Block id="minecraft:mycelium" x="0" y="0" z="-1" />
  <Block id="minecraft:mycelium" x="0" y="0" z="0" />
  <Block id="minecraft:mycelium" x="0" y="0" z="1" />
  <Block id="minecraft:mycelium" x="0" y="0" z="2" />
  <Block id="minecraft:mycelium" x="0" y="0" z="3" />
  <Block id="minecraft:mycelium" x="1" y="0" z="-3" />
  <Block id="minecraft:mycelium" x="1" y="0" z="-2" />
  <Block id="minecraft:mycelium" x="1" y="0" z="-1" />
  <Block id="minecraft:mycelium" x="1" y="0" z="0" />
  <Block id="minecraft:mycelium" x="1" y="0" z="1" />
  <Block id="minecraft:mycelium" x="1" y="0" z="2" />
  <Block id="minecraft:mycelium" x="1" y="0" z="3" />
  <Block id="minecraft:mycelium" x="2" y="0" z="-3" />
  <Block id="minecraft:mycelium" x="2" y="0" z="-2" />
  <Block id="minecraft:mycelium" x="2" y="0" z="-1" />
  <Block id="minecraft:mycelium" x="2" y="0" z="0" />
  <Block id="minecraft:mycelium" x="2" y="0" z="1" />
  <Block id="minecraft:mycelium" x="2" y="0" z="2" />
  <Block id="minecraft:mycelium" x="2" y="0" z="3" />
  <Block id="minecraft:mycelium" x="3" y="0" z="-3" />
  <Block id="minecraft:mycelium" x="3" y="0" z="-2" />
  <Block id="minecraft:mycelium" x="3" y="0" z="-1" />
  <Block id="minecraft:mycelium" x="3" y="0" z="0" />
  <Block id="minecraft:mycelium" x="3" y="0" z="1" />
  <Block id="minecraft:mycelium" x="3" y="0" z="2" />
  <Block id="minecraft:mycelium" x="3" y="0" z="3" />
  <Block id="barelyfunctionalcontraptions:mycelial_generator" x="0" y="1" z="0" p:facing="south" p:active="true" />
  <Block id="barelyfunctionalcontraptions:fluid_tank" x="1" y="1" z="0" />
  <Block id="barelyfunctionalcontraptions:fluid_pipe" x="1" y="2" z="0" p:north="none" p:south="none" p:east="none" p:west="none" p:up="none" p:down="machine" />
  <Block id="barelyfunctionalcontraptions:energy_cable" x="-1" y="1" z="0" p:north="none" p:south="none" p:east="machine" p:west="machine" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:mechanical_separator" x="-2" y="1" z="0" p:facing="south" />
  <Entity id="minecraft:sheep" x="-0.5" y="1" z="2.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:red_mushroom',uses_remaining:100}},Sheared:1b,NoAI:1b}" />
  <Entity id="minecraft:sheep" x="2.5" y="1" z="2.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:brown_mushroom',uses_remaining:100}},Sheared:1b,NoAI:1b}" />
  <Entity id="minecraft:sheep" x="1.5" y="1" z="-1.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:red_mushroom',uses_remaining:100}},NoAI:1b}" />
  <Block id="minecraft:red_mushroom" x="-2" y="1" z="-2" />
  <Block id="minecraft:brown_mushroom" x="2" y="1" z="-1" />
  <DiamondAnnotation pos="1.5 1.5 0.5" color="#ff66ddff">
    Water from a tank, pipe, bucket or a Fluid Reservoir next to it.
  </DiamondAnnotation>
  <DiamondAnnotation pos="0.5 1.5 0.5" color="#ffffcc33">
    Mushrooms or Mushroom Wool go in its top slot.
  </DiamondAnnotation>
</GameScene>

*A Mycelial Generator on mycelium, with sheared Mushroom sheep grazing it.*

## Running it

- Give it water with a bucket, a bucket in its slot, a pipe, or a Fluid Reservoir placed next to it.
- Put mushrooms or Mushroom Wool in the top slot. Hoppers and pipes can insert from any side.
- It pushes energy into cables and machines next to it.

Each generator works on its own: touching generators don't boost each other.

## Mycelium

Running generators slowly turn nearby dirt into mycelium and sometimes sprout huge mushrooms, which gives you more fuel. Sheared Mushroom sheep graze mycelium the way sheep graze grass, eating it back to dirt and regrowing their wool, so a pen of them beside the generator keeps it fed.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:mycelial_generator" fallbackText="" />
</Row>
