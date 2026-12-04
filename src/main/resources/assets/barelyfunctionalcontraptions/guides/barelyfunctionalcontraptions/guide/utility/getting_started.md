---
navigation:
  title: Getting Started
  parent: utility/index.md
  icon: barelyfunctionalcontraptions:functional_machine_block
  position: 1
item_ids:
  - barelyfunctionalcontraptions:functional_machine_block
  - barelyfunctionalcontraptions:blue_steel
  - barelyfunctionalcontraptions:blue_steel_block
  - barelyfunctionalcontraptions:contraptions_manual
---

# Getting Started

Barely Functional Contraptions makes power from mushrooms, light and empty space, and grows resources on sheep.

<GameScene zoom="4" interactive={true}>
  <Block id="minecraft:grass_block" x="-1" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="0" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="1" />
  <Block id="minecraft:grass_block" x="0" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="0" y="0" z="0" />
  <Block id="minecraft:grass_block" x="0" y="0" z="1" />
  <Block id="minecraft:grass_block" x="1" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="1" y="0" z="0" />
  <Block id="minecraft:grass_block" x="1" y="0" z="1" />
  <Block id="barelyfunctionalcontraptions:functional_machine_block" x="0" y="1" z="0" />
</GameScene>

*The Functional Machine Block, the casing every machine is built round.*

## The machine casing

Every machine is built around a Functional Machine Block: craft it from Blue Steel, copper ingots and redstone, and use it in the machine recipes.

## Blue Steel

Every contraption's recipe takes Blue Steel where it would take an Iron Ingot: craft one from an Iron Ingot and any wool. Nine make a Block of Blue Steel, which recipes take where they'd take a Block of Iron (and it gives the nine back).

## The loop

- Mycelial Generators burn mushrooms and water to make Forge Energy (FE).
- Infuse sheep with a resource (an iron ingot, a diamond...) at an Infusion Altar to change their wool.
- Shear them for resource wool, and turn the wool back into resources in a Mechanical Separator powered by FE.
- Mushroom sheep give the generators their fuel, which closes the loop.

Sneak and right-click a sheep with an empty hand to see what it is infused with. JEI and Jade, if installed, show recipes and machine details.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:functional_machine_block" fallbackText="" />
  <RecipesFor id="barelyfunctionalcontraptions:blue_steel" fallbackText="" />
  <RecipesFor id="barelyfunctionalcontraptions:blue_steel_block" fallbackText="" />
  <RecipesFor id="barelyfunctionalcontraptions:contraptions_manual" fallbackText="" />
</Row>
