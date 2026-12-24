package com.roockydev.mactouchmc.input;

import com.roockydev.mactouchmc.Logger;
import com.roockydev.mactouchmc.config.TouchBarButtonConfig;
import com.roockydev.mactouchmc.mixin.KeyboardInvoker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import org.apache.logging.log4j.Level;
import org.lwjgl.glfw.GLFW;

public class VirtualInputHandler {
  public static void handleButtonPress(int buttonIndex, boolean isdown) {
    MinecraftClient client = MinecraftClient.getInstance();
    if (client == null || client.getWindow() == null || client.keyboard == null) {
      return;
    }

    if (buttonIndex < 0 || buttonIndex > TouchBarButtonConfig.MAX_KEY_ID) {
      return;
    }

    int keyCode = TouchBarButtonConfig.virtualKeyCode(buttonIndex);
    int action = isdown ? GLFW.GLFW_PRESS : GLFW.GLFW_RELEASE;
    long window = client.getWindow().getHandle();
    int scancode = GLFW.glfwGetKeyScancode(keyCode);
    sendKey(window, action, keyCode, scancode);
    if (action == GLFW.GLFW_PRESS) {
      KeyReleaseManager.scheduleRelease(keyCode, 2);
    }
  }

  static void sendKey(long window, int action, int keyCode, int scancode) {
    MinecraftClient client = MinecraftClient.getInstance();
    if (client == null || client.keyboard == null) {
      return;
    }

    try {
      ((KeyboardInvoker) client.keyboard)
          .invokeOnKey(window, action, new KeyInput(keyCode, scancode, 0));
    } catch (RuntimeException error) {
      Logger.log(Level.ERROR, "Unable to press virtual key " + keyCode + ": " + error.getMessage());
    }
  }
}
