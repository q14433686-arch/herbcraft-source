package com.herbcraft.nutrition;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server's authoritative nutrition setting, with the client's permission state. */
public record NutritionConfigSyncPayload(boolean enabled, boolean canConfigure) implements CustomPacketPayload {
   public static final Type<NutritionConfigSyncPayload> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath("herbcraft", "nutrition_config_sync"));
   public static final StreamCodec<RegistryFriendlyByteBuf, NutritionConfigSyncPayload> STREAM_CODEC =
      CustomPacketPayload.codec(NutritionConfigSyncPayload::write, NutritionConfigSyncPayload::read);

   public Type<NutritionConfigSyncPayload> type() {
      return TYPE;
   }

   private void write(RegistryFriendlyByteBuf buf) {
      buf.writeBoolean(enabled);
      buf.writeBoolean(canConfigure);
   }

   private static NutritionConfigSyncPayload read(RegistryFriendlyByteBuf buf) {
      return new NutritionConfigSyncPayload(buf.readBoolean(), buf.readBoolean());
   }
}
