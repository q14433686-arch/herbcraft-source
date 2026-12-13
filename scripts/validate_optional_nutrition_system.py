#!/usr/bin/env python3
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
errors = []


def read(relative_path: str) -> str:
    return (ROOT / relative_path).read_text(encoding="utf-8")


def require(condition: bool, message: str) -> None:
    if not condition:
        errors.append(message)


config = read("core/src/main/java/com/herbcraft/HerbcraftConfig.java")
config_commands = read("core/src/main/java/com/herbcraft/nutrition/NutritionConfigCommands.java")
initializer = read("core/src/main/java/com/herbcraft/Herbcraft.java")
manager = read("core/src/main/java/com/herbcraft/nutrition/NutritionManager.java")
discovery = read("core/src/main/java/com/herbcraft/nutrition/NutritionDiscoveryHooks.java")
runtime = read("core/src/main/java/com/herbcraft/nutrition/NutritionRuntimeService.java")
debug = read("core/src/main/java/com/herbcraft/nutrition/NutritionDebugCommands.java")
payload = read("core/src/main/java/com/herbcraft/nutrition/NutritionSyncPayload.java")
client_cache = read("core/src/main/java/com/herbcraft/nutrition/client/NutritionClientCache.java")
config_networking = read("core/src/main/java/com/herbcraft/nutrition/NutritionConfigNetworking.java")
config_request = read("core/src/main/java/com/herbcraft/nutrition/NutritionConfigRequestPayload.java")
config_sync = read("core/src/main/java/com/herbcraft/nutrition/NutritionConfigSyncPayload.java")
client_config_networking = read("core/src/main/java/com/herbcraft/nutrition/client/NutritionConfigClientNetworking.java")
config_screen = read("core/src/main/java/com/herbcraft/nutrition/client/NutritionConfigScreen.java")
client_init = read("core/src/main/java/com/herbcraft/knowledge/client/HerbcraftCoreClient.java")
network_bootstrap = read("core/src/main/java/com/herbcraft/bootstrap/HerbcraftNetworkingBootstrap.java")
lifecycle_bootstrap = read("core/src/main/java/com/herbcraft/bootstrap/HerbcraftLifecycleBootstrap.java")
modmenu_api = read("core/src/main/java/com/herbcraft/compat/modmenu/HerbcraftModMenu.java")
mod_metadata = read("core/src/main/resources/fabric.mod.json")
mod_metadata_json = json.loads(mod_metadata)
build_gradle = read("build.gradle")

