package com.herbcraft.nutrition;

import com.herbcraft.HerbcraftConfig;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Server-side networking for the client-facing nutrition settings screen. */
public final class NutritionConfigNetworking {
   private NutritionConfigNetworking() {
   }

   public static void registerServerReceiver() {
      ServerPlayNetworking.registerGlobalReceiver(NutritionConfigRequestPayload.TYPE, (payload, context) -> {
         ServerPlayer player = context.player();
         if (!payload.update()) {
            sendState(player);
            return;
         }

         if (!NutritionConfigCommands.mayConfigure(player)) {
            player.sendSystemMessage(Component.translatable("nutrition.herbcraft.config.permission_denied"));
            sendState(player);
            return;
         }

         boolean changed = payload.enabled() != HerbcraftConfig.nutritionEnabled();
         if (!NutritionConfigCommands.applySetting(context.server(), payload.enabled())) {
            player.sendSystemMessage(Component.translatable("nutrition.herbcraft.config.save_failed"));
            sendState(player);
            return;
         }

         if (changed) {
            player.sendSystemMessage(Component.translatable(
               payload.enabled() ? "nutrition.herbcraft.config.enabled" : "nutrition.herbcraft.config.disabled"));
         } else {
            sendState(player);
         }
      });
   }

   public static void sendState(ServerPlayer player) {
      ServerPlayNetworking.send(player, new NutritionConfigSyncPayload(
         HerbcraftConfig.nutritionEnabled(), NutritionConfigCommands.mayConfigure(player)));
   }

   public static void broadcastState(MinecraftServer server) {
      for (ServerPlayer player : server.getPlayerList().getPlayers()) {
         sendState(player);
      }
   }
}
