package com.roockydev.mactouchmc.config;

import net.minecraft.client.gui.screen.Screen;

/** Settings page for the debug actions in the bug popover. */
public class DebugSettingsScreen extends ActionGroupScreen {
  public DebugSettingsScreen(Screen parent) {
    super(parent, ActionButton.Group.DEBUG);
  }
}
