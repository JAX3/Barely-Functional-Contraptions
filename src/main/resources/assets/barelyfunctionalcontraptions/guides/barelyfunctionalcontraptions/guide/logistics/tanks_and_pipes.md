---
navigation:
  title: Tanks and Pipes
  parent: logistics/index.md
  icon: barelyfunctionalcontraptions:fluid_tank
  position: 2
item_ids:
  - barelyfunctionalcontraptions:fluid_tank
  - barelyfunctionalcontraptions:fluid_pipe
  - barelyfunctionalcontraptions:item_pipe
---

# Tanks and Pipes

## Fluid Tank

Holds 16 buckets of one fluid. Touching tanks join into one big tank that fills from the bottom up. Use buckets on it, or connect pipes on any side.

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
  <Block id="minecraft:stone" x="3" y="0" z="-1" />
  <Block id="minecraft:stone" x="3" y="0" z="0" />
  <Block id="minecraft:stone" x="3" y="0" z="1" />
  <Block id="barelyfunctionalcontraptions:fluid_tank" x="-2" y="1" z="0" />
  <Block id="barelyfunctionalcontraptions:fluid_tank" x="-2" y="2" z="0" />
  <Block id="barelyfunctionalcontraptions:fluid_pipe" x="-1" y="1" z="0" p:north="none" p:south="none" p:east="cable" p:west="machine" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:fluid_pipe" x="0" y="1" z="0" p:north="none" p:south="none" p:east="machine" p:west="cable" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:mycelial_generator" x="1" y="1" z="0" p:facing="south" />
  <Block id="minecraft:chest" x="3" y="1" z="0" p:facing="south" />
  <Block id="barelyfunctionalcontraptions:item_pipe" x="3" y="2" z="0" p:north="none" p:south="none" p:east="none" p:west="cable" p:up="none" p:down="pull" />
  <Block id="barelyfunctionalcontraptions:item_pipe" x="2" y="2" z="0" p:north="none" p:south="none" p:east="cable" p:west="cable" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:item_pipe" x="1" y="2" z="0" p:north="none" p:south="none" p:east="cable" p:west="none" p:up="none" p:down="machine" />
  <DiamondAnnotation pos="-1.5 2.5 0.5" color="#ff66ddff">
    Touching tanks join into one tank that fills from the bottom up.
  </DiamondAnnotation>
  <DiamondAnnotation pos="3.5 2.5 0.5" color="#ffff9933">
    An Item Pipe set to Pull (orange) empties the chest into the generator.
  </DiamondAnnotation>
</GameScene>

*Two tanks joined into one, piping water to a generator; an item pipe feeds it mushrooms.*

## Fluid Pipe

Carries fluid between anything that holds it, up to 4 buckets a tick. Machines are filled first, then tanks.

Item Pipes carry items the same way, up to 16 a tick, taking only from output slots so chests and machine inputs are never drained.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:fluid_tank" fallbackText="" />
  <RecipesFor id="barelyfunctionalcontraptions:fluid_pipe" fallbackText="" />
  <RecipesFor id="barelyfunctionalcontraptions:item_pipe" fallbackText="" />
</Row>
