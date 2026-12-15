<!-- Project page text for Modrinth and CurseForge (both accept Markdown). The images load from the
     GitHub repository (main branch). Paste everything below this comment. -->

![A weather station with all seven instruments in clear weather](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/station_clear.png)

# Weather Instruments

**Copper weather instruments that read the vanilla weather without changing it.**

Minecraft already knows when the next rain will start and how long a thunderstorm will last: it keeps
hidden weather timers. **Weather Instruments** turns those timers into something you can see. Hang a
barometer on the wall and it will tell you that rain is coming before the first drop falls. Put up a
weather vane and an anemometer to watch the wind, collect rainfall in a rain gauge and check the
temperature of your biome. And because every instrument has a **comparator output**, your redstone can
react to the weather too: close a greenhouse roof before the rain, light a storm warning lamp, prepare
for a thunderstorm.

- **Seven instruments**: barometer, storm glass, weather vane, anemometer, rain gauge, thermometer and wind sock.
- **Real forecasts, no guessing**: the barometer and the storm glass read the game's own weather timers.
- **Redstone everywhere**: every instrument drives a comparator.
- **Vanilla style**: copper that oxidizes and can be waxed, animated models, no new ores or materials.
- **Fabric, NeoForge and Forge** on Minecraft 26.1.2, 26.2 and 26.3.

![All seven instruments: barometer, storm glass, weather vane, anemometer, rain gauge, thermometer, wind sock](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/instruments.png)

---

## The instruments

### Barometer

The heart of the mod. A copper dial that hangs on a wall. Its needle points at **clear**, **rain** or
**thunderstorm**: the weather that is coming next, read straight from the game's weather timers. When the
change is very close, the needle starts to tremble. A fresh barometer sees up to 20 minutes ahead; as its
copper ages, it sees less far (see *Copper that ages* below).

**Comparator:** rises from 1 to 15 as the change approaches, 0 if no change is expected within its
horizon. It can be read **through the wall** it hangs on, like an item frame.

![Barometer on a wall](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/barometer_angle.png)

### Storm Glass

A glass jar with crystals that tells **which** weather is coming. In fair weather the crystals rest at
the bottom. Before rain the liquid turns cloudy and specks swirl in it. Before a thunderstorm, fern-like
crystals grow up from the bottom and down from the lid. A fresh storm glass looks 10 minutes ahead.

**Comparator:** clear 0, rain 8, thunderstorm 15. Together with the barometer, which tells **when**, it
gives you full weather automation.

![Storm glass in clear weather, before rain and before a thunderstorm](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/storm_glass_states.png)

### Weather Vane

The arrow turns into the wind, smoothly and with a gentle sway that gets stronger in storms. The
compass cross below always points to the real north. The wind has a prevailing direction that slowly
shifts with time and weather, and every instrument in the world feels the same wind.

**Comparator:** one of 16 compass points, clockwise from north: 0 = N, 4 = E, 8 = S, 12 = W.

![Weather vane](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/weather_vane_angle.png)

### Anemometer

Three copper cups that spin faster as the wind grows: lazily in clear weather, fast in rain, wildly in
a thunderstorm, with gusts in between.

**Comparator:** wind strength with gusts, 0..15.

![Anemometer](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/anemometer_angle.png)

### Rain Gauge

Collects rain over time, faster in thunderstorms, and snow in cold biomes. In fair weather the water
slowly evaporates: faster in the sun, slower at night, almost at once in the Nether. A red and white
float rides on the water behind the glass.

It works like a cauldron: take water with a bucket or bottles, pour it back with a water bucket or
water bottles, fill it with powder snow buckets (two buckets fill it). Water and snow do not mix.

**Comparator:** the fill level, 0..15.

![Rain gauge: empty, half full, full and filled with snow](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/rain_gauge_levels.png)

### Thermometer

Hangs on a wall and shows the local temperature: the biome first, then height (colder on mountain
tops) and weather (cooler in rain, colder in a thunderstorm).

**Comparator:** 0 freezing .. 15 hot.

![Thermometer in a snowy, a temperate and a desert biome](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/thermometer_range.png)

### Wind Sock

The simple one, made of iron and wool. It droops in calm weather, lifts in a breeze, stretches out and
flaps in a gale.

**Comparator:** 0 / 5 / 10 / 15.

![Wind sock](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/wind_sock_angle.png)

Wind instruments need open sky above them: anything that stops rain counts as a roof. Under a roof the
anemometer and the wind sock stop, and the weather vane keeps its last direction.

![The same station in a thunderstorm](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/station_storm.png)

---

## Copper that ages

All instruments but the wind sock are made of copper and age like vanilla copper blocks, in four
stages. Wax one with a **honeycomb** to keep its stage, scrape off wax or one stage of patina with an
**axe**. Each stage and its waxed variant is a separate item, so a picked-up instrument keeps its look.

Patina is not only a look. Old copper works worse, while the comparator outputs stay true measurements:

