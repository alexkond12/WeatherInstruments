# Publishing checklist

Everything needed to publish Weather Instruments on GitHub, Modrinth and CurseForge. Nothing here
publishes by itself.

| File | What for |
|---|---|
| [`description.md`](description.md) | full project page text for Modrinth and CurseForge (Markdown, with images from GitHub) |
| [`description.html`](description.html) | the same as a web page: open it in a browser, Ctrl+A, Ctrl+C, paste into a visual editor (CurseForge). Rebuild with `python scripts/description_html.py` |
| [`icon-512.png`](icon-512.png) | project icon (pixel art by `scripts/mod_icon.py`, the same as in game) |
| [`../gallery/`](../gallery/) | screenshots for the project galleries (list below) |
| [`../../scripts/release-notes.sh`](../../scripts/release-notes.sh) | version changelog: `scripts/release-notes.sh 1.0.0` |

## 1. GitHub

1. Create the public repository `alexkond12/WeatherInstruments` (empty: no README, license or .gitignore).
2. Push: `git remote add origin https://github.com/alexkond12/WeatherInstruments.git`, then `git push -u origin main`.
3. Wait for the **Build** workflow (Actions tab) to pass on all three Minecraft versions.
4. Repository settings: description = the short summary below; website = the Modrinth page once it exists;
   topics `minecraft`, `minecraft-mod`, `fabric`, `neoforge`, `forge`, `weather`, `redstone`.
5. Release: `git tag -a v1.0.0 -m "Weather Instruments 1.0.0"`, then `git push origin v1.0.0`. The **Release**
   workflow checks that the tag matches `mod_version`, builds the 9 jars and creates the GitHub release with
   the changelog section and a "which file do I need" table.

The image links in `description.md` and `README.md` point at the `main` branch on GitHub, so push first.

## 2. Project metadata (both sites)

| Field | Value |
|---|---|
| Name | Weather Instruments |
| Slug | `weather-instruments` (fall back to `weatherinstruments` if taken) |
| Summary | Copper weather instruments that read the vanilla weather: forecast rain and storms before they start, measure wind, rain and temperature, drive redstone. |
| Short summary (if a site wants under 100 characters) | Copper weather instruments: forecast rain and storms, measure wind and rain, drive redstone. |
| License | MIT |
| Environment | client: required, server: required |
| Source | https://github.com/alexkond12/WeatherInstruments |
| Issues | https://github.com/alexkond12/WeatherInstruments/issues |
| Modrinth categories | Decoration, Technology, Utility (additional: Game Mechanics) |
| CurseForge categories | Redstone (main), Technology, Cosmetic |
| Languages | 15: en, ru, uk, be, de, es, fr, it, pl, pt-BR, tr, ja, ko, zh-CN, zh-TW |

Check the category names in the site's form; they change from time to time.

## 3. Files: 9 jars, one upload each

After `./gradlew buildAllTargets` (or from the GitHub release) the jars are in `dist/`:

| Jar | Loader | Minecraft | Required | Optional |
|---|---|---|---|---|
| `weatherinstruments-fabric-1.0.0+mc26.3.jar` | Fabric | 26.3 | Fabric API | Jade, Mod Menu |
| `weatherinstruments-fabric-1.0.0+mc26.2.jar` | Fabric | 26.2 | Fabric API | Jade, Mod Menu |
| `weatherinstruments-fabric-1.0.0+mc26.1.2.jar` | Fabric | 26.1.2 | Fabric API | Jade, Mod Menu |
| `weatherinstruments-neoforge-1.0.0+mc26.3.jar` | NeoForge | 26.3 | | Jade |
| `weatherinstruments-neoforge-1.0.0+mc26.2.jar` | NeoForge | 26.2 | | Jade |
| `weatherinstruments-neoforge-1.0.0+mc26.1.2.jar` | NeoForge | 26.1.2 | | Jade |
| `weatherinstruments-forge-1.0.0+mc26.3.jar` | Forge | 26.3 | | |
| `weatherinstruments-forge-1.0.0+mc26.2.jar` | Forge | 26.2 | | WTHIT |
| `weatherinstruments-forge-1.0.0+mc26.1.2.jar` | Forge | 26.1.2 | | WTHIT |

Tick only the exact game version of each jar: a 26.3 jar does not run on 26.2.

**Modrinth**: one version per jar. Version number `1.0.0+fabric-26.3` (loader and Minecraft in it, because
Modrinth wants version numbers unique), version name `1.0.0 (Fabric 26.3)`, release channel *Release*,
changelog = the output of `scripts/release-notes.sh 1.0.0` without the table at the end. Dependencies
as in the table: Fabric API *required*, the others *optional*.

**CurseForge**: one file per jar, release type *Release*, game version + loader + Java 25, the same
changelog, relations: Fabric API *Required Dependency*, the others *Optional Dependency*.

## 4. Gallery

Upload in this order; the first one is the featured image.

| Image | Title | Caption |
|---|---|---|
| `station_clear.png` | Weather station | All seven instruments in clear weather |
| `station_storm.png` | Thunderstorm | The same station in a thunderstorm |
| `instruments.png` | The instruments | Barometer, storm glass, weather vane, anemometer, rain gauge, thermometer, wind sock |
| `storm_glass_states.png` | Storm glass | Clear weather, before rain, before a storm |
| `barometer_stages.png` | Copper stages | A barometer ages like vanilla copper |
| `stages_weather_vane.png` | Weather vanes | Four copper stages of the weather vane |
| `rain_gauge_levels.png` | Rain gauge | Empty, half full, full and with snow |
| `thermometer_range.png` | Thermometer | In a snowy, a temperate and a desert biome |
| `redstone_barometer.png` | Redstone | A barometer lights a lamp a minute before rain |
| `redstone_rain_gauge.png` | Rain gauge and dust | The fill level as a comparator signal |
| `jade_barometer.png` | Tooltips | Jade shows the forecast |
| `creative_tab.png` | Creative tab | Every instrument in every copper stage |
| `advancements.png` | Advancements | Four advancements in their own tab |
| `config_screen.png` | Settings | Client settings in game |

## 5. Before every release

1. `mod_version` in `gradle.properties` and a `## [x.y.z] - date` section in `CHANGELOG.md` (move the
   lines from `## [Unreleased]`). Put the real release date in it.
2. `./gradlew :common:test buildAllTargets` and the game tests (see [`../TESTING.md`](../TESTING.md)).
3. Try one jar per loader in a real launcher with nothing else installed, then with Jade / Mod Menu.
4. Commit, tag `vx.y.z`, push the tag; upload the jars of the GitHub release to Modrinth and CurseForge.
