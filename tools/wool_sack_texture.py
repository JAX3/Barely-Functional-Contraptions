# Draws the Wool Sack's three item textures (empty, full, and tight, past 55% of the way to splitting):
#   python3 tools/wool_sack_texture.py [folder]   (default: the mod's textures/item folder)
# In the machines' colours: a sack of wool in the Contraptions Manual's page whites, shaded from the top left with the
# wool items' diagonal stripes, tied at the neck with a blue-steel band and a gold buckle (like the Crate Strap's),
# and a purple stitched seam. The tight sack is wider and lumpy, and its seam splits with the fleece pushing out.
import sys, math
from PIL import Image
C = {'O':'231c35','1':'f4f2f8','2':'e3e1ea','3':'b7b3c6','4':'8a849e',
     's':'3f4766','m':'5d6687','l':'8d97bc','h':'dfe4f5','g':'aa781e','G':'ecbe40','y':'ffe58a',
     'v':'5c2aa6','V':'9a52f0','p':'d39bff','w':'ffffff'}
RAMP = '1234'

def body(grid, cx, cy, rx, ry, flat=None, lumps=0.0):
    for y in range(16):
        for x in range(16):
            nx, ny = (x + .5 - cx) / rx, (y + .5 - cy) / ry
            r = nx * nx + ny * ny
            if lumps:  # bulges between the stitches
                r -= lumps * math.cos(math.atan2(ny, nx) * 5) ** 2
            if r > 1 or (flat is not None and y > flat): continue
            light = -0.55 * nx - 0.7 * ny + 0.15 * (1 - r)   # from the top left
            k = 0 if light > .45 else 1 if light > -.05 else 2 if light > -.5 else 3
            if k in (1, 2) and (x + y) % 4 == 0 and r < .8: k += 1   # the wool's diagonal stripes
            if r > .72 and k < 3 and (nx > .2 or ny > .3): k += 1     # a darker rim, bottom right
            grid[y][x] = RAMP[min(k, 3)]

def put(grid, x, y, rows):
    for j, r in enumerate(rows):
        for i, c in enumerate(r):
            if c != '.': grid[y + j][x + i] = c

def outline(grid):
    out = [row[:] for row in grid]
    for y in range(16):
        for x in range(16):
            if grid[y][x] != '.': continue
            if any(0 <= y + dy < 16 and 0 <= x + dx < 16 and grid[y + dy][x + dx] not in '.O'
                   for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                out[y][x] = 'O'
    return out

NECK = ["..12..",   # the gathered top
        ".1223.",
        "..23..",
        "hlGGms",   # steel tie with a gold buckle
        "lmyGgs"]

def sack(kind):
    g = [['.'] * 16 for _ in range(16)]
    if kind == 'empty':
        body(g, 7.5, 14.2, 6.6, 6.2, flat=14)
        put(g, 5, 4, NECK)
        for y, c in zip(range(9, 14), "VpVpV"): g[y][8] = c
        for x, y in ((4, 11), (5, 12), (11, 11), (12, 12)): g[y][x] = '3' if g[y][x] in '12' else '4'  # slack folds
    elif kind == 'full':
        body(g, 7.5, 10.6, 6.9, 5.6)
        put(g, 5, 0, NECK)
        for y, c in zip(range(6, 15), "VpVpVpVpV"): g[y][8] = c
    else:  # tight: wider, lumpy between the stitches, the seam pulled open with fleece pushing out
        body(g, 7.5, 10.3, 7.7, 5.8, lumps=.13)
        put(g, 5, 0, NECK)
        for y, c in zip(range(6, 15), "VpVpVpVpV"): g[y][8] = c
        # The seam splits: fleece pushes out through one long opening, the stitches pulled out to either side.
        for y, c in zip(range(8, 13), "1ww1w"): g[y][8] = c
        for y, c in zip(range(8, 13), "3122."): g[y][9] = c if c != '.' else g[y][9]
        for x, y in ((7, 8), (9, 9), (7, 10), (9, 11), (7, 12)): g[y][x] = 'V'
        g[13][9] = 'v'
    g = outline(g)
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            c = g[y][x]
            if c != '.': im.putpixel((x, y), tuple(int(C[c][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    return im

if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources/assets/barelyfunctionalcontraptions/textures/item'
    for n, k in (('wool_sack', 'empty'), ('wool_sack_full', 'full'), ('wool_sack_tight', 'tight')):
        sack(k).save(f'{out}/{n}.png')
