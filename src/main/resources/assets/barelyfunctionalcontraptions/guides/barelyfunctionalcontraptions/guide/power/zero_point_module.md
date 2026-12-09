---
navigation:
  title: Zero Point Module
  parent: power/index.md
  icon: barelyfunctionalcontraptions:zero_point_energy_module
  position: 7
item_ids:
  - barelyfunctionalcontraptions:zero_point_energy_module
---

# Zero Point Module

*Late Game*

Place two modules facing each other, on a floor and ceiling or on two walls, with open space between them.

<GameScene zoom="2" interactive={true}>
  <Block id="minecraft:end_stone" x="-2" y="0" z="-2" />
  <Block id="minecraft:end_stone" x="-2" y="0" z="-1" />
  <Block id="minecraft:end_stone" x="-2" y="0" z="0" />
  <Block id="minecraft:end_stone" x="-2" y="0" z="1" />
  <Block id="minecraft:end_stone" x="-2" y="0" z="2" />
  <Block id="minecraft:end_stone" x="-1" y="0" z="-2" />
  <Block id="minecraft:end_stone" x="-1" y="0" z="-1" />
  <Block id="minecraft:end_stone" x="-1" y="0" z="0" />
  <Block id="minecraft:end_stone" x="-1" y="0" z="1" />
  <Block id="minecraft:end_stone" x="-1" y="0" z="2" />
  <Block id="minecraft:end_stone" x="0" y="0" z="-2" />
  <Block id="minecraft:end_stone" x="0" y="0" z="-1" />
  <Block id="minecraft:end_stone" x="0" y="0" z="0" />
  <Block id="minecraft:end_stone" x="0" y="0" z="1" />
  <Block id="minecraft:end_stone" x="0" y="0" z="2" />
  <Block id="minecraft:end_stone" x="1" y="0" z="-2" />
  <Block id="minecraft:end_stone" x="1" y="0" z="-1" />
  <Block id="minecraft:end_stone" x="1" y="0" z="0" />
  <Block id="minecraft:end_stone" x="1" y="0" z="1" />
  <Block id="minecraft:end_stone" x="1" y="0" z="2" />
  <Block id="minecraft:end_stone" x="2" y="0" z="-2" />
  <Block id="minecraft:end_stone" x="2" y="0" z="-1" />
  <Block id="minecraft:end_stone" x="2" y="0" z="0" />
  <Block id="minecraft:end_stone" x="2" y="0" z="1" />
  <Block id="minecraft:end_stone" x="2" y="0" z="2" />
  <Block id="barelyfunctionalcontraptions:zero_point_energy_module" x="0" y="1" z="0" p:facing="up" p:linked="true" />
  <Block id="barelyfunctionalcontraptions:zero_point_energy_module" x="0" y="6" z="0" p:facing="down" p:linked="true" />
  <Block id="minecraft:obsidian" x="-1" y="7" z="0" />
  <Block id="minecraft:obsidian" x="-1" y="7" z="1" />
  <Block id="minecraft:obsidian" x="0" y="7" z="0" />
  <Block id="minecraft:obsidian" x="0" y="7" z="1" />
  <Block id="minecraft:obsidian" x="-1" y="1" z="1" />
  <Block id="minecraft:obsidian" x="-1" y="2" z="1" />
  <Block id="minecraft:obsidian" x="-1" y="3" z="1" />
  <Block id="minecraft:obsidian" x="-1" y="4" z="1" />
  <Block id="minecraft:obsidian" x="-1" y="5" z="1" />
  <Block id="minecraft:obsidian" x="-1" y="6" z="1" />
  <Entity id="minecraft:sheep" x="0.5" y="2.5" z="0.5" rotationY="-45" data="{'neoforge:attachments':{'barelyfunctionalcontraptions:sheep_infusion':{resource:'barelyfunctionalcontraptions:dragon',uses_remaining:100}},NoAI:1b}" />
  <Block id="barelyfunctionalcontraptions:energy_cable" x="-1" y="1" z="0" p:north="cable" p:south="none" p:east="machine" p:west="none" p:up="none" p:down="none" />
  <Block id="barelyfunctionalcontraptions:energy_cable" x="-1" y="1" z="-1" p:north="none" p:south="cable" p:east="none" p:west="none" p:up="none" p:down="none" />
  <BoxAnnotation min="0 2 0" max="1 6 1" color="#ffcc66ff" thickness="0.05">
    The beam: up to 16 blocks of open space. 1,000 FE/t for every block of gap.
  </BoxAnnotation>
</GameScene>

*Two modules, floor and ceiling, shuttling a Dragon sheep along their beam.*

- They link with a beam, up to 16 blocks apart. On its own the beam makes nothing.
- Walk a Dragon sheep into the beam: it catches the sheep and carries it back and forth between the modules. While it does, the pair makes 1,000 FE/t for every block of gap. One sheep a pair.
- Break a module, or block the beam, and the sheep drops and walks off.
- Take the energy from either end.
- A comparator against either module reads the gap (1 to 15) while the beam holds a Dragon sheep, 0 when it makes nothing.
- Stained glass in the gap colours the beam.
- The beam burns anything that walks into it.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:zero_point_energy_module" fallbackText="" />
</Row>
