package com.herbcraft.nutrition.client;

/** Last server response shown by the optional nutrition configuration screen. */
public final class NutritionConfigClientState {
   private static volatile boolean enabled;
   private static volatile boolean canConfigure;
   private static volatile boolean received;

   private NutritionConfigClientState() {
   }

   public static void update(boolean enabled, boolean canConfigure) {
      NutritionConfigClientState.enabled = enabled;
      NutritionConfigClientState.canConfigure = canConfigure;
      received = true;
   }

   public static void reset() {
      received = false;
      canConfigure = false;
   }

   public static boolean enabled() {
      return enabled;
   }

   public static boolean canConfigure() {
      return canConfigure;
   }

   public static boolean received() {
      return received;
   }
}
