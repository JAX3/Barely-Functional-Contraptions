#!/usr/bin/env python3
"""
Builds the GuideME version of the Contraptions Manual from the manual itself.

  python3 tools/guideme/build_guide.py          # write the pages
  python3 tools/guideme/build_guide.py --check  # fail if the pages are out of date (run before a release)

Reads   src/main/resources/assets/barelyfunctionalcontraptions/guide/en_us.json (the manual's chapters) and the
        built-in sheep resources (for the Recipes pages).
Writes  src/main/resources/assets/barelyfunctionalcontraptions/guides/barelyfunctionalcontraptions/guide/
        index.md, one folder per manual tab (power, logistics, production, utility) with a page per chapter, and
        recipes/ for the manual's Recipes tab.

Each machine's page gets a 3D diagram (a GuideME GameScene, drawn from the DIAGRAMS below: the machine, the sheep it
uses and its working area, outlined) after its first paragraph, and the crafting recipes of its items at the end.
The chapters' text is the manual's, word for word, so edit the manual (en_us.json) and run this again.
"""
import glob
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
NS = "barelyfunctionalcontraptions"
ASSETS = os.path.join(ROOT, "src/main/resources/assets", NS)
MANUAL = os.path.join(ASSETS, "guide/en_us.json")
RESOURCES = os.path.join(ROOT, "src/main/resources/data", NS, NS, "sheep_resources")
OUT = os.path.join(ASSETS, "guides", NS, "guide")

TABS = [("power", "Power", "hume_energy_cube"), ("logistics", "Logistics", "fluid_pipe"),
        ("production", "Production", "mechanical_separator"), ("utility", "Utility", "wrench")]


def slug(title):
    return re.sub(r"[^a-z0-9]+", "_", title.lower().replace("i/o", "io")).strip("_")


# ----------------------------------------------------------------------------------------------------------------
# Diagram helpers. Scenes are built on a grass floor at y=0; machines stand at y=1. Machines face south (+z), towards
# the default camera.
# ----------------------------------------------------------------------------------------------------------------

def block(id, x, y, z, **props):
    if ":" not in id:
        id = NS + ":" + id
    p = "".join(f' p:{k}="{str(v).lower()}"' for k, v in props.items())
    return f'  <Block id="{id}" x="{x}" y="{y}" z="{z}"{p} />'


def floor(x0, x1, z0, z1, id="minecraft:grass_block", y=0):
    return [block(id, x, y, z) for x in range(x0, x1 + 1) for z in range(z0, z1 + 1)]


def sheep(resource, x, z, y=1, rot=-45, sheared=False, baby=False):
    """A sheep (infused with resource, if given) standing at block column x, z."""
    tags = []
    if resource:
        tags.append(f"'neoforge:attachments':{{'{NS}:sheep_infusion':{{resource:'{NS}:{resource}',uses_remaining:100}}}}")
    if sheared:
        tags.append("Sheared:1b")
    if baby:
        tags.append("Age:-24000")
    tags.append("NoAI:1b")
    return f'  <Entity id="minecraft:sheep" x="{x + 0.5}" y="{y}" z="{z + 0.5}" rotationY="{rot}" data="{{{",".join(tags)}}}" />'


def area(x0, y0, z0, x1, y1, z1, colour, text):
    """An outline round blocks x0..x1, y0..y1, z0..z1 (inclusive), with a tooltip."""
    # The tooltip goes on its own line: on the tag's line it would be read as inline text, not part of the scene.
    return (f'  <BoxAnnotation min="{x0} {y0} {z0}" max="{x1 + 1} {y1 + 1} {z1 + 1}" color="{colour}" thickness="0.05">\n'
            f"    {text}\n  </BoxAnnotation>")


def note(x, y, z, colour, text):
    return f'  <DiamondAnnotation pos="{x + 0.5} {y + 0.5} {z + 0.5}" color="{colour}">\n    {text}\n  </DiamondAnnotation>'


def cable(id, x, y, z, **sides):
    """An Energy Cable, Fluid Pipe or Item Pipe with the given sides (cable, machine, pull, push); the rest none."""
    props = {d: sides.get(d, "none") for d in ("north", "south", "east", "west", "up", "down")}
    return block(id, x, y, z, **props)


def scene(lines, zoom=3, caption=None):
    out = [f'<GameScene zoom="{zoom}" interactive={{true}}>'] + lines + ["</GameScene>"]
    if caption:
        out.append("")
        out.append(f"*{caption}*")
    return "\n".join(out)


AREA = "#ff66ccff"
HOT = "#ffff6633"
COLD = "#ff66ddff"
POWER = "#ffffcc33"


def ring(x0, x1, z0, z1):
    """The block columns round the edge of a rectangle, for fences."""
    return [(x, z) for x in range(x0, x1 + 1) for z in range(z0, z1 + 1) if x in (x0, x1) or z in (z0, z1)]


def fence(x0, x1, z0, z1, y=1, id="minecraft:oak_fence"):
    return [block(id, x, y, z) for x, z in ring(x0, x1, z0, z1)]


# ----------------------------------------------------------------------------------------------------------------
# One diagram per machine chapter, keyed by the chapter's slug.
# ----------------------------------------------------------------------------------------------------------------

def d_getting_started():
    return scene(floor(-1, 1, -1, 1) + [block("functional_machine_block", 0, 1, 0)], zoom=4,
                 caption="The Functional Machine Block, the casing every machine is built round.")


