package com.roockydev.mactouchmc;

import net.minecraft.text.Text;

/** Resolves translation keys to plain strings for the jTouchBar API and log messages. */
public final class Lang {
   private Lang() {
   }

   public static String tr(String key, Object... args) {
      return Text.translatable(key, args).getString();
   }

   /** True once the game has loaded its language resources and mod translations resolve. */
   public static boolean isReady() {
      return !"mactouchmc.menu.title".equals(tr("mactouchmc.menu.title"));
   }
}
