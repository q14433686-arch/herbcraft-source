package com.herbcraft.nutrition;

import com.herbcraft.HerbcraftConfig;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** In-game, server-authoritative nutrition configuration commands. */
public final class NutritionConfigCommands {
   private NutritionConfigCommands() {
   }

   public static int status(CommandContext<CommandSourceStack> context) {
      boolean enabled = HerbcraftConfig.nutritionEnabled();
      context.getSource().sendSuccess(
         () -> Component.translatable(
            "command.herbcraft.config.nutrition.status",
            Component.translatable(enabled
               ? "command.herbcraft.config.nutrition.enabled_value"
               : "command.herbcraft.config.nutrition.disabled_value")
         ),
         false
      );
      return 1;
   }

   public static int set(CommandContext<CommandSourceStack> context, boolean enabled) {
      boolean wasEnabled = HerbcraftConfig.nutritionEnabled();
      if (!HerbcraftConfig.setNutritionEnabled(enabled)) {
         context.getSource().sendFailure(Component.translatable("command.herbcraft.config.nutrition.save_failed"));
         return 0;
      }

      if (wasEnabled != enabled) {
         for (ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
            NutritionRuntimeService.onConfigChanged(player);
         }
      }

      context.getSource().sendSuccess(
         () -> Component.translatable(enabled
            ? "command.herbcraft.config.nutrition.enabled"
            : "command.herbcraft.config.nutrition.disabled"),
         true
      );
      return 1;
   }
}