| Stage | Barometer sees ahead | Storm glass sees ahead | Anemometer cups | Weather vane turns |
|---|---|---|---|---|
| Fresh | 20 minutes | 10 minutes | full speed | full speed |
| Exposed | 12 minutes | 6 minutes | 80 % | 50 % |
| Weathered | 6 minutes | 3 minutes | 60 % | 25 % |
| Oxidized | 2 minutes | 1 minute | 40 % | 10 % |

The thermometer and the rain gauge only change their look.

![The four copper stages of the barometer](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/barometer_stages.png)

![The four copper stages of the weather vane](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/stages_weather_vane.png)

---

## Redstone

Comparators read the instruments like any vanilla block with a comparator output. Some ideas:

1. **Close the greenhouse roof when it rains.** Rain gauge -> comparator -> pistons. Any water powers
   the pistons; when the gauge dries up, they retract.
2. **Get ready for a thunderstorm.** Storm glass at 15 (storm coming) AND barometer at 12 or more (a
   few minutes left) -> open a pen for charged creepers or set up a lightning rod.
3. **Storm warning light.** Anemometer -> comparator -> 11 blocks of redstone dust -> lamp: the lamp
   lights up only in strong wind.
4. **Wind direction display.** Weather vane -> comparator -> a line of lamps: 16 compass points.

![A barometer lights a lamp when rain is a minute away](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/redstone_barometer.png)

![A rain gauge at level 7 lights seven blocks of dust](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/redstone_rain_gauge.png)

---

## Recipes

All recipes are shaped and give one instrument. They unlock in the recipe book when you pick up a copper
ingot (an iron nugget for the wind sock, an amethyst shard for the storm glass, a honeycomb for waxing).

| Instrument | Ingredients |
|---|---|
| Barometer | 3 copper ingots, glass pane, redstone |
| Storm Glass | copper ingot, 2 glass, amethyst shard, wooden slab |
| Weather Vane | copper ingot, 2 iron ingots, 2 iron nuggets |
| Anemometer | 3 copper ingots, 2 iron ingots, 2 iron nuggets |
| Rain Gauge | 4 copper ingots, glass, wooden slab |
| Thermometer | 3 copper ingots, glass pane, red dye |
| Wind Sock | 3 iron nuggets, orange wool, white wool |
| Waxed instrument | any copper instrument + honeycomb |

Recipe viewers (JEI, EMI, REI) show them without extra integration.

---

## Tooltips, settings, creative tab and advancements

With **[Jade](https://modrinth.com/mod/jade)** (Fabric, NeoForge) or **[WTHIT](https://modrinth.com/mod/wthit)**
(Forge 26.1.2 and 26.2) installed, looking at an instrument shows its reading: the forecast of a
barometer, the coming weather of a storm glass, wind direction and strength, rain gauge level,
temperature. Both are optional.

![Jade shows the forecast of a barometer](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/jade_barometer.png)

Client settings (animations, animation distance, storm glass particles) can be changed in game: with
**[Mod Menu](https://modrinth.com/mod/modmenu)** on Fabric, with the mod list's *Config* button on
NeoForge and Forge.

![Client settings screen](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/config_screen.png)

Every instrument in every copper stage has its place in the mod's own creative tab. The mod also adds
its own advancement tab: *Weather Instruments*, *Copper Remembers* (wax a copper instrument), *Rain
Catcher* (place a rain gauge under the open sky) and the challenge *Weather Station* (collect every
instrument).

![Creative tab](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/creative_tab.png)

![Advancements](https://raw.githubusercontent.com/alexkond12/WeatherInstruments/main/docs/gallery/advancements.png)

---

## Commands and configuration

- `/weatherinstruments forecast` (operators) prints the weather timers of the current dimension: when
  the rain, the thunder and the clear weather end. Handy to check what the barometer shows.
- `config/weatherinstruments.json` (server): update interval, forecast horizon per copper stage, copper
  aging on/off and its speed, wind strength per weather, dimensions with wind, rain gauge fill and
  evaporation speeds, buckets on/off.
- `config/weatherinstruments-client.json` (client): animations, animation distance, storm glass particles.

---

## Compatibility and FAQ

**Does the mod change the weather?** No. The instruments only read the vanilla weather. Your world's
weather stays exactly as it was.

**Server or client?** Install the mod on **both** the server and every client.

**What else do I need?** On Fabric, [Fabric API](https://modrinth.com/mod/fabric-api). Jade, WTHIT and
Mod Menu are optional.

**Does it work in the Nether and the End?** There is no weather there, so the barometer and the storm
glass show none and wind instruments stay still. The thermometer works everywhere, and the Nether is hot.

**Weather mods?** Mods that replace the weather system (Weather Storms & Tornadoes, ProtoManly's
Weather and similar) are not supported: the instruments read the vanilla weather, which such mods may
ignore.

**Languages:** English, Russian, Ukrainian, Belarusian, German, Spanish, French, Italian, Polish,
Brazilian Portuguese, Turkish, Japanese, Korean, Simplified and Traditional Chinese.

---

**Source code, full documentation and issue tracker:** [GitHub](https://github.com/alexkond12/WeatherInstruments).
License: MIT.
