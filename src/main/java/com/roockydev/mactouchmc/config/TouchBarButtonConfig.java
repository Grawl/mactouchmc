package com.roockydev.mactouchmc.config;

public class TouchBarButtonConfig {
  public static final int MAX_KEY_ID = 12;

  /** GLFW key code of F13; custom buttons press F13..F25. */
  public static final int VIRTUAL_KEY_BASE = 302;

  public String name = "";
  public String icon = "lucide:eye";
  public String color = "FFFFFF";
  public int keyId = -1;
  public TouchBarButtonConfig.ActionType type = TouchBarButtonConfig.ActionType.PRESS;

  /** GLFW key code pressed by a custom button: keyId 0 is F13 (302), keyId 12 is F25 (314). */
  public static int virtualKeyCode(int keyId) {
    return VIRTUAL_KEY_BASE + keyId;
  }

  public static enum ActionType {
    PRESS,
    TOGGLE;
  }
}
