---
navigation:
  title: Glow Panels
  parent: power/index.md
  icon: barelyfunctionalcontraptions:glow_panel
  position: 1
item_ids:
  - barelyfunctionalcontraptions:glow_panel
---

# Glow Panels

*Early Game*

The Glow Panel makes power from the light falling on its top.

<GameScene zoom="3" interactive={true}>
  <Block id="minecraft:grass_block" x="-1" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="0" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="1" />
  <Block id="minecraft:grass_block" x="0" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="0" y="0" z="0" />
  <Block id="minecraft:grass_block" x="0" y="0" z="1" />
  <Block id="minecraft:grass_block" x="1" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="1" y="0" z="0" />
  <Block id="minecraft:grass_block" x="1" y="0" z="1" />
  <Block id="minecraft:grass_block" x="2" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="2" y="0" z="0" />
  <Block id="minecraft:grass_block" x="2" y="0" z="1" />
  <Block id="minecraft:grass_block" x="3" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="3" y="0" z="0" />
  <Block id="minecraft:grass_block" x="3" y="0" z="1" />
  <Block id="barelyfunctionalcontraptions:glow_panel" x="0" y="1" z="0" p:glow="3" />
  <Block id="barelyfunctionalcontraptions:glow_panel" x="1" y="1" z="0" p:glow="3" />
  <Block id="barelyfunctionalcontraptions:glow_panel" x="2" y="1" z="0" p:glow="3" />
  <Block id="barelyfunctionalcontraptions:glow_panel" x="0" y="1" z="1" p:glow="3" />
  <Block id="barelyfunctionalcontraptions:glow_panel" x="1" y="1" z="1" p:glow="3" />
  <Block id="barelyfunctionalcontraptions:glow_panel" x="2" y="1" z="1" p:glow="3" />
  <Entity id="minecraft:sheep" x="1.5" y="1.375" z="0.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:glow_ink',uses_remaining:100}},NoAI:1b}" />
  <Block id="minecraft:oak_fence" x="-1" y="1" z="-1" />
  <Block id="minecraft:oak_fence" x="-1" y="1" z="0" />
  <Block id="minecraft:oak_fence" x="-1" y="1" z="1" />
  <Block id="minecraft:oak_fence" x="3" y="1" z="-1" />
  <Block id="minecraft:oak_fence" x="3" y="1" z="0" />
  <Block id="minecraft:oak_fence" x="3" y="1" z="1" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="-3" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="0" y="0" z="-3" />
  <Block id="minecraft:grass_block" x="0" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="1" y="0" z="-3" />
  <Block id="minecraft:grass_block" x="1" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="2" y="0" z="-3" />
  <Block id="minecraft:grass_block" x="2" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="3" y="0" z="-3" />
  <Block id="minecraft:grass_block" x="3" y="0" z="-2" />
  <Block id="barelyfunctionalcontraptions:energy_cable" x="1" y="1" z="-1" p:north="machine" p:south="machine" p:east="none" p:west="none" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:mechanical_separator" x="1" y="1" z="-2" p:facing="south" />
  <DiamondAnnotation pos="1.5 1.5 0.5" color="#ffffcc33">
    A Glow Ink sheep on a panel lights it, and the panels round it, day or night.
  </DiamondAnnotation>
</GameScene>

*A row of Glow Panels with a Glow Ink sheep fenced in on top.*

- In full sunlight it makes 60 FE/t, less at dawn, dusk and in rain, and nothing at night.
- Under block light it makes up to 40 FE/t.
- A Glow Ink sheep standing on it, or on the panels around it (up to two blocks above), gives the full 40 FE/t, day or night, even underground. Fence one in over a row of panels.

Its cells glow brighter the more it makes: dim at dawn, dusk or in rain, half lit under a Glow Ink sheep at night, fully lit in the midday sun, and dark when it makes nothing.

It pushes its energy into blocks beside and below it.

A comparator reads how much it makes: 15 in the midday sun, 10 under a Glow Ink sheep, 0 in the dark.

## Dust

Panels gather dust: over half an hour a panel loses up to half its power. Rain on it washes it clean, and a Brush cleans it at once. Panels under a roof, such as ones lit by Glow Ink sheep underground, need brushing now and then.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:glow_panel" fallbackText="" />
</Row>
