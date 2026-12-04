"""Draws the Mycelial Generator's front and window (option A, "Terrarium") and the Creative Generator (option D,
"Infinity cell"), chosen in 1.5.30 from docs/plans/generator-fronts.png so the two no longer look alike.

    python3 tools/generator_fronts_texture.py [assets/barelyfunctionalcontraptions/textures/block]

Writes generator_front.png, generator_chamber_off.png, generator_chamber_on.png (8 frames) and
creative_generator.png (8 frames), with their .mcmeta files.

The Mycelial Generator's model draws a 10x10 "chamber" cube over the front at pixels 3..12 (a little proud of the
face), so the window's contents live in the chamber textures and the front is only the casing round it.
"""
import json
import math
import os
import sys

from PIL import Image

DEFAULT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets",
                       "barelyfunctionalcontraptions", "textures", "block")


def hx(s, a=255):
    s = s.lstrip("#")
    return (int(s[0:2], 16), int(s[2:4], 16), int(s[4:6], 16), a)


CLEAR = (0, 0, 0, 0)
O = hx("231c35")                                                   # outline
H, S, s_, D = hx("dfe4f5"), hx("8d97bc"), hx("5d6687"), hx("3f4766")  # steel, light to dark
P, p, q = hx("d39bff"), hx("9a52f0"), hx("5c2aa6")                 # purple
G, g, y = hx("ffe58a"), hx("ecbe40"), hx("aa781e")                 # gold
K = hx("141019")                                                   # core
R, r, W = hx("e8473f"), hx("a8262a"), hx("f4f0e6")                 # mushroom cap and spots
ST, st = hx("e6d7b8"), hx("b9a582")                                # stem
M, m = hx("8fd14f"), hx("4f8f2a")                                  # mycelium
BL, bl = hx("6ab8ff"), hx("2f6fd0")                                # water
GL, gl = hx("2a3348"), hx("364262")                                # glass and its glint
GL_OFF, gl_OFF = hx("1d2333"), hx("283149")                        # glass with no light behind it
SPORE = hx("c8f59a")


def img():
    return Image.new("RGBA", (16, 16), CLEAR)


def px(im, x, yy, c):
    if 0 <= x < 16 and 0 <= yy < 16:
        im.putpixel((x, yy), c)


def rect(im, x0, y0, x1, y1, c):
    for yy in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px(im, x, yy, c)


def plate(im):
    """The machine casing: outline, steel lit from the top-left, bolts in the corners."""
    rect(im, 0, 0, 15, 15, O)
    rect(im, 1, 1, 14, 14, S)
    rect(im, 1, 1, 14, 1, H)
    rect(im, 1, 1, 1, 14, H)
    rect(im, 1, 14, 14, 14, s_)
    rect(im, 14, 1, 14, 14, s_)
    for x, yy in ((2, 2), (13, 2), (2, 13), (13, 13)):
        px(im, x, yy, D)


# ---------------------------------------------------------------------------------------- Mycelial Generator

def generator_front():
    """The casing round the window, with the water feed pipe coming in at the top right."""
    im = img()
    plate(im)
    rect(im, 3, 3, 12, 12, O)               # under the chamber; shows only at its edges
    rect(im, 10, 2, 12, 2, bl)
    px(im, 10, 2, BL)
    return im


