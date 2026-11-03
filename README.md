# Weather Instruments

Copper weather instruments for Minecraft Java that read the **vanilla** weather without changing it.
The barometer sees rain and thunderstorms coming before they start, because the game already knows
when the weather will change. Other instruments show wind, rainfall and temperature, and every
instrument drives redstone through a comparator.

> **Status: in development (milestone M3 done).** All seven instruments are in the game; Jade support, advancements and the release polish follow. Full specification: [`SPEC.md`](SPEC.md),
> approved visual concept: [`docs/concept/weather-instruments-concept.html`](docs/concept/weather-instruments-concept.html).

## Planned instruments

| Instrument | What it shows | Comparator |
|---|---|---|
| Barometer (4 copper stages, waxable) | the next weather change within its forecast horizon | rises as the change approaches |
| Storm Glass | which weather is coming (crystals) | clear 0 / rain 8 / storm 15 |
| Weather Vane | wind direction | 16 compass points |
| Anemometer | wind strength | 0..15 |
| Rain Gauge | collected rain or snow | fill level 0..15 |
| Thermometer | local temperature | 0..15 |
| Wind Sock | rough wind strength | 0 / 5 / 10 / 15 |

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

See [`CONTRIBUTING.md`](CONTRIBUTING.md) for the project layout and [`docs/TESTING.md`](docs/TESTING.md) for in-game checks.

## License

MIT, see [`LICENSE`](LICENSE).
