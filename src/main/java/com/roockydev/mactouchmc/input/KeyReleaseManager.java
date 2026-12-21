package com.roockydev.mactouchmc.input;

import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class KeyReleaseManager {
   private static final Map<Integer, Integer> keysToRelease = new ConcurrentHashMap<>();

   public static void scheduleRelease(int outputKeyCode, int ticks) {
      keysToRelease.put(outputKeyCode, ticks);
   }

   public static void tick() {
      if (!keysToRelease.isEmpty()) {
         Iterator<Entry<Integer, Integer>> iterator = keysToRelease.entrySet().iterator();

         while (iterator.hasNext()) {
            Entry<Integer, Integer> entry = iterator.next();
            int key = entry.getKey();
            int ticks = entry.getValue();
            if (ticks <= 0) {
               releaseKey(key);
               iterator.remove();
            } else {
               entry.setValue(ticks - 1);
            }
         }
      }
   }

   private static void releaseKey(int keyCode) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client != null && client.getWindow() != null && client.keyboard != null) {
         long window = client.getWindow().getHandle();
         int scancode = GLFW.glfwGetKeyScancode(keyCode);
         client.execute(() -> {
            if (client.keyboard != null) {
               VirtualInputHandler.sendKey(window, 0, keyCode, scancode);
            }
         });
      }
   }
}
