# -*- coding: utf-8 -*-
"""
Generates block states, block models, item models and item definitions from the geometry of the
concept board (SPEC.md section 5, docs/concept/weather-instruments-concept.html, object MODELS).

Run `python scripts/gen_models.py`. Do not edit the generated JSON by hand; change this script.

Conventions (SPEC.md 5.0):
- Geometry is written exactly as on the concept board: wall instruments face +Z (south) with their
  back on z = 0. Block models are built facing north by turning them 180 degrees around the block
  centre (x' = 16 - x, z' = 16 - z); the block state turns them with y = 0 / 90 / 180 / 270 for
  north / east / south / west. A rotation, not a mirror image (as SPEC.md 5.0 suggests), keeps
  asymmetric parts on the side where the concept has them, as seen from the front.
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
MARKS = {"dark": (0, 0), "red": (4, 0), "white": (8, 0), "orange": (12, 0), "cold": (0, 4)}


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

    # Turning 180 degrees swaps the faces on both horizontal axes.
    TURN = {"north": "south", "south": "north", "west": "east", "east": "west"}

    def __init__(self, turn=True):
        """turn=False for floor instruments: the concept already uses north = -Z, nothing to turn."""
        self.elements = []
        self.turn = turn

    def box(self, x0, y0, z0, x1, y1, z1, texture, faces=None, uv=None, cull_back=False):
        """faces: concept face names to draw (default all); uv: {face: [u0, v0, u1, v1]}."""
        f = {}
        for face in (faces or FACES):
            out = self.TURN.get(face, face) if self.turn else face
            entry = {"texture": texture if isinstance(texture, str) else texture.get(face, texture["side"])}
            if uv and face in uv:
                entry["uv"] = uv[face]
            # The concept back face (z = 0) lies against the wall: cull it like a full face.
            if cull_back and face == "north" and z0 == 0:
                entry["cullface"] = "south"
            if face == "down" and y0 == 0:
                entry["cullface"] = "down"
            f[out] = entry
        if self.turn:
            x0, x1, z0, z1 = 16 - x1, 16 - x0, 16 - z1, 16 - z0
        self.elements.append({
            "from": [r(x0), r(y0), r(z0)],
            "to": [r(x1), r(y1), r(z1)],
            "faces": f,
        })

    def mark(self, x0, y0, z0, x1, y1, z1, colour, faces=None):
        """A box in one colour of marks.png (same swatches as client/render/Marks.java)."""
        u, v = MARKS[colour]
        region = [u, v, u + 4, v + 4]
        drawn = faces or FACES
        self.box(x0, y0, z0, x1, y1, z1, "#marks", faces=drawn, uv={face: region for face in drawn})

    def json(self, textures, particle):
        textures = dict(textures)
        textures["particle"] = particle
        return {"textures": textures, "elements": self.elements}


# ---- Barometer (SPEC.md 5.1) ------------------------------------------------------------------

def barometer_model():
    m = Model()
    # Octagonal copper body: a square with four side pieces, a loop to hang it on. The concept builds it
    # from three overlapping bars, but their front faces would lie in one plane behind the dial and
    # flicker through its transparent corners, so the pieces only touch (faces between them not drawn).
    m.box(3, 3, 0, 13, 13, 2.3, "#copper", cull_back=True)
    m.box(4, 13, 0, 12, 14, 2.3, "#copper", faces=["north", "south", "west", "east", "up"], cull_back=True)
    m.box(4, 2, 0, 12, 3, 2.3, "#copper", faces=["north", "south", "west", "east", "down"], cull_back=True)
    m.box(2, 4, 0, 3, 12, 2.3, "#copper", faces=["north", "south", "west", "up", "down"], cull_back=True)
    m.box(13, 4, 0, 14, 12, 2.3, "#copper", faces=["north", "south", "east", "up", "down"], cull_back=True)
    m.box(7, 14, 0.5, 9, 15, 1.5, "#copper")
    # Dial: only the front face, showing the dial texture (transparent outside the dial, the body shows
    # through). Its 0.1 px edges would lie in the planes of the glass walls.
    m.box(3, 3, 2.3, 13, 13, 2.4, "#dial", faces=["south"], uv={"south": [3, 3, 13, 13]})
    # Needle axle, a little wider than the needle (1 px) so that their sides never share a plane; the
    # needle itself is drawn by the block entity renderer.
    m.box(7.4, 7.4, 2.4, 8.6, 8.6, 3.05, "#copper", faces=["south", "west", "east", "up", "down"])
    # Front glass: one face with the octagon mask and the glint; no side faces.
    m.box(3, 3, 3.1, 13, 13, 3.35, "#glass", faces=["south"], uv={"south": [3, 3, 13, 13]})
    # Glass walls along the octagon outline, from the body to the front glass. Their back faces lie on
    # the body and their front faces in the plane of the front glass, so only the sides are drawn.
    # The pieces must not overlap: two translucent faces in one plane flicker (SPEC.md 7.3). So the
    # horizontal edges own the corners and the vertical sides stop where an edge begins; the vertical
    # sides draw no up/down faces, which would lie on an edge.
    rows = [(5, 11, 12, 13), (4, 12, 11, 12), (3, 13, 5, 11), (4, 12, 4, 5), (5, 11, 3, 4)]
    t, z0, z1 = 0.15, 2.3, 3.35

    def wall(x0, y0, x1, y1, sides=("west", "east", "up", "down")):
        m.box(x0, y0, z0, x1, y1, z1, "#wall", faces=list(sides))

    for i, (x0, x1, y0, y1) in enumerate(rows):
        above = rows[i - 1] if i > 0 else None
        below = rows[i + 1] if i + 1 < len(rows) else None

        def edge(neighbour, yy):
            """Horizontal wall where this row is wider than its neighbour; reaches under the neighbour's side."""
            left = neighbour is None or neighbour[0] > x0
            right = neighbour is None or neighbour[1] < x1
            if neighbour is None:
                wall(x0, yy, x1, yy + t)
            else:
                if left:
                    wall(x0, yy, neighbour[0] + t, yy + t)
                if right:
                    wall(neighbour[1] - t, yy, x1, yy + t)
            return left, right

        top_left, top_right = edge(above, y1 - t)
        bottom_left, bottom_right = edge(below, y0)
        vertical = ("west", "east")
        wall(x0, y0 + (t if bottom_left else 0), x0 + t, y1 - (t if top_left else 0), vertical)
        wall(x1 - t, y0 + (t if bottom_right else 0), x1, y1 - (t if top_right else 0), vertical)
    return m