def d_glow_panels():
    lines = floor(-1, 3, -1, 1)
    lines += [block("glow_panel", x, 1, 0, glow=3) for x in range(0, 3)]
    lines += [block("glow_panel", x, 1, 1, glow=3) for x in range(0, 3)]
    lines += [sheep("glow_ink", 1, 0, y=1.375)]
    lines += [block("minecraft:oak_fence", x, 1, z) for x, z in [(-1, -1), (-1, 0), (-1, 1), (3, -1), (3, 0), (3, 1)]]
    lines += floor(-1, 3, -3, -2)
    lines += [cable("energy_cable", 1, 1, -1, south="machine", north="machine"), block("mechanical_separator", 1, 1, -2, facing="south")]
    lines += [note(1, 1, 0, POWER, "A Glow Ink sheep on a panel lights it, and the panels round it, day or night.")]
    return scene(lines, caption="A row of Glow Panels with a Glow Ink sheep fenced in on top.")


def d_sheep_treadmill():
    lines = floor(-2, 3, -2, 2)
    lines += [block("sheep_treadmill", 0, 1, 0, facing="east", part=0, running="true"),
              block("sheep_treadmill", 1, 1, 0, facing="east", part=1, running="true")]
    lines += [sheep(None, 0, 0, y=1.375, rot=-90)]
    lines += [cable("energy_cable", -1, 1, 0, east="machine", west="machine"), block("mechanical_separator", -2, 1, 0, facing="south")]
    lines += [note(1, 2, 0, POWER, "The wheat hangs at the far end; the sheep walks towards it."),
              note(-1, 1, 0, POWER, "Power comes out round the generator housing, at the end you placed it from.")]
    return scene(lines, caption="A sheep walking the treadmill, powering a separator.")


def d_blaze_furnace():
    lines = floor(-3, 3, -3, 3)
    lines += [block("blaze_furnace", 0, 1, 0, facing="south", lit="true")]
    lines += [sheep("blaze", x, z) for x, z in [(-2, -1), (1, -2), (2, 1), (-1, 2)]]
    lines += [area(-2, 1, -2, 2, 2, 2, HOT, "The 5x5 area, on the furnace's level or on top of it: up to four Blaze sheep count.")]
    return scene(lines, caption="Four Blaze sheep round a Blaze Sheep Furnace.")


def d_mycelial_generator():
    lines = floor(-3, 3, -3, 3, id="minecraft:mycelium")
    lines += [block("mycelial_generator", 0, 1, 0, facing="south", active="true"),
              block("fluid_tank", 1, 1, 0), cable("fluid_pipe", 1, 2, 0, down="machine"),
              cable("energy_cable", -1, 1, 0, east="machine", west="machine"), block("mechanical_separator", -2, 1, 0, facing="south")]
    lines += [sheep("red_mushroom", -1, 2, sheared=True), sheep("brown_mushroom", 2, 2, sheared=True), sheep("red_mushroom", 1, -2)]
    lines += [block("minecraft:red_mushroom", -2, 1, -2), block("minecraft:brown_mushroom", 2, 1, -1)]
    lines += [note(1, 1, 0, COLD, "Water from a tank, pipe, bucket or a Fluid Reservoir next to it."),
              note(0, 1, 0, POWER, "Mushrooms or Mushroom Wool go in its top slot.")]
    return scene(lines, caption="A Mycelial Generator on mycelium, with sheared Mushroom sheep grazing it.")


def d_static_generator():
    lines = floor(-3, 3, -3, 3)
    lines += [block("static_generator", 0, 1, 0, facing="south", half="lower", active="true"),
              block("static_generator", 0, 2, 0, facing="south", half="upper", active="true")]
    combs = [(-2, -2), (2, -2), (-2, 2), (2, 2)]
    lines += [block("copper_comb", x, 1, z, age=i % 4) for i, (x, z) in enumerate(combs)]
    lines += [sheep(None, -1, -2), sheep("copper", 2, -1), sheep("redstone", -2, 1), sheep(None, 1, 2)]
    lines += fence(-3, 3, -3, 3)
    lines += [area(-2, 1, -2, 2, 2, 2, AREA, "Its 5x5 pen. A sheep right next to a Copper Comb gets rubbed."),
              note(2, 1, 2, "#ffe08a4f", "Copper Combs age like copper; scrape them with an axe or wax them.")]
    return scene(lines, caption="A Static Generator with four Copper Combs (one at each stage) in its pen.")


def d_zero_point_module():
    lines = floor(-2, 2, -2, 2, id="minecraft:end_stone")
    lines += [block("zero_point_energy_module", 0, 1, 0, facing="up", linked="true"),
              block("zero_point_energy_module", 0, 6, 0, facing="down", linked="true")]
    # The ceiling and its pillar stay at the back of the view (low x, high z), so they don't hide the top module.
    lines += [block("minecraft:obsidian", x, 7, z) for x in range(-1, 1) for z in range(0, 2)]
    lines += [block("minecraft:obsidian", -1, y, 1) for y in range(1, 7)]
    lines += [sheep("dragon", 0, 0, y=2.5)]
    lines += [cable("energy_cable", -1, 1, 0, east="machine", north="cable"), cable("energy_cable", -1, 1, -1, south="cable")]
    lines += [area(0, 2, 0, 0, 5, 0, "#ffcc66ff", "The beam: up to 16 blocks of open space. 1,000 FE/t for every block of gap.")]
    return scene(lines, zoom=2, caption="Two modules, floor and ceiling, shuttling a Dragon sheep along their beam.")


def d_thermal_reaction_chamber():
    lines = floor(-6, 6, -3, 3)
    lines += [block("thermal_reaction_chamber", 0, 1, 0, facing="south", active="true")]
    lines += [sheep("blaze", x, z) for x, z in [(-3, -1), (-4, 1), (-2, 2)]]
    lines += [sheep("snow", x, z) for x, z in [(3, -1), (4, 1), (2, 2)]]
    lines += [cable("fluid_pipe", 0, 1, -1, south="machine", up="cable"), block("fluid_tank", 0, 2, -1)]
    lines += [area(-5, 1, -2, -1, 2, 2, HOT, "The hot pen, on its left as you face the gauge panel: Blaze sheep."),
              area(1, 1, -2, 5, 2, 2, COLD, "The cold pen, on its right: Snow sheep. Keep the two sides matched.")]
    return scene(lines, zoom=2, caption="Three Blaze sheep matched by three Snow sheep, and water from a tank behind it.")


