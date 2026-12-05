---
navigation:
  title: Implosion Chamber
  parent: production/index.md
  icon: barelyfunctionalcontraptions:implosion_chamber
  position: 7
item_ids:
  - barelyfunctionalcontraptions:implosion_chamber
---

# Implosion Chamber

Cracks Cobblestone into Gravel, and Gravel into Sand, with the blasts of Explosive sheep. Infuse a sheep with TNT at the altar (2 Gunpowder and a Fire Charge round it) for an Explosive sheep.

<GameScene zoom="3" interactive={true}>
  <Block id="minecraft:stone" x="-3" y="0" z="-3" />
  <Block id="minecraft:stone" x="-3" y="0" z="-2" />
  <Block id="minecraft:stone" x="-3" y="0" z="-1" />
  <Block id="minecraft:stone" x="-3" y="0" z="0" />
  <Block id="minecraft:stone" x="-3" y="0" z="1" />
  <Block id="minecraft:stone" x="-3" y="0" z="2" />
  <Block id="minecraft:stone" x="-3" y="0" z="3" />
  <Block id="minecraft:stone" x="-2" y="0" z="-3" />
  <Block id="minecraft:stone" x="-2" y="0" z="-2" />
  <Block id="minecraft:stone" x="-2" y="0" z="-1" />
  <Block id="minecraft:stone" x="-2" y="0" z="0" />
  <Block id="minecraft:stone" x="-2" y="0" z="1" />
  <Block id="minecraft:stone" x="-2" y="0" z="2" />
  <Block id="minecraft:stone" x="-2" y="0" z="3" />
  <Block id="minecraft:stone" x="-1" y="0" z="-3" />
  <Block id="minecraft:stone" x="-1" y="0" z="-2" />
  <Block id="minecraft:stone" x="-1" y="0" z="-1" />
  <Block id="minecraft:stone" x="-1" y="0" z="0" />
  <Block id="minecraft:stone" x="-1" y="0" z="1" />
  <Block id="minecraft:stone" x="-1" y="0" z="2" />
  <Block id="minecraft:stone" x="-1" y="0" z="3" />
  <Block id="minecraft:stone" x="0" y="0" z="-3" />
  <Block id="minecraft:stone" x="0" y="0" z="-2" />
  <Block id="minecraft:stone" x="0" y="0" z="-1" />
  <Block id="minecraft:stone" x="0" y="0" z="0" />
  <Block id="minecraft:stone" x="0" y="0" z="1" />
  <Block id="minecraft:stone" x="0" y="0" z="2" />
  <Block id="minecraft:stone" x="0" y="0" z="3" />
  <Block id="minecraft:stone" x="1" y="0" z="-3" />
  <Block id="minecraft:stone" x="1" y="0" z="-2" />
  <Block id="minecraft:stone" x="1" y="0" z="-1" />
  <Block id="minecraft:stone" x="1" y="0" z="0" />
  <Block id="minecraft:stone" x="1" y="0" z="1" />
  <Block id="minecraft:stone" x="1" y="0" z="2" />
  <Block id="minecraft:stone" x="1" y="0" z="3" />
  <Block id="minecraft:stone" x="2" y="0" z="-3" />
  <Block id="minecraft:stone" x="2" y="0" z="-2" />
  <Block id="minecraft:stone" x="2" y="0" z="-1" />
  <Block id="minecraft:stone" x="2" y="0" z="0" />
  <Block id="minecraft:stone" x="2" y="0" z="1" />
  <Block id="minecraft:stone" x="2" y="0" z="2" />
  <Block id="minecraft:stone" x="2" y="0" z="3" />
  <Block id="minecraft:stone" x="3" y="0" z="-3" />
  <Block id="minecraft:stone" x="3" y="0" z="-2" />
  <Block id="minecraft:stone" x="3" y="0" z="-1" />
  <Block id="minecraft:stone" x="3" y="0" z="0" />
  <Block id="minecraft:stone" x="3" y="0" z="1" />
  <Block id="minecraft:stone" x="3" y="0" z="2" />
  <Block id="minecraft:stone" x="3" y="0" z="3" />
  <Block id="barelyfunctionalcontraptions:implosion_chamber" x="0" y="1" z="0" p:facing="south" p:blasting="true" />
  <Block id="minecraft:hopper" x="0" y="0" z="0" p:facing="south" />
  <Block id="minecraft:chest" x="0" y="2" z="0" p:facing="south" />
  <Entity id="minecraft:sheep" x="-1.5" y="1" z="-0.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:explosive',uses_remaining:100}},NoAI:1b}" />
  <Entity id="minecraft:sheep" x="2.5" y="1" z="-1.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:explosive',uses_remaining:100}},NoAI:1b}" />
  <Entity id="minecraft:sheep" x="1.5" y="1" z="2.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:explosive',uses_remaining:100}},NoAI:1b}" />
  <BoxAnnotation min="-2 1 -2" max="3 3 3" color="#ffff3333" thickness="0.05">
    The 5x5 pen: every 5 seconds it lights the nearest Explosive sheep.
  </BoxAnnotation>
  <DiamondAnnotation pos="0.5 0.5 0.5" color="#ffcccccc">
    A hopper right under it catches everything that rattles out.
  </DiamondAnnotation>
</GameScene>

*An Implosion Chamber with three Explosive sheep in its pen.*

- Keep Explosive sheep in the 5x5 round it. Every 5 seconds, if it has stone to crack, room for what it makes and 1,000 FE, it lights the fuse of the nearest one that has its fleece on.
- The sheep hisses and pops, breaking nothing: the chamber catches the blast, and the Explosive Wool it blows off too, in a slot of its own. Each blast cracks up to 8 items a step: first the Gravel it cracked last time into Sand, then 8 Cobblestone into Gravel. So Cobblestone takes two blasts to become Sand.
- A popped sheep can't blast again until its wool grows back. Explosive sheep regrow their wool on their own, in about 20 seconds; a Grass Seeder in the pen helps the rest.
- A sheep lit any other way in its pen (fire, or your flint and steel) counts too.

Load it by right-clicking it with Cobblestone or Gravel, or with a hopper or pipe; take Sand and Gravel out the same way. Power comes in on every side. Right-click it with an empty hand to open its window: its slots, a fuse to its next spark, its sheep and the Gravel button, which makes it stop at Gravel. Sneak-right-click it to show its pen. A comparator reads how full its output is.

It rattles when it blasts: now and then (one blast in four) a couple of what it cracked spill out onto the floor of its pen. A hopper or pipe right under it catches everything, so nothing spills.

## Making it

- Blue Steel, Obsidian, Blue Steel on top; Explosive Wool, a Functional Machine Block, Explosive Wool in the middle; Blue Steel, a Piston, Blue Steel at the bottom.

## Config

Its sparks, power, batch size and spills, and how fast Explosive sheep regrow their wool, are in the [implosion_chamber] section of the server config.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:implosion_chamber" fallbackText="" />
</Row>
