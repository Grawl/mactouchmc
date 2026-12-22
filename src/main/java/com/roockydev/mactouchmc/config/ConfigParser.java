package com.roockydev.mactouchmc.config;

import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.Lang;
import com.thizzer.jtouchbar.common.Color;
import java.util.Locale;

/** Parses and serialises the raw {@code Name,Icon,Color,Type[,keyId]} button definitions. */
public final class ConfigParser {
  private ConfigParser() {}

  public static TouchBarButtonConfig parse(String definition) {
    TouchBarButtonConfig config = new TouchBarButtonConfig();
    if (definition == null || definition.isBlank()) {
      config.name = Lang.tr("mactouchmc.button.default_name");
      return config;
    }

    try {
      String[] parts = definition.split(",", -1);
      int iconIndex = findIconAndColor(parts);
      int nameEnd;
      if (iconIndex >= 0) {
        config.icon = IconCatalog.normalize(parts[iconIndex]);
        config.color = normalizeColor(parts[iconIndex + 1]);
        nameEnd = iconIndex;
        parseSuffix(config, parts, iconIndex + 2);
      } else {
        nameEnd = parseWithoutIconAndColor(config, parts);
      }

      config.icon = IconCatalog.normalize(config.icon);
      config.color = normalizeColor(config.color);
      String name = joinName(parts, nameEnd);
      config.name = name.isEmpty() ? Lang.tr("mactouchmc.button.default_name") : name;
    } catch (RuntimeException error) {
      System.err.println("Failed to parse button definition: " + definition);
    }

    return config;
  }

  /** Index of the rightmost icon+colour pair; anything after it is a type, key id or ignored tail. */
  private static int findIconAndColor(String[] parts) {
    for (int index = parts.length - 2; index >= 0; index--) {
      if (isIcon(parts[index]) && parseColor(parts[index + 1]) != null) {
        return index;
      }
    }

    return -1;
  }

  /** Reads type and key id from the tokens after icon+colour; unknown tokens are dropped as a broken tail. */
  private static void parseSuffix(TouchBarButtonConfig config, String[] parts, int start) {
    boolean hasType = false;
    for (int index = start; index < parts.length; index++) {
      String token = parts[index].trim();
      if (!hasType && isActionType(token)) {
        config.type = actionType(token);
        hasType = true;
      } else if (config.keyId == -1 && isInteger(token)) {
        applyKeyId(config, token);
      }
    }
  }

  /** Fallback for definitions without a valid icon+colour pair: icon only, colour only or type/key id only. */
  private static int parseWithoutIconAndColor(TouchBarButtonConfig config, String[] parts) {
    int end = parts.length;
    if (end >= 2 && isInteger(parts[end - 1]) && isActionType(parts[end - 2])) {
      applyKeyId(config, parts[end - 1]);
      end--;
    }

    if (end >= 2 && isActionType(parts[end - 1])) {
      config.type = actionType(parts[end - 1]);
      end--;
    } else if (end >= 3 && isActionType(parts[end - 2])) {
      config.type = actionType(parts[end - 2]);
      end -= 2;
    }

    if (end >= 3 && isIcon(parts[end - 2])) {
      config.icon = IconCatalog.normalize(parts[end - 2]);
      config.color = normalizeColor(parts[end - 1]);
      end -= 2;
    } else if (end >= 2 && isIcon(parts[end - 1])) {
      config.icon = IconCatalog.normalize(parts[end - 1]);
      end--;
    } else if (end >= 2 && parseColor(parts[end - 1]) != null) {
      config.color = normalizeColor(parts[end - 1]);
      end--;
      if (end >= 2 && isIcon(parts[end - 1])) {
        config.icon = IconCatalog.normalize(parts[end - 1]);
        end--;
      }
    }

    return end;
  }

  private static void applyKeyId(TouchBarButtonConfig config, String value) {
    int keyId = Integer.parseInt(value.trim());
    if (keyId >= 0 && keyId <= TouchBarButtonConfig.MAX_KEY_ID) {
      config.keyId = keyId;
    }
  }

  private static TouchBarButtonConfig.ActionType actionType(String value) {
    return TouchBarButtonConfig.ActionType.valueOf(value.trim().toUpperCase(Locale.ROOT));
  }

  private static boolean isActionType(String value) {
    String candidate = value.trim().toUpperCase(Locale.ROOT);
    return candidate.equals(TouchBarButtonConfig.ActionType.PRESS.name())
        || candidate.equals(TouchBarButtonConfig.ActionType.TOGGLE.name());
  }

  private static boolean isIcon(String value) {
    return IconCatalog.isIcon(value);
  }

  private static String joinName(String[] parts, int count) {
    StringBuilder name = new StringBuilder();
    for (int partIndex = 0; partIndex < count; partIndex++) {
      String part = parts[partIndex].trim();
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

  /** Parses an RGB hex color such as FF0000, #FF0000 or 0xFF0000; returns null when the value is not a color. */
  public static Color parseColor(String value) {
    String hex = bareHex(value);
    if (hex == null) {
      return null;
    }

    int rgb = Integer.parseInt(hex, 16);
    return new Color(
        ((rgb >> 16) & 0xFF) / 255.0F, ((rgb >> 8) & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F);
  }

  /** Strips an optional # or 0x prefix and returns the six RGB digits, or null when the value is not a colour. */
  private static String bareHex(String value) {
    if (value == null) {
      return null;
    }

    String hex = value.trim();
    if (hex.startsWith("#")) {
      hex = hex.substring(1);
    } else if (hex.startsWith("0x") || hex.startsWith("0X")) {
      hex = hex.substring(2);
    }

    return hex.matches("[0-9a-fA-F]{6}") ? hex : null;
  }

  /** Opaque ARGB colour for a hex value, or opaque white when the value is not a colour. */
  public static int colorArgb(String value) {
    String hex = bareHex(value);
    return 0xFF000000 | (hex == null ? 0xFFFFFF : Integer.parseInt(hex, 16));
  }

  /** ARGB colour of auto-contrast text for a bezel colour. */
  public static int contrastArgb(String value) {
    return IconCatalog.contrastArgb(colorArgb(value) & 0xFFFFFF);
  }

  /** True when a bezel colour is bright enough to need dark text and icons. */
  public static boolean isLightColor(String value) {
    String hex = bareHex(value);
    return hex != null && IconCatalog.needsDarkForeground(Integer.parseInt(hex, 16));
  }

  /** Returns a bare uppercase six-digit RGB colour, or FFFFFF when the value is not a colour. */
  public static String normalizeColor(String value) {
    String hex = bareHex(value);
    return hex == null ? "FFFFFF" : hex.toUpperCase(Locale.ROOT);
  }

  public static String serialize(TouchBarButtonConfig config) {
    return String.format(
        "%s,%s,%s,%s,%d", config.name, config.icon, config.color, config.type.name(), config.keyId);
  }
}
