# -*- coding: utf-8 -*-
"""
Item icons in the vanilla style (imported by gen_textures.py). Pure standard library.

Each icon is a 16x16 fill map: one character per pixel, "." is empty. Every filled shape gets a
1-pixel outline in the darkest tone of its material (OUTLINE), like vanilla items; "o" is an
explicit outline pixel. Shading: light from the top left, highlight -> base -> shadow ramps.
Copper colours follow the vanilla copper ingot and lightning rod of each oxidation stage.
"""
import math

# Copper ramps per stage, from the vanilla copper ingot / lightning rod textures:
# o outline, d deep shadow, c shadow, b base, a light, h highlight.
COPPER = {
    "unaffected": {"o": "#6d3421", "d": "#8a4129", "c": "#9c4e31", "b": "#c15a36", "a": "#e77c56", "h": "#fc9982"},
    "exposed":    {"o": "#4f4238", "d": "#665849", "c": "#8f725e", "b": "#a87762", "a": "#ba8277", "h": "#ce8d83"},
    # Weathered leans to olive sage and oxidized to bright teal, so the two read apart in the inventory
    # (closer to the vanilla ramps they looked almost the same at icon size).
    "weathered":  {"o": "#3a4a33", "d": "#4f6347", "c": "#5f7a57", "b": "#74916a", "a": "#88a57a", "h": "#a3bd8e"},
    "oxidized":   {"o": "#1d5246", "d": "#2f7563", "c": "#3c8d77", "b": "#4fae93", "a": "#63c7a8", "h": "#8ee6c8"},
}
BASE = {
    # dial
    "w": "#f3efe3", "n": "#cfc6ae", "W": "#ffffff",
    "k": "#2e2a2a", "K": "#4a4545",
    "r": "#e0443a", "R": "#9e1f1f", "s": "#ff8f80",
    "y": "#4fd6d6", "u": "#3f6fd8", "p": "#8e4fd0",
    # glass
    "g": "#dff1f5", "G": "#a9d0dc", "E": "#6fa2c4", "j": "#b7dbe6", "J": "#8fc0d0", "V": "#ffffff", "Z": "#d9e6ea",
    # iron / steel
    "1": "#3a3a3a", "2": "#5f5f5f", "3": "#8c8c8c", "4": "#b9b9b9", "5": "#e2e2e2",
    # water
    "l": "#4a80ea", "L": "#2f58b8", "m": "#86aef5",
    # cloth
    "f": "#f39233", "F": "#c06418", "x": "#f6f6f6", "X": "#c9c9c9",
    # wood
    "q": "#5a4122", "O": "#8a6a3c", "Q": "#b8945f",
}
# Outline colour of each fill key (material's darkest tone).
OUTLINE = {}
for k in "dcbah":
    OUTLINE[k] = "o"
for k in "wnWkKyup":
    OUTLINE[k] = "o"
for k in "rRs":
    OUTLINE[k] = "#5a1010"
for k in "gGEjJVZ":
    OUTLINE[k] = "#3f6f94"
for k in "12345":
    OUTLINE[k] = "#333333"
for k in "lLm":
    OUTLINE[k] = "#3f6f94"
for k in "fFxX":
    OUTLINE[k] = "#6a3410"
for k in "qOQ":
    OUTLINE[k] = "#3a2a14"


def rgba(h):
    n = int(h[1:], 16)
    return (n >> 16 & 255, n >> 8 & 255, n & 255, 255)


