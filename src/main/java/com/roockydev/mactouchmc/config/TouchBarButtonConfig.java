package com.roockydev.mactouchmc.config;

public class TouchBarButtonConfig {
  public static final int MAX_KEY_ID = 12;
  public String name = "";
  public String icon = "TOGGLE_HUD";
  public String color = "FFFFFF";
  public int keyId = -1;
  public TouchBarButtonConfig.ActionType type = TouchBarButtonConfig.ActionType.PRESS;

  public static enum ActionType {
    PRESS,
    TOGGLE;
  }
}
