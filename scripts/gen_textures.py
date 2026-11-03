# -*- coding: utf-8 -*-
"""
Turns the pixel maps of the concept board (docs/concept/weather-instruments-concept.html:
ICONS, BASEPAL, COPPER) into PNG files. Pure standard library, no Pillow needed.

Run `python scripts/gen_textures.py`. The results are starting versions; the author may
redraw them by hand (then stop regenerating that file).

Writes (under assets/weatherinstruments/):
  icon.png                         mod icon: the barometer icon, scaled x8 to 128x128
  textures/item/<stage>barometer.png  item icons, one per copper stage (waxed items reuse them)
  textures/block/barometer_dial.png   dial 10x10 in the area 3..13, transparent outside (SPEC.md 5.1)
  textures/block/barometer_glass.png  octagon mask, ~16% fill, 3 glint pixels
  textures/block/glass_wall.png       glass walls, flat ~45%
  textures/block/marks.png            colour swatches 4x4 (see client/render/Marks.java)
  textures/block/thermometer_tube.png thermometer tube, flat ~27%
  textures/item/<instrument>.png      item icons of the other instruments

The dial is transparent outside its shape instead of copying the copper of each stage: the body
behind it shows through, so one texture serves all stages and resource packs keep working.
"""
import os, struct, zlib

# ---- Copied from the concept board --------------------------------------------------------
ICONS = {
 "barometer": [".......bb.......","....dddddddd....","...dbbbbbbbbd...","..dbbddddddbbd..","..dbdyyuuppdbd..","..dbdygwwwpdbd..","..dbdwwkwwwdbd..","..dbdwwkwwwdbd..","..dbdwwkwwwdbd..","..dbdwwwwwwdbd..","..dbbdwwwwdbbd..","..dbbbddddbbbd..","...dbbbbbbbbd...","....dddddddd....","................","................"],
 "storm_glass": ["....dbbbbbbd....",".....GggggG.....",".....GgggWG.....",".....GgWggG.....",".....GggggG.....",".....GgWggG.....",".....GggWgG.....",".....GWgggG.....",".....GgWWgG.....",".....GWWgWG.....",".....GWWWWG.....",".....GWWWWG.....","...qooooooooq...","...qOOOOOOOOq...","...qqqqqqqqqq...","................"],
 "weather_vane": ["................",".cb.........b...","cbaaaaaaaaaabbb.",".cb.....i...b...","........i.......","........i.......","...JJJJJiJJJJJ..","...J....i....J..","........i.......","........i.......","........i.......","........i.......","........i.......","......JJJJJ.....","......JIIIJ.....","................"],
 "anemometer": ["................",".bb..........bb.","bccb........bccb","bccbiiiiiiiibccb",".bb....JJ....bb.",".......ii.......",".......iI.......",".......iI.......",".......iI.......",".......iI.......",".......iI.......",".......iI.......",".......iI.......",".....JJJJJJ.....",".....JIIIIJ.....","................"],
 "rain_gauge": ["...dbbbbbbbbd...","....dbbbbbbd....",".....dkkkkd.....",".....cggggc.....",".....cgJggc.....",".....cggggc.....",".....cgJggc.....",".....clrrlc.....",".....cllllc.....",".....clJllc.....",".....cllllc.....",".....cLLLLc.....","....bbbbbbbb....","....qooooooq....","....qqqqqqqq....","................"],
 "thermometer": [".......bb.......",".....dbbbbd.....",".....aagGfa.....",".....akgGaa.....",".....aagGaa.....",".....akrraa.....",".....aarraa.....",".....akrraa.....",".....aarraa.....",".....akrraa.....",".....aarrsa.....",".....abrrba.....",".....brrrrb.....",".....dbbbbd.....","................","................"],
 "wind_sock": ["................","..J.............","..Jfffhhhfff....","..Jfffhhhfffhh..","..Jfffhhhfffhhf.","..J.ffhhhfffhhf.","..J....hhfffhh..","..J.........h...","..J.............","..J.............","..J.............","..J.............","..J.............","..J.............",".JJJ............","................"],
}
BASEPAL = {"w":"#f3efe3","k":"#2a2a2a","y":"#4fd6d6","u":"#3f6fd8","p":"#8e4fd0","r":"#d43c3c","g":"#d4ecf1","G":"#8fbccb","W":"#ffffff","o":"#b8945f","O":"#8a6a3c","q":"#5e4626","i":"#d8d8d8","I":"#a0a0a0","J":"#6b6b6b","l":"#3f76e4","L":"#2c55b0","f":"#f08a24","h":"#f4f4f4","s":"#6fb6e6"}
# Copper palette per oxidation stage (a light, b base, c shadow, d outline), SPEC.md 7.2.
COPPER = {
 "unaffected": {"a":"#e98a5e","b":"#c4643c","c":"#93442a","d":"#5f2a1c"},
 "exposed":    {"a":"#c49e86","b":"#a27e6a","c":"#7b5f52","d":"#4d3b33"},
 "weathered":  {"a":"#86b896","b":"#66a07d","c":"#4e7f63","d":"#2f4c3c"},
 "oxidized":   {"a":"#74c7ad","b":"#50a68c","c":"#3a8171","d":"#234d43"},
}

