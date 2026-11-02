# -*- coding: utf-8 -*-
"""
Source of truth for the mod's translations.

Run `python scripts/translations.py` to regenerate every
common/src/main/resources/assets/weatherinstruments/lang/*.json file.
Add new keys here (and as constants in text/LangKeys.java), never only in the JSON files:
the unit test LangFilesTest checks that all languages have the same keys and placeholders
as en_us.json. Glossary and full en_us/ru_ru texts: SPEC.md, section 11.
"""
import json, os

KEYS = [
 "weatherinstruments.weather.clear", "weatherinstruments.weather.rain", "weatherinstruments.weather.storm",
]

T = {}

T["en_us"] = ["Clear", "Rain", "Thunderstorm"]
T["ru_ru"] = ["Ясно", "Дождь", "Гроза"]
T["uk_ua"] = ["Ясно", "Дощ", "Гроза"]
T["be_by"] = ["Ясна", "Дождж", "Навальніца"]
T["de_de"] = ["Klar", "Regen", "Gewitter"]
T["es_es"] = ["Despejado", "Lluvia", "Tormenta"]
T["fr_fr"] = ["Dégagé", "Pluie", "Orage"]
T["it_it"] = ["Sereno", "Pioggia", "Temporale"]
T["pl_pl"] = ["Bezchmurnie", "Deszcz", "Burza"]
T["pt_br"] = ["Limpo", "Chuva", "Tempestade"]
T["tr_tr"] = ["Açık", "Yağmur", "Fırtına"]
T["ja_jp"] = ["晴れ", "雨", "雷雨"]
T["ko_kr"] = ["맑음", "비", "뇌우"]
T["zh_cn"] = ["晴", "雨", "雷暴"]
T["zh_tw"] = ["晴", "雨", "雷雨"]

def main():
    here = os.path.dirname(os.path.abspath(__file__))
    out = os.path.join(here, "..", "common", "src", "main", "resources", "assets", "weatherinstruments", "lang")
    os.makedirs(out, exist_ok=True)
    for lang, values in T.items():
        assert len(values) == len(KEYS), f"{lang}: {len(values)} values for {len(KEYS)} keys"
        for k, v, e in zip(KEYS, values, T["en_us"]):
            assert v.count("%s") == e.count("%s"), f"{lang} {k}: placeholder count differs"
        with open(os.path.join(out, lang + ".json"), "w", encoding="utf-8", newline="\n") as f:
            json.dump(dict(zip(KEYS, values)), f, ensure_ascii=False, indent=2)
            f.write("\n")
    print(f"Wrote {len(T)} language files with {len(KEYS)} keys each to {os.path.normpath(out)}")

if __name__ == "__main__":
    main()
