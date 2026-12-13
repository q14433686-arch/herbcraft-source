package com.herbcraft.nutrition.client;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Server-authoritative, visual settings screen for the optional nutrition system. */
public final class NutritionConfigScreen extends Screen {
   private final Screen parent;
   private Button toggleButton;
   private Button refreshButton;
   private boolean waitingForServer;
   private int responseWaitTicks;

   public NutritionConfigScreen(Screen parent) {
      super(Component.translatable("nutrition.herbcraft.config.screen.title"));
      this.parent = parent;
   }

   @Override
   protected void init() {
      int centerX = this.width / 2;
      int buttonWidth = Math.max(1, Math.min(240, this.width - 32));
      int left = centerX - buttonWidth / 2;
      int buttonY = this.height / 2 + 2;

      this.toggleButton = Button.builder(toggleLabel(), button -> this.requestToggle())
         .bounds(left, buttonY, buttonWidth, 24).build();
      this.toggleButton.active = false;
      this.addRenderableWidget(this.toggleButton);

      this.refreshButton = Button.builder(Component.translatable("nutrition.herbcraft.config.refresh"), button -> this.requestRefresh())
         .bounds(left, buttonY + 30, buttonWidth, 20).build();
      this.addRenderableWidget(this.refreshButton);

      this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
         .bounds(left, buttonY + 56, buttonWidth, 20).build());

      this.requestRefresh();
      this.updateWidgets();
   }

   @Override
   public void tick() {
      super.tick();
      if (NutritionConfigClientState.received()) {
         this.waitingForServer = false;
         this.responseWaitTicks = 0;
      } else if (this.waitingForServer && ++this.responseWaitTicks >= 100) {
         this.waitingForServer = false;
      }
      this.updateWidgets();
   }

   @Override
   public void onClose() {
      this.minecraft.gui.setScreen(this.parent);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
      super.extractRenderState(extractor, mouseX, mouseY, partialTick);
      int centerX = this.width / 2;
      int centerY = this.height / 2;
      int maxWidth = Math.max(1, Math.min(this.width - 32, 340));

      drawCentered(extractor, this.title.getVisualOrderText(), centerX, centerY - 74, 0xFFFFFFFF);
      drawCentered(extractor, statusText().getVisualOrderText(), centerX, centerY - 52, statusColor());
      drawCentered(extractor, permissionText().getVisualOrderText(), centerX, centerY - 34, 0xFFCCCCCC);

      Component explanation = Component.translatable("nutrition.herbcraft.config.screen.description");
      List<FormattedCharSequence> lines = this.font.split(explanation, maxWidth);
      int y = centerY - 16;
      for (int i = 0; i < Math.min(lines.size(), 3); i++) {
         drawCentered(extractor, lines.get(i), centerX, y, 0xFFBBBBBB);
         y += 10;
      }
   }

   private void requestRefresh() {
      this.waitingForServer = NutritionConfigClientNetworking.requestState();
      this.responseWaitTicks = 0;
      this.updateWidgets();
   }

   private void requestToggle() {
      if (!NutritionConfigClientState.received() || !NutritionConfigClientState.canConfigure()
          || this.waitingForServer) {
         return;
      }
      this.waitingForServer = NutritionConfigClientNetworking.sendToggle(!NutritionConfigClientState.enabled());
      this.responseWaitTicks = 0;
      this.updateWidgets();
   }

   private void updateWidgets() {
      if (this.toggleButton == null || this.refreshButton == null) {
         return;
      }
      this.toggleButton.setMessage(toggleLabel());
      this.toggleButton.active = !this.waitingForServer
         && NutritionConfigClientState.received()
         && NutritionConfigClientState.canConfigure()
         && NutritionConfigClientNetworking.canTalkToServer();
      this.refreshButton.active = !this.waitingForServer && NutritionConfigClientNetworking.canTalkToServer();
   }

   private Component toggleLabel() {
      if (!NutritionConfigClientNetworking.canTalkToServer()) {
         return Component.translatable("nutrition.herbcraft.config.unavailable_button");
      }
      if (this.waitingForServer || !NutritionConfigClientState.received()) {
         return Component.translatable("nutrition.herbcraft.config.loading");
      }
      return Component.translatable(NutritionConfigClientState.enabled()
         ? "nutrition.herbcraft.config.button.disable" : "nutrition.herbcraft.config.button.enable");
   }

   private Component statusText() {
      if (!NutritionConfigClientNetworking.canTalkToServer()) {
         return Component.translatable("nutrition.herbcraft.config.unavailable");
      }
      if (NutritionConfigClientState.received()) {
         return Component.translatable(NutritionConfigClientState.enabled()
            ? "nutrition.herbcraft.config.status.enabled" : "nutrition.herbcraft.config.status.disabled");
      }
      return Component.translatable(this.waitingForServer
         ? "nutrition.herbcraft.config.loading" : "nutrition.herbcraft.config.no_response");
   }

   private Component permissionText() {
      if (!NutritionConfigClientNetworking.canTalkToServer() || !NutritionConfigClientState.received()) {
         return Component.empty();
      }
      return Component.translatable(NutritionConfigClientState.canConfigure()
         ? "nutrition.herbcraft.config.permission.allowed" : "nutrition.herbcraft.config.permission.denied");
   }

   private int statusColor() {
      if (!NutritionConfigClientNetworking.canTalkToServer() || !NutritionConfigClientState.received()) {
         return 0xFFFFCC66;
      }
      return NutritionConfigClientState.enabled() ? 0xFF75DD8B : 0xFFFFAA77;
   }

   private void drawCentered(GuiGraphicsExtractor extractor, FormattedCharSequence text, int centerX, int y, int color) {
      extractor.text(this.font, text, centerX - this.font.width(text) / 2, y, color);
   }
}