def rgba(hex_color):
    n = int(hex_color[1:], 16)
    return (n >> 16 & 255, n >> 8 & 255, n & 255, 255)

def render(rows, stage="unaffected", scale=1):
    """Pixel map -> list of RGBA rows, each map pixel becomes a scale x scale square."""
    pal = dict(BASEPAL, **COPPER[stage])
    out = []
    for row in rows:
        line = []
        for x in range(16):
            ch = row[x] if x < len(row) else "."
            px = rgba(pal[ch]) if ch in pal else (0, 0, 0, 0)
            line.extend([px] * scale)
        out.extend([line] * scale)
    return out

def write_png(path, pixels):
    h, w = len(pixels), len(pixels[0])
    raw = b"".join(b"\x00" + bytes(c for px in row for c in px) for row in pixels)
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xFFFFFFFF)
    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0)) \
        + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(png)
    print("wrote", os.path.normpath(path))

# ---- Block textures (SPEC.md 5.1, 7.1) ------------------------------------------------------
DIAL = ["..dddddd..", ".dyyuuppd.", "dyyyuupppd", "dyywwwwppd", "dwwwwwwwwd",
        "dwwwwwwwwd", "dwnwwwwnwd", "dwwwwwwwwd", ".dwwnnwwd.", "..dddddd.."]
DIAL_COLORS = {"d": "#4a2f22", "y": "#4fd6d6", "u": "#3f6fd8", "p": "#8e4fd0", "w": "#f3efe3", "n": "#a39680"}
# Rows of the octagon in model pixels: (x0, x1, y0, y1).
OCTAGON = [(5, 11, 12, 13), (4, 12, 11, 12), (3, 13, 5, 11), (4, 12, 4, 5), (5, 11, 3, 4)]
GLINT = [(5, 10), (6, 11), (4, 9)]  # lower-left corners (x, y) of the glint pixels in model pixels

def blank():
    return [[(0, 0, 0, 0)] * 16 for _ in range(16)]

def with_alpha(hex_color, alpha):
    return rgba(hex_color)[:3] + (alpha,)

def dial():
    img = blank()
    for row, line in enumerate(DIAL):
        for col, ch in enumerate(line):
            if ch in DIAL_COLORS:
                img[3 + row][3 + col] = rgba(DIAL_COLORS[ch])
    return img

def inside_octagon(x, y):
    """(x, y): lower-left corner of a model pixel."""
    return any(x0 <= x < x1 and y0 <= y < y1 for x0, x1, y0, y1 in OCTAGON)

