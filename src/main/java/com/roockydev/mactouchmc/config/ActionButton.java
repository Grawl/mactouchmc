package com.roockydev.mactouchmc.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Built-in Touch Bar action buttons in the popovers; each one can be toggled in the action settings. */
public enum ActionButton {
  HUD("hud", "pixel:eye", "mactouchmc.action.hud", Group.QUICK),
  SCREENSHOT("screenshot", "pixel:camera", "mactouchmc.action.screenshot", Group.QUICK),
  COPY_LOCATION("copy_location", "pixel:map-pin", "mactouchmc.action.copy_location", Group.QUICK),
  CLEAR_CHAT("clear_chat", "pixel:trash", "mactouchmc.action.clear_chat", Group.QUICK),
  RENDER_DISTANCE(
      "render_distance", "pixel:expand", "mactouchmc.action.render_distance", Group.QUICK),
  ADVANCED_TOOLTIPS(
      "advanced_tooltips", "pixel:info-box", "mactouchmc.action.advanced_tooltips", Group.QUICK),
  AUTO_PAUSE("auto_pause", "pixel:pause", "mactouchmc.action.auto_pause", Group.QUICK),
  CYCLE_GAMEMODE(
      "cycle_gamemode", "pixel:shuffle", "mactouchmc.action.cycle_gamemode", Group.QUICK),
  RELOAD_CHUNKS("reload_chunks", "pixel:reload", "mactouchmc.action.reload_chunks", Group.DEBUG),
  SHOW_HITBOXES("show_hitboxes", "pixel:frame", "mactouchmc.action.show_hitboxes", Group.DEBUG),
  SHOW_CHUNK_BOUNDARIES(
      "show_chunk_boundaries",
      "pixel:grid-2x2-2",
      "mactouchmc.action.show_chunk_boundaries",
      Group.DEBUG),
  COPY_DATA("copy_data", "pixel:copy", "mactouchmc.action.copy_data", Group.DEBUG),
  RELOAD_RESOURCE_PACKS(
      "reload_resource_packs",
      "pixel:image",
      "mactouchmc.action.reload_resource_packs",
      Group.DEBUG),
  PAUSE_WITHOUT_PAUSE_MENU(
      "pause_without_pause_menu",
      "pixel:menu",
      "mactouchmc.action.pause_without_pause_menu",
      Group.DEBUG);

  public enum Group {
    QUICK,
    DEBUG
  }

  private final String id;
  private final String icon;
  private final String labelKey;
  private final Group group;

  ActionButton(String id, String icon, String labelKey, Group group) {
    this.id = id;
    this.icon = icon;
    this.labelKey = labelKey;
    this.group = group;
  }

  public String id() {
    return this.id;
  }

  /** Raw pack icon key; consumers normalize it, and the tests verify that it is a bundled icon. */
  public String icon() {
    return this.icon;
  }

  public String labelKey() {
    return this.labelKey;
  }

  public String descriptionKey() {
    return this.labelKey + ".description";
  }

  public Group group() {
    return this.group;
  }

  public boolean isEnabled() {
    return ModConfig.isActionEnabled(this.id);
  }

  public static List<ActionButton> inGroup(Group group) {
    List<ActionButton> buttons = new ArrayList<>();
    for (ActionButton button : values()) {
      if (button.group == group) {
        buttons.add(button);
      }
    }

    return buttons;
  }

  /** Enabled buttons of a popover group in catalog order. */
  public static List<ActionButton> enabled(Group group) {
    return enabled(group, ModConfig.getInstance().disabledActionButtons);
  }

  /** Buttons of a group that are not in the disabled list, in catalog order. */
  public static List<ActionButton> enabled(Group group, Collection<String> disabledIds) {
    List<ActionButton> buttons = new ArrayList<>();
    for (ActionButton button : inGroup(group)) {
      if (disabledIds == null || !disabledIds.contains(button.id)) {
        buttons.add(button);
      }
    }

    return buttons;
  }
}
