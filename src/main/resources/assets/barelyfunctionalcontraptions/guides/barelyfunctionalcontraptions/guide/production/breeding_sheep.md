---
navigation:
  title: Breeding Sheep
  parent: production/index.md
  icon: minecraft:wheat
  position: 4
---

# Breeding Sheep

Every sheep has three stats from 1 to 10. Wild sheep are all 1s.

<GameScene zoom="4" interactive={true}>
  <Block id="minecraft:grass_block" x="-2" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="0" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="1" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="2" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="0" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="1" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="2" />
  <Block id="minecraft:grass_block" x="0" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="0" y="0" z="0" />
  <Block id="minecraft:grass_block" x="0" y="0" z="1" />
  <Block id="minecraft:grass_block" x="0" y="0" z="2" />
  <Block id="minecraft:grass_block" x="1" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="1" y="0" z="0" />
  <Block id="minecraft:grass_block" x="1" y="0" z="1" />
  <Block id="minecraft:grass_block" x="1" y="0" z="2" />
  <Block id="minecraft:grass_block" x="2" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="2" y="0" z="0" />
  <Block id="minecraft:grass_block" x="2" y="0" z="1" />
  <Block id="minecraft:grass_block" x="2" y="0" z="2" />
  <Entity id="minecraft:sheep" x="-0.5" y="1" z="1.5" rotationY="-60" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:iron',uses_remaining:100}},NoAI:1b}" />
  <Entity id="minecraft:sheep" x="1.5" y="1" z="1.5" rotationY="-30" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:iron',uses_remaining:100}},NoAI:1b}" />
  <Entity id="minecraft:sheep" x="0.5" y="1" z="-0.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:iron',uses_remaining:100}},Age:-24000,NoAI:1b}" />
</GameScene>

*Two Iron sheep and their lamb, born infused.*

- Yield: more wool per shearing. Yield 10 gives about 2.35 times as much.
- Growth: sheared wool grows back on its own, without grass. At Growth 10 it takes about 11 seconds.
- Endurance: an infusion lasts more shearings. Endurance 10 makes it last 1.9 times as long.

A lamb gets the average of its parents' stats, with a 1 in 4 chance of each going up one (and a small chance of one down). Keep breeding your best sheep together to push a line up.

Sneak and right-click a sheep with an empty hand to see its stats, or look at it with Jade.

Lambs of infused sheep are born infused too, and their own Endurance counts.
