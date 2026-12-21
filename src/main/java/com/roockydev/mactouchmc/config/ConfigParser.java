package com.roockydev.mactouchmc.config;

import com.roockydev.mactouchmc.Icons;
import com.thizzer.jtouchbar.common.Color;
import java.util.Locale;

public class ConfigParser {
   /** Parses a single button definition: Name,Icon,Color,Type[,keyId]. Commas inside the name are joined back together. */
   public static TouchBarButtonConfig parse(String definition) {
      TouchBarButtonConfig config = new TouchBarButtonConfig();

      try {
         String[] parts = definition.split(",", -1);
         int end = parts.length;

         if (end >= 2 && isInteger(parts[end - 1]) && isActionType(parts[end - 2])) {
            int keyId = Integer.parseInt(parts[end - 1].trim());
            if (keyId >= 0 && keyId <= TouchBarButtonConfig.MAX_KEY_ID) {
               config.keyId = keyId;
            }

            end--;
         }

         if (end >= 2 && isActionType(parts[end - 1])) {
            config.type = TouchBarButtonConfig.ActionType.valueOf(parts[end - 1].trim().toUpperCase(Locale.ROOT));
            end--;
         }

         if (end >= 3 && isIcon(parts[end - 2])) {
            config.icon = parts[end - 2].trim();
            config.color = parts[end - 1].trim();
            end -= 2;
         } else {
            if (end >= 2 && parseColor(parts[end - 1]) != null) {
               config.color = parts[end - 1].trim();
               end--;
            }

            if (end >= 2) {
               if (!parts[end - 1].isBlank()) {
                  config.icon = parts[end - 1].trim();
               }

               end--;
            }
         }

         String name = joinName(parts, end);
         if (!name.isEmpty()) {
            config.name = name;
         }
      } catch (Exception error) {
         System.err.println("Failed to parse button definition: " + definition);
      }

      return config;
   }

   private static String joinName(String[] parts, int count) {
      StringBuilder name = new StringBuilder();

      for (int i = 0; i < count; i++) {
         String part = parts[i].trim();
         if (!part.isEmpty()) {
            if (name.length() > 0) {
               name.append(", ");
            }

            name.append(part);
         }
      }

      return name.toString();
   }

   private static boolean isInteger(String value) {
      try {
         Integer.parseInt(value.trim());
         return true;
      } catch (NumberFormatException error) {
         return false;
      }
   }

   private static boolean isActionType(String value) {
      String candidate = value.trim().toUpperCase(Locale.ROOT);
      return candidate.equals(TouchBarButtonConfig.ActionType.PRESS.name()) || candidate.equals(TouchBarButtonConfig.ActionType.TOGGLE.name());
   }

   private static boolean isIcon(String value) {
      try {
         Icons.valueOf(value.trim().toUpperCase(Locale.ROOT));
         return true;
      } catch (IllegalArgumentException error) {
         return false;
      }
   }

   /** Parses an RGB hex color such as FF0000, #FF0000 or 0xFF0000; returns null when the value is not a color. */
   public static Color parseColor(String value) {
      if (value == null) {
         return null;
      }

      String hex = value.trim();
      if (hex.startsWith("#")) {
         hex = hex.substring(1);
      } else if (hex.startsWith("0x") || hex.startsWith("0X")) {
         hex = hex.substring(2);
      }

      if (!hex.matches("[0-9a-fA-F]{6}")) {
         return null;
      }

      int rgb = Integer.parseInt(hex, 16);
      return new Color(((rgb >> 16) & 0xFF) / 255.0F, ((rgb >> 8) & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F);
   }

   public static String serialize(TouchBarButtonConfig config) {
      return String.format("%s,%s,%s,%s,%d", config.name, config.icon, config.color, config.type.name(), config.keyId);
   }
}
