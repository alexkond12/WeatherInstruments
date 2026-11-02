# -*- coding: utf-8 -*-
"""
Turns the pixel maps of the concept board (docs/concept/weather-instruments-concept.html:
ICONS, BASEPAL, COPPER) into PNG files. Pure standard library, no Pillow needed.

Run `python scripts/gen_textures.py`. The results are starting versions; the author may
redraw them by hand (then stop regenerating that file).

Writes:
  assets/weatherinstruments/icon.png   mod icon: the barometer icon, scaled x8 to 128x128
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

def main():
    here = os.path.dirname(os.path.abspath(__file__))
    assets = os.path.join(here, "..", "common", "src", "main", "resources", "assets", "weatherinstruments")
    write_png(os.path.join(assets, "icon.png"), render(ICONS["barometer"], scale=8))

if __name__ == "__main__":
    main()
