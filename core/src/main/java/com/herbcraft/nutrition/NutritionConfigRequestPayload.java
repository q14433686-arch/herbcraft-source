package com.herbcraft.nutrition;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client request to query or change the server-authoritative nutrition setting. */
public record NutritionConfigRequestPayload(boolean update, boolean enabled) implements CustomPacketPayload {
   public static final Type<NutritionConfigRequestPayload> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath("herbcraft", "nutrition_config_request"));
   public static final StreamCodec<RegistryFriendlyByteBuf, NutritionConfigRequestPayload> STREAM_CODEC =
      CustomPacketPayload.codec(NutritionConfigRequestPayload::write, NutritionConfigRequestPayload::read);

   public Type<NutritionConfigRequestPayload> type() {
      return TYPE;
   }

   public static NutritionConfigRequestPayload query() {
      return new NutritionConfigRequestPayload(false, false);
   }

   public static NutritionConfigRequestPayload set(boolean enabled) {
      return new NutritionConfigRequestPayload(true, enabled);
   }

   private void write(RegistryFriendlyByteBuf buf) {
      buf.writeBoolean(update);
      buf.writeBoolean(enabled);
   }

   private static NutritionConfigRequestPayload read(RegistryFriendlyByteBuf buf) {
      return new NutritionConfigRequestPayload(buf.readBoolean(), buf.readBoolean());
   }
}
