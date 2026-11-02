# -*- coding: utf-8 -*-
"""
Writes the game test arena (SPEC.md 14.3): a 7x7x7 structure with a stone floor and air above,
common/src/gametest/resources/data/weatherinstruments/structure/empty7.nbt.

The file is saved with the DataVersion of the oldest supported Minecraft version (26.1.2), so every
newer version can upgrade it. Pure standard library: a minimal NBT writer.
Run `python scripts/gen_test_structure.py` after changing it.
"""
import gzip, os, struct

DATA_VERSION = 4790  # Minecraft 26.1.2 (SharedConstants.WORLD_VERSION)
SIZE = 7

TAG_END, TAG_INT, TAG_STRING, TAG_LIST, TAG_COMPOUND = 0, 3, 8, 9, 10

def string(s):
    b = s.encode("utf-8")
    return struct.pack(">H", len(b)) + b

def named(tag, name, payload):
    return bytes([tag]) + string(name) + payload

def compound(entries):
    return b"".join(entries) + bytes([TAG_END])

def int_list(values):
    return bytes([TAG_INT]) + struct.pack(">i", len(values)) + b"".join(struct.pack(">i", v) for v in values)

def compound_list(payloads):
    return bytes([TAG_COMPOUND]) + struct.pack(">i", len(payloads)) + b"".join(payloads)

def main():
    palette = [compound([named(TAG_STRING, "Name", string("minecraft:stone"))]),
               compound([named(TAG_STRING, "Name", string("minecraft:air"))])]
    blocks = []
    for y in range(SIZE):
        for z in range(SIZE):
            for x in range(SIZE):
                blocks.append(compound([
                    named(TAG_LIST, "pos", int_list([x, y, z])),
                    named(TAG_INT, "state", struct.pack(">i", 0 if y == 0 else 1)),
                ]))
    root = named(TAG_COMPOUND, "", compound([
        named(TAG_INT, "DataVersion", struct.pack(">i", DATA_VERSION)),
        named(TAG_LIST, "size", int_list([SIZE, SIZE, SIZE])),
        named(TAG_LIST, "palette", compound_list(palette)),
        named(TAG_LIST, "blocks", compound_list(blocks)),
        named(TAG_LIST, "entities", bytes([TAG_END]) + struct.pack(">i", 0)),
    ]))
    here = os.path.dirname(os.path.abspath(__file__))
    out = os.path.join(here, "..", "common", "src", "gametest", "resources", "data", "weatherinstruments", "structure", "empty7.nbt")
    os.makedirs(os.path.dirname(out), exist_ok=True)
    with open(out, "wb") as f:
        f.write(gzip.compress(root, mtime=0))
    print("wrote", os.path.normpath(out))

if __name__ == "__main__":
    main()
