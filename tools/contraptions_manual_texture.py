import sys
# Draws the Contraptions Manual item texture: python3 tools/contraptions_manual_texture.py src/main/resources/assets/barelyfunctionalcontraptions/textures/item/contraptions_manual.png
# A steel-bound manual in the machines' colours: blue-steel cover with rivets (one missing), purple spine, the
# Functional Machine Block's purple window, page edges and a gold bookmark.
from PIL import Image
P = {'O': '#231c35', 'p': '#9a52f0', 'P': '#5c2aa6', 'c': '#5d6687', 'h': '#8d97bc', 's': '#3f4766',
     'r': '#dfe4f5', 'k': '#141019', 'w': '#e3e1ea', 'W': '#b7b3c6', 'g': '#ecbe40', 'G': '#aa781e', 'd': '#2a2238'}
ROWS = [
    "................",
    "...OOOOOOOOOOOO.",
    "..OpPhhhhhhhhsO.",
    "..OpPhrccccrcsO.",
    "..OpPhsssssscsO.",
    "..OpPhssppsscsO.",
    "..OpPhspPkPscsO.",
    "..OpPhspkkPscsO.",
    "..OpPhssPPsscsO.",
    "..OpPhsssssscsO.",
    "..OpPhrccccdcsO.",
    "..OpPsssssssssO.",
    "..OPwwwwwwgwwWO.",
    "..OPPPPPPPgPPPO.",
    "...OOOOOOOgOOOO.",
    "..........G.....",
]
assert all(len(r) == 16 for r in ROWS), [len(r) for r in ROWS]
im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y, row in enumerate(ROWS):
    for x, ch in enumerate(row):
        if ch != '.':
            v = P[ch]; im.putpixel((x, y), tuple(int(v[i:i + 2], 16) for i in (1, 3, 5)) + (255,))
im.save(sys.argv[1])
