# Contributing to Weather Instruments

Thanks for helping! This file explains how the project is organised and how to do the common tasks.
What the mod must do is described in [`SPEC.md`](SPEC.md); rules for working in the repository are in [`CLAUDE.md`](CLAUDE.md).

## Ground rules

* **Gameplay code goes into `common/`.** Loader projects (`fabric/`, `neoforge/`, `forge/`) only register content and forward events to `common`. If you find yourself writing logic in a loader project, it probably belongs in `common`.
* **Pure logic stays pure.** The `weather/` and `redstone/` packages must not use Minecraft classes and are covered by unit tests.
* **Every visible text is translatable.** Add a constant to `text/LangKeys.java` and the key with all 15 translations to `scripts/translations.py`, then run `python scripts/translations.py`.
* **Data files are shared by every Minecraft version of the branch.** Recipes, advancements and models in `common/` are used as-is on 26.1.2, 26.2 and 26.3, so only use JSON formats that are the same in all of them (for example, `minecraft:recipe_unlocked` is not). `DataFilesTest` checks what it can, but always start one client per version after changing a data file.
* **No custom network packets** (sync only through block entity data) and **no dependencies** except the optional Jade integration.
* **Run the tests before you commit:** `./gradlew :common:test`, then `./gradlew build` for the default Minecraft version, and the game tests (see `docs/TESTING.md`).
* Code style: 4 spaces, UTF-8, LF line endings (see `.editorconfig`).

## Project layout

```
settings.gradle          picks the Minecraft target (-Pmc_target=..., default in gradle.properties)
                         and the loaders (-Pwi_loaders=fabric,neoforge,forge)
versions/<mc>.properties exact Minecraft / loader versions for one target
build-logic/             convention plugins shared by all sub-projects
common/                  all game logic and resources, compiled against vanilla Minecraft
  src/gametest/          game test scenarios and their data, shared by every loader
fabric/ neoforge/ forge/ entry points; each compiles common/ into one self-contained jar
scripts/                 translations.py, gen_textures.py, gen_test_structure.py, build-all.*, release-notes.sh
docs/concept/            the approved concept board (models, colours, icons)
```

## Adding a new Minecraft version

1. Copy `versions/26.3.properties` to `versions/<new>.properties` and update every version in it
   (links to the version lists are in the file).
2. Build it: `./gradlew build -Pmc_target=<new>` and fix compile errors in `common/` first.
3. `buildAllTargets` picks up the new file automatically. Add the version to `scripts/release-notes.sh` and the table in `README.md`.
4. Optionally add IntelliJ run configurations in `.run/` (copy an existing file and change `-Pmc_target`).
5. Change the default `mc_target` in `gradle.properties` if the new version should become the default.

## Translations

* Language files: `common/src/main/resources/assets/weatherinstruments/lang/<locale>.json`, generated from `scripts/translations.py`.
* Keep every `%s` / `%1$s` placeholder. `LangFilesTest` fails if a language misses a key, has an extra key or a different number of placeholders.
* Glossary of instrument names for all languages: `SPEC.md`, section 11.3.

## Textures

`python scripts/gen_textures.py` turns the pixel maps of the concept board into PNG files (currently the mod icon).
Hand-drawn replacements are welcome; remove the file from the script once it is drawn by hand.

## Releasing

1. Bump `mod_version` in `gradle.properties` and turn `## [Unreleased]` in `CHANGELOG.md` into `## [x.y.z] - date`.
2. `./gradlew buildAllTargets`, then try at least one jar per loader in a real launcher.
3. Commit and tag: `git tag -a v1.0.0 -m "Weather Instruments 1.0.0"`. Release notes for a version: `scripts/release-notes.sh 1.0.0`.
