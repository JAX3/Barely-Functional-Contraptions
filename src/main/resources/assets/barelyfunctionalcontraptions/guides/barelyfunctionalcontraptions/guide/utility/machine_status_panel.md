---
navigation:
  title: Machine Status Panel
  parent: utility/index.md
  icon: barelyfunctionalcontraptions:status_panel
  position: 5
item_ids:
  - barelyfunctionalcontraptions:status_panel
---

# Machine Status Panel

A thin screen that hangs on a wall and shows how up to 4 machines are doing, all in one place. It needs no power.

<GameScene zoom="3" interactive={true}>
  <Block id="minecraft:stone" x="-3" y="0" z="-1" />
  <Block id="minecraft:stone" x="-3" y="0" z="0" />
  <Block id="minecraft:stone" x="-3" y="0" z="1" />
  <Block id="minecraft:stone" x="-3" y="0" z="2" />
  <Block id="minecraft:stone" x="-2" y="0" z="-1" />
  <Block id="minecraft:stone" x="-2" y="0" z="0" />
  <Block id="minecraft:stone" x="-2" y="0" z="1" />
  <Block id="minecraft:stone" x="-2" y="0" z="2" />
  <Block id="minecraft:stone" x="-1" y="0" z="-1" />
  <Block id="minecraft:stone" x="-1" y="0" z="0" />
  <Block id="minecraft:stone" x="-1" y="0" z="1" />
  <Block id="minecraft:stone" x="-1" y="0" z="2" />
  <Block id="minecraft:stone" x="0" y="0" z="-1" />
  <Block id="minecraft:stone" x="0" y="0" z="0" />
  <Block id="minecraft:stone" x="0" y="0" z="1" />
  <Block id="minecraft:stone" x="0" y="0" z="2" />
  <Block id="minecraft:stone" x="1" y="0" z="-1" />
  <Block id="minecraft:stone" x="1" y="0" z="0" />
  <Block id="minecraft:stone" x="1" y="0" z="1" />
  <Block id="minecraft:stone" x="1" y="0" z="2" />
  <Block id="minecraft:stone" x="2" y="0" z="-1" />
  <Block id="minecraft:stone" x="2" y="0" z="0" />
  <Block id="minecraft:stone" x="2" y="0" z="1" />
  <Block id="minecraft:stone" x="2" y="0" z="2" />
  <Block id="minecraft:stone" x="3" y="0" z="-1" />
  <Block id="minecraft:stone" x="3" y="0" z="0" />
  <Block id="minecraft:stone" x="3" y="0" z="1" />
  <Block id="minecraft:stone" x="3" y="0" z="2" />
  <Block id="minecraft:stone_bricks" x="-1" y="1" z="-1" />
  <Block id="minecraft:stone_bricks" x="-1" y="2" z="-1" />
  <Block id="minecraft:stone_bricks" x="-1" y="3" z="-1" />
  <Block id="minecraft:stone_bricks" x="0" y="1" z="-1" />
  <Block id="minecraft:stone_bricks" x="0" y="2" z="-1" />
  <Block id="minecraft:stone_bricks" x="0" y="3" z="-1" />
  <Block id="minecraft:stone_bricks" x="1" y="1" z="-1" />
  <Block id="minecraft:stone_bricks" x="1" y="2" z="-1" />
  <Block id="minecraft:stone_bricks" x="1" y="3" z="-1" />
  <Block id="barelyfunctionalcontraptions:status_panel" x="-1" y="2" z="0" p:facing="south" p:joined_left="false" p:joined_right="true" p:joined_up="true" p:joined_down="false" />
  <Block id="barelyfunctionalcontraptions:status_panel" x="-1" y="3" z="0" p:facing="south" p:joined_left="false" p:joined_right="true" p:joined_up="false" p:joined_down="true" />
  <Block id="barelyfunctionalcontraptions:status_panel" x="0" y="2" z="0" p:facing="south" p:joined_left="true" p:joined_right="true" p:joined_up="true" p:joined_down="false" />
  <Block id="barelyfunctionalcontraptions:status_panel" x="0" y="3" z="0" p:facing="south" p:joined_left="true" p:joined_right="true" p:joined_up="false" p:joined_down="true" />
  <Block id="barelyfunctionalcontraptions:status_panel" x="1" y="2" z="0" p:facing="south" p:joined_left="true" p:joined_right="false" p:joined_up="true" p:joined_down="false" />
  <Block id="barelyfunctionalcontraptions:status_panel" x="1" y="3" z="0" p:facing="south" p:joined_left="true" p:joined_right="false" p:joined_up="false" p:joined_down="true" />
  <Block id="barelyfunctionalcontraptions:blaze_furnace" x="-3" y="1" z="2" p:facing="south" />
  <Block id="barelyfunctionalcontraptions:chiller" x="3" y="1" z="2" p:facing="south" />
  <Block id="barelyfunctionalcontraptions:mechanical_separator" x="0" y="1" z="2" p:facing="south" />
  <DiamondAnnotation pos="0.5 2.5 0.5" color="#ff66cc66">
    Six panels joined into one 3x2 screen: 4 machines a panel.
  </DiamondAnnotation>
</GameScene>

*A 3x2 Machine Status Panel on a wall, watching the machines in front of it.*

- Put panels side by side and on top of each other in a rectangle, up to 3x3, and they join into one bigger screen with 4 machines for each panel (36 on a 3x3).
- Link machines with the Barely Functional Wrench: click the panel with it (the wrench glows), then each machine within 200 blocks (again to unlink it), then the panel again to finish.
- Each machine gets two lines: its name with a lamp, then its status and one number that suits it (FE/t for a generator, progress or stored energy for the rest). Green is working, amber waiting, red a problem, grey idle. A machine that's been broken reads Missing.
- A comparator reads how many of its machines have a problem, up to 15: put a lamp or a bell on it for an alarm.

Right-click it with an empty hand for its window: name machines, move them up or down, unlink them, switch which ones' problems set off the alarm, sort the screen, change its colours, or make its comparator count working machines instead.

## Recipes

<Row>
  <RecipesFor id="barelyfunctionalcontraptions:status_panel" fallbackText="" />
</Row>
