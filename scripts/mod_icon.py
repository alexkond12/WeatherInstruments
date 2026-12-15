# -*- coding: utf-8 -*-
"""
Draws the mod icon: a 32x32 pixel-art barometer in front of a sky with a rain cloud, in the colours
of the item icons (scripts/item_icons.py). Pure logic per pixel, no anti-aliasing, so it stays crisp
when scaled by whole numbers.

    python scripts/mod_icon.py

writes common/src/main/resources/assets/weatherinstruments/icon.png (128x128, the in-game mod list)
and docs/publishing/icon-512.png (512x512, Modrinth and CurseForge).
"""
import math, os, struct, zlib

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
N = 32

SKY_TOP, SKY_BOTTOM = (0x7f, 0xc3, 0xff), (0x3d, 0x86, 0xd6)
FRAME = (0x1e, 0x3f, 0x6b)
COPPER = {"o": (0x6d, 0x34, 0x21), "d": (0x8a, 0x41, 0x29), "c": (0x9c, 0x4e, 0x31), "b": (0xc1, 0x5a, 0x36),
          "a": (0xe7, 0x7c, 0x56), "h": (0xfc, 0x99, 0x82)}
FACE, FACE_SHADE, TICK = (0xf3, 0xee, 0xe0), (0xd8, 0xd0, 0xbc), (0x3a, 0x33, 0x2e)
CLEAR, RAIN, STORM = (0xf7, 0xc8, 0x3c), (0x3f, 0x78, 0xe0), (0x8e, 0x4f, 0xd6)
NEEDLE, NEEDLE_DARK, HUB = (0xe0, 0x3c, 0x34), (0x9e, 0x22, 0x22), (0x2a, 0x26, 0x24)
CLOUD, CLOUD_SHADE, CLOUD_EDGE = (0xff, 0xff, 0xff), (0xcf, 0xdb, 0xe8), (0x8a, 0x9b, 0xb0)
DROP = (0x2f, 0x6c, 0xd8)

CX, CY = 13.5, 18.5          # dial centre (pixel centres are at i + 0.5)


def draw():
    img = [[None] * N for _ in range(N)]

    # Rounded square of sky with a dark frame.
    for y in range(N):
        for x in range(N):
            dx = max(0, abs(x - 15.5) - 11.5)
            dy = max(0, abs(y - 15.5) - 11.5)
            r = math.hypot(dx, dy)
            if r < 4.5:
                t = y / (N - 1)
                sky = tuple(round(a + (b - a) * t) for a, b in zip(SKY_TOP, SKY_BOTTOM))
                img[y][x] = FRAME if r >= 3.5 or x in (0, N - 1) or y in (0, N - 1) else sky

    # Barometer: copper ring with an outline, shaded from the top left.
    for y in range(N):
        for x in range(N):
            px, py = x + 0.5 - CX, y + 0.5 - CY
            r = math.hypot(px, py)
            light = (-px - py) / max(r, 1e-6)          # 1 = towards the top left
            if 9.6 <= r < 10.7:
                img[y][x] = COPPER["o"]
            elif 7.9 <= r < 9.6:
                tone = "h" if light > 0.75 else "a" if light > 0.2 else "b" if light > -0.45 else "c"
                if r < 8.5:                           # inner edge of the ring is in shadow
                    tone = {"h": "a", "a": "b", "b": "c", "c": "d"}[tone]
                img[y][x] = COPPER[tone]
            elif 7.2 <= r < 7.9:
                img[y][x] = COPPER["o"]
            elif r < 7.2:
                img[y][x] = FACE_SHADE if (px + py) > 8.0 else FACE

    # Weather band along the top of the face: clear, rain, storm from left to right.
    for y in range(N):
        for x in range(N):
            px, py = x + 0.5 - CX, y + 0.5 - CY
            r = math.hypot(px, py)
            if 4.6 <= r < 6.4 and py < 0.5:
                a = math.degrees(math.atan2(-py, px))    # 180 = left, 90 = up, 0 = right
                if 8 <= a <= 172 and abs(a - 122) > 5 and abs(a - 58) > 5:
                    img[y][x] = CLEAR if a > 122 else RAIN if a > 58 else STORM

    # Needle straight up at the rain segment, lit on the left, with a dark hub.
    for y in range(13, 18):
        img[y][13], img[y][14] = NEEDLE, NEEDLE_DARK
    for x, y in ((13, 18), (14, 18), (13, 19), (14, 19)):
        img[y][x] = HUB
    img[18][13] = (0x6a, 0x60, 0x58)

    # Glint on the glass in the lower left of the face.
    for x, y in ((8, 21), (8, 22), (9, 23)):
        img[y][x] = (0xff, 0xff, 0xff)

    # Rain cloud in front of the top right of the ring, with rain falling from it.
    blobs = [(24.5, 6.0, 3.3), (27.6, 7.4, 2.5), (21.4, 7.8, 2.4), (25.2, 8.4, 2.8)]
    for y in range(1, 14):
        for x in range(16, 31):
            d = min(math.hypot(x + 0.5 - bx, y + 0.5 - by) - br for bx, by, br in blobs)
            if y > 10:
                continue
            if d < 0:
                img[y][x] = CLOUD_SHADE if y >= 10 or d > -0.7 and x + 0.5 > 26 else CLOUD
            elif d < 1.0:
                img[y][x] = CLOUD_EDGE
    for x, y in ((24, 13), (24, 14), (27, 12), (27, 13), (29, 15), (29, 16), (26, 17), (26, 18), (28, 20), (28, 21)):
        img[y][x] = DROP

    return img


def scaled(img, k):
    return [[img[y // k][x // k] for x in range(len(img[0]) * k)] for y in range(len(img) * k)]


def write_png(path, img):
    h, w = len(img), len(img[0])
    raw = b"".join(b"\x00" + b"".join(bytes((*c, 255)) if c else b"\x00\x00\x00\x00" for c in row) for row in img)

    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xFFFFFFFF)

    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
                + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))
    print("wrote", path)


if __name__ == "__main__":
    icon = draw()
    write_png(os.path.join(ROOT, "common", "src", "main", "resources", "assets", "weatherinstruments", "icon.png"), scaled(icon, 4))
    write_png(os.path.join(ROOT, "docs", "publishing", "icon-512.png"), scaled(icon, 16))
