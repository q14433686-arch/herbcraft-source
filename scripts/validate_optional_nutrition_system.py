#!/usr/bin/env python3
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
errors = []


def read(relative_path: str) -> str:
    return (ROOT / relative_path).read_text(encoding="utf-8")


def require(condition: bool, message: str) -> None:
    if not condition:
        errors.append(message)


config = read("core/src/main/java/com/herbcraft/HerbcraftConfig.java")
initializer = read("core/src/main/java/com/herbcraft/Herbcraft.java")
manager = read("core/src/main/java/com/herbcraft/nutrition/NutritionManager.java")
discovery = read("core/src/main/java/com/herbcraft/nutrition/NutritionDiscoveryHooks.java")
runtime = read("core/src/main/java/com/herbcraft/nutrition/NutritionRuntimeService.java")
debug = read("core/src/main/java/com/herbcraft/nutrition/NutritionDebugCommands.java")
payload = read("core/src/main/java/com/herbcraft/nutrition/NutritionSyncPayload.java")
client_cache = read("core/src/main/java/com/herbcraft/nutrition/client/NutritionClientCache.java")
client_init = read("core/src/main/java/com/herbcraft/knowledge/client/HerbcraftCoreClient.java")

require('"enable_nutrition_system"' in config, "config key for nutrition gameplay is missing")
require("nutritionEnabled = false;" in config, "nutrition must default to disabled")
require('resolve("herbcraft.json")' in config, "Core config should be stored at config/herbcraft.json")
require("HerbcraftConfig.initialize();" in initializer, "Core must load the config during common initialization")
require(initializer.index("HerbcraftConfig.initialize();") < initializer.index("HerbcraftDataBootstrap.initialize();"), "config must load before Core bootstraps")
require("if (nutritionEnabled)" in manager and "state.addFromProfile(profile);" in manager, "food consumption must only mutate player nutrition when enabled")
require("NutritionDiscoveryHooks.onFoodConsumed(player, stack, profile);" in manager, "food knowledge discovery should remain available when nutrition gameplay is disabled")
require("NutritionDiscoveryHooks.onNutritionApplied(player, stack, profile);" in manager, "nutrition applied event must be separated from food discovery")
require("HerbcraftEvents.NUTRITION_APPLIED" in discovery, "nutrition applied event hook is missing")
require("if (!HerbcraftConfig.nutritionEnabled())" in runtime, "nutrition runtime should guard disabled settings")
require("clearDisabledNutritionState(player);" in runtime and "NutritionEffectApplicator.clearNutritionEffects(player);" in runtime, "login with nutrition disabled must clear lingering effects")
on_death = runtime[runtime.index("public static void onDeath"):runtime.index("public static void relieveDietaryImbalance")]
require("if (!HerbcraftConfig.nutritionEnabled())" in on_death, "death handling must preserve saved nutrition when gameplay is disabled")
require(on_death.index("clearDisabledNutritionState(player);") < on_death.index("resetOnDeath()"), "disabled death handling must return before resetting nutrition values")
require("NutritionEffectApplicator.removeAllModifiers(player);" in runtime, "login with nutrition disabled must remove lingering modifiers")
require("requireEnabled(context.getSource())" in debug, "debug commands should reject use while nutrition gameplay is disabled")
require("boolean enabled" in payload and "buf.writeBoolean(enabled)" in payload and "buf.readBoolean()" in payload, "nutrition enabled state must be included in server sync")
require("return new NutritionSyncPayload(false, Map.of(), 3);" in payload, "disabled sync should not publish player nutrition values")
require("public static boolean isEnabled()" in client_cache and "enabled = false;" in client_cache, "client cache must track and reset server nutrition state")
require("if (!NutritionClientCache.isEnabled())" in client_init, "nutrition panel key must honor the server setting")
require("NutritionClientCache.clear();" in client_init, "client nutrition state must clear on disconnect")

for locale in ("zh_cn", "en_us"):
    language = read(f"core/src/main/resources/assets/herbcraft/lang/{locale}.json")
    require('"command.herbcraft.nutrition.disabled"' in language, f"missing disabled-command message for {locale}")

readme = read("README.md")
require("enable_nutrition_system" in readme and "off by default" in readme, "README should explain the default-off config and enabling steps")

if errors:
    print("FAIL - optional nutrition system validation")
    for error in errors:
        print(f" - {error}")
    raise SystemExit(1)

print("PASS - optional nutrition gameplay defaults off, is server-synced, clears stale effects, and preserves food discovery.")
