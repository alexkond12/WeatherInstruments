<!-- Project page text for Modrinth and CurseForge (both accept Markdown). Images load from the
     GitHub repository, so push it before pasting this. -->

![A weather station with all seven instruments](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/station_clear.png)

**Copper weather instruments that read the vanilla weather without changing it.**

The game already knows when the next rain or thunderstorm will start. The **barometer** reads those
timers and shows the change before it happens. Six more instruments show wind, rainfall and
temperature, and **every instrument drives redstone** through a comparator.

## Instruments

| Instrument | What it shows | Comparator |
|---|---|---|
| **Barometer** (wall) | the weather that is coming; the needle trembles when the change is close | rises from 1 to 15 as the change approaches |
| **Storm Glass** | settled crystals in fair weather, a cloudy swirl before rain, fern crystals before a storm | clear 0, rain 8, thunderstorm 15 |
| **Weather Vane** | where the wind comes from; the compass cross points to the real north | one of 16 compass points |
| **Anemometer** | wind strength: the cups spin faster in strong wind | wind strength with gusts |
| **Rain Gauge** | rain or snow collected over time; dries up in fair weather | the fill level |
| **Thermometer** (wall) | local temperature: biome, height and weather | 0 freezing .. 15 hot |
| **Wind Sock** | droops in calm, stretches out and flaps in a gale | 0 / 5 / 10 / 15 |

![Storm glass in clear weather, before rain and before a storm](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/storm_glass_states.png)

## Copper that ages

All instruments but the wind sock are made of copper and oxidize like vanilla copper blocks. Wax them
with a **honeycomb**, scrape them with an **axe**. Patina also changes how they work: an old barometer
sees less far ahead, old anemometer cups spin slower, an old weather vane turns sluggishly.
The comparator outputs stay true measurements.

![The four copper stages of the barometer](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/barometer_stages.png)

## Redstone

- Close the greenhouse roof when it rains: rain gauge -> comparator -> pistons.
- Get ready for a thunderstorm: storm glass at 15 AND barometer at 12 or more.
- Storm warning light: anemometer -> 11 blocks of dust -> lamp, lights only in strong wind.
- Wind direction display: weather vane -> comparator -> 16 compass points.

Wall instruments can be read **through the wall** they hang on, like an item frame.

![A barometer lights a lamp when rain is a minute away](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/redstone_barometer.png)

## Also

- Recipes from copper, glass and iron; recipe viewers (JEI, EMI, REI) show them without extra integration.
- Own creative tab and four advancements, including the challenge *Weather Station*.
- Optional tooltips with **Jade** (Fabric, NeoForge) or **WTHIT** (Forge 26.1.2 and 26.2).
- Client settings in game with **Mod Menu** (Fabric) or the mod list's *Config* button (NeoForge, Forge).
- `/weatherinstruments forecast` for operators: the weather timers of the dimension.
- Configurable forecast horizons, aging speed, wind and rain gauge speeds.
- 15 languages.

## Compatibility

- Needed on **both the client and the server**.
- **Fabric** needs [Fabric API](https://modrinth.com/mod/fabric-api).
- Mods that replace the weather (Weather Storms & Tornadoes, ProtoManly's Weather and similar) are not
  supported: the instruments read the vanilla weather.

Full documentation, comparator tables and config reference:
[GitHub](https://github.com/alexkond12/WeatherInstruments).
