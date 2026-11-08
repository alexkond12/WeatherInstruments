# -*- coding: utf-8 -*-
"""
Generates the data files of the mod: recipes, recipe advancements, tags and loot tables
(SPEC.md sections 5.0 and 8). Run `python scripts/gen_data.py`; do not edit the JSON by hand.

All files are shared by Minecraft 26.1.2, 26.2 and 26.3 (one source tree), so only formats that
every version reads are used; DataFilesTest and the game test "data_loaded" check them.

The one exception are the advancement criteria with a block location: 26.1/26.2 read a list of
conditions keyed "condition", 26.3 one condition keyed "type", in the same field, so no file fits
both. Those advancements are written twice, into common/src/overlay/<format>/, and the build adds
the overlay named by `data_overlay` in versions/<mc>.properties (SPEC.md 9).
"""
import json, os

NS = "weatherinstruments"
HERE = os.path.dirname(os.path.abspath(__file__))
DATA = os.path.join(HERE, "..", "common", "src", "main", "resources", "data")
OVERLAY = os.path.join(HERE, "..", "common", "src", "overlay")
OVERLAYS = ("26.1", "26.3")   # data formats: 26.1 = Minecraft 26.1.2 and 26.2, 26.3 = 26.3

STAGE_PREFIXES = ["", "exposed_", "weathered_", "oxidized_"]
# Every copper instrument has 8 blocks: 4 copper stages, plain and waxed (SPEC.md 4.4). The tag of each
# instrument has the plural name (weatherinstruments:thermometers).
FAMILIES = {"barometer": "barometers", "thermometer": "thermometers", "weather_vane": "weather_vanes",
            "anemometer": "anemometers", "rain_gauge": "rain_gauges", "storm_glass": "storm_glasses"}


def family(name):
    return [w + p + name for w in ("", "waxed_") for p in STAGE_PREFIXES]


BAROMETERS = family("barometer")
COPPER_FAMILY_BLOCKS = [b for name in FAMILIES for b in family(name)]
INSTRUMENTS = COPPER_FAMILY_BLOCKS + ["wind_sock"]
# The storm glass breaks with any tool (SPEC.md 5.0), so it is not in the pickaxe tags; the wind sock
# is iron but mined like the copper ones.
PICKAXE = [i for i in INSTRUMENTS if not i.endswith("storm_glass")]


def write(rel, data):
    path = os.path.join(DATA, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, indent=2)
        f.write("\n")


def write_overlay(fmt, rel, data):
    global DATA
    saved, DATA = DATA, os.path.join(OVERLAY, fmt, "data")
    try:
        write(rel, data)
    finally:
        DATA = saved


def ids(names):
    return [NS + ":" + n for n in names]


def loot_table(block):
    """
    Drops the block itself unless destroyed by an explosion. The pool condition is written in both
    formats: 26.1/26.2 read "conditions" (a list), 26.3 reads "condition" (one object); each version
    ignores the key it does not know.
    """
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1,
            "bonus_rolls": 0,
            "entries": [{"type": "minecraft:item", "name": NS + ":" + block}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
            "condition": {"type": "minecraft:survives_explosion"},
        }],
        "random_sequence": NS + ":blocks/" + block,
    }


def recipe_unlock(recipes, criterion, item):
    """Recipe book unlock with the version-independent inventory_changed trigger (see DataFilesTest)."""
    return {
        "parent": "minecraft:recipes/root",
        "criteria": {criterion: {"trigger": "minecraft:inventory_changed",
                                 "conditions": {"items": [{"items": item}]}}},
        "requirements": [[criterion]],
        "rewards": {"recipes": ids(recipes)},
    }


def display(name, icon, frame="task", background=None, toast=True):
    d = {
        "icon": {"id": NS + ":" + icon},
        "title": {"translate": "advancements.%s.%s.title" % (NS, name)},
        "description": {"translate": "advancements.%s.%s.description" % (NS, name)},
        "frame": frame,
        "show_toast": toast,
        "announce_to_chat": toast,
    }
    if background:
        d["background"] = background
    return d


