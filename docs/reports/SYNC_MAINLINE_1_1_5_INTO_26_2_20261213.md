# Mainline Core 1.1.5 sync into the Minecraft 26.2 line — 2026-12-13

## Why

The repository's default branch `herbcraft-source-26.1.2` moved ahead of the Minecraft
`26.2` branch after the 26.2 port (`86bf326`, 2026-07-19) was committed. Three merged PRs
only ever landed on the 26.1.2 line:

| PR | Merge commit | Content |
|---|---|---|
| #1 | `6a58c19` | Skip external herb natures whose item id is not registered (`FunnyEntity`) |
| #2 | `994feb5` | Optional nutrition gameplay, persistent config, server-authoritative visual nutrition settings GUI, Java 25 CI |
| #3 | `b7a3a5a` | Core `1.1.4` -> `1.1.5` version bump, per-module Gradle versions, 1.1.5 docs |

The 26.2 branch therefore shipped Core `1.1.4` without the nutrition toggle, without the
settings screen, and without CI. This pass merges the mainline work into the 26.2 branch and
keeps the 26.2 toolchain.

## What was merged

`git merge origin/herbcraft-source-26.1.2` into `arena/6b5498c0-herbcraft-source`
(12 files conflicted, 6 more resolved by hand after the automatic merge).

### Kept from 26.2 (merge "ours")

| Item | Value |
|---|---|
| Minecraft | `26.2` |
| Fabric API | `0.155.2+26.2` |
| Fabric Loom | `1.17-SNAPSHOT` |
| Fabric Loader | `0.19.3` |
| Java | `25` |
| Gradle Wrapper | `9.5.1` |
| Jade | `26.2.1+fabric` (`jade_version` in `gradle.properties`, `suggests.jade >=26.2.1`) |
| JEI / REI / Architectury | `30.12.0.72` / `26.2.820` / `21.0.4` |

### Taken from mainline

- Core `herbcraft` `1.1.4` -> `1.1.5` (Gradle, `fabric.mod.json`, README row, JAR audit,
  `check_module_versions.py`). Alchemy stays `1.1.4` (Core minimum `>=1.1.4`), Cuisine stays
  `1.1.3` (Core minimum `>=1.1.3`).
- `com.herbcraft.HerbcraftConfig` — `config/herbcraft.json` with `enable_nutrition_system`,
  default `false`, atomic temp-file write, unknown keys preserved, malformed file left alone.
- Optional-nutrition gating in `NutritionManager`, `NutritionRuntimeService`,
  `NutritionDiscoveryHooks`, `NutritionDebugCommands`, `NutritionDebugService`,
  `NutritionSyncPayload` (now carries `enabled`), and `NutritionClientCache`.
- Server-authoritative settings: `NutritionConfigCommands`,
  `NutritionConfigNetworking`, `NutritionConfigRequestPayload`, `NutritionConfigSyncPayload`,
  `NutritionConfigClientNetworking`, `NutritionConfigClientState`, `NutritionConfigScreen`,
  `com.herbcraft.compat.modmenu.HerbcraftModMenu`, plus the `modmenu` entrypoint, the
  `suggests.modmenu` declaration and the optional `K` keybind.
- `HerbNatureRegistry` guard that skips external nature JSON whose item id is not registered.
- CI: `.github/workflows/ci.yml`, `scripts/run_ci_checks.sh`, `scripts/check_module_versions.py`,
  `scripts/ci_validation_utils.py`, `scripts/requirements-ci.txt`.
- Docs: `docs/ADDON_AUTHOR_QUICKSTART_1_1_5.md`, `docs/JSON_EXTENSION_SPEC_1_1_5.md`,
  `docs/RELEASE_PAGE_COPY_1.1.5.md`, `docs/MCMOD_RELEASE_COPY_1.1.5.md`,
  `docs/reports/VERSION_BUMP_CORE_1_1_5_20261213.md`.

## 26.2 adaptation applied to the merged code

`Minecraft.screen` / `Minecraft.setScreen` moved to `Minecraft.gui.screen()` /
`Minecraft.gui.setScreen(...)` in 26.2, so every new client call site was re-applied:

- `HerbcraftCoreClient`: snapshot receiver, open-codex payload, nutrition-disabled panel close,
  disconnect cleanup, `K` (settings) and `N` (panel) key handling;
- `NutritionConfigScreen#onClose` (`this.minecraft.gui.setScreen(this.parent)`).

GLFW key constants were deliberately **kept** (`InputConstants.Type.KEYSYM` +
`GLFW.GLFW_KEY_N` / `GLFW.GLFW_KEY_K`, `GLFW.GLFW_KEY_T` in `CodexScreen`,
`GLFW.GLFW_KEY_N` in `NutritionPanelScreen`). 26.2 still ships LWJGL GLFW; the SDL3
`InputConstants.Type.KEYBOARD` move only happened for 26.3.

`build.gradle` keeps `maven.modrinth:jade:${jade_version}` (26.2 line) instead of the
mainline's hardcoded `26.1.0+fabric`, and adds
`compileOnly "com.terraformersmc:modmenu:${rootProject.modmenu_version}"` with
`modmenu_version=18.1.0-beta.2` for the Mod Menu API.

## Fixes made while merging

1. `scripts/validate_codex_payload_separation.py` still matched the pre-26.2
   `context.client().screen` / `context.client().setScreen(...)` strings and had been failing
   on this branch since the 26.2 port. It now accepts either API shape.
2. `scripts/validate_item_textures.py` still looked for Loom's `26.1.2` client jars and
   `client-26.1.2.jar`; it now looks for `26.2`.
3. The mainline release docs (`RELEASE_PAGE_COPY_1.1.5.md`, `MCMOD_RELEASE_COPY_1.1.5.md`,
   `JSON_EXTENSION_SPEC_1_1_5.md`, `ADDON_AUTHOR_QUICKSTART_1_1_5.md`) declared
   Minecraft `26.1.2` / Fabric API `0.151.0+26.1.2`; they now declare `26.2` /
   `0.155.2+26.2`, which matches this branch.
4. `README.md` and `AI_ONBOARDING.md` now document Mod Menu as an optional integration and
   list the exact optional dependency versions for this branch.

## Validation

| Check | Result |
|---|---|
| `python3 scripts/check_module_versions.py` | PASS |
| `python3 scripts/check_lang_diff.py` | PASS (3 modules, 0 diff) |
| `bash scripts/run_ci_checks.sh --source` | PASS (full suite, 6 checks skipped as build/cache dependent) |
| `python3 scripts/validate_codex_payload_separation.py` | PASS (after the fix above) |
| Java 25 `./gradlew build` | **not run** — this sandbox has no JDK; `scripts/setup_jdk25_temurin.sh` needs adoptium.net, which is outside the sandbox allowlist. CI (`build` job) covers it. |
| Client/server smoke test | **not run** — needs a real client |

## Client-only follow-up

1. Boot with the three jars; the mod list should show Core `1.1.5`, Alchemy `1.1.4`,
   Cuisine `1.1.3` on Minecraft `26.2`.
2. Mod Menu Config button and the `K` key both open the Nutrition Settings screen; `N` opens
   the nutrition panel only while nutrition is enabled.
3. Operators can toggle, non-operators see a read-only state, and `config/herbcraft.json`
   keeps unrelated keys.
4. With nutrition disabled, no decay/effects run and saved values survive a death.
5. Then rerun the still-outstanding 26.2 port checks (`NEXT_TASK.md`).
