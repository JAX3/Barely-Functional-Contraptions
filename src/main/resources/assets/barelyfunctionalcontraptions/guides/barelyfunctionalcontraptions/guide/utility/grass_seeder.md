---
navigation:
  title: Grass Seeder
  parent: utility/index.md
  icon: barelyfunctionalcontraptions:grass_seeder
  position: 4
item_ids:
  - barelyfunctionalcontraptions:grass_seeder
---

# Grass Seeder

Keeps a sheep pen green. Sheep eat grass down to dirt, and a sheared sheep only grows its wool back when it eats, so a bare pen is a slow pen. Place the Seeder in the middle of one.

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
  <Block id="minecraft:dirt" x="-2" y="0" z="1" />
  <Block id="minecraft:dirt" x="1" y="0" z="-2" />
  <Block id="minecraft:dirt" x="2" y="0" z="2" />
  <Block id="barelyfunctionalcontraptions:grass_seeder" x="0" y="1" z="0" />
  <Block id="minecraft:short_grass" x="-1" y="1" z="-2" />
  <Block id="minecraft:short_grass" x="2" y="1" z="-1" />
  <Block id="minecraft:short_grass" x="-2" y="1" z="2" />
  <Block id="minecraft:short_grass" x="1" y="1" z="1" />
  <Entity id="minecraft:sheep" x="-0.5" y="1" z="1.5" rotationY="-45" data="{Sheared:1b,NoAI:1b}" />
  <Entity id="minecraft:sheep" x="2.5" y="1" z="0.5" rotationY="-45" data="{Sheared:1b,NoAI:1b}" />
  <Entity id="minecraft:sheep" x="-1.5" y="1" z="-0.5" rotationY="-45" data="{NoAI:1b}" />
  <BoxAnnotation min="-2 0 -2" max="3 1 3" color="#ff55cc33" thickness="0.05">
    The 5x5 ground it tends: bare dirt back to grass, then short grass.
  </BoxAnnotation>
</GameScene>

*A Grass Seeder in the middle of a pen of sheared sheep.*

- Every 2 seconds it tends one block of the 5x5 ground around it: dirt that's been eaten bare goes back to grass. Once it's all grass, it grows short grass on up to 40% of it, for the sheep to eat instead.
- While it has fuel, sheared sheep standing in its area graze four times as often, so their wool comes back much sooner. Sheep with their fleece on are left alone.
- Fuel: right-click it with Bone Meal (one tends 8 blocks), or feed it from a hopper or pipe. Or give it FE and water: 800 FE and 10 mB a block, from cables, pipes or a Water Bucket. It uses power and water first and saves its Bone Meal.
- With nothing to tend, it overgrows: its short grass shoots up into tall grass, which sheep can't eat and Automatic Shears can't see them in. Switch Trim on in its window (the shears button) and it cuts the tall grass back instead.
- A comparator reads how green its area is.

Right-click it with an empty hand to open its window: power and water, a map of its ground (grass, short grass, bare dirt), how green it is, its Bone Meal, and how many sheep are grazing. Its spyglass button, or a sneak-right-click with an empty hand, outlines its area. It pairs well with Automatic Shears on the same pen, and with a Static Generator, whose sheep only count with their fleece on.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:grass_seeder" fallbackText="" />
</Row>
