package com.herbcraft;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Common server configuration for optional Core gameplay systems. */
public final class HerbcraftConfig {
   private static final String NUTRITION_ENABLED_KEY = "enable_nutrition_system";
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

   private static volatile boolean loaded;
   private static volatile boolean nutritionEnabled = false;

   private HerbcraftConfig() {
   }

   /** Loads the common config once during mod initialization. */
   public static void initialize() {
      load();
   }

   /**
    * Returns the server's nutrition gameplay setting. The setting is false when
    * the config file or key is absent, and the server synchronizes it to clients.
    */
   public static boolean nutritionEnabled() {
      if (!loaded) {
         load();
      }
      return nutritionEnabled;
   }

   private static synchronized void load() {
      if (loaded) {
         return;
      }

      Path path = FabricLoader.getInstance().getConfigDir().resolve("herbcraft.json");
      JsonObject config;
      boolean needsWrite = !Files.exists(path);
      try {
         if (Files.exists(path)) {
            JsonElement root = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8));
            if (!root.isJsonObject()) {
               throw new JsonParseException("Expected a JSON object in herbcraft.json");
            }
            config = root.getAsJsonObject();
         } else {
            config = new JsonObject();
         }

         JsonElement configuredValue = config.get(NUTRITION_ENABLED_KEY);
         if (configuredValue != null && configuredValue.isJsonPrimitive()
            && configuredValue.getAsJsonPrimitive().isBoolean()) {
            nutritionEnabled = configuredValue.getAsBoolean();
         } else {
            nutritionEnabled = false;
            config.addProperty(NUTRITION_ENABLED_KEY, false);
            needsWrite = true;
         }
      } catch (IOException | RuntimeException exception) {
         nutritionEnabled = false;
         config = new JsonObject();
         config.addProperty(NUTRITION_ENABLED_KEY, false);
         needsWrite = true;
         Herbcraft.LOGGER.warn("Could not read config/herbcraft.json; nutrition gameplay remains disabled by default.", exception);
      }

      if (needsWrite) {
         write(path, config);
      }
      Herbcraft.LOGGER.info("Nutrition gameplay is {}.", nutritionEnabled ? "enabled" : "disabled");
      loaded = true;
   }

   private static void write(Path path, JsonObject config) {
      try {
         Files.createDirectories(path.getParent());
         Files.writeString(path, GSON.toJson(config), StandardCharsets.UTF_8);
      } catch (IOException exception) {
         Herbcraft.LOGGER.warn("Could not write config/herbcraft.json; continuing with the nutrition setting loaded in memory.", exception);
      }
   }
}
