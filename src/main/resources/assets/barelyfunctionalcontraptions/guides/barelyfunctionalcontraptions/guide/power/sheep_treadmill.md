---
navigation:
  title: Sheep Treadmill
  parent: power/index.md
  icon: barelyfunctionalcontraptions:sheep_treadmill
  position: 2
item_ids:
  - barelyfunctionalcontraptions:sheep_treadmill
---

# Sheep Treadmill

*Early Game*

A belt for a sheep to walk on, two blocks long. Place it facing the way you want the sheep to walk: the wheat hangs at the far end, the generator housing is at your end.

<GameScene zoom="3" interactive={true}>
  <Block id="minecraft:grass_block" x="-2" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="0" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="1" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="2" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="0" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="1" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="2" />
  <Block id="minecraft:grass_block" x="0" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="0" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="0" y="0" z="0" />
  <Block id="minecraft:grass_block" x="0" y="0" z="1" />
  <Block id="minecraft:grass_block" x="0" y="0" z="2" />
  <Block id="minecraft:grass_block" x="1" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="1" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="1" y="0" z="0" />
  <Block id="minecraft:grass_block" x="1" y="0" z="1" />
  <Block id="minecraft:grass_block" x="1" y="0" z="2" />
  <Block id="minecraft:grass_block" x="2" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="2" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="2" y="0" z="0" />
  <Block id="minecraft:grass_block" x="2" y="0" z="1" />
  <Block id="minecraft:grass_block" x="2" y="0" z="2" />
  <Block id="minecraft:grass_block" x="3" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="3" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="3" y="0" z="0" />
  <Block id="minecraft:grass_block" x="3" y="0" z="1" />
  <Block id="minecraft:grass_block" x="3" y="0" z="2" />
  <Block id="barelyfunctionalcontraptions:sheep_treadmill" x="0" y="1" z="0" p:facing="east" p:part="0" p:running="true" />
  <Block id="barelyfunctionalcontraptions:sheep_treadmill" x="1" y="1" z="0" p:facing="east" p:part="1" p:running="true" />
  <Entity id="minecraft:sheep" x="0.5" y="1.375" z="0.5" rotationY="-90" data="{NoAI:1b}" />
  <Block id="barelyfunctionalcontraptions:energy_cable" x="-1" y="1" z="0" p:north="none" p:south="none" p:east="machine" p:west="machine" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:mechanical_separator" x="-2" y="1" z="0" p:facing="south" />
  <DiamondAnnotation pos="1.5 2.5 0.5" color="#ffffcc33">
    The wheat hangs at the far end; the sheep walks towards it.
  </DiamondAnnotation>
  <DiamondAnnotation pos="-0.5 1.5 0.5" color="#ffffcc33">
    Power comes out round the generator housing, at the end you placed it from.
  </DiamondAnnotation>
</GameScene>

*A sheep walking the treadmill, powering a separator.*

Put Wheat or Hay Bales in it (right-click, or a hopper or pipe). While it has food and no sheep, it calls the nearest grown sheep within 8 blocks over, and the sheep hops onto the belt. You can also lead one on. The sheep walks for the wheat and turns the belt.

## Power

- 20 FE/t while a sheep walks. Each level of Speed adds a fifth more; Slowness takes as much off.
- A sheared sheep runs lighter: a quarter more.
- It pushes its power into the blocks around the generator housing, up to 200 FE/t, and stores 20,000 FE.

## Upkeep

- One Wheat lasts 30 seconds of walking, a Hay Bale four and a half minutes. Without food the sheep wanders off.
- After 2 minutes the sheep is worn out. It steps off and rests for 30 seconds before it will walk again; put a fresh sheep on meanwhile. Sheep bred for Endurance walk for longer.
- While its buffer is full the sheep stands still and eats nothing.

Lambs are too small for the belt.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:sheep_treadmill" fallbackText="" />
</Row>
