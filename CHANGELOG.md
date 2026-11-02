# Changelog

All notable changes to this project are documented here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Added
- Project skeleton: one source tree for Fabric, NeoForge and Forge on Minecraft 26.1.2, 26.2 and 26.3
  (build system taken over from Village Census), `buildAllTargets` task, mod icon, translation and
  texture generator scripts, unit test scaffolding.
- Weather core: forecast from the vanilla weather counters, deterministic wind model, temperature,
  comparator signal formulas, JSON config (`config/weatherinstruments.json`, `-client.json`).
- `/weatherinstruments forecast` command (operators): weather timers and the forecast of every
  barometer stage and the storm glass.
- Automated game tests on Fabric, NeoForge and Forge and a Fabric client test with screenshots.
