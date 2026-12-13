package com.herbcraft.nutrition;

import com.herbcraft.HerbcraftConfig;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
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
      if (!applySetting(context.getSource().getServer(), enabled)) {
         context.getSource().sendFailure(Component.translatable("command.herbcraft.config.nutrition.save_failed"));
         return 0;
      }

      context.getSource().sendSuccess(
         () -> Component.translatable(enabled
            ? "command.herbcraft.config.nutrition.enabled"
            : "command.herbcraft.config.nutrition.disabled"),
         true
      );
      return 1;
   }

   /** Persists a setting change, refreshes every online player, and broadcasts the authoritative state. */
   public static boolean applySetting(MinecraftServer server, boolean enabled) {
      boolean changed = HerbcraftConfig.nutritionEnabled() != enabled;
      if (!HerbcraftConfig.setNutritionEnabled(enabled)) {
         return false;
      }

      if (changed) {
         for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            NutritionRuntimeService.onConfigChanged(player);
         }
         NutritionConfigNetworking.broadcastState(server);
      }
      return true;
   }

   /** Uses the same permission predicate as the in-game configuration command. */
   public static boolean mayConfigure(ServerPlayer player) {
      return net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.Commands.LEVEL_GAMEMASTERS)
         .test(player.createCommandSourceStack());
   }
}
