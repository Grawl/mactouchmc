package com.roockydev.mactouchmc.config;

import net.minecraft.client.gui.screen.Screen;

/** Settings page for the quick actions in the sliders popover. */
public class ActionSettingsScreen extends ActionGroupScreen {
  public ActionSettingsScreen(Screen parent) {
    super(parent, ActionButton.Group.QUICK);
  }
}