def echo_chamber_blocks(ox, oy, oz):
    # Facing south: the block placed is the front middle (part 1, layer 0); columns run east-west (part % 3) and back
    # to the north (part / 3), as EchoChamberBlock.at() lays them out (right = facing's counter-clockwise = east).
    out = []
    for layer in range(3):
        for part in range(9):
            x = ox + (part % 3 - 1)
            z = oz - part // 3
            out.append(block("echo_chamber", x, oy + layer, z, facing="south", part=part, layer=layer))
    return out


def d_echo_chamber():
    lines = floor(-3, 3, -3, 7)
    lines += echo_chamber_blocks(0, 1, 0)
    lines += [sheep("warden", x, z) for x, z in [(-1, 3), (1, 4), (0, 5), (2, 2)]]
    lines += [block("minecraft:note_block", -2, 1, 6), block("minecraft:redstone_block", -2, 1, 7)]
    lines += [block("minecraft:white_wool", x, y, 7) for x in range(-1, 3) for y in (1, 2)]
    lines += [area(-2, 1, 2, 2, 2, 6, "#ff3ad1c4", "The listening pen: 5x5, one block out from its dish."),
              note(-2, 1, 6, "#ff3ad1c4", "A note block on a steady clock keeps the noise in its sweet spot (5-10)."),
              note(0, 1, -2, POWER, "Its power port: the middle of its back, on the bottom layer.")]
    return scene(lines, zoom=2, caption="An Echo Chamber with four Warden sheep listening to a note block.")


def hume_blocks(ox, oy, oz):
    out = []
    for layer in range(3):
        for part, (dx, dz) in enumerate([(0, 0), (1, 0), (0, 1), (1, 1)]):
            out.append(block("hume_field_generator", ox + dx, oy + layer, oz + dz, part=part, layer=layer))
    return out


def d_hume_field_generator():
    lines = floor(-4, 5, -4, 5)
    lines += hume_blocks(0, 1, 0)
    lines += [block("hume_energy_cube", 2, 1, 0), block("hume_energy_cube", 2, 1, 1)]
    lines += [sheep("warden", x, z) for x, z in [(-2, 0), (0, 3), (3, 3), (-1, -2)]]
    lines += [area(-4, 1, -4, 5, 3, 5, "#ffb266ff", "Sculk sheep within 4 blocks tune its field, up to four.")]
    lines += [note(2, 1, 0, POWER, "A Hume Energy Cube against it catches the power it makes; it has no buffer.")]
    return scene(lines, zoom=2, caption="A Hume Field Generator tuned by four Sculk sheep, with cubes catching its power.")


def d_cables_and_meter():
    lines = floor(-3, 3, -1, 1, id="minecraft:stone")
    lines += [block("glow_panel", -3, 1, 0, glow=3),
              cable("energy_cable", -2, 1, 0, west="machine", east="cable"),
              cable("energy_cable", -1, 1, 0, west="cable", east="machine"),
              block("energy_meter", 0, 1, 0, facing="east", screen="south"),
              cable("energy_cable", 1, 1, 0, west="machine", east="cable"),
              cable("energy_cable", 2, 1, 0, west="cable", east="machine"),
              block("mechanical_separator", 3, 1, 0, facing="south")]
    lines += [note(0, 1, 0, POWER, "The Energy Meter shows the FE/t passing through, in at the back and out at the front.")]
    return scene(lines, caption="A Glow Panel powering a separator through cables and an Energy Meter.")


def d_tanks_and_pipes():
    lines = floor(-2, 3, -1, 1, id="minecraft:stone")
    lines += [block("fluid_tank", -2, 1, 0), block("fluid_tank", -2, 2, 0),
              cable("fluid_pipe", -1, 1, 0, west="machine", east="cable"),
              cable("fluid_pipe", 0, 1, 0, west="cable", east="machine"),
              block("mycelial_generator", 1, 1, 0, facing="south"),
              block("minecraft:chest", 3, 1, 0, facing="south"),
              cable("item_pipe", 3, 2, 0, down="pull", west="cable"),
              cable("item_pipe", 2, 2, 0, east="cable", west="cable"),
              cable("item_pipe", 1, 2, 0, east="cable", down="machine")]
    lines += [note(-2, 2, 0, COLD, "Touching tanks join into one tank that fills from the bottom up."),
              note(3, 2, 0, "#ffff9933", "An Item Pipe set to Pull (orange) empties the chest into the generator.")]
    return scene(lines, caption="Two tanks joined into one, piping water to a generator; an item pipe feeds it mushrooms.")


def d_energy_storage():
    lines = floor(-1, 2, -1, 2, id="minecraft:stone")
    lines += [block("hume_energy_cube", x, y, z) for x in (0, 1) for y in (1, 2) for z in (0, 1)]
    lines += [note(1, 2, 1, POWER, "Touching cubes join into one bigger battery.")]
    return scene(lines, caption="Eight Hume Energy Cubes joined into one battery.")


def d_pipe_sides():
    lines = floor(-2, 2, -1, 1, id="minecraft:stone")
    lines += [block("minecraft:chest", -2, 1, 0, facing="south"),
              cable("item_pipe", -1, 1, 0, west="pull", east="cable"),
              cable("item_pipe", 0, 1, 0, west="cable", east="cable"),
              cable("item_pipe", 1, 1, 0, west="cable", east="push"),
              block("wool_packer", 2, 1, 0, facing="south")]
    lines += [note(-1, 1, 0, "#ffff9933", "Pull (orange): empties the chest."),
              note(1, 1, 0, "#ff66cc33", "Push (green): only fills the packer, never takes from it.")]
    return scene(lines, caption="A pipe pulling wool out of a chest and pushing it into a Wool Packer.")


