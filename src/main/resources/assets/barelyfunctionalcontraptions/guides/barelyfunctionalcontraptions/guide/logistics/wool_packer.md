---
navigation:
  title: Wool Packer
  parent: logistics/index.md
  icon: barelyfunctionalcontraptions:wool_packer
  position: 5
item_ids:
  - barelyfunctionalcontraptions:wool_packer
---

# Wool Packer

The Wool Packer presses 9 of the same resource wool into one Wool Bale. Each bale takes 1,000 FE over 1 second.

<GameScene zoom="4" interactive={true}>
  <Block id="minecraft:stone" x="-1" y="0" z="-1" />
  <Block id="minecraft:stone" x="-1" y="0" z="0" />
  <Block id="minecraft:stone" x="-1" y="0" z="1" />
  <Block id="minecraft:stone" x="0" y="0" z="-1" />
  <Block id="minecraft:stone" x="0" y="0" z="0" />
  <Block id="minecraft:stone" x="0" y="0" z="1" />
  <Block id="minecraft:stone" x="1" y="0" z="-1" />
  <Block id="minecraft:stone" x="1" y="0" z="0" />
  <Block id="minecraft:stone" x="1" y="0" z="1" />
  <Block id="barelyfunctionalcontraptions:wool_packer" x="0" y="1" z="0" p:facing="south" p:active="true" />
  <Block id="minecraft:hopper" x="0" y="2" z="0" p:facing="down" />
  <Block id="minecraft:chest" x="0" y="3" z="0" p:facing="south" />
  <Block id="minecraft:hopper" x="1" y="1" z="0" p:facing="east" />
  <Block id="barelyfunctionalcontraptions:wool_bale" x="-1" y="1" z="0" p:axis="y" />
  <DiamondAnnotation pos="0.5 2.5 0.5" color="#ffffcc33">
    Wool in from the top; it takes 1,000 FE a bale.
  </DiamondAnnotation>
</GameScene>

*A hopper feeding a Wool Packer; a placed Wool Bale beside it.*

Right-click it with resource wool, put wool in the left slot of its window, or feed it with a hopper or pipe. The nine pips light up as the wool for the next bale comes in. Hoppers and pipes take the bales out of any side, but never the wool.

Now and then it packs a bale loose: one more wool goes in and puffs away as fluff, so that bale costs 10. It only happens with 10 or more wool in, and Jade shows how much it has lost.

## Separating bales

Put a whole bale in the Mechanical Separator. It takes 15 times the power of one wool, more than its 9 wool would, and as long as those 9 one at a time. In return it gives 12 wool's worth of everything: a third more resources.

An Iron Wool Bale, for example, gives 24-48 raw iron and 24 string for about 300,000 FE, where its 9 wool would give 18-36 raw iron.

Bales stack to 64, so they also carry nine times as much wool in a chest or pipe.

To get the wool back, put a bale on its own in any crafting grid: it gives its 9 wool.

## As a block

A bale can be placed like a hay bale, in the colour of its wool, and softens falls the same way. Breaking it gives the bale back.

## Config

The packer's power and speed, and what bales cost and give in the separator, are in the [wool_packer] section of the server config.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:wool_packer" fallbackText="" />
</Row>
