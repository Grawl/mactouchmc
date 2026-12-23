package com.roockydev.mactouchmc;

import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;

public enum Screens {
  TITLE_SCREEN(TitleScreen.class),
  SELECT_WORLD(SelectWorldScreen.class),
  CREATE_NEW_WORLD(CreateWorldScreen.class),
  PLAY_MULTIPLAYER(MultiplayerScreen.class),
  OPTIONS(OptionsScreen.class),
  GAME_MENU(GameMenuScreen.class),
  INGAME(null);

  private final Class<? extends Screen> screenClass;

  private Screens(Class<? extends Screen> screenClass) {
    this.screenClass = screenClass;
  }

  /** Recognizes the vanilla menu screens listed above; null for other screens and INGAME when no screen is open. */
  public static Screens of(Screen current) {
    if (current == null) {
      return INGAME;
    }

    for (Screens s : values()) {
      if (s.screenClass != null && s.screenClass.isInstance(current)) {
        return s;
      }
    }

    return null;
  }
}
