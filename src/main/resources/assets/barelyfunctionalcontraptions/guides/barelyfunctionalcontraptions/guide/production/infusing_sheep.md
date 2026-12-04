---
navigation:
  title: Infusing Sheep
  parent: production/index.md
  icon: minecraft:iron_ingot
  position: 1
---

# Infusing Sheep

Sheep are infused at a powered Infusion Altar (see its chapter): the resource in the centre, two of its blocks and a rarity item round it, and a grown sheep standing beside it.

<GameScene zoom="3" interactive={true}>
  <Block id="minecraft:grass_block" x="-3" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="0" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="1" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="2" />
  <Block id="minecraft:grass_block" x="-3" y="0" z="3" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="0" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="1" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="2" />
  <Block id="minecraft:grass_block" x="-2" y="0" z="3" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="0" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="1" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="2" />
  <Block id="minecraft:grass_block" x="-1" y="0" z="3" />
  <Block id="minecraft:grass_block" x="0" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="0" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="0" y="0" z="0" />
  <Block id="minecraft:grass_block" x="0" y="0" z="1" />
  <Block id="minecraft:grass_block" x="0" y="0" z="2" />
  <Block id="minecraft:grass_block" x="0" y="0" z="3" />
  <Block id="minecraft:grass_block" x="1" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="1" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="1" y="0" z="0" />
  <Block id="minecraft:grass_block" x="1" y="0" z="1" />
  <Block id="minecraft:grass_block" x="1" y="0" z="2" />
  <Block id="minecraft:grass_block" x="1" y="0" z="3" />
  <Block id="minecraft:grass_block" x="2" y="0" z="-2" />
  <Block id="minecraft:grass_block" x="2" y="0" z="-1" />
  <Block id="minecraft:grass_block" x="2" y="0" z="0" />
  <Block id="minecraft:grass_block" x="2" y="0" z="1" />
  <Block id="minecraft:grass_block" x="2" y="0" z="2" />
  <Block id="minecraft:grass_block" x="2" y="0" z="3" />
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
  <Entity id="minecraft:sheep" x="-1.5" y="1" z="2.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:iron',uses_remaining:100}},NoAI:1b}" />
  <Entity id="minecraft:sheep" x="2.5" y="1" z="2.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:gold',uses_remaining:100}},NoAI:1b}" />
  <DiamondAnnotation pos="0.5 1.5 0.5" color="#ffcc66ff">
    The resource in the centre, its catalysts round it, and the altar powered.
  </DiamondAnnotation>
</GameScene>

*A plain sheep beside a powered altar, and the Iron and Gold sheep it made.*

- Its fleece takes the resource's colour, and small blocks of the resource grow out of it.
- Each infusion lasts 100 shearings by default.
- Breed infused sheep with wheat and the lamb is born infused too.
- Kill an infused sheep with its wool for a little extra.
- Some sheep are found already infused: Wood sheep among the sheep of forests and taigas, and Stone sheep wandering on cave floors.
- In creative, the Resource Wool tab has a spawn egg for every sheep, which spawns it already infused.

Right-clicking a sheep with a resource does nothing now; wheat, dyes and shears behave as usual. A server can bring hand feeding back in the config ([infusion_altar] handFeedingMaxTier).

## More resources

Data packs can add any resource, and operators can run /bfc generate to make one for every metal in the modpack. Generated sheep take 2 of the block, an ingot and a Golden Carrot.
