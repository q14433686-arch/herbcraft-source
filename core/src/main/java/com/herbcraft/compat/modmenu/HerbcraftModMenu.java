package com.herbcraft.compat.modmenu;

import com.herbcraft.nutrition.client.NutritionConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Registers Herbcraft's server-authoritative settings screen in Mod Menu. */
public final class HerbcraftModMenu implements ModMenuApi {
   @Override
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return NutritionConfigScreen::new;
   }
}