def paint(rows, stage="unaffected"):
    """Fill map -> RGBA 16x16 with an outline drawn around every filled shape."""
    pal = dict(BASE, **COPPER[stage])
    grid = [list(r.ljust(16, ".")[:16]) for r in rows]
    assert len(grid) == 16, len(grid)
    out = [[(0, 0, 0, 0)] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            ch = grid[y][x]
            if ch in pal:
                out[y][x] = rgba(pal[ch])
            elif ch == ".":
                cands = []
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < 16 and 0 <= ny < 16 and grid[ny][nx] in pal and grid[ny][nx] != "o":
                        o = OUTLINE.get(grid[ny][nx], "o")
                        cands.append(pal.get(o, o))
                if cands:
                    out[y][x] = rgba(min(cands, key=lambda h: sum(int(h[i:i + 2], 16) for i in (1, 3, 5))))
    return out


def barometer_map():
    """Round copper case (outline drawn explicitly), recessed dial, scale arc, needle, glint."""
    outer = {1: (5, 10), 2: (3, 12), 3: (2, 13), 4: (2, 13), 5: (1, 14), 6: (1, 14), 7: (1, 14), 8: (1, 14),
             9: (1, 14), 10: (1, 14), 11: (2, 13), 12: (2, 13), 13: (3, 12), 14: (5, 10)}
    dial = {4: (6, 9), 5: (5, 10), 6: (4, 11), 7: (4, 11), 8: (4, 11), 9: (4, 11), 10: (5, 10), 11: (6, 9)}

    def inside(table, x, y):
        return y in table and table[y][0] <= x <= table[y][1]

    g = [["."] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            if not inside(outer, x, y):
                continue
            edge = any(not inside(outer, x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            dx, dy = x - 7.5, y - 7.5
            light = -(dx + dy) / (abs(dx) + abs(dy) + 1e-6)
            if edge:
                g[y][x] = "o"
            elif inside(dial, x, y):
                g[y][x] = "n" if dx + dy >= 4.5 else "w"
            elif any(inside(dial, x + ax, y + ay) for ax, ay in ((1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (-1, -1), (1, -1), (-1, 1))):
                g[y][x] = "d" if light > 0.3 else "c" if light > -0.3 else "a"   # recessed lip
            else:
                g[y][x] = "h" if light > 0.6 else "a" if light > 0.1 else "b" if light > -0.5 else "c"
    g[0][7] = g[0][8] = "o"                       # hanging loop
    for x, y, c in [(5, 5, "y"), (6, 4, "y"), (7, 4, "u"), (8, 4, "u"), (9, 4, "p"), (10, 5, "p"),
                    (4, 6, "y"), (11, 6, "p")]:
        g[y][x] = c                               # clear / rain / storm scale
    for x, y, c in [(8, 8, "K"), (7, 7, "k"), (6, 6, "r")]:
        g[y][x] = c                               # needle pointing at "clear"
    g[9][7] = "n"; g[7][9] = "W"; g[8][10] = "W"  # glass glint
    return ["".join(r) for r in g]


ICONS = {
    "thermometer": [
        "................",
        ".......cb.......",
        "......habc......",
        "......aWgc......",
        "......kgGc......",
        "......agGc......",
        "......krRc......",
        "......arRc......",
        "......krRc......",
        "......arRc......",
        "......krRc......",
        ".....hrrRRd.....",
        ".....rsrrRR.....",
        ".....rrrRRR.....",
        "......RRRR......",
        "................",
    ],
    "weather_vane": [
        "................",
        "....h......hab..",
        "...ha.....aabb..",
        "..hab.....abbc..",
        ".aabbaaaaabbcd..",
        "..ccc..c........",
        "...dd..4........",
        "....d..4........",
        "...5444434443...",
        ".......3........",
        ".......3........",
        ".......3........",
        ".......3........",
        ".....24432......",
        ".....12221......",
        "................",
    ],
    "anemometer": [
        "................",
        "................",
        "................",
        "..ha........ha..",
        ".hddb......habc.",
        ".addc44ab44abcc.",
        "..cc...bc...cd..",
        ".......43.......",
        ".......43.......",
        ".......43.......",
        ".......43.......",
        ".......43.......",
        ".......43.......",
        ".....244432.....",
        ".....122221.....",
        "................",
    ],
    "wind_sock": [
        "................",
        ".5..............",
        ".4abbb..........",
        ".4fffxxxff......",
        ".4fffxxxffxxf...",
        ".4fffxxxffxxff..",
        ".4FFFXXXFFXXF...",
        ".3...XXXFF......",
        ".3..............",
        ".3..............",
        ".3..............",
        ".3..............",
        ".3..............",
        "234.............",
        "122.............",
        "................",
    ],
    "rain_gauge": [
        "................",
        "...hhaaaabbbc...",
        "....abbbbbcd....",
        ".....dccccd.....",
        ".....VggGGE.....",
        ".....gKgggE.....",
        ".....ggggGE.....",
        ".....gKgggE.....",
        ".....mlllLE.....",
        ".....lKlllL.....",
        ".....llllLL.....",
        ".....lKllLL.....",
        "....habbbbcd....",
        "....QOOOOOOq....",
        "....qqqqqqqq....",
        "................",
    ],
    "storm_glass": [
        "................",
        ".......ab.......",
        "....hhaaabbc....",
        ".....GVjjjE.....",
        ".....GVjjjE.....",
        ".....GjjjjE.....",
        ".....GjjVjE.....",
        ".....GjjjjE.....",
        ".....GVjjjE.....",
        ".....GjjjVE.....",
        ".....GjVjjE.....",
        ".....GVjVWE.....",
        ".....GWWWWE.....",
        "...hhaabbbbcc...",
        "....QQQOOOOq....",
        "................",
    ],
}
