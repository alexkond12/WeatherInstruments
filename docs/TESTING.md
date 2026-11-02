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
The scenarios live in `common/src/gametest` (see `CLAUDE.md`, "Как устроены игровые автотесты").

## Manual test checklist

Run it on each loader (Fabric, NeoForge, Forge) and on each supported Minecraft version.
The full checklist for the finished mod is in `SPEC.md`, section 14.2; it is filled in here as the instruments are added.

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
| 4 | `/weatherinstruments forecast` | Weather timers, the weather cycle state and one forecast line per barometer stage and for the storm glass. |
| 5 | `/weather rain 600`, then `/weatherinstruments forecast` | Rain timer about 30 s; every stage forecasts "Clear in ~30 s". |
| 6 | `/weather clear 1200`, then `/weatherinstruments forecast` | Clear timer about 1 min; stages whose horizon is longer than 1 min forecast a thunderstorm (vanilla starts one when forced clear weather ends). |
| 7 | `/gamerule minecraft:advance_weather false`, then `/weatherinstruments forecast` | "Weather cycle is disabled" and no changes expected. |
| 8 | In the Nether: `/weatherinstruments forecast` | "No weather in this dimension". |
| 9 | Look at `config/weatherinstruments.json` | Created with every option and its default value. |
