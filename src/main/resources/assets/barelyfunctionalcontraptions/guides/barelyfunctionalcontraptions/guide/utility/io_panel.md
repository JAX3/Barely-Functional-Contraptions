---
navigation:
  title: I/O Panel
  parent: utility/index.md
  icon: minecraft:hopper
  position: 9
---

# I/O Panel

Every processing machine (the Mechanical Separator, Wool Packer, Infusion Altar, Automatic Shears, Snow Sheep Chiller, Grass Seeder, Fleece Trawler and Implosion Chamber) and every generator that holds items (the Blaze Sheep Furnace, Sheep Treadmill, Thermal Reaction Chamber and Mycelial Generator) has a hopper tab on the left of its window. Click it to open the I/O panel: the machine's six sides as seen from its front, each showing the block beside it.

Click a side to change what hoppers and pipes may do there; right-click to go back one:

- Green, Input/Output: items go in and come out. Every side starts like this.
- Blue, Input: items go in; nothing comes out.
- Orange, Output: items come out; nothing goes in. The Mechanical Separator pushes its outputs into these sides.
- Grey, Off: hoppers and pipes can't reach its items from that side.

A side only narrows what the machine already allows: an input slot never gives items up and an output slot never takes them, whatever the side says.

The Mechanical Separator starts as it always worked: in through the top, back, left and right (out as well, unless the separator config's pipesTakeOutputsFromAnySide is off), out through the bottom, and nothing through the front. The Infusion Altar and Grass Seeder don't face a way, so their front is north.

The panel's settings stay with the machine when you break it or pick it up with the wrench.
