# Draws the Barely Functional Wrench item texture:
#   python3 tools/wrench_texture.py src/main/resources/assets/barelyfunctionalcontraptions/textures/item/mycelium_wrench.png
# A ring spanner in the machines' colours: a blue-steel ring holding the Functional Machine Block's purple window, a
# steel neck, a gold collar and a purple grip. Shapes are filled by material; the outline and the light (from the top
# left) are added automatically.
import sys
from PIL import Image

OUTLINE = (0x23, 0x1c, 0x35)
MATERIALS = {  # light, mid, dark
    'S': ('#dfe4f5', '#8d97bc', '#5d6687'),  # blue steel
    'P': ('#d39bff', '#9a52f0', '#5c2aa6'),  # purple
    'G': ('#ffe58a', '#ecbe40', '#aa781e'),  # gold
    'K': ('#5c2aa6', '#141019', '#141019'),  # the window's dark core
}


def rgb(v):
    return tuple(int(v[i:i + 2], 16) for i in (1, 3, 5))


def shape():
    g = [['.'] * 16 for _ in range(16)]

    def fill(test, m):
        for y in range(16):
            for x in range(16):
                if test(x, y):
                    g[y][x] = m

    fill(lambda x, y: 1 <= x <= 9 and x + y in (15, 16), 'S')                         # neck
    fill(lambda x, y: x <= 6 and x + y in (14, 15, 16), 'P')                           # grip
    fill(lambda x, y: 6 <= x <= 7 and x + y in (14, 15, 16), 'G')                      # collar
    fill(lambda x, y: (x - 11.5) ** 2 + (y - 3.5) ** 2 <= 3.3 ** 2, 'S')               # ring
    fill(lambda x, y: 10 <= x <= 13 and 2 <= y <= 5 and (x in (10, 13)) + (y in (2, 5)) < 2, 'P')  # window rim
    fill(lambda x, y: 11 <= x <= 12 and 3 <= y <= 4, 'K')                              # window
    return g


def draw(g):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    filled = lambda x, y: 0 <= x < 16 and 0 <= y < 16 and g[y][x] != '.'
    for y in range(16):
        for x in range(16):
            m = g[y][x]
            if m == '.':
                if any(filled(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    im.putpixel((x, y), OUTLINE + (255,))
                continue
            light, mid, dark = MATERIALS[m]
            if not filled(x, y - 1) or not filled(x - 1, y):
                c = light
            elif not filled(x, y + 1) or not filled(x + 1, y):
                c = dark
            else:
                c = mid
            im.putpixel((x, y), rgb(c) + (255,))
    return im


if __name__ == '__main__':
    draw(shape()).save(sys.argv[1])