# ---- Thermometer (SPEC.md 5.6) -----------------------------------------------------------------

def thermometer_model():
    m = Model()
    m.box(5, 1.5, 0, 11, 14, 1, "#copper", cull_back=True)            # plank, up to the top plate
    m.box(4.5, 14, 0, 11.5, 15.5, 1.5, "#copper", cull_back=True)     # top plate
    m.box(7.25, 15.5, 0.3, 8.75, 16, 1.2, "#copper")                  # loop
    m.box(4.5, 0.5, 0, 11.5, 1.5, 1.5, "#copper", cull_back=True)     # bottom plate
    m.box(6.5, 1.5, 1, 9.5, 4.5, 1.4, "#copper", faces=["south", "west", "east", "up", "down"])  # bulb rim
    m.mark(7, 2, 1.4, 9, 4, 2.3, "red", faces=["south", "west", "east", "up", "down"])            # bulb
    # Tube: clearer glass without a frame. Its back face lies on the plank and its bottom face on the
    # bulb (SPEC.md 7.3 rule 4), so neither is drawn. The red column inside is the block entity renderer.
    m.box(7.5, 4, 1, 8.5, 13.5, 1.8, "#tube", faces=["south", "west", "east", "up"])
    front = ["south", "west", "east", "up", "down"]
    for y, long in ((5, True), (7, False), (9, True), (11, False), (13, True)):
        m.mark(5.6 if long else 6.2, y, 1, 7.2, y + 0.7, 1.2, "dark", faces=front)  # scale
    m.mark(9, 12.6, 1, 10, 13.6, 1.2, "orange", faces=front)  # warm mark
    m.mark(9, 4.6, 1, 10, 5.6, 1.2, "cold", faces=front)      # cold mark
    return m


# ---- Weather vane (SPEC.md 5.3) ----------------------------------------------------------------