require('"enable_nutrition_system"' in config, "config key for nutrition gameplay is missing")
require("nutritionEnabled = false;" in config, "nutrition must default to disabled")
require('resolve("herbcraft.json")' in config, "Core config should be stored at config/herbcraft.json")
require("public static synchronized boolean setNutritionEnabled(boolean enabled)" in config, "runtime config changes must persist through a synchronized setter")
setter = config[config.index("public static synchronized boolean setNutritionEnabled"):config.index("private static synchronized void load")]
require("updated = readConfig(path, configValues);" in setter, "runtime config update should re-read and preserve unrelated settings")
require("updated.addProperty(NUTRITION_ENABLED_KEY, enabled);" in setter, "runtime nutrition setting should update the config document")
require("writeAtomically(path, updated)" in setter, "runtime setting must be persisted before it becomes active")
require(setter.index("writeAtomically(path, updated)") < setter.index("nutritionEnabled = enabled;"), "failed persistence must not change the runtime setting")
require("Files.createTempFile(parent" in config and "StandardCopyOption.ATOMIC_MOVE" in config, "config updates should use a same-directory temporary file and atomic replacement")
require("channel.force(true)" in config, "config contents should be flushed before replacing the persisted file")
require("file was left untouched" in config and "refusing to overwrite it" in config, "malformed config files must not be destructively replaced")
require("HerbcraftConfig.initialize();" in initializer, "Core must load the config during common initialization")
require(initializer.index("HerbcraftConfig.initialize();") < initializer.index("HerbcraftDataBootstrap.initialize();"), "config must load before Core bootstraps")
require("if (nutritionEnabled)" in manager and "state.addFromProfile(profile);" in manager, "food consumption must only mutate player nutrition when enabled")
require("NutritionDiscoveryHooks.onFoodConsumed(player, stack, profile);" in manager, "food knowledge discovery should remain available when nutrition gameplay is disabled")
require("NutritionDiscoveryHooks.onNutritionApplied(player, stack, profile);" in manager, "nutrition applied event must be separated from food discovery")
require("HerbcraftEvents.NUTRITION_APPLIED" in discovery, "nutrition applied event hook is missing")
require("if (!HerbcraftConfig.nutritionEnabled())" in runtime, "nutrition runtime should guard disabled settings")
require("clearDisabledNutritionState(player);" in runtime and "NutritionEffectApplicator.clearNutritionEffects(player);" in runtime, "login with nutrition disabled must clear lingering effects")
require("public static void onConfigChanged(ServerPlayer player)" in runtime, "runtime setting changes must have an online-player refresh hook")
on_death = runtime[runtime.index("public static void onDeath"):runtime.index("public static void relieveDietaryImbalance")]
require("if (!HerbcraftConfig.nutritionEnabled())" in on_death, "death handling must preserve saved nutrition when gameplay is disabled")
require(on_death.index("clearDisabledNutritionState(player);") < on_death.index("resetOnDeath()"), "disabled death handling must return before resetting nutrition values")
require("NutritionEffectApplicator.removeAllModifiers(player);" in runtime, "login with nutrition disabled must remove lingering modifiers")
require("requireEnabled(context.getSource())" in debug, "debug commands should reject use while nutrition gameplay is disabled")
require('Commands.literal("config")' in debug and 'Commands.literal("nutrition")' in debug, "in-game config command should be registered under /herbcraft")
require("Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)" in debug, "nutrition configuration must require server-operator permission")
require("NutritionConfigCommands::status" in debug and "NutritionConfigCommands.set(context, true)" in debug and "NutritionConfigCommands.set(context, false)" in debug, "in-game config command should expose status/on/off")
require("HerbcraftConfig.setNutritionEnabled(enabled)" in config_commands, "in-game config changes must use the persistent setter")
require("server.getPlayerList().getPlayers()" in config_commands and "NutritionRuntimeService.onConfigChanged(player)" in config_commands, "config changes must refresh every online player")
require("NutritionConfigNetworking.broadcastState(server)" in config_commands, "config changes must broadcast the new server-authoritative setting")
require("Commands.hasPermission(net.minecraft.commands.Commands.LEVEL_GAMEMASTERS)" in config_commands and "applySetting(context.server()" in config_networking, "persistent updates and GUI requests must share the operator permission and server-side apply path")
require('"command.herbcraft.config.nutrition.save_failed"' in config_commands, "failed persistence must be reported to the command user")
require("NutritionConfigRequestPayload.TYPE" in network_bootstrap and "NutritionConfigSyncPayload.TYPE" in network_bootstrap, "both settings payloads must be registered before use")
require("boolean update, boolean enabled" in config_request and "NutritionConfigRequestPayload::read" in config_request, "client query and update requests must have a typed payload")
require("boolean enabled, boolean canConfigure" in config_sync and "NutritionConfigSyncPayload::read" in config_sync, "server responses must carry authoritative status and permission state")
require("NutritionConfigNetworking.registerServerReceiver()" in network_bootstrap, "the server must register the settings request receiver")
require("!NutritionConfigCommands.mayConfigure(player)" in config_networking, "server must reject unauthorized GUI toggle requests")
require("NutritionConfigCommands.applySetting(context.server(), payload.enabled())" in config_networking, "GUI updates must use the same persisted server setting path as commands")
require("ClientPlayNetworking" not in config_networking, "common/server networking must not load client-only networking classes")
require("NutritionConfigNetworking.sendState(handler.getPlayer())" in lifecycle_bootstrap, "server must send authoritative settings to players on login")
require("NutritionConfigClientNetworking.registerReceiver()" in client_init and "NutritionConfigClientNetworking.requestState()" in client_init, "client must register and request settings state")
require("ClientPlayNetworking.registerGlobalReceiver" in client_config_networking and "ClientPlayNetworking.send" in client_config_networking, "client networking must receive server state and send requests")
require("NutritionConfigClientState.reset();" in client_init, "client settings state must clear on disconnect")
require("Button.builder(toggleLabel()" in config_screen and "NutritionConfigClientNetworking.sendToggle" in config_screen, "the visual screen must expose an interactive enable/disable button")
require("NutritionConfigClientState.canConfigure()" in config_screen, "the visual screen must display/enforce server permission state")
require("NutritionConfigClientNetworking.canTalkToServer()" in config_screen, "the visual screen must handle offline or incompatible servers")
require("implements ModMenuApi" in modmenu_api and "NutritionConfigScreen::new" in modmenu_api, "Mod Menu must link to Herbcraft's visual settings screen")
require('"modmenu"' in mod_metadata and "com.herbcraft.compat.modmenu.HerbcraftModMenu" in mod_metadata, "Fabric metadata must register the optional Mod Menu config entrypoint")
require("modmenu" in mod_metadata_json.get("suggests", {}) and "modmenu" not in mod_metadata_json.get("depends", {}), "Mod Menu must remain optional rather than a hard dependency")
require("compileOnly \"com.terraformersmc:modmenu:" in build_gradle and "maven.terraformersmc.com" in build_gradle, "Mod Menu API must be compile-only from the Terraformers repository")
require('"key.herbcraft.open_nutrition_config"' in client_init and "NutritionConfigScreen(null)" in client_init, "players need a rebindable in-game key to open settings without commands")
require("boolean enabled" in payload and "buf.writeBoolean(enabled)" in payload and "buf.readBoolean()" in payload, "nutrition enabled state must be included in server sync")
require("return new NutritionSyncPayload(false, Map.of(), 3);" in payload, "disabled sync should not publish player nutrition values")
require("public static boolean isEnabled()" in client_cache and "enabled = false;" in client_cache, "client cache must track and reset server nutrition state")
require("if (!NutritionClientCache.isEnabled())" in client_init, "nutrition panel key must honor the server setting")
require("NutritionClientCache.clear();" in client_init, "client nutrition state must clear on disconnect")

