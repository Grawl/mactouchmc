package com.roockydev.mactouchmc.api;

import com.thizzer.jtouchbar.item.TouchBarItem;
import net.minecraft.client.MinecraftClient;

public interface TouchBarWidget {
   String getID();

   TouchBarItem getTouchBarItem();

   void update(MinecraftClient var1);
}
