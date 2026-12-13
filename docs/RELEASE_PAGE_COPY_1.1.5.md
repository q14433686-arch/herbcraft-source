# Herbcraft 1.1.5 Release Page Copy

Status: current Core 1.1.5 release notes; Alchemy remains 1.1.4 and Cuisine remains 1.1.3.

## Current files

- Core / `herbcraft`: `herbcraft-1.1.5.jar`
- Alchemy / `herbcraft_alchemy`: `herbcraft-alchemy-1.1.4.jar`
- Cuisine / `herbcraft_cuisine`: `herbcraft-cuisine-1.1.3.jar`

## Dependencies

- Core requires Minecraft `26.1.2`, Fabric Loader `0.19.3+`, Fabric API `0.151.0+26.1.2+`, Java `25+`.
- Alchemy `1.1.4` requires Herbcraft Core `>=1.1.4` and is compatible with Core `1.1.5`.
- Cuisine remains `1.1.3` and requires Herbcraft Core `>=1.1.3`; it is compatible with Core `1.1.5`.
- Mod Menu is optional. Its Config button opens Herbcraft's visual nutrition settings screen; in-game, the same screen is available through the configurable `Open Nutrition Settings` key (default `K`).

## Release highlights

- Nutrition gameplay remains optional and off by default.
- Server operators can view and toggle nutrition gameplay through the visual settings screen without entering a command. The server validates permission, persists the setting, refreshes online players, and synchronizes the authoritative state to clients.
- Disabling nutrition removes active nutrition effects but preserves saved player nutrition values, including across deaths while disabled. `/herbcraft config nutrition [on|off]` remains available as a fallback.

## Version changelog: 1.1.5

- Bumped Herbcraft Core from `1.1.4` to `1.1.5`.
- Alchemy remains at `1.1.4` with its existing Core minimum `>=1.1.4`.
- Cuisine remains at `1.1.3`.
- The 1.1.5 release line includes the server-authoritative visual nutrition settings GUI merged in PR #2. This metadata bump adds no additional gameplay or data changes.

## Packaging note

Before publishing, complete a Java 25 build and built-JAR verification, then stage the verified jars under `release_output/herbcraft_test_20260614_review/`. The source archive follows the project convention `herbcraft-source-current-20260614.zip`.
