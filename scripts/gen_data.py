# -*- coding: utf-8 -*-
"""
Generates the data files of the mod: recipes, recipe advancements, tags and loot tables
(SPEC.md sections 5.0 and 8). Run `python scripts/gen_data.py`; do not edit the JSON by hand.

All files are shared by Minecraft 26.1.2, 26.2 and 26.3 (one source tree), so only formats that
every version reads are used; DataFilesTest and the game test "data_loaded" check them.
"""
import json, os

NS = "weatherinstruments"
HERE = os.path.dirname(os.path.abspath(__file__))
DATA = os.path.join(HERE, "..", "common", "src", "main", "resources", "data")

STAGE_PREFIXES = ["", "exposed_", "weathered_", "oxidized_"]
BAROMETERS = [w + p + "barometer" for w in ("", "waxed_") for p in STAGE_PREFIXES]
INSTRUMENTS = BAROMETERS + ["thermometer", "weather_vane", "anemometer", "wind_sock", "rain_gauge", "storm_glass"]
# The storm glass breaks with any tool (SPEC.md 5.0), so it is not in the pickaxe tags.
COPPER_INSTRUMENTS = [i for i in INSTRUMENTS if i != "storm_glass"]


def write(rel, data):
    path = os.path.join(DATA, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, indent=2)
        f.write("\n")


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


def main():
    # ---- Recipes (SPEC.md 8) ----
    write("%s/recipe/barometer.json" % NS, {
        "type": "minecraft:crafting_shaped",
        "category": "redstone",
        "pattern": [" G ", "CRC", " C "],
        "key": {"G": "minecraft:glass_pane", "C": "minecraft:copper_ingot", "R": "minecraft:redstone"},
        "result": {"id": NS + ":barometer"},
    })
    waxing = []
    for prefix in STAGE_PREFIXES:
        name = "waxed_" + prefix + "barometer"
        waxing.append(name)
        write("%s/recipe/%s.json" % (NS, name), {
            "type": "minecraft:crafting_shapeless",
            "category": "redstone",
            "group": "waxed_barometer",
            "ingredients": [NS + ":" + prefix + "barometer", "minecraft:honeycomb"],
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
    write("minecraft/tags/block/mineable/pickaxe.json", {"values": ids(COPPER_INSTRUMENTS)})
    write("minecraft/tags/block/needs_stone_tool.json", {"values": ids(COPPER_INSTRUMENTS)})
    for kind in ("block", "item"):
        write("%s/tags/%s/barometers.json" % (NS, kind), {"values": ids(BAROMETERS)})
        write("%s/tags/%s/instruments.json" % (NS, kind), {"values": ids(INSTRUMENTS)})

    # ---- Loot tables: every block drops itself ----
    for block in INSTRUMENTS:
        write("%s/loot_table/blocks/%s.json" % (NS, block), loot_table(block))
    print("wrote data for %d blocks" % len(INSTRUMENTS))


if __name__ == "__main__":
    main()
