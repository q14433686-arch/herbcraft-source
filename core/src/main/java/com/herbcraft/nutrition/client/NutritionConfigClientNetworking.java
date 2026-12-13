package com.herbcraft.nutrition.client;

import com.herbcraft.nutrition.NutritionConfigRequestPayload;
import com.herbcraft.nutrition.NutritionConfigSyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Client-only networking helpers for the nutrition settings screen. */
public final class NutritionConfigClientNetworking {
   private NutritionConfigClientNetworking() {
   }

   public static void registerReceiver() {
      ClientPlayNetworking.registerGlobalReceiver(NutritionConfigSyncPayload.TYPE, (payload, context) ->
         NutritionConfigClientState.update(payload.enabled(), payload.canConfigure()));
   }

   public static boolean canTalkToServer() {
      return ClientPlayNetworking.canSend(NutritionConfigRequestPayload.TYPE);
   }

   public static boolean requestState() {
      if (!canTalkToServer()) {
         return false;
      }
      NutritionConfigClientState.reset();
      ClientPlayNetworking.send(NutritionConfigRequestPayload.query());
      return true;
   }

   public static boolean sendToggle(boolean enabled) {
      if (!canTalkToServer()) {
         return false;
      }
      NutritionConfigClientState.reset();
      ClientPlayNetworking.send(NutritionConfigRequestPayload.set(enabled));
      return true;
   }
}