def location(fmt, *conditions):
    """Criterion location in the data format `fmt`; each condition is (type, fields)."""
    if fmt == "26.1":
        return [dict({"condition": t}, **fields) for t, fields in conditions]
    terms = [dict({"type": t}, **fields) for t, fields in conditions]
    return terms[0] if len(terms) == 1 else {"type": "minecraft:all_of", "terms": terms}


def advancements():
    """The mod's advancement tab (SPEC.md 9), vanilla triggers only."""
    root = NS + ":root"
    write("%s/advancement/root.json" % NS, {
        "display": display("root", "barometer", background="minecraft:block/copper_block", toast=False),
        "criteria": {"has_instrument": {"trigger": "minecraft:inventory_changed",
                                        "conditions": {"items": [{"items": "#%s:instruments" % NS}]}}},
        "requirements": [["has_instrument"]],
    })
    # Any copper stage counts: one item tag per instrument.
    station = {name: {"items": "#%s:%s" % (NS, tag)} for name, tag in FAMILIES.items()}
    station["wind_sock"] = {"items": NS + ":wind_sock"}
    write("%s/advancement/weather_station.json" % NS, {
        "parent": root,
        "display": display("weather_station", "weather_vane", frame="challenge"),
        # One criterion per instrument, all required: the progress shows what is still missing.
        "criteria": {name: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [item]}}
                     for name, item in station.items()},
        "requirements": [[name] for name in station],
        "rewards": {"experience": 50},
    })
    for fmt in OVERLAYS:
        write_overlay(fmt, "%s/advancement/wax_on.json" % NS, {
            "parent": root,
            "display": display("wax_on", "waxed_barometer"),
            "criteria": {"wax_on": {"trigger": "minecraft:item_used_on_block", "conditions": {"location": location(
                fmt,
                ("minecraft:location_check", {"predicate": {"block": {"blocks": "#%s:copper_instruments" % NS}}}),
                ("minecraft:match_tool", {"predicate": {"items": "minecraft:honeycomb"}}))}}},
            "requirements": [["wax_on"]],
        })
        write_overlay(fmt, "%s/advancement/rain_catcher.json" % NS, {
            "parent": root,
            "display": display("rain_catcher", "rain_gauge"),
            "criteria": {"rain_catcher": {"trigger": "minecraft:placed_block", "conditions": {"location": location(
                fmt,
                ("minecraft:location_check", {"predicate": {"block": {"blocks": "#%s:rain_gauges" % NS},
                                                            "can_see_sky": True}}))}}},
            "requirements": [["rain_catcher"]],
        })