def barometer_glass():
    img = blank()
    for ty in range(16):
        for tx in range(16):
            x, y = tx, 15 - ty  # texture row 0 is the top of the face
            if inside_octagon(x, y):
                img[ty][tx] = with_alpha("#c8e6f0", 41)  # ~16%
    for x, y in GLINT:
        img[15 - y][x] = (255, 255, 255, 160)  # ~63%
    return img

def instrument_glass():
    """Framed glass (SPEC.md 7.1): opaque 1 px frame, ~16% fill, a sparse diagonal glint ~43%."""
    img = [[with_alpha("#bee2ec", 41)] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                img[y][x] = rgba("#cdeaf0")
            elif (x + y) % 7 == 0:
                img[y][x] = (255, 255, 255, 110)
    return img

def crystal():
    """Storm glass crystals (SPEC.md 7.1): white and #DFF3F8. Texel (0, 0) stays white: the liquid uses it."""
    import random
    rnd = random.Random(7)
    img = [[rgba("#ffffff") if rnd.random() < 0.6 else rgba("#dff3f8") for _ in range(16)] for _ in range(16)]
    img[0][0] = rgba("#ffffff")
    return img

def flat(hex_color, alpha):
    return [[with_alpha(hex_color, alpha)] * 16 for _ in range(16)]

def marks():
    img = [[rgba("#2a2a2a")] * 16 for _ in range(16)]
    def fill(u, v, color):
        for y in range(v, v + 4):
            for x in range(u, u + 4):
                img[y][x] = rgba(color)
    fill(0, 0, "#2a2a2a")
    fill(4, 0, "#d43c3c")
    for x, y in ((5, 1), (7, 2), (4, 3), (6, 3)):  # a little shade like the concept
        img[y][x] = rgba("#b52f2f")
    fill(8, 0, "#f4f4f4")
    fill(12, 0, "#f08a24")
    fill(0, 4, "#6fb6e6")
    return img

STAGE_FILES = [("unaffected", ""), ("exposed", "exposed_"), ("weathered", "weathered_"), ("oxidized", "oxidized_")]

def main():
    here = os.path.dirname(os.path.abspath(__file__))
    assets = os.path.join(here, "..", "common", "src", "main", "resources", "assets", "weatherinstruments")
    write_png(os.path.join(assets, "icon.png"), render(ICONS["barometer"], scale=8))
    for stage, prefix in STAGE_FILES:
        write_png(os.path.join(assets, "textures", "item", prefix + "barometer.png"), render(ICONS["barometer"], stage))
    block = os.path.join(assets, "textures", "block")
    write_png(os.path.join(block, "barometer_dial.png"), dial())
    write_png(os.path.join(block, "barometer_glass.png"), barometer_glass())
    write_png(os.path.join(block, "glass_wall.png"), flat("#d7eef4", 115))  # ~45%
    write_png(os.path.join(block, "marks.png"), marks())
    write_png(os.path.join(block, "thermometer_tube.png"), flat("#d7eef4", 69))  # ~27%
    write_png(os.path.join(assets, "textures", "item", "thermometer.png"), render(ICONS["thermometer"]))
    write_png(os.path.join(assets, "textures", "item", "weather_vane.png"), render(ICONS["weather_vane"]))
    write_png(os.path.join(assets, "textures", "item", "anemometer.png"), render(ICONS["anemometer"]))
    write_png(os.path.join(assets, "textures", "item", "wind_sock.png"), render(ICONS["wind_sock"]))
    write_png(os.path.join(assets, "textures", "item", "rain_gauge.png"), render(ICONS["rain_gauge"]))
    write_png(os.path.join(block, "instrument_glass.png"), instrument_glass())
    write_png(os.path.join(assets, "textures", "item", "storm_glass.png"), render(ICONS["storm_glass"]))
    write_png(os.path.join(block, "crystal.png"), crystal())

if __name__ == "__main__":
    main()
