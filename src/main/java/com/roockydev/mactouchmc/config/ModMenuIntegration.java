package com.roockydev.mactouchmc.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;

public class ModMenuIntegration implements ModMenuApi {
  private static final boolean HAS_YACL =
      FabricLoader.getInstance().isModLoaded("yet_another_config_lib_v3");

  public ConfigScreenFactory<?> getModConfigScreenFactory() {
    return HAS_YACL ? MacTouchMCConfigScreen::create : parent -> parent;
  }
}