def main():
    # ---- Recipes (SPEC.md 8) ----
    write("%s/recipe/barometer.json" % NS, {
        "type": "minecraft:crafting_shaped",
        "category": "redstone",
        "pattern": [" G ", "CRC", " C "],
        "key": {"G": "minecraft:glass_pane", "C": "minecraft:copper_ingot", "R": "minecraft:redstone"},
        "result": {"id": NS + ":barometer"},
    })
    # Waxing like vanilla copper: any stage + honeycomb = the waxed block of that stage.
    waxing = []
    for instrument in FAMILIES:
        for prefix in STAGE_PREFIXES:
            name = "waxed_" + prefix + instrument
            waxing.append(name)
            write("%s/recipe/%s.json" % (NS, name), {
                "type": "minecraft:crafting_shapeless",
                "category": "redstone",
                "group": "waxed_" + instrument,
                "ingredients": [NS + ":" + prefix + instrument, "minecraft:honeycomb"],
                "result": {"id": NS + ":" + name},
            })
    write("%s/recipe/thermometer.json" % NS, {
        "type": "minecraft:crafting_shaped",
        "category": "redstone",
        "pattern": [" C ", "CPC", " D "],
        "key": {"C": "minecraft:copper_ingot", "P": "minecraft:glass_pane", "D": "minecraft:red_dye"},
        "result": {"id": NS + ":thermometer"},
    })
    write("%s/recipe/weather_vane.json" % NS, {
        "type": "minecraft:crafting_shaped",
        "category": "redstone",
        "pattern": [" C ", "NIN", " I "],
        "key": {"C": "minecraft:copper_ingot", "I": "minecraft:iron_ingot", "N": "minecraft:iron_nugget"},
        "result": {"id": NS + ":weather_vane"},
    })
    write("%s/recipe/anemometer.json" % NS, {
        "type": "minecraft:crafting_shaped",
        "category": "redstone",
        "pattern": ["CCC", " I ", "NIN"],
        "key": {"C": "minecraft:copper_ingot", "I": "minecraft:iron_ingot", "N": "minecraft:iron_nugget"},
        "result": {"id": NS + ":anemometer"},
    })
    write("%s/recipe/wind_sock.json" % NS, {
        "type": "minecraft:crafting_shaped",
        "category": "redstone",
        "pattern": ["NOW", "N  ", "N  "],
        "key": {"N": "minecraft:iron_nugget", "O": "minecraft:orange_wool", "W": "minecraft:white_wool"},
        "result": {"id": NS + ":wind_sock"},
    })
    write("%s/recipe/rain_gauge.json" % NS, {
        "type": "minecraft:crafting_shaped",
        "category": "redstone",
        "pattern": ["C C", "CGC", " S "],
        "key": {"C": "minecraft:copper_ingot", "G": "minecraft:glass", "S": "#minecraft:wooden_slabs"},
        "result": {"id": NS + ":rain_gauge"},
    })
    write("%s/recipe/storm_glass.json" % NS, {
        "type": "minecraft:crafting_shaped",
        "category": "redstone",
        "pattern": [" C ", "GAG", " S "],
        "key": {"C": "minecraft:copper_ingot", "G": "minecraft:glass", "A": "minecraft:amethyst_shard",
                "S": "#minecraft:wooden_slabs"},
        "result": {"id": NS + ":storm_glass"},
    })
    write("%s/advancement/recipes/redstone/storm_glass.json" % NS,
          recipe_unlock(["storm_glass"], "has_amethyst_shard", "minecraft:amethyst_shard"))
    write("%s/advancement/recipes/redstone/barometer.json" % NS,
          recipe_unlock(["barometer", "thermometer", "weather_vane", "anemometer", "rain_gauge"], "has_copper_ingot",
                        "minecraft:copper_ingot"))
    write("%s/advancement/recipes/redstone/wind_sock.json" % NS,
          recipe_unlock(["wind_sock"], "has_iron_nugget", "minecraft:iron_nugget"))
    write("%s/advancement/recipes/redstone/waxed_barometer.json" % NS,
          recipe_unlock(waxing, "has_honeycomb", "minecraft:honeycomb"))

    # ---- Tags (SPEC.md 5.0) ----
    write("minecraft/tags/block/mineable/pickaxe.json", {"values": ids(PICKAXE)})
    write("minecraft/tags/block/needs_stone_tool.json", {"values": ids(PICKAXE)})
    for kind in ("block", "item"):
        for name, tag in FAMILIES.items():
            write("%s/tags/%s/%s.json" % (NS, kind, tag), {"values": ids(family(name))})
        write("%s/tags/%s/copper_instruments.json" % (NS, kind), {"values": ids(COPPER_FAMILY_BLOCKS)})
        write("%s/tags/%s/instruments.json" % (NS, kind), {"values": ids(INSTRUMENTS)})

    # ---- Loot tables: every block drops itself ----
    for block in INSTRUMENTS:
        write("%s/loot_table/blocks/%s.json" % (NS, block), loot_table(block))
    advancements()
    print("wrote data for %d blocks" % len(INSTRUMENTS))


if __name__ == "__main__":
    main()
