package com.herbcraft;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import net.fabricmc.loader.api.FabricLoader;

/** Common server configuration for optional Core gameplay systems. */
public final class HerbcraftConfig {
   private static final String NUTRITION_ENABLED_KEY = "enable_nutrition_system";
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

   private static volatile boolean loaded;
   private static volatile boolean nutritionEnabled = false;
   private static JsonObject configValues = new JsonObject();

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

   /**
    * Persists a runtime change before publishing it in memory. The file is read
    * again before writing so unrelated/unknown config keys are retained.
    */
   public static synchronized boolean setNutritionEnabled(boolean enabled) {
      if (!loaded) {
         load();
      }

      Path path = configPath();
      JsonObject updated;
      try {
         updated = readConfig(path, configValues);
      } catch (IOException | RuntimeException exception) {
         Herbcraft.LOGGER.warn("Could not read config/herbcraft.json; refusing to overwrite it from the in-game config command.", exception);
         return false;
      }

      updated.addProperty(NUTRITION_ENABLED_KEY, enabled);
      if (!writeAtomically(path, updated)) {
         return false;
      }

      configValues = updated;
      nutritionEnabled = enabled;
      Herbcraft.LOGGER.info("Nutrition gameplay is {}.", enabled ? "enabled" : "disabled");
      return true;
   }

   private static synchronized void load() {
      if (loaded) {
         return;
      }

      Path path = configPath();
      JsonObject config;
      try {
         config = readConfig(path, new JsonObject());
         JsonElement configuredValue = config.get(NUTRITION_ENABLED_KEY);
         if (configuredValue != null && configuredValue.isJsonPrimitive()
            && configuredValue.getAsJsonPrimitive().isBoolean()) {
            nutritionEnabled = configuredValue.getAsBoolean();
         } else {
            nutritionEnabled = false;
            config.addProperty(NUTRITION_ENABLED_KEY, false);
            writeAtomically(path, config);
         }
      } catch (IOException | RuntimeException exception) {
         // Keep a malformed file untouched; silently replacing it could destroy
         // other settings added by a future version or another integration.
         nutritionEnabled = false;
         config = new JsonObject();
         Herbcraft.LOGGER.warn("Could not read config/herbcraft.json; nutrition gameplay remains disabled and the file was left untouched.", exception);
      }

      configValues = config;
      loaded = true;
      Herbcraft.LOGGER.info("Nutrition gameplay is {}.", nutritionEnabled ? "enabled" : "disabled");
   }

   private static Path configPath() {
      return FabricLoader.getInstance().getConfigDir().resolve("herbcraft.json");
   }

   private static JsonObject readConfig(Path path, JsonObject fallback) throws IOException {
      if (!Files.exists(path)) {
         return fallback.deepCopy();
      }
      JsonElement root = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8));
      if (!root.isJsonObject()) {
         throw new JsonParseException("Expected a JSON object in herbcraft.json");
      }
      return root.getAsJsonObject();
   }

   /** Writes and flushes a sibling temp file, then replaces the config atomically when supported. */
   private static boolean writeAtomically(Path path, JsonObject config) {
      Path temporary = null;
      try {
         Path parent = path.getParent();
         Files.createDirectories(parent);
         temporary = Files.createTempFile(parent, "herbcraft-", ".json.tmp");
         byte[] contents = GSON.toJson(config).getBytes(StandardCharsets.UTF_8);
         try (FileChannel channel = FileChannel.open(temporary, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
            ByteBuffer buffer = ByteBuffer.wrap(contents);
            while (buffer.hasRemaining()) {
               channel.write(buffer);
            }
            channel.force(true);
         }

         try {
            Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
         }
         return true;
      } catch (IOException | SecurityException exception) {
         Herbcraft.LOGGER.warn("Could not persist config/herbcraft.json; keeping the current runtime setting.", exception);
         return false;
      } finally {
         if (temporary != null) {
            try {
               Files.deleteIfExists(temporary);
            } catch (IOException exception) {
               Herbcraft.LOGGER.warn("Could not remove temporary Herbcraft config file {}.", temporary, exception);
            }
         }
      }
   }
}
