# Changelog

All notable changes to this project are documented here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.0.0] - 2026-12-15

First release, for Minecraft 26.1.2, 26.2 and 26.3 on Fabric, NeoForge and Forge.

### Added
- **Barometer** (wall): the needle points at the weather that is coming, read from the game's own
  weather timers, and trembles when the change is close. Comparator output rises from 1 to 15 as
  the change approaches.
- **Storm glass** (floor): crystals settle in fair weather, the liquid clouds before rain and fern
  crystals grow before a thunderstorm. Comparator output: clear 0, rain 8, thunderstorm 15.
- **Weather vane** (floor): the arrow turns into the wind and the compass cross points to the real
  north. Comparator output: one of 16 compass points.
- **Anemometer** (floor): the cups spin faster in strong wind. Comparator output: wind strength with gusts.
- **Rain gauge** (floor): fills with rain or snow and dries up in fair weather. Buckets and bottles
  work like on a cauldron, powder snow buckets too. Comparator output: the fill level.
- **Thermometer** (wall): local temperature from the biome, height and weather. Comparator output 0..15.
- **Wind sock** (floor): droops in calm, stretches out and flaps in a gale. Comparator output 0/5/10/15.
- **Copper**: every instrument but the wind sock ages through 4 copper stages like vanilla copper,
  can be waxed with honeycomb and scraped with an axe. Patina shortens the forecast of the barometer
  and the storm glass and slows the anemometer and the weather vane.
- Wall instruments can be read by a comparator through the wall they hang on. Wind instruments need
  open sky above them.
- Own creative tab and advancement tab (Weather Instruments, Copper Remembers, Rain Catcher and the
  challenge Weather Station).
- Optional tooltips with [Jade](https://modrinth.com/mod/jade) (Fabric, NeoForge) or
  [WTHIT](https://modrinth.com/mod/wthit) (Forge 26.1.2 and 26.2).
- Client settings screen: with [Mod Menu](https://modrinth.com/mod/modmenu) on Fabric, with the mod
  list's *Config* button on NeoForge and Forge.
- `/weatherinstruments forecast` (operators) prints the weather timers of the current dimension.
- Server config `config/weatherinstruments.json` (forecast horizons, aging, wind, rain gauge speeds)
  and client config `config/weatherinstruments-client.json`.
- Translations: English, Russian, Ukrainian, Belarusian, German, Spanish, French, Italian, Polish,
  Brazilian Portuguese, Turkish, Japanese, Korean, Simplified and Traditional Chinese.