def terrarium(on, frame=0):
    """One 16x16 chamber frame: a glass grow-box with a red mushroom on a mycelium bed (pixels 3..12)."""
    im = img()
    glass, glint = (GL, gl) if on else (GL_OFF, gl_OFF)
    rect(im, 3, 3, 12, 12, O)
    rect(im, 4, 4, 11, 11, glass)
    rect(im, 4, 4, 11, 4, glint)
    px(im, 5, 5, glint)
    px(im, 6, 5, glint)
    bed_top, bed = (M, m) if on else (m, hx("3d6e22"))
    rect(im, 4, 10, 11, 11, bed)
    rect(im, 4, 10, 11, 10, bed_top)
    px(im, 5, 9, bed_top)
    px(im, 10, 9, bed_top)
    rect(im, 7, 8, 8, 9, ST)                # stem
    px(im, 8, 8, st)
    px(im, 8, 9, st)
    rect(im, 5, 6, 10, 7, R)                # cap
    rect(im, 6, 5, 9, 5, R)
    rect(im, 5, 7, 10, 7, r)
    px(im, 6, 6, W)
    px(im, 9, 6, W)
    px(im, 7, 5, W)
    px(im, 11, 3, BL if on else bl)         # where the feed pipe comes through the lid
    if on:
        # A drop falls from the feed down the right-hand glass to the bed, one row a frame (and a frame on the bed).
        drop_y = 4 + frame
        if drop_y <= 9:
            px(im, 11, drop_y, BL)
            if drop_y > 4:
                px(im, 11, drop_y - 1, bl)
        else:
            px(im, 11, 9, bl)
        # Spores drift up from the bed at either side of the stem, out of step with each other.
        for x, phase in ((4, 0), (9, 4)):
            sy = 9 - (frame + phase) % 6
            if im.getpixel((x, sy)) in (glass, glint, bed_top):   # in front of the glass, never over the mushroom
                px(im, x, sy, SPORE)
    return im


def chamber_strip(on):
    frames = 8 if on else 1
    strip = Image.new("RGBA", (16, 16 * frames), CLEAR)
    for f in range(frames):
        strip.paste(terrarium(on, f), (0, 16 * f))
    return strip


# ---------------------------------------------------------------------------------------- Creative Generator

INFINITY = [" ###    ### ",
            "#   #  #   #",
            "#    ##    #",
            "#   #  #   #",
            " ###    ### "]
# The infinity sign's pixels in drawing order, so a glint can run round the loop.
LOOP = [(1, 0), (2, 0), (3, 0), (4, 1), (5, 2), (6, 2), (7, 3), (8, 4), (9, 4), (10, 4), (11, 3), (11, 2), (11, 1),
        (10, 0), (9, 0), (8, 0), (7, 1), (6, 2), (5, 2), (4, 3), (3, 4), (2, 4), (1, 4), (0, 3), (0, 2), (0, 1)]


def infinity_cell(frame=0, frames=8):
    """A gold infinity sign on a purple core with gold corners; a glint runs round the loop."""
    im = img()
    rect(im, 0, 0, 15, 15, O)
    rect(im, 1, 1, 14, 14, q)
    rect(im, 2, 2, 13, 13, p)
    rect(im, 1, 1, 14, 1, P)
    rect(im, 1, 1, 1, 14, P)
    for x, yy in ((1, 1), (2, 1), (1, 2), (14, 1), (13, 1), (14, 2), (1, 14), (1, 13), (2, 14), (14, 14), (13, 14), (14, 13)):
        px(im, x, yy, g)
    rect(im, 2, 4, 13, 11, K)
    for j, row in enumerate(INFINITY):
        for i, ch in enumerate(row):
            if ch == "#":
                px(im, 2 + i, 5 + j, G if j < 3 else g)
    head = frame * len(LOOP) // frames
    for k, c in ((0, W), (1, G), (2, G)):
        lx, ly = LOOP[(head - k) % len(LOOP)]
        px(im, 2 + lx, 5 + ly, c)
    return im


def creative_strip(frames=8):
    strip = Image.new("RGBA", (16, 16 * frames), CLEAR)
    for f in range(frames):
        strip.paste(infinity_cell(f, frames), (0, 16 * f))
    return strip


def main():
    out = sys.argv[1] if len(sys.argv) > 1 else DEFAULT
    os.makedirs(out, exist_ok=True)
    generator_front().save(os.path.join(out, "generator_front.png"))
    chamber_strip(False).save(os.path.join(out, "generator_chamber_off.png"))
    chamber_strip(True).save(os.path.join(out, "generator_chamber_on.png"))
    creative_strip().save(os.path.join(out, "creative_generator.png"))
    for name, frametime in (("generator_chamber_on", 3), ("creative_generator", 2)):
        with open(os.path.join(out, name + ".png.mcmeta"), "w") as fh:
            fh.write(json.dumps({"animation": {"frametime": frametime, "interpolate": False}}, indent=2) + "\n")
    print("wrote the Mycelial Generator front and window and the Creative Generator to", out)


if __name__ == "__main__":
    main()
