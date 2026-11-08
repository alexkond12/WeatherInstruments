# Testing

## Automated tests

| What | Command | Notes |
|---|---|---|
| Unit tests | `./gradlew :common:test` | pure logic, config, translations, data files |
| Game tests, Fabric | `./gradlew :fabric:runGameTest -Pmc_target=<v> -Pwi_loaders=fabric` | |
| Game tests, NeoForge | `./gradlew :neoforge:runGameTestServer -Pmc_target=<v> -Pwi_loaders=neoforge` | |
| Game tests, Forge | `./gradlew :forge:runGameTestServer -Pmc_target=<v> -Pwi_loaders=forge` | runs `runGametestGameTestServer` |
| Client test with screenshots | `./gradlew :fabric:runClientGameTest -Pmc_target=<v> -Pwi_loaders=fabric` | screenshots in `fabric/build/run/clientGameTest/screenshots/` |

A game test run ends with `All N required tests passed` in the log; a failing test makes the Gradle task fail.

The game test runs also load the optional tooltip mods: Jade on Fabric and NeoForge, WTHIT (with Bad
Packets) on Forge 26.1.2 and 26.2. The Fabric client test checks the tooltip lines of every instrument
and takes a screenshot of the Jade tooltip; it also grants the four advancements by playing (placing a
rain gauge, waxing a barometer, collecting all instruments), lights a lamp from a barometer through a
comparator, and takes the screenshots used in `docs/gallery/`.
The scenarios live in `common/src/gametest` (see `CLAUDE.md`, "Как устроены игровые автотесты").

## Manual test checklist

Run it on each loader (Fabric, NeoForge, Forge) and on each supported Minecraft version.
The full checklist is at the end of this file (SPEC.md, section 14.2).

## 1. Start a dev client

IntelliJ: pick **3. Run MC <version> → <Loader> Client** in the run configuration drop-down and press Run.
Command line: `./gradlew :fabric:runClient -Pmc_target=26.3 -Pwi_loaders=fabric` (use `neoforge` or `forge` for the others).

Create a world: *Creative*, *Superflat*.

## 2. Checks

| # | Action | Expected |
|---|---|---|
| 1 | Main menu → *Mods* (NeoForge, Forge) | *Weather Instruments* is listed with the copper barometer icon, version and description. Fabric has no mod list without Mod Menu: check the log instead. |
| 2 | Check `runs/client/logs/latest.log` | The line `Weather Instruments loaded (<Loader>)`, no errors or warnings that mention `weatherinstruments`. (Errors about `authlib`/`401` are normal: the dev client is not logged in.) |
| 3 | Create and enter a world | The world loads without errors. |
| 4 | `/weatherinstruments forecast` | Weather timers and the weather cycle state, nothing else. |
| 5 | `/weather rain 600`, then `/weatherinstruments forecast` | Rain timer about 30 s; every barometer stage shows "Clear". |
| 6 | `/weather clear 1200`, then `/weatherinstruments forecast` | Clear timer about 1 min; barometers whose horizon is longer than 1 min point at a thunderstorm (vanilla starts one when forced clear weather ends). |
| 7 | `/gamerule minecraft:advance_weather false`, then `/weatherinstruments forecast` | "Weather cycle is disabled"; barometers expect no change. |
| 8 | In the Nether: `/weatherinstruments forecast` | "No weather in this dimension". |
| 9 | Look at `config/weatherinstruments.json` | Created with every option and its default value. |

### Barometer

```mcfunction
/give @s weatherinstruments:barometer 4
/give @s minecraft:honeycomb 4
/give @s minecraft:iron_axe
/give @s minecraft:comparator 2
```

| # | Action | Expected |
|---|---|---|
| B1 | Place the barometer on the side of a block; try the floor and a ceiling | It hangs on walls only, dial towards you, "Clear" sector on the left. |
| B2 | Break the wall block behind it | The barometer drops as an item. |
| B3 | `/weather rain 1200`, look at the needle; `/weather clear 100000` | The needle swings smoothly (no jumps) to "Clear" (left, cyan), then while the forced clear weather lasts it stays on "Clear". |
| B4 | `/weather thunder 600` | Needle on "Clear" if the storm ends within the horizon, otherwise on "Thunderstorm" (right, purple). Compare with `/weatherinstruments forecast`. |
| B5 | Comparator behind the barometer's wall block, and one right next to the barometer | Both show the same signal; it grows as the forecast change comes closer. |
| B6 | Honeycomb on the barometer, then an axe twice on a waxed exposed one | Wax particles and sound; axe: wax off, then scrape, with particles and sounds. Facing and needle stay. |
| B7 | Hover the item in the inventory | Two grey lines: what it does and how many minutes ahead it sees. Creative tab: *Weather Instruments* only (all 49 items, grouped by instrument). |
| B8 | Look at the glass from the side and from far away | Walls of the glass visible, no flickering, no missing frame lines. |

### Thermometer

| # | Action | Expected |
|---|---|---|
| T1 | Hang it on a wall in plains, a snowy biome and a desert | Column about half, low, full; the scale on the left, the warm (orange) mark top right, the cold (blue) mark bottom right. |
| T2 | `/weather rain` while it hangs under the open sky | The column drops a little, smoothly; under a roof it stays. |
| T3 | Comparator next to it | Signal matches the column height (0..15). |

