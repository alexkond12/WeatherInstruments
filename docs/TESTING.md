# Manual test checklist

Run it on each loader (Fabric, NeoForge, Forge) and on each supported Minecraft version.
The full checklist for the finished mod is in `SPEC.md`, section 14.2; it is filled in here as the instruments are added.

## 1. Start a dev client

IntelliJ: pick **3. Run MC <version> → <Loader> Client** in the run configuration drop-down and press Run.
Command line: `./gradlew :fabric:runClient -Pmc_target=26.3 -Pwi_loaders=fabric` (use `neoforge` or `forge` for the others).

Create a world: *Creative*, *Superflat*.

## 2. Checks (milestone M0: empty mod)

| # | Action | Expected |
|---|---|---|
| 1 | Main menu → *Mods* (NeoForge, Forge) | *Weather Instruments* is listed with the copper barometer icon, version and description. Fabric has no mod list without Mod Menu: check the log instead. |
| 2 | Check `runs/client/logs/latest.log` | The line `Weather Instruments loaded (<Loader>)`, no errors or warnings that mention `weatherinstruments`. (Errors about `authlib`/`401` are normal: the dev client is not logged in.) |
| 3 | Create and enter a world | The world loads without errors. |