def weather_vane_model():
    m = Model(turn=False)
    m.box(6, 0, 6, 10, 1, 10, "#iron")              # base
    m.box(7.5, 1, 7.5, 8.5, 15, 8.5, "#iron")       # pole
    m.box(7.75, 9, 2, 8.25, 9.5, 14, "#iron")       # north-south bar
    m.box(2, 9, 7.75, 7.5, 9.5, 8.25, "#iron")      # west-east bar, in two halves outside the pole
    m.box(8.5, 9, 7.75, 14, 9.5, 8.25, "#iron")
    # Compass marks 1.2 px wide on top of the bars; north is red. The arrow is the block entity renderer.
    m.mark(7.4, 9.5, 1.9, 8.6, 10.7, 3.1, "red")
    for x, z in ((8, 13.5), (2.5, 8), (13.5, 8)):
        m.box(x - 0.6, 9.5, z - 0.6, x + 0.6, 10.7, z + 0.6, "#copper")
    return m


# ---- Anemometer (SPEC.md 5.4) -------------------------------------------------------------------

def anemometer_model():
    m = Model(turn=False)
    m.box(6, 0, 6, 10, 1, 10, "#iron")              # base
    m.box(7.25, 1, 7.25, 8.75, 13, 8.75, "#iron")   # mast; the rotor is the block entity renderer
    return m


# ---- Wind sock (SPEC.md 5.7) --------------------------------------------------------------------

def wind_sock_model():
    m = Model(turn=False)
    m.box(6.5, 0, 6.5, 9.5, 1, 9.5, "#iron")        # base
    m.box(7.5, 1, 7.5, 8.5, 15.5, 8.5, "#iron")     # pole; ring and sleeve are the block entity renderer
    return m


# ---- Rain gauge (SPEC.md 5.5) -------------------------------------------------------------------

def glass_container(m, x0, y0, z0, x1, y1, z1, sides=("north", "south", "west", "east")):
    """
    A glass vessel (SPEC.md 7.3): the outer walls (framed glass texture over the whole face) plus an
    inner lining 0.1 px further in whose faces point inwards, so the far wall shows through the near
    one. No bottom or top faces: they would lie on the base and under the lid (rule 4).
    """
    full = [0, 0, 16, 16]
    m.box(x0, y0, z0, x1, y1, z1, "#glass", faces=list(sides), uv={f: full for f in sides})
    e, t = 0.1, 0.01
    a0, b0, c0, a1, b1, c1 = x0 + e, y0 + e, z0 + e, x1 - e, y1 - e, z1 - e
    m.box(a0, b0, c1 - t, a1, b1, c1, "#glass", faces=["north"], uv={"north": full})  # far side of the south wall
    m.box(a0, b0, c0, a1, b1, c0 + t, "#glass", faces=["south"], uv={"south": full})
    m.box(a0, b0, c0, a0 + t, b1, c1, "#glass", faces=["east"], uv={"east": full})
    m.box(a1 - t, b0, c0, a1, b1, c1, "#glass", faces=["west"], uv={"west": full})


def ring(m, o0, o1, y0, y1, t, texture, inner=True):
    """Four bars of thickness t around the square o0..o1 (concept helper ring())."""
    outer_only = {"north": ["north", "west", "east", "up", "down"], "south": ["south", "west", "east", "up", "down"],
                  "west": ["west", "north", "south", "up", "down"], "east": ["east", "north", "south", "up", "down"]}
    m.box(o0, y0, o0, o1, y1, o0 + t, texture, faces=None if inner else outer_only["north"])
    m.box(o0, y0, o1 - t, o1, y1, o1, texture, faces=None if inner else outer_only["south"])
    m.box(o0, y0, o0 + t, o0 + t, y1, o1 - t, texture, faces=None if inner else outer_only["west"])
    m.box(o1 - t, y0, o0 + t, o1, y1, o1 - t, texture, faces=None if inner else outer_only["east"])


def rain_gauge_model():
    m = Model()  # turned like the wall instruments: the scale (concept +Z) faces the block's facing
    m.box(4, 0, 4, 12, 2, 12, "#oak")                    # base
    m.box(3.6, 1.6, 3.6, 12.4, 2.4, 12.4, "#copper")     # belt
    glass_container(m, 5.5, 2.4, 5.5, 10.5, 12, 10.5)    # cylinder; water and float are the renderer
    for x, z in ((5, 5), (10.4, 5), (5, 10.4), (10.4, 10.4)):
        m.box(x, 2.4, z, x + 0.6, 7, z + 0.6, "#copper")   # posts, below and above the clamp
        m.box(x, 7.5, z, x + 0.6, 12, z + 0.6, "#copper")
    ring(m, 5, 11, 7, 7.5, 0.5, "#copper", inner=False)  # clamp: its inner faces would touch the glass
    ring(m, 5, 11, 12, 13, 0.8, "#copper")               # funnel
    ring(m, 4.5, 11.5, 13, 14, 0.8, "#copper")
    ring(m, 4, 12, 14, 14.8, 0.8, "#copper")
    m.mark(5.8, 12.1, 5.8, 10.2, 12.4, 10.2, "dark")     # neck
    front = ["south", "west", "east", "up", "down"]
    for y, long in ((4, True), (5.5, False), (8.5, False), (10, True)):
        m.mark(6, y, 10.5, 7.4 if long else 6.8, y + 0.6, 10.6, "dark", faces=front)  # scale
    return m


