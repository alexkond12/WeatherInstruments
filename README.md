# Weather Instruments

Copper weather instruments for Minecraft Java that read the **vanilla** weather without changing it.
The barometer sees rain and thunderstorms coming before they start, because the game already knows
when the weather will change. The other instruments show wind, rainfall and temperature, and every
instrument drives redstone through a comparator.

![A weather station with all seven instruments in clear weather](docs/gallery/station_clear.png)

- **Seven instruments**: barometer, storm glass, weather vane, anemometer, rain gauge, thermometer, wind sock.
- **Real forecasts**: no random guessing. The barometer reads the game's own weather timers.
- **Redstone everywhere**: every instrument has a comparator output (table below).
- **Vanilla style**: copper that oxidizes and can be waxed, vanilla textures, no new ores or items to learn.
- **Fabric, NeoForge and Forge** on Minecraft 26.1.2, 26.2 and 26.3. Optional [Jade](https://modrinth.com/mod/jade)
  or [WTHIT](https://modrinth.com/mod/wthit) tooltips.

## Instruments

| Instrument | Placement | What it shows | Comparator (0..15) |
|---|---|---|---|
| **Barometer** | wall | the next weather change within its forecast horizon: the needle points at *clear*, *rain* or *thunderstorm* and trembles when the change is very close | rises from 1 to 15 as the change approaches, 0 if no change is expected |
| **Storm Glass** | floor | which weather is coming, with crystals: settled in fair weather, a cloudy swirl before rain, branching crystals before a storm | clear 0, rain 8, thunderstorm 15 |
| **Weather Vane** | floor | where the wind comes from; the compass cross points to the real north | one of 16 compass points, 0..15 clockwise from north: 0 = N, 2 = NE, 4 = E, 6 = SE, 8 = S, 10 = SW, 12 = W, 14 = NW |
| **Anemometer** | floor | wind strength: the cups spin faster in strong wind | wind strength with gusts |
| **Rain Gauge** | floor | rain or snow collected over time; dries up in fair weather | the fill level |
| **Thermometer** | wall | local temperature: biome, height and weather | 0 freezing .. 15 hot |
| **Wind Sock** | floor | rough wind strength: droops in calm, stretches out and flaps in a gale | 0 / 5 / 10 / 15 |

Wind instruments need open sky above them (anything that stops rain counts as a roof). Under a roof
the anemometer and the wind sock stop and the weather vane keeps its last direction.

### Copper

All instruments but the wind sock are made of copper and age like vanilla copper blocks, in four
stages. Use a **honeycomb** to wax one and keep its stage, an **axe** to scrape off wax or one stage
of patina. Each stage and its waxed variant is a separate item, so a picked-up instrument keeps its stage.

Patina also changes how some instruments work. The comparator outputs stay true measurements:

| Stage | Barometer sees ahead | Storm glass sees ahead | Anemometer cups | Weather vane turns |
|---|---|---|---|---|
| Fresh | 20 minutes | 10 minutes | full speed | full speed |
| Exposed | 12 minutes | 6 minutes | 80 % | 50 % |
| Weathered | 6 minutes | 3 minutes | 60 % | 25 % |
| Oxidized | 2 minutes | 1 minute | 40 % | 10 %, sways less |

The thermometer and the rain gauge only change their look.

![The four copper stages of the barometer](docs/gallery/barometer_stages.png)
![The four copper stages of the weather vane](docs/gallery/stages_weather_vane.png)

### Storm glass

![Storm glass in clear weather, before rain and before a storm](docs/gallery/storm_glass_states.png)

### Rain gauge

Fills faster in thunderstorms, collects snow in cold biomes, evaporates faster in the sun and very
quickly in the Nether. Buckets and bottles work on it like on a cauldron: a water bucket fills it,
a bottle is a third of it, a powder snow bucket is half of it (two fill it, two empty buckets take it back). Water and snow do not mix.

![Rain gauge levels](docs/gallery/rain_gauge_levels.png)

## Redstone

![A barometer lights a lamp when rain is a minute away](docs/gallery/redstone_barometer.png)

Comparators read the instruments like any vanilla block with a comparator output. The wall instruments
(barometer, thermometer) can also be read **through the wall** they hang on, like an item frame.
The value is recalculated once a second and comparators are only updated when it changes.

Example circuits:

1. **Close the greenhouse roof when it rains.** Rain gauge -> comparator -> pistons. Any level of 1 or
   more powers the pistons; when the gauge dries up they retract. The comparator signal fades one level
   per block of redstone dust, so the dust line itself shows the level:

   ![A rain gauge at level 7 lights seven blocks of dust](docs/gallery/redstone_rain_gauge.png)

2. **Get ready for a thunderstorm.** Storm glass at 15 (storm coming) AND barometer at 12 or more
   (a couple of minutes left) -> turn on whatever needs a thunderstorm: a pen for charged creepers,
   a lightning rod with a trident setup. The storm glass tells *which* weather, the barometer *when*.
3. **Storm warning light.** Anemometer -> comparator -> 11 blocks of redstone dust -> lamp: the dust
   eats 11 levels, so the lamp only lights up in strong wind (12 and more).
4. **Wind direction display.** Weather vane -> comparator -> a line of 15 lamps or a dust "dial":
   16 compass points, 0 = north, clockwise.

## Recipes

All shaped, one item each. Recipes unlock when you pick up a copper ingot (iron nugget for the wind
sock, amethyst shard for the storm glass, honeycomb for waxing).

| Instrument | Ingredients |
|---|---|
| Barometer | 3 copper ingots, glass pane, redstone |
| Storm Glass | copper ingot, 2 glass, amethyst shard, wooden slab |
| Weather Vane | copper ingot, 2 iron ingots, 2 iron nuggets |
| Anemometer | 3 copper ingots, 2 iron ingots, 2 iron nuggets |
| Rain Gauge | 4 copper ingots, glass, wooden slab |
| Thermometer | 3 copper ingots, glass pane, red dye |
| Wind Sock | 3 iron nuggets, orange wool, white wool |
| Waxed instruments | any copper instrument + honeycomb (shapeless) |

Recipe viewers (JEI, EMI, REI) show them without extra integration.

## Creative tab and advancements

All items are in their own *Weather Instruments* creative tab. The mod adds
its own advancement tab: *Weather Instruments*, *Copper Remembers* (wax a copper instrument), *Rain Catcher*
(place a rain gauge under the open sky) and the challenge *Weather Station* (collect every instrument).

| | |
|---|---|
| ![Creative tab](docs/gallery/creative_tab.png) | ![Advancements](docs/gallery/advancements.png) |

## Tooltip mods

With [Jade](https://modrinth.com/mod/jade) (Fabric, NeoForge) or [WTHIT](https://modrinth.com/mod/wthit)
(Forge 26.1.2 and 26.2; there is no Jade for Forge) installed, looking at an instrument shows its
reading: the forecast of a barometer, the coming weather of a storm glass, wind direction and
strength, rain gauge level, temperature. Neither is required.

![Jade tooltip of a barometer](docs/gallery/jade_barometer.png)

## Command

`/weatherinstruments forecast` (operators) prints the weather timers of the current dimension: when
rain, thunder and clear weather end. Useful to check what the barometer shows.

## Configuration

`config/weatherinstruments.json` (server):

| Key | Default | Meaning |
|---|---|---|
| `updateIntervalTicks` | 20 | how often instruments recalculate (1..200) |
| `barometer.horizonTicks` | `[24000, 14400, 7200, 2400]` | forecast horizon per copper stage |
| `stormGlass.horizonTicks` | `[12000, 7200, 3600, 1200]` | forecast horizon per copper stage |
| `oxidation.enabled` / `speedMultiplier` | true / 1.0 | copper aging of the instruments |
| `wind.clear` / `rain` / `storm` | 0.22 / 0.60 / 0.95 | base wind strength per weather |
| `wind.dimensions` | `[]` | dimensions with wind (empty: all with a sky and no ceiling) |
| `thermometer.rainOffset` / `stormOffset` | -0.08 / -0.12 | cooling in rain and storms |
| `rainGauge.fillTicksRain` / `Storm` / `Snow` | 600 / 300 / 1200 | ticks per level |
| `rainGauge.evaporateTicksDay` / `Night` / `Ultrawarm` | 2400 / 6000 / 100 | ticks per level |
| `rainGauge.allowBuckets` | true | buckets (water and powder snow) |

`config/weatherinstruments-client.json`: `animations` (true), `animationDistance` (32 blocks),
`stormGlass.particleMultiplier` (1.0). The same options can be changed in game: with
[Mod Menu](https://modrinth.com/mod/modmenu) on Fabric, with the mod list's *Config* button on NeoForge and Forge.

![The client settings screen](docs/gallery/config_screen.png)

## Compatibility

- Required on both the server and the client.
- Mods that replace the weather (Weather Storms & Tornadoes, ProtoManly's Weather and similar) are
  not supported: the instruments read the vanilla weather, which such mods may ignore.
- No other dependencies (Fabric API on Fabric). Optional: Jade or WTHIT, Mod Menu.

## Supported versions

| Minecraft | Loaders |
|---|---|
| 26.1.2, 26.2, 26.3 | Fabric (+ Fabric API), NeoForge, Forge |
| 1.21.1 (planned) | NeoForge, Fabric |
| 1.20.1 (planned) | Forge, Fabric |

## Building

```bash
./gradlew :common:test        # unit tests
./gradlew build               # all loaders for the default target (26.3)
./gradlew buildAllTargets     # all loaders for every target into ./dist (9 jars)
```

See [`CONTRIBUTING.md`](CONTRIBUTING.md) for the project layout and [`docs/TESTING.md`](docs/TESTING.md) for
the automated and in-game checks.

## License

MIT, see [`LICENSE`](LICENSE).