def d_wool_packer():
    lines = floor(-1, 1, -1, 1, id="minecraft:stone")
    lines += [block("wool_packer", 0, 1, 0, facing="south", active="true"),
              block("minecraft:hopper", 0, 2, 0, facing="down"),
              block("minecraft:chest", 0, 3, 0, facing="south"),
              block("minecraft:hopper", 1, 1, 0, facing="east"),
              block("wool_bale", -1, 1, 0, axis="y")]
    lines += [note(0, 2, 0, POWER, "Wool in from the top; it takes 1,000 FE a bale.")]
    return scene(lines, zoom=4, caption="A hopper feeding a Wool Packer; a placed Wool Bale beside it.")


def crate(x, y, z, **props):
    base = {"facing": "south", "bulging": "false", "locked": "false", "strapped": "false", "tagged": "false"}
    base.update(props)
    return block("wool_lined_crate", x, y, z, **base)


def d_wool_lined_crate():
    lines = floor(-2, 2, -1, 1, id="minecraft:spruce_planks")
    lines += [crate(-1, 1, 0), crate(0, 1, 0, locked="true"), crate(1, 1, 0, bulging="true"), crate(0, 2, 0, strapped="true")]
    lines += [note(1, 1, 0, "#ffffaa33", "Past 90% full its lid bulges; a full crate can burst unless strapped."),
              note(0, 1, 0, "#ffdddddd", "Locked to its item: a padlock shows on its front.")]
    return scene(lines, zoom=4, caption="Wool-Lined Crates: one locked, one bulging, one strapped down.")


def d_crate_controller():
    lines = floor(-2, 2, -1, 1, id="minecraft:spruce_planks")
    for x in range(-2, 3):
        for y in (1, 2, 3):
            if (x, y) == (0, 2):
                lines.append(block("crate_controller", x, y, 0, facing="south"))
            else:
                lines.append(crate(x, y, 0, tagged="true"))
    lines += [cable("item_pipe", 0, 2, 1, north="machine", down="cable"), block("minecraft:hopper", 0, 1, 1, facing="north")]
    lines += [note(0, 2, 0, "#ffc9a227", "Crates touching it, or a crate already in its store, join by themselves.")]
    return scene(lines, caption="A Crate Controller built into a wall of crates (each wears a brass tag).")


def altar_setup(lines):
    lines += [block("infusion_altar", 0, 1, 0, active="true"),
              cable("energy_cable", 0, 1, -1, south="machine", west="cable"),
              cable("energy_cable", -1, 1, -1, east="cable", west="machine"),
              block("glow_panel", -2, 1, -1, glow=3)]
    return lines


def d_infusing_sheep():
    lines = altar_setup(floor(-3, 3, -2, 3))
    lines += [sheep(None, 1, 1), sheep("iron", -2, 2), sheep("gold", 2, 2)]
    lines += [note(0, 1, 0, "#ffcc66ff", "The resource in the centre, its catalysts round it, and the altar powered.")]
    return scene(lines, caption="A plain sheep beside a powered altar, and the Iron and Gold sheep it made.")