### Weather vane

| # | Action | Expected |
|---|---|---|
| V1 | Place it on a block, break the block below | Stands on the floor only, drops when the support goes. |
| V2 | Watch it for a minute in clear weather, then `/weather thunder` | The arrow turns slowly and smoothly; in the storm it sways more. The red mark is on the north side (`F3`: facing north). |
| V3 | Put a block above it | The arrow stops where it is; the comparator keeps its value. |
| V4 | Comparator next to it, compare with `F3` and the arrow | 0 = wind from the north, 4 = east, 8 = south, 12 = west. |

### Anemometer

| # | Action | Expected |
|---|---|---|
| A1 | Watch it in clear weather, then `/weather thunder` | Spins slowly, then clearly faster; speed changes never jerk. |
| A2 | Put a block above it | It slows down smoothly and stops; the comparator goes to 0. Remove the block: it spins up again. |
| A3 | Comparator next to it in a storm | High values that flicker with the gusts. |

### Wind sock

| # | Action | Expected |
|---|---|---|
| S1 | Watch it in clear weather, then `/weather thunder` | Droops in light wind; in the storm it straightens out and flaps. All changes smooth, no jerks. |
| S2 | Look at it from close by, half off the screen edge | The sleeve does not disappear when the pole leaves the screen. |
| S3 | Comparator next to it | Only 0, 5, 10 or 15. |

### Rain gauge

| # | Action | Expected |
|---|---|---|
| R1 | Place it; the scale faces you | Glass with frame, the far wall visible through the near one, no flickering. |
| R2 | `/weather rain` (or set `rainGauge.fillTicksRain` low in the config) | The water rises smoothly, the float bobs on it and stays under the funnel when full; tinted like the biome's water. Empty: no float. |
| R3 | In a snowy biome while it snows | It fills with snow; no float. |
| R4 | Full gauge: empty bucket; 5+ levels: glass bottle; less than full: water bucket | Water bucket (powder snow bucket if snow); water bottle and 5 levels less; full gauge. Cauldron sounds. |
| R5 | Clear weather, day, then night; in the Nether | Dries up slowly, slower at night; in the Nether almost at once. |

### Storm glass

| # | Action | Expected |
|---|---|---|
| G1 | Place it; `/weather clear`, `/weather rain`, `/weather thunder`, ~10 s each | Clear: crystals rest on the bottom, a few sparks rise. Rain: cloudy liquid, swirling specks, small crystals. Storm: tall branching crystals grow from the bottom and hang from the lid. Changes are slow and smooth. |
| G2 | Two glasses side by side | Each has its own crystal pattern, always the same after reloading. |
| G3 | Breaks with a hand; glass sound | Drops itself. |
| G4 | Client config `animations: false`, then `stormGlass.particleMultiplier: 0.5` | No movement, final state shown; fewer floating specks. |

## Full checklist before a release (SPEC.md 14.2)

On every loader and Minecraft version of the branch (at least one target for milestone M3):

```mcfunction
/give @s weatherinstruments:barometer
/give @s weatherinstruments:storm_glass
/give @s weatherinstruments:weather_vane
/give @s weatherinstruments:anemometer
/give @s weatherinstruments:rain_gauge
/give @s weatherinstruments:thermometer
/give @s weatherinstruments:wind_sock
/give @s minecraft:comparator 8
```

- [ ] Every instrument can be placed and broken and drops itself; wall instruments (barometer, thermometer) only on walls and break with their support; floor instruments break without the block below.
- [ ] The barometer forecast matches the timers of `/weatherinstruments forecast`; copper stages change the horizon (tooltip).
- [ ] Honeycomb and axe on the barometer; the rain gauge fills in rain, dries up, works with buckets and bottles.
- [ ] Under a roof the wind is 0 (anemometer stops, wind sock droops, vane stands still).
- [ ] Comparators show the values of SPEC.md section 6.
- [ ] Animations are smooth; no flickering glass (barometer, rain gauge, storm glass, thermometer tube), from close by and from far away.
- [ ] Everything is translated: switch the language to Русский and 日本語 (names, tooltips, command output).
- [ ] The weather station of the concept board (5 x 3 blocks) looks like `docs/gallery/station_*.png`.
- [ ] With Jade (Fabric, NeoForge) or WTHIT (Forge 26.1.2, 26.2): looking at each instrument shows its reading (SPEC.md 12.2).
- [ ] Advancements tab *Weather Instruments*: placing a rain gauge outdoors, waxing a barometer and collecting all seven instruments grant the advancements; a rain gauge under a roof does not.
- [ ] Creative tab *Weather Instruments* lists all 49 items, grouped by instrument.
- [ ] Every copper instrument (all but the wind sock): honeycomb waxes it, an axe removes the wax and scrapes patina (sound and particles); it ages over time unless waxed and keeps its data (water level, crystals, forecast).
- [ ] Oxidized: the storm glass sees a storm later, the anemometer spins slower, the weather vane turns slower.
- [ ] Optional: with Sodium / Iris (Fabric) the instruments and glass render correctly.
