# Core 1.1.5 Version Bump — 2026-12-13

## Scope

Only Herbcraft Core is bumped in this pass, for the visual nutrition settings screen merged in PR #2:

- Core `herbcraft`: `1.1.4` -> `1.1.5`
- Alchemy `herbcraft_alchemy`: remains `1.1.4`
- Cuisine `herbcraft_cuisine`: remains `1.1.3`

The Alchemy feature set is unchanged. Alchemy keeps its existing Core minimum dependency `>=1.1.4`, which is compatible with Core `1.1.5`. Cuisine keeps its existing minimum Core dependency `>=1.1.3`.

## Metadata changes

- Gradle now declares per-module versions explicitly: Core `1.1.5`, Alchemy `1.1.4`, Cuisine `1.1.3`.
- Core `fabric.mod.json` and its built-JAR expectation use `1.1.5`.
- Alchemy metadata and JAR expectation remain `1.1.4`; its minimum Core dependency remains `>=1.1.4`.
- `scripts/check_module_versions.py` cross-checks each module's Gradle version, Fabric metadata, README row, JAR expectation, and that addon Core minimums remain compatible.

## Release content and documentation

The Core `1.1.5` release line includes the optional nutrition settings GUI merged in PR #2. Mod Menu remains optional; the settings screen is also available in-game via the default `K` key. Server-side permission validation, persisted server-authoritative configuration, online-player refresh/sync, default-off behavior, and preservation of saved nutrition values while disabled remain intact.

Updated Core `1.1.5` release-facing documentation and added versioned copies of the release page, MC百科 release copy, JSON extension spec, and addon-author quickstart. Alchemy and Cuisine release versions and behavior are unchanged.

## Expected release artifact names

- `herbcraft-1.1.5.jar`
- `herbcraft-alchemy-1.1.4.jar`
- `herbcraft-cuisine-1.1.3.jar`
- `herbcraft-source-current-20260614.zip`

The source-only archive has been refreshed at `release_output/herbcraft_test_20260614_review/herbcraft-source-current-20260614.zip`. Public jars should not be committed to source control. A Java 25 build and built-JAR verification have not been run in this workspace because no Java executable is installed. No release JARs are staged locally.

## Validation

- `scripts/check_module_versions.py` — PASS.
- `PYTHONPATH=/tmp/herbcraft-test-python bash scripts/run_ci_checks.sh --source` — PASS.
- Fabric metadata/language JSON parsing and `git diff --check` — PASS.
- Java 25 `clean build` and `scripts/verify_built_jars.py` — not run; no local Java runtime or built JARs are available.
