package com.roockydev.mactouchmc.api;

import com.thizzer.jtouchbar.JTouchBar;
import net.minecraft.client.MinecraftClient;

public interface TouchBarLayout {
   JTouchBar getTouchBar();

   default void update(MinecraftClient client) {
   }
}
