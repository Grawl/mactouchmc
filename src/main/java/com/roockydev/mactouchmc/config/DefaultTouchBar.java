package com.roockydev.mactouchmc.config;

import java.util.ArrayList;
import java.util.List;

/** The bar shown by default in game, in the pause menu and on other mods' screens. */
public enum DefaultTouchBar {
  CUSTOM("custom", "mactouchmc.settings.default_bar.custom"),
  HOTBAR("hotbar", "mactouchmc.settings.default_bar.hotbar"),
  DEBUG("debug", "mactouchmc.settings.default_bar.debug"),
  ACTIONS("actions", "mactouchmc.settings.default_bar.actions");

  private final String id;
  private final String labelKey;

  DefaultTouchBar(String id, String labelKey) {
    this.id = id;
    this.labelKey = labelKey;
  }

  public String id() {
    return this.id;
  }

  public String labelKey() {
    return this.labelKey;
  }

  public static DefaultTouchBar byId(String id) {
    for (DefaultTouchBar bar : values()) {
      if (bar.id.equals(id)) {
        return bar;
      }
    }

    return null;
  }

  /** Known mode or the in-game hotbar bar for unknown and missing values. */
  public static DefaultTouchBar normalize(String id) {
    DefaultTouchBar bar = byId(id);
    return bar == null ? HOTBAR : bar;
  }

  public static List<String> ids() {
    List<String> ids = new ArrayList<>();
    for (DefaultTouchBar bar : values()) {
      ids.add(bar.id);
    }

    return ids;
  }
}