def d_themed_sheep():
    themed = ["hay", "snow", "glow_ink", "blaze", "ghast", "spider", "skeleton", "wither_skeleton", "tide", "explosive",
              "energy", "magnet", "glitch", "warden", "wither", "dragon"]
    lines = floor(-1, 15, -1, 4)
    for i, r in enumerate(themed):
        x, z = (i % 8) * 2, (i // 8) * 3
        lines.append(sheep(r, x, z, rot=-30))
    return scene(lines, zoom=2, caption="The themed sheep: Hay, Snow, Glow Ink, Blaze, Ghast, Spider, Skeleton, "
                                       "Wither Skeleton, Tide, Explosive, Energy, Magnet, Glitch, Warden, Wither "
                                       "and Dragon.")


def d_infusion_altar():
    lines = altar_setup(floor(-3, 3, -3, 3))
    lines += [sheep(None, 1, 1), sheep(None, -2, 2)]
    lines += [block("minecraft:hopper", 0, 2, 0, facing="down"), block("minecraft:chest", 0, 3, 0, facing="south")]
    lines += [area(-2, 1, -2, 2, 2, 2, "#ffcc66ff", "The sheep must stand within 2 blocks of the altar.")]
    return scene(lines, caption="A powered Infusion Altar fed by a hopper, with sheep waiting in its area.")


def d_breeding_sheep():
    lines = floor(-2, 2, -1, 2)
    # The lamb stands in front, where the grown sheep can't hide it.
    lines += [sheep("iron", -1, 1, rot=-60), sheep("iron", 1, 1, rot=-30), sheep("iron", 0, -1, baby=True)]
    return scene(lines, zoom=4, caption="Two Iron sheep and their lamb, born infused.")


def d_snow_sheep_chiller():
    lines = floor(-3, 3, -3, 3, id="minecraft:snow_block")
    lines += [block("chiller", 0, 1, 0, facing="south", active="true"),
              block("fluid_reservoir", 1, 1, 0, fill=4), block("minecraft:hopper", 0, 0, 0, facing="south")]
    lines += [sheep("snow", x, z) for x, z in [(-2, -1), (1, -2), (2, 2), (-1, 2)]]
    lines += [area(-2, 1, -2, 2, 2, 2, COLD, "The 5x5 area: up to four Snow sheep with their fleece on count.")]
    return scene(lines, caption="Four Snow sheep round a Snow Sheep Chiller; a hopper under it takes the Ice.")


def d_fleece_trawler():
    lines = floor(-4, 4, -2, 0, id="minecraft:sand")
    lines += [block("minecraft:sand", x, y, z) for x in range(-4, 5) for z in range(1, 9) for y in (-3, -2, -1, 0)
              if not (-3 <= x <= 3 and 1 <= z <= 7 and y >= -1)]
    lines += [block("minecraft:water", x, y, z) for x in range(-3, 4) for z in range(1, 8) for y in (-1, 0)]
    lines += [block("fleece_trawler", 0, 1, 0, facing="south")]
    lines += [sheep("tide", x, z, y=0.6) for x, z in [(-1, 3), (2, 5), (0, 6)]]
    lines += [area(-3, -1, 1, 3, 0, 7, "#ff3399ff", "Its pool: the water in the 7x7 in front of it, down to 4 deep.")]
    return scene(lines, zoom=2, caption="A Fleece Trawler on the bank, with three Tide sheep swimming in its pool.")


def d_tidal_basin():
    lines = floor(-4, 4, -2, 0, id="minecraft:sand")
    lines += [block("minecraft:sand", x, y, z) for x in range(-4, 5) for z in range(1, 9) for y in (-3, -2, -1, 0)
              if not (-3 <= x <= 3 and 1 <= z <= 7 and y >= -1)]
    lines += [block("minecraft:water", x, y, z) for x in range(-3, 4) for z in range(1, 8) for y in (-1, 0)]
    lines += [block("tidal_basin", 0, 1, 0, facing="south"), block("hume_energy_cube", 1, 1, 0)]
    lines += [sheep("tide", x, z, y=0.6) for x, z in [(-2, 2), (2, 3), (-1, 5), (1, 6)]]
    lines += [area(-3, -1, 1, 3, 0, 7, "#ff3fa6e0", "Its pool: the water in the 7x7 in front of it, down to 4 deep.")]
    return scene(lines, zoom=2, caption="A Tidal Basin on the bank, four Tide sheep in its pool and a Hume Energy Cube taking its power.")


def d_implosion_chamber():
    lines = floor(-3, 3, -3, 3, id="minecraft:stone")
    lines += [block("implosion_chamber", 0, 1, 0, facing="south", blasting="true"),
              block("minecraft:hopper", 0, 0, 0, facing="south"), block("minecraft:chest", 0, 2, 0, facing="south")]
    lines += [sheep("explosive", x, z) for x, z in [(-2, -1), (2, -2), (1, 2)]]
    lines += [area(-2, 1, -2, 2, 2, 2, "#ffff3333", "The 5x5 pen: every 5 seconds it lights the nearest Explosive sheep.")]
    lines += [note(0, 0, 0, "#ffcccccc", "A hopper right under it catches everything that rattles out.")]
    return scene(lines, caption="An Implosion Chamber with three Explosive sheep in its pen.")


def d_grass_seeder():
    lines = floor(-3, 3, -3, 3)
    lines += [block("minecraft:dirt", x, 0, z) for x, z in [(-2, 1), (1, -2), (2, 2)]]
    lines += [block("grass_seeder", 0, 1, 0)]
    lines += [block("minecraft:short_grass", x, 1, z) for x, z in [(-1, -2), (2, -1), (-2, 2), (1, 1)]]
    lines += [sheep(None, -1, 1, sheared=True), sheep(None, 2, 0, sheared=True), sheep(None, -2, -1)]
    lines += [area(-2, 0, -2, 2, 0, 2, "#ff55cc33", "The 5x5 ground it tends: bare dirt back to grass, then short grass.")]
    return scene(lines, caption="A Grass Seeder in the middle of a pen of sheared sheep.")


def d_machine_status_panel():
    lines = floor(-3, 3, -1, 2, id="minecraft:stone")
    lines += [block("minecraft:stone_bricks", x, y, -1) for x in range(-1, 2) for y in (1, 2, 3)]
    lines += [block("status_panel", x, y, 0, facing="south", joined_left=str(x > -1), joined_right=str(x < 1),
                    joined_up=str(y < 3), joined_down=str(y > 2)) for x in range(-1, 2) for y in (2, 3)]
    lines += [block("blaze_furnace", -3, 1, 2, facing="south"), block("chiller", 3, 1, 2, facing="south"),
              block("mechanical_separator", 0, 1, 2, facing="south")]
    lines += [note(0, 2, 0, "#ff66cc66", "Six panels joined into one 3x2 screen: 4 machines a panel.")]
    return scene(lines, caption="A 3x2 Machine Status Panel on a wall, watching the machines in front of it.")


def d_sheep_attractor():
    lines = floor(-3, 3, -3, 3)
    lines += [block("blaze_furnace", 0, 1, 0, facing="south", lit="true"), block("sheep_attractor", 0, 2, 0, facing="up")]
    lines += [sheep("blaze", -1, -2), sheep("blaze", 2, 1), sheep("blaze", 4, -3, y=0)]
    lines += floor(4, 6, -4, -2)
    lines += [area(-2, 1, -2, 2, 2, 2, HOT, "The furnace's area."),
              area(-6, 1, -6, 6, 2, 6, "#ffffffff", "With an attractor fitted, a sheep up to 4 blocks out walks back in.")]
    return scene(lines, zoom=2, caption="A Sheep Attractor clipped on top of a Blaze Sheep Furnace.")


def d_herd_counter():
    lines = floor(-4, 4, -1, 7)
    lines += [block("herd_counter", 0, 1, 0, facing="south"), block("minecraft:comparator", 0, 1, -1, facing="south")]
    lines += [sheep(None, -2, 2), sheep(None, 1, 3, sheared=True), sheep("iron", 2, 5), sheep(None, -1, 6, baby=True)]
    lines += [area(-3, 1, 1, 3, 2, 7, "#ffffdd55", "It counts the 7x7 in front of its screen, every second.")]
    return scene(lines, caption="A Herd Counter at the edge of a pen, its count read by a comparator.")


def d_wool_machines():
    lines = floor(-3, 3, -1, 4)
    lines += [block("automatic_shears", 0, 1, 0, facing="south", active="true"),
              cable("item_pipe", 0, 0, 0, up="pull", west="cable"),
              cable("item_pipe", -1, 0, 0, east="cable", up="cable"),
              cable("item_pipe", -1, 1, 0, down="cable", west="machine"),
              block("mechanical_separator", -2, 1, 0, facing="south", active="true"),
              cable("energy_cable", 1, 1, 0, west="machine", east="cable"),
              block("glow_panel", 2, 1, 0, glow=3)]
    lines += [sheep("iron", -1, 2), sheep("iron", 1, 3), sheep("gold", 0, 2)]
    lines += [area(-1, 1, 1, 1, 2, 3, AREA, "The Automatic Shears shear every sheep in the 3x3 in front of their blades.")]
    return scene(lines, caption="Automatic Shears shearing a pen; a pipe carries the wool to a Mechanical Separator.")


def d_fluid_reservoir():
    lines = floor(-2, 2, -1, 1, id="minecraft:stone")
    lines += [block("minecraft:water", 0, 0, 0), block("minecraft:water", -1, 0, 0)]
    lines += [block("fluid_reservoir", 0, 1, 0, fill=4), block("mycelial_generator", 1, 1, 0, facing="south")]
    lines += [note(0, 0, 0, COLD, "It needs an infinite water source under it (two water sources side by side).")]
    return scene(lines, zoom=4, caption="A Fluid Reservoir on infinite water, feeding a Mycelial Generator beside it.")


def d_barely_functional_wrench():
    lines = floor(-2, 2, -1, 1, id="minecraft:stone")
    lines += [block("blaze_furnace", -1, 1, 0, facing="south"), cable("item_pipe", 0, 1, 0, west="pull", east="push"),
              block("wool_packer", 1, 1, 0, facing="south")]
    lines += [note(0, 1, 0, "#ffff9933", "Right-click a pipe's plug with the wrench to cycle its mode.")]
    return scene(lines, zoom=4, caption="The wrench sets pipe sides, links panels and crates, and picks machines up.")


DIAGRAMS = {
    "getting_started": d_getting_started,
    "barely_functional_wrench": d_barely_functional_wrench,
    "glow_panels": d_glow_panels,
    "sheep_treadmill": d_sheep_treadmill,
    "blaze_furnace": d_blaze_furnace,
    "mycelial_generator": d_mycelial_generator,
    "static_generator": d_static_generator,
    "tidal_basin": d_tidal_basin,
    "zero_point_module": d_zero_point_module,
    "thermal_reaction_chamber": d_thermal_reaction_chamber,
    "echo_chamber": d_echo_chamber,
    "hume_field_generator": d_hume_field_generator,
    "cables_and_meter": d_cables_and_meter,
    "tanks_and_pipes": d_tanks_and_pipes,
    "energy_storage": d_energy_storage,
    "pipe_sides": d_pipe_sides,
    "wool_packer": d_wool_packer,
    "wool_lined_crate": d_wool_lined_crate,
    "crate_controller": d_crate_controller,
    "infusing_sheep": d_infusing_sheep,
    "themed_sheep": d_themed_sheep,
    "infusion_altar": d_infusion_altar,
    "breeding_sheep": d_breeding_sheep,
    "snow_sheep_chiller": d_snow_sheep_chiller,
    "fleece_trawler": d_fleece_trawler,
    "implosion_chamber": d_implosion_chamber,
    "grass_seeder": d_grass_seeder,
    "machine_status_panel": d_machine_status_panel,
    "sheep_attractor": d_sheep_attractor,
    "herd_counter": d_herd_counter,
    "wool_machines": d_wool_machines,
    "fluid_reservoir": d_fluid_reservoir,
}

# The items each chapter covers: GuideME links these items to the page, and the page shows their crafting recipes.
CHAPTER_ITEMS = {
    "getting_started": ["functional_machine_block", "blue_steel", "blue_steel_block", "contraptions_manual"],
    "barely_functional_wrench": ["wrench"],
    "glow_panels": ["glow_panel"],
    "sheep_treadmill": ["sheep_treadmill"],
    "blaze_furnace": ["blaze_furnace"],
    "mycelial_generator": ["mycelial_generator"],
    "static_generator": ["static_generator", "copper_comb"],
    "tidal_basin": ["tidal_basin", "tide_core"],
    "zero_point_module": ["zero_point_energy_module"],
    "thermal_reaction_chamber": ["thermal_reaction_chamber"],
    "echo_chamber": ["echo_chamber"],
    "hume_field_generator": ["hume_field_generator"],
    "cables_and_meter": ["energy_cable", "energy_meter"],
    "tanks_and_pipes": ["fluid_tank", "fluid_pipe", "item_pipe"],
    "energy_storage": ["hume_energy_cube"],
    "wool_packer": ["wool_packer"],
    "wool_lined_crate": ["wool_lined_crate", "crate_strap"],
    "crate_controller": ["crate_controller"],
    "wool_sack": ["wool_sack"],
    "infusion_altar": ["infusion_altar"],
    "snow_sheep_chiller": ["chiller"],
    "fleece_trawler": ["fleece_trawler"],
    "implosion_chamber": ["implosion_chamber"],
    "grass_seeder": ["grass_seeder"],
    "machine_status_panel": ["status_panel"],
    "sheep_attractor": ["sheep_attractor"],
    "herd_counter": ["herd_counter"],
    "wool_machines": ["mechanical_separator", "automatic_shears"],
    "fluid_reservoir": ["fluid_reservoir"],
    "upgrade_cards": ["upgrade_base", "speed_upgrade", "efficiency_upgrade", "capacity_upgrade", "range_upgrade",
                      "yield_upgrade", "muffler_upgrade"],
}


# ----------------------------------------------------------------------------------------------------------------
# Text
# ----------------------------------------------------------------------------------------------------------------

def escape(text):
    """Manual text to GuideME markdown: paths and placeholders such as data/<namespace>/... become code."""
    text = re.sub(r"(\S*<[a-z_]+>\S*)", lambda m: "`" + m.group(1).rstrip(".,") + "`" + m.group(1)[len(m.group(1).rstrip(".,")):], text)
    return text.replace("{", "\\{").replace("}", "\\}")


def body(lines):
    """The manual's lines as markdown: headings and list items as they are, every other line its own paragraph."""
    out, prev_list = [], False
    for line in lines:
        is_list = line.startswith("- ")
        if out and not (is_list and prev_list):
            out.append("")
        out.append(escape(line))
        prev_list = is_list
    return out


def frontmatter(title, parent, icon, position, item_ids=()):
    fm = ["---", "navigation:", f"  title: {title}"]
    if parent:
        fm.append(f"  parent: {parent}")
    if icon:
        fm.append(f"  icon: {icon}")
    fm.append(f"  position: {position}")
    if item_ids:
        fm.append("item_ids:")
        fm += [f"  - {NS}:{i}" for i in item_ids]
    fm.append("---")
    return fm


def recipes(items):
    if not items:
        return []
    out = ["", "## Recipes", "", "<Row>"]
    out += [f'  <RecipesFor id="{NS}:{i}" fallbackText="" />' for i in items]
    out.append("</Row>")
    return out


def chapter_page(chapter, tab, position):
    s = slug(chapter["title"])
    text = chapter["text"]
    lines = frontmatter(chapter["title"], f"{tab}/index.md", chapter.get("icon"), position, CHAPTER_ITEMS.get(s, ()))
    lines += ["", f"# {chapter['title']}", ""]
    if chapter.get("group"):
        lines += [f"*{chapter['group']}*", ""]
    # The diagram goes straight after the opening paragraph (or the first heading's, if it opens with one).
    split = 2 if text and text[0].startswith("## ") else 1
    intro, rest = text[:split], text[split:]
    lines += body(intro)
    if s in DIAGRAMS:
        lines += ["", DIAGRAMS[s]()]
    if rest:
        lines += [""] + body(rest)
    lines += recipes(CHAPTER_ITEMS.get(s, []))
    return s, "\n".join(lines) + "\n"


# ----------------------------------------------------------------------------------------------------------------
# Recipes tab: crafting recipes, infusion and separation, from the built-in resources.
# ----------------------------------------------------------------------------------------------------------------

def item_name(id):
    return id.split(":")[-1].replace("_", " ").title()


def wool_image(resource):
    return f'<ItemImage id="{NS}:resource_wool" components="{NS}:sheep_resource=\'{NS}:{resource}\'" />'


def recipe_pages():
    pages = {}
    resources = []
    for f in sorted(glob.glob(os.path.join(RESOURCES, "*.json"))):
        resources.append((os.path.basename(f)[:-5], json.load(open(f))))

    machines = ["glow_panel", "sheep_treadmill", "blaze_furnace", "mycelial_generator", "static_generator", "tidal_basin",
                "zero_point_energy_module", "thermal_reaction_chamber", "echo_chamber", "hume_field_generator",
                "hume_energy_cube", "wool_packer", "wool_lined_crate", "crate_controller", "infusion_altar", "chiller",
                "fleece_trawler", "implosion_chamber", "mechanical_separator", "automatic_shears", "fluid_reservoir",
                "grass_seeder", "status_panel", "herd_counter", "energy_meter"]
    parts = ["functional_machine_block", "blue_steel", "blue_steel_block", "wrench", "contraptions_manual",
             "energy_cable", "fluid_tank", "fluid_pipe", "item_pipe", "copper_comb", "tide_core", "sheep_attractor", "crate_strap", "wool_sack",
             "upgrade_base", "speed_upgrade", "efficiency_upgrade", "capacity_upgrade", "range_upgrade", "yield_upgrade",
             "muffler_upgrade"]

    def craft_page(name, title, position, items):
        lines = frontmatter(title, "recipes/index.md", items[0], position) + ["", f"# {title}", "", "<Row>"]
        lines += [f'  <RecipesFor id="{NS}:{i}" fallbackText="" />' for i in items]
        lines.append("</Row>")
        pages[f"recipes/{name}.md"] = "\n".join(lines) + "\n"

    craft_page("machines", "Machines", 0, machines)
    craft_page("parts_and_tools", "Parts and Tools", 1, parts)

    # Infusion: what each sheep is fed, with the altar's catalysts round it.
    lines = frontmatter("Infusion", "recipes/index.md", "minecraft:iron_ingot", 2)
    lines += ["", "# Infusion", "",
              "What each sheep is infused with at the Infusion Altar (the centre slot), the catalysts round it, and the "
              "wool it then grows. Data packs and the server config can change these; JEI shows the recipes in play.", ""]
    for name, d in resources:
        altar = d.get("altar", {})
        cats = ", ".join(f"{c['count']} {item_name(c['ingredient'].lstrip('#'))}{' (any)' if c['ingredient'].startswith('#') else ''}"
                         for c in altar.get("catalysts", []))
        feed = d["feeding_item"]
        lines += [f"## {item_name(name)}", "", "<Row>", f"  {wool_image(name)}", f'  <ItemImage id="{feed}" />', "</Row>", "",
                  f"Infuse with {d.get('feeding_amount', 1)} {item_name(feed)}, with {cats}. Tier {altar.get('tier', 1)}.", ""]
    pages["recipes/infusion.md"] = "\n".join(lines)

    # Separation: what every wool gives in the Mechanical Separator.
    lines = frontmatter("Mechanical Separator", "recipes/index.md", f"{NS}:mechanical_separator", 3)
    lines += ["", "# Mechanical Separator", "", "What each resource wool gives in the Mechanical Separator, with its power "
              "and time (the built-in values; data packs and the config can change them).", ""]
    for name, d in resources:
        sep = d.get("separator", {})
        out = []
        pc = sep.get("primary_count", 1)
        pc = f"{pc['min']}-{pc['max']}" if isinstance(pc, dict) else pc
        if "primary_output" in sep:
            out.append(f"{pc} {item_name(sep['primary_output'])}")
        if "secondary_output" in sep:
            out.append(f"{sep.get('secondary_count', 1)} {item_name(sep['secondary_output'])}")
        bonus = sep.get("bonus_output")
        if bonus:
            item = bonus["item"] if isinstance(bonus["item"], str) else bonus["item"]["id"]
            out.append(f"sometimes {item_name(item)} ({round(bonus.get('chance', 0) * 100)}%)")
        cost = sep.get("energy_cost")
        ticks = sep.get("processing_ticks")
        extra = f" {cost:,} FE over {ticks / 20:g} seconds." if cost and ticks else ""
        lines += [f"## {item_name(name)} Wool", "", "<Row>", f"  {wool_image(name)}"]
        if "primary_output" in sep:
            lines.append(f'  <ItemImage id="{sep["primary_output"]}" />')
        lines += ["</Row>", "", f"{', '.join(out)}.{extra}", ""]
    pages["recipes/mechanical_separator.md"] = "\n".join(lines)

    lines = frontmatter("Wool Bales", "recipes/index.md", f"{NS}:wool_bale", 4)
    lines += ["", "# Wool Bales", "",
              "- The Wool Packer presses 9 of the same resource wool into one Wool Bale, for 1,000 FE.",
              "- A bale on its own in a crafting grid gives its 9 wool back.",
              "- A bale in the Mechanical Separator gives 12 wool's worth of everything, for 15 times one wool's power.", ""]
    pages["recipes/wool_bales.md"] = "\n".join(lines)
    return pages


# ----------------------------------------------------------------------------------------------------------------

def build():
    manual = json.load(open(MANUAL))
    pages = {}
    pages["index.md"] = "\n".join(frontmatter("Contraptions Manual", None, f"{NS}:contraptions_manual", 0) + [
        "", "# Contraptions Manual", "",
        "Barely Functional Contraptions makes power from mushrooms, light and empty space, and grows resources on sheep. "
        "This is the Contraptions Manual, chapter for chapter, with a 3D diagram of every machine: drag a diagram to turn "
        "it, scroll to zoom, and hover over its outlines and markers for notes.", "",
        "Start with [Getting Started](utility/getting_started.md).", "",
        "## Power", "", '<SubPages id="power/index.md" icons={true} />', "",
        "## Logistics", "", '<SubPages id="logistics/index.md" icons={true} />', "",
        "## Production", "", '<SubPages id="production/index.md" icons={true} />', "",
        "## Utility", "", '<SubPages id="utility/index.md" icons={true} />', "",
        "## Recipes", "", '<SubPages id="recipes/index.md" icons={true} />', ""])
    for i, (key, title, icon) in enumerate(TABS):
        pages[f"{key}/index.md"] = "\n".join(frontmatter(title, "index.md", f"{NS}:{icon}", i + 1) + [
            "", f"# {title}", "", "<SubPages icons={true} />", ""])
    pages["recipes/index.md"] = "\n".join(frontmatter("Recipes", "index.md", "minecraft:crafting_table", len(TABS) + 1) + [
        "", "# Recipes", "", "Every crafting recipe of the mod, what each sheep is infused with, and what each wool "
        "separates into. With JEI installed, it shows these too, as they are in your game.", "",
        "<SubPages icons={true} />", ""])
    positions = {}
    for chapter in manual["chapters"]:
        tab = chapter.get("tab", "utility")
        positions[tab] = positions.get(tab, 0) + 1
        s, text = chapter_page(chapter, tab, positions[tab])
        pages[f"{tab}/{s}.md"] = text
    pages.update(recipe_pages())
    return pages


def main():
    pages = build()
    check = "--check" in sys.argv
    stale = []
    existing = {os.path.relpath(p, OUT) for p in glob.glob(os.path.join(OUT, "**/*.md"), recursive=True)}
    for path, text in sorted(pages.items()):
        full = os.path.join(OUT, path)
        old = open(full).read() if os.path.exists(full) else None
        if old != text:
            stale.append(path)
            if not check:
                os.makedirs(os.path.dirname(full), exist_ok=True)
                open(full, "w").write(text)
    for path in sorted(existing - set(pages)):
        stale.append(path + " (no longer a chapter)")
        if not check:
            os.remove(os.path.join(OUT, path))
    machine_pages = [s for s in DIAGRAMS]
    if check:
        if stale:
            print("GuideME pages out of date (run tools/guideme/build_guide.py):\n  " + "\n  ".join(stale))
            sys.exit(1)
        print(f"GuideME pages up to date: {len(pages)} pages, {len(machine_pages)} diagrams.")
    else:
        print(f"Wrote {len(stale)} of {len(pages)} pages ({len(machine_pages)} diagrams) to {os.path.relpath(OUT, ROOT)}")


if __name__ == "__main__":
    main()
