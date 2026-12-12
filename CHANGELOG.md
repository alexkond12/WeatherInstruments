# Changelog

All notable changes to this project are documented here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Added
- Client settings screen (animations, animation distance, storm glass particles): from Mod Menu on
  Fabric (optional) and the mod list's "Config" button on NeoForge and Forge.
- Rain gauge: water bottles pour in 5 levels, a powder snow bucket 8 levels (two fill it), two empty
  buckets take a full gauge of snow back. Water and snow do not mix.

### Changed
- Jade and WTHIT name the same 16 compass points as the weather vane's comparator signal.
- An aged weather vane turns much slower (50 %, 25 %, 10 % of fresh copper, with a top speed) and sways less.
- Weathered and oxidized item icons are easier to tell apart.
- Filling or emptying a rain gauge by hand shows the new level at once, without the slow animation.

### Fixed
- The barometer's comparator output reaches 15 in the last fifteenth of its horizon (it stopped at 14).
- Storm glass animations stay smooth on computers with a long uptime (time was kept as a float).
- Anemometer: the mast no longer shows through the turning hub, and the spokes no longer flicker on the cups.

## [1.0.0] - 2026-11-05

First release, for Minecraft 26.1.2, 26.2 and 26.3 on Fabric, NeoForge and Forge.

### Added
- Project skeleton: one source tree for Fabric, NeoForge and Forge on Minecraft 26.1.2, 26.2 and 26.3
  (build system taken over from Village Census), `buildAllTargets` task, mod icon, translation and
  texture generator scripts, unit test scaffolding.
- Weather core: forecast from the vanilla weather counters, deterministic wind model, temperature,
  comparator signal formulas, JSON config (`config/weatherinstruments.json`, `-client.json`).
- `/weatherinstruments forecast` command (operators): weather timers and the forecast of every
  barometer stage and the storm glass.
- Automated game tests on Fabric, NeoForge and Forge and a Fabric client test with screenshots.
- Barometer in 4 copper stages, each also waxed: hangs on walls, needle points at the coming weather,
  comparator output rises as the change approaches. Ages like vanilla copper; honeycomb waxes, an axe
  removes wax or scrapes patina. Recipes, recipe unlocks, tags, loot tables, tooltips in 15 languages.
- Thermometer: hangs on walls, the red column shows the biome temperature (colder at height and in
  rain or storms), comparator output 0..15.
- Weather vane: the arrow turns into the deterministic wind (smoothly, sways more in storms), the
  compass cross points to the real north; comparator output is the compass point 0..15. Sheltered,
  it stays where it is.
- Anemometer: three cups spin faster in stronger wind and slow down smoothly when sheltered;
  comparator output is the wind strength with gusts.
- Wind sock: a striped sleeve that stretches out and flaps in strong wind and droops in calm,
  animated only from the smoothed wind (no jerks); comparator output 0/5/10/15.
- Rain gauge: fills with rain (faster in storms) or snow, dries up in fair weather (faster in the sun,
  at once in the Nether); water level and a red and white float visible through the glass; buckets
  and bottles work like on a cauldron; comparator output is the level.
- Storm glass: crystals settle in clear weather, the liquid clouds and specks swirl before rain, branching
  crystals grow from the bottom and the lid before a storm (12000-tick forecast); comparator 0/8/15.
- Instruments count as sheltered when anything that stops rain is above them (rain height map).
- Own creative tab *Weather Instruments* with all items.
- Jade support (Fabric, NeoForge) and WTHIT support (Forge 26.1.2 and 26.2, where Jade does not exist):
  each instrument shows its reading when looked at. Both optional.
- Copper stages for every instrument but the wind sock: 4 stages, waxed or not (48 copper blocks),
  aging, honeycomb and axe like vanilla copper. Patina shortens the storm glass forecast like the
  barometer's (`stormGlass.horizonTicks` is now a list per stage) and slows the anemometer and the
  weather vane; the thermometer and the rain gauge only change their look.
- Advancement tab with four advancements: Weather Instruments, Copper Remembers, Rain Catcher and the
  challenge Weather Station.
- README with the comparator outputs, example circuits and a screenshot gallery (`docs/gallery/`).
- Item icons redrawn in the vanilla style: vanilla copper colours per oxidation stage, shading from
  the top left and material-coloured outlines (`scripts/item_icons.py`).