for locale in ("zh_cn", "en_us"):
    language = read(f"core/src/main/resources/assets/herbcraft/lang/{locale}.json")
    require('"command.herbcraft.nutrition.disabled"' in language, f"missing disabled-command message for {locale}")
    for key in [
        "command.herbcraft.config.nutrition.status",
        "command.herbcraft.config.nutrition.enabled_value",
        "command.herbcraft.config.nutrition.disabled_value",
        "command.herbcraft.config.nutrition.enabled",
        "command.herbcraft.config.nutrition.disabled",
        "command.herbcraft.config.nutrition.save_failed",
        "nutrition.herbcraft.config.screen.title",
        "nutrition.herbcraft.config.screen.description",
        "nutrition.herbcraft.config.unavailable",
        "nutrition.herbcraft.config.unavailable_button",
        "nutrition.herbcraft.config.loading",
        "nutrition.herbcraft.config.no_response",
        "nutrition.herbcraft.config.status.enabled",
        "nutrition.herbcraft.config.status.disabled",
        "nutrition.herbcraft.config.permission.allowed",
        "nutrition.herbcraft.config.permission.denied",
        "nutrition.herbcraft.config.button.enable",
        "nutrition.herbcraft.config.button.disable",
        "nutrition.herbcraft.config.refresh",
        "nutrition.herbcraft.config.permission_denied",
        "nutrition.herbcraft.config.save_failed",
        "nutrition.herbcraft.config.enabled",
        "nutrition.herbcraft.config.disabled",
        "key.herbcraft.open_nutrition_config",
    ]:
        require(f'"{key}"' in language, f"missing in-game config message {key} for {locale}")

readme = read("README.md")
require("enable_nutrition_system" in readme and "off by default" in readme, "README should explain the default-off config and enabling steps")
require("/herbcraft config nutrition on" in readme and "atomically replacing the config when supported" in readme, "README should document the in-game command and persisted runtime update")
require("preserves saved player nutrition values, including across deaths while disabled" in readme, "README should explain persistence while the feature is disabled")
require("visual settings" in readme and "Mod Menu" in readme and "default `K`" in readme, "README should document the visual settings UI and in-game key")
require("server verifies and persists every request" in readme, "README should document the server-authoritative GUI permission/persistence model")

if errors:
    print("FAIL - optional nutrition system validation")
    for error in errors:
        print(f" - {error}")
    raise SystemExit(1)

print("PASS - optional nutrition defaults off; operator toggles persist safely, refresh/sync players, preserve disabled state, and keep food discovery.")
