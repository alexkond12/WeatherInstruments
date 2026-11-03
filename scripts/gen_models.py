# -*- coding: utf-8 -*-
"""
Generates block states, block models, item models and item definitions from the geometry of the
concept board (SPEC.md section 5, docs/concept/weather-instruments-concept.html, object MODELS).

Run `python scripts/gen_models.py`. Do not edit the generated JSON by hand; change this script.

Conventions (SPEC.md 5.0):
- Geometry is written exactly as on the concept board: wall instruments face +Z (south) with their
  back on z = 0. Block models are built facing north by mirroring z' = 16 - z; the block state turns
  them with y = 0 / 90 / 180 / 270 for north / east / south / west.
- Copper, oak and iron use vanilla textures with UVs following the element coordinates.
- Glass rules (SPEC.md 7.3): no translucent face lies in the plane of an opaque face or of another
  translucent face; such faces are left out.
"""
import json, os

NS = "weatherinstruments"
HERE = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(HERE, "..", "common", "src", "main", "resources", "assets", NS)

STAGES = ["", "exposed_", "weathered_", "oxidized_"]
COPPER_TEXTURES = ["minecraft:block/copper_block", "minecraft:block/exposed_copper",
                   "minecraft:block/weathered_copper", "minecraft:block/oxidized_copper"]
FACES = ["north", "south", "west", "east", "up", "down"]


def write(rel, data):
    path = os.path.join(ASSETS, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, indent=2)
        f.write("\n")


def r(v):
    """Round to avoid float noise like 13.649999999 in the JSON."""
    v = round(v, 4)
    return int(v) if v == int(v) else v


class Model:
    """Collects elements given in concept coordinates (south-facing) and writes a north-facing model."""

    def __init__(self):
        self.elements = []

    def box(self, x0, y0, z0, x1, y1, z1, texture, faces=None, uv=None, cull_back=False):
        """faces: concept face names to draw (default all); uv: {face: [u0, v0, u1, v1]}."""
        # Mirror z' = 16 - z: concept south becomes north and the other way round.
        mirror = {"north": "south", "south": "north"}
        f = {}
        for face in (faces or FACES):
            out = mirror.get(face, face)
            entry = {"texture": texture if isinstance(texture, str) else texture.get(face, texture["side"])}
            if uv and face in uv:
                entry["uv"] = uv[face]
            # The concept back face (z = 0) lies against the wall: cull it like a full face.
            if cull_back and face == "north" and z0 == 0:
                entry["cullface"] = "south"
            f[out] = entry
        self.elements.append({
            "from": [r(x0), r(y0), r(16 - z1)],
            "to": [r(x1), r(y1), r(16 - z0)],
            "faces": f,
        })

    def json(self, textures, particle):
        textures = dict(textures)
        textures["particle"] = particle
        return {"textures": textures, "elements": self.elements}


# ---- Barometer (SPEC.md 5.1) ------------------------------------------------------------------

def barometer_model():
    m = Model()
    # Octagonal copper body: three overlapping bars, a loop to hang it on.
    m.box(4, 2, 0, 12, 14, 2.3, "#copper", cull_back=True)
    m.box(3, 3, 0, 13, 13, 2.3, "#copper", cull_back=True)
    m.box(2, 4, 0, 14, 12, 2.3, "#copper", cull_back=True)
    m.box(7, 14, 0.5, 9, 15, 1.5, "#copper")
    # Dial: front face shows the dial texture (transparent outside the dial, the body shows through).
    m.box(3, 3, 2.3, 13, 13, 2.4, {"south": "#dial", "side": "#copper"}, faces=["south", "west", "east", "up", "down"],
          uv={"south": [3, 3, 13, 13]})
    # Needle axle; the needle itself is drawn by the block entity renderer.
    m.box(7.5, 7.5, 2.4, 8.5, 8.5, 3.05, "#copper", faces=["south", "west", "east", "up", "down"])
    # Front glass: one face with the octagon mask and the glint; no side faces.
    m.box(3, 3, 3.1, 13, 13, 3.35, "#glass", faces=["south"], uv={"south": [3, 3, 13, 13]})
    # Glass walls along the octagon outline, from the body to the front glass. Their back faces lie on
    # the body and their front faces in the plane of the front glass, so only the sides are drawn.
    rows = [(5, 11, 12, 13), (4, 12, 11, 12), (3, 13, 5, 11), (4, 12, 4, 5), (5, 11, 3, 4)]
    t, z0, z1 = 0.15, 2.3, 3.35
    sides = ["west", "east", "up", "down"]

    def wall(x0, y0, x1, y1):
        m.box(x0, y0, z0, x1, y1, z1, "#wall", faces=sides)

    for i, (x0, x1, y0, y1) in enumerate(rows):
        wall(x0, y0, x0 + t, y1)
        wall(x1 - t, y0, x1, y1)

        def edge(neighbour, yy):
            if neighbour is None:
                wall(x0, yy, x1, yy + t)
                return
            if neighbour[0] > x0:
                wall(x0, yy, neighbour[0], yy + t)
            if neighbour[1] < x1:
                wall(neighbour[1], yy, x1, yy + t)

        edge(rows[i - 1] if i > 0 else None, y1 - t)
        edge(rows[i + 1] if i + 1 < len(rows) else None, y0)
    return m


def main():
    template = barometer_model()
    write("models/block/barometer_template.json",
          template.json({"dial": NS + ":block/barometer_dial", "glass": NS + ":block/barometer_glass",
                         "wall": NS + ":block/glass_wall"}, "#copper"))
    for stage, prefix in enumerate(STAGES):
        name = prefix + "barometer"
        write("models/block/%s.json" % name,
              {"parent": NS + ":block/barometer_template", "textures": {"copper": COPPER_TEXTURES[stage]}})
        for waxed in ("", "waxed_"):
            block = waxed + name
            write("blockstates/%s.json" % block, {"variants": {
                "facing=%s" % facing: dict({"model": NS + ":block/" + name}, **({"y": y} if y else {}))
                for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
            # Item: flat icon of its stage (SPEC.md 7.2), the waxed one uses the same icon.
            write("models/item/%s.json" % block,
                  {"parent": "minecraft:item/generated", "textures": {"layer0": NS + ":item/" + name}})
            write("items/%s.json" % block, {"model": {"type": "minecraft:model", "model": NS + ":item/" + block}})
    print("barometer: %d elements" % len(template.elements))


if __name__ == "__main__":
    main()