# ---- Storm glass (SPEC.md 5.2) ------------------------------------------------------------------

def storm_glass_model():
    m = Model(turn=False)
    m.box(4, 0, 4, 12, 2, 12, "#oak")                    # stand
    m.box(3.6, 1.6, 3.6, 12.4, 2.4, 12.4, "#copper")     # belt
    glass_container(m, 5, 2, 5, 11, 14, 11)              # flask; liquid and crystals are the renderer
    m.box(4.5, 14, 4.5, 11.5, 15.2, 11.5, "#copper")     # lid
    m.box(7, 15.2, 7, 9, 16, 9, "#copper")               # knob
    return m


def single_state(model):
    return {"variants": {"": {"model": model}}}


def facing_variants(model):
    return {"variants": {
        "facing=%s" % facing: dict({"model": model}, **({"y": y} if y else {}))
        for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}}


def simple_item(block, icon):
    write("models/item/%s.json" % block, {"parent": "minecraft:item/generated", "textures": {"layer0": NS + ":item/" + icon}})
    write("items/%s.json" % block, {"model": {"type": "minecraft:model", "model": NS + ":item/" + block}})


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
            write("blockstates/%s.json" % block, facing_variants(NS + ":block/" + name))
            # Item: flat icon of its stage (SPEC.md 7.2), the waxed one uses the same icon.
            simple_item(block, name)
    print("barometer: %d elements" % len(template.elements))

    thermometer = thermometer_model()
    write("models/block/thermometer.json", thermometer.json(
        {"copper": COPPER_TEXTURES[0], "marks": NS + ":block/marks", "tube": NS + ":block/thermometer_tube"}, "#copper"))
    write("blockstates/thermometer.json", facing_variants(NS + ":block/thermometer"))
    simple_item("thermometer", "thermometer")
    print("thermometer: %d elements" % len(thermometer.elements))

    vane = weather_vane_model()
    write("models/block/weather_vane.json", vane.json(
        {"copper": COPPER_TEXTURES[0], "iron": "minecraft:block/iron_block", "marks": NS + ":block/marks"}, "#copper"))
    write("blockstates/weather_vane.json", single_state(NS + ":block/weather_vane"))
    simple_item("weather_vane", "weather_vane")
    print("weather vane: %d elements" % len(vane.elements))

    anemometer = anemometer_model()
    write("models/block/anemometer.json", anemometer.json({"iron": "minecraft:block/iron_block"}, "minecraft:block/copper_block"))
    write("blockstates/anemometer.json", single_state(NS + ":block/anemometer"))
    simple_item("anemometer", "anemometer")

    sock = wind_sock_model()
    write("models/block/wind_sock.json", sock.json({"iron": "minecraft:block/iron_block"}, "minecraft:block/iron_block"))
    write("blockstates/wind_sock.json", single_state(NS + ":block/wind_sock"))
    simple_item("wind_sock", "wind_sock")

    gauge = rain_gauge_model()
    write("models/block/rain_gauge.json", gauge.json({"copper": COPPER_TEXTURES[0], "oak": "minecraft:block/oak_planks",
                                                      "glass": NS + ":block/instrument_glass", "marks": NS + ":block/marks"},
                                                     "#copper"))
    write("blockstates/rain_gauge.json", facing_variants(NS + ":block/rain_gauge"))
    simple_item("rain_gauge", "rain_gauge")

    glass = storm_glass_model()
    write("models/block/storm_glass.json", glass.json({"copper": COPPER_TEXTURES[0], "oak": "minecraft:block/oak_planks",
                                                       "glass": NS + ":block/instrument_glass"}, "#copper"))
    write("blockstates/storm_glass.json", single_state(NS + ":block/storm_glass"))
    simple_item("storm_glass", "storm_glass")


if __name__ == "__main__":
    main()
