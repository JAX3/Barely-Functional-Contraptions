---
navigation:
  title: Fluid Reservoir
  parent: production/index.md
  icon: barelyfunctionalcontraptions:fluid_reservoir
  position: 9
item_ids:
  - barelyfunctionalcontraptions:fluid_reservoir
---

# Fluid Reservoir

Place it on top of an infinite water source and it fills with a bucket of water a second, which it pushes into tanks and generators beside it.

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
  <Block id="minecraft:water" x="0" y="0" z="0" />
  <Block id="minecraft:water" x="-1" y="0" z="0" />
  <Block id="barelyfunctionalcontraptions:fluid_reservoir" x="0" y="1" z="0" p:fill="4" />
  <Block id="barelyfunctionalcontraptions:mycelial_generator" x="1" y="1" z="0" p:facing="south" />
  <DiamondAnnotation pos="0.5 0.5 0.5" color="#ff66ddff">
    It needs an infinite water source under it (two water sources side by side).
  </DiamondAnnotation>
</GameScene>

*A Fluid Reservoir on infinite water, feeding a Mycelial Generator beside it.*

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:fluid_reservoir" fallbackText="" />
</Row>
