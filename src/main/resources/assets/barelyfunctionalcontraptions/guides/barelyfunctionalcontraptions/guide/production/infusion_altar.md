---
navigation:
  title: Infusion Altar
  parent: production/index.md
  icon: barelyfunctionalcontraptions:infusion_altar
  position: 3
item_ids:
  - barelyfunctionalcontraptions:infusion_altar
---

# Infusion Altar

Every sheep is infused at the Infusion Altar. Put the resource in the centre slot and its catalysts in the slots round it, power the altar, and stand a grown sheep within 2 blocks of it. The sheep takes the resource when the bar fills, and the items are used up then. The altar slows the sheep down while it works, so it doesn't wander off, and lets it go once it's done.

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
  <Block id="barelyfunctionalcontraptions:infusion_altar" x="0" y="1" z="0" p:active="true" />
  <Block id="barelyfunctionalcontraptions:energy_cable" x="0" y="1" z="-1" p:north="none" p:south="machine" p:east="none" p:west="cable" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:energy_cable" x="-1" y="1" z="-1" p:north="none" p:south="none" p:east="cable" p:west="machine" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:glow_panel" x="-2" y="1" z="-1" p:glow="3" />
  <Entity id="minecraft:sheep" x="1.5" y="1" z="1.5" rotationY="-45" data="{NoAI:1b}" />
  <Entity id="minecraft:sheep" x="-1.5" y="1" z="2.5" rotationY="-45" data="{NoAI:1b}" />
  <Block id="minecraft:hopper" x="0" y="2" z="0" p:facing="down" />
  <Block id="minecraft:chest" x="0" y="3" z="0" p:facing="south" />
  <BoxAnnotation min="-2 1 -2" max="3 3 3" color="#ffcc66ff" thickness="0.05">
    The sheep must stand within 2 blocks of the altar.
  </BoxAnnotation>
</GameScene>

*A powered Infusion Altar fed by a hopper, with sheep waiting in its area.*

## The recipe

Most sheep take the same pattern: the ingot (or gem, dust or item) in the centre, 2 of its blocks, and one more item for how rare the sheep is.

- Common, a Wheat: Stone, Wood, Coal, Copper, Hay, Snow, Red and Brown Mushroom.
- Uncommon, a Golden Carrot: Iron, Gold, Redstone, Lapis, Quartz, Glow Ink, Spider, Skeleton.
- Rare, a Golden Apple: Diamond, Emerald, Blaze, Ghast.
- Explosive: TNT, with 2 Gunpowder and a Fire Charge.
- Energy: a Hume Energy Cube, with 2 Lightning Rods.
- Epic, an Eye of Ender: Netherite (with Ancient Debris), Wither Skeleton (with Nether Bricks).

For example, Iron is an Iron Ingot in the centre with 2 Blocks of Iron and a Golden Carrot. They take 20,000 FE over 2.5 seconds.

## Tier 2: legendary sheep

- Wither: Nether Star, with 4 Soul Sand, 2 Bone Blocks, 1 Wither Rose.
- Dragon: Dragon's Breath, with 4 End Stone, 4 Popped Chorus Fruit, 2 Eyes of Ender.
- Warden: Echo Shard, with 4 Sculk, 4 Amethyst Shards, 1 Sculk Catalyst.

Tier 2 takes 200,000 FE over 2.5 seconds.

The catalysts still needed show faded in the empty slots, and the Recipes tab lists every sheep's. Hoppers and pipes can feed it from any side, so it can infuse a pen without you. The spyglass button in its window, or a sneak-right-click with an empty hand, outlines the area the sheep must stand in.

When the resource and all its catalysts are in, the altar gives a one-tick redstone pulse on every side, so a dispenser or piston can bring the next sheep, or a circuit can stop the hoppers. A comparator reads its progress.

Now and then a ritual fizzles (one in ten): one of its catalysts is used up, the resource and the rest stay, the sheep isn't infused, and the altar smokes for 5 seconds before carrying on from half way.

Data packs set a resource's tier, catalysts and power in its "altar" block.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:infusion_altar" fallbackText="" />
</Row>
