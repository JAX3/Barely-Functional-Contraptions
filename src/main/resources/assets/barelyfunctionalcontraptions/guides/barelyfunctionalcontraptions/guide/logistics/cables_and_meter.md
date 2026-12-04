---
navigation:
  title: Cables and Meter
  parent: logistics/index.md
  icon: barelyfunctionalcontraptions:energy_cable
  position: 1
item_ids:
  - barelyfunctionalcontraptions:energy_cable
  - barelyfunctionalcontraptions:energy_meter
---

# Cables and Meter

## Energy Cable

Joins generators, batteries and machines into one network moving up to 100,000 FE/t. Generators power machines first and charge cubes with the rest.

<GameScene zoom="3" interactive={true}>
  <Block id="minecraft:stone" x="-3" y="0" z="-1" />
  <Block id="minecraft:stone" x="-3" y="0" z="0" />
  <Block id="minecraft:stone" x="-3" y="0" z="1" />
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
  <Block id="minecraft:stone" x="3" y="0" z="-1" />
  <Block id="minecraft:stone" x="3" y="0" z="0" />
  <Block id="minecraft:stone" x="3" y="0" z="1" />
  <Block id="barelyfunctionalcontraptions:glow_panel" x="-3" y="1" z="0" p:glow="3" />
  <Block id="barelyfunctionalcontraptions:energy_cable" x="-2" y="1" z="0" p:north="none" p:south="none" p:east="cable" p:west="machine" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:energy_cable" x="-1" y="1" z="0" p:north="none" p:south="none" p:east="machine" p:west="cable" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:energy_meter" x="0" y="1" z="0" p:facing="east" p:screen="south" />
  <Block id="barelyfunctionalcontraptions:energy_cable" x="1" y="1" z="0" p:north="none" p:south="none" p:east="cable" p:west="machine" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:energy_cable" x="2" y="1" z="0" p:north="none" p:south="none" p:east="machine" p:west="cable" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:mechanical_separator" x="3" y="1" z="0" p:facing="south" />
  <DiamondAnnotation pos="0.5 1.5 0.5" color="#ffffcc33">
    The Energy Meter shows the FE/t passing through, in at the back and out at the front.
  </DiamondAnnotation>
</GameScene>

*A Glow Panel powering a separator through cables and an Energy Meter.*

## Energy Meter

Place it between a generator or battery and what it powers: it works out which way the energy flows by itself (in at the back, out at the front). The wrench flips it. Its screens show the FE/t passing through. Right-click for the total, and read it with a comparator: the signal rises with the flow.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:energy_cable" fallbackText="" />
  <RecipesFor id="barelyfunctionalcontraptions:energy_meter" fallbackText="" />
</Row>
