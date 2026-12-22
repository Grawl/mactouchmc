package com.roockydev.mactouchmc.config;

import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.Lang;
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
        config.type =
            TouchBarButtonConfig.ActionType.valueOf(parts[end - 1].trim().toUpperCase(Locale.ROOT));
        end--;
      } else if (end >= 3 && isActionType(parts[end - 2])) {
        // A valid type followed by a non-numeric token: keep the type and drop the broken keyId.
        config.type =
            TouchBarButtonConfig.ActionType.valueOf(parts[end - 2].trim().toUpperCase(Locale.ROOT));
        end -= 2;
      }

      if (end >= 5
          && isInteger(parts[end - 1])
          && isIcon(parts[end - 4])
          && parseColor(parts[end - 3]) != null) {
        // A broken type between icon+colour and the numeric keyId: keep icon, colour and the keyId.
        config.icon = IconCatalog.normalize(parts[end - 4]);
        config.color = normalizeColor(parts[end - 3]);
        int keyId = Integer.parseInt(parts[end - 1].trim());
        if (keyId >= 0 && keyId <= TouchBarButtonConfig.MAX_KEY_ID) {
          config.keyId = keyId;
        }

        end -= 4;
      } else if (end >= 3 && isIcon(parts[end - 2])) {
        config.icon = IconCatalog.normalize(parts[end - 2]);
        config.color = normalizeColor(parts[end - 1]);
        end -= 2;
      } else if (end >= 4 && isIcon(parts[end - 3]) && parseColor(parts[end - 2]) != null) {
        // A broken type after icon and colour: keep icon and colour, keep PRESS and drop the tail.
        config.icon = IconCatalog.normalize(parts[end - 3]);
        config.color = normalizeColor(parts[end - 2]);
        end -= 3;
      } else {
        if (end >= 2 && parseColor(parts[end - 1]) != null) {
          config.color = normalizeColor(parts[end - 1]);
          end--;
        }

        if (end >= 2) {
          if (!parts[end - 1].isBlank()) {
            config.icon = parts[end - 1].trim();
          }

          end--;
        }
      }

      config.icon = IconCatalog.normalize(config.icon);
      config.color = normalizeColor(config.color);
      String name = joinName(parts, end);
      if (!name.isEmpty()) {
        config.name = name;
      } else {
        config.name = Lang.tr("mactouchmc.button.default_name");
      }
    } catch (Exception error) {
      System.err.println("Failed to parse button definition: " + definition);
    }

    return config;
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

  private static boolean isActionType(String value) {
    String candidate = value.trim().toUpperCase(Locale.ROOT);
    return candidate.equals(TouchBarButtonConfig.ActionType.PRESS.name())
        || candidate.equals(TouchBarButtonConfig.ActionType.TOGGLE.name());
  }

  private static boolean isIcon(String value) {
    return IconCatalog.isIcon(value);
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
