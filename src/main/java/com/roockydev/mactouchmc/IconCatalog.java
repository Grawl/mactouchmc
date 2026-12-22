package com.roockydev.mactouchmc;

import com.thizzer.jtouchbar.common.Image;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.Level;

/**
 * Resolves custom button icons: built-in {@link Icons} names and the bundled Pixelarticons pack
 * ({@code pixel:<name>}).
 */
public final class IconCatalog {
  public static final String PIXEL_PREFIX = "pixel:";
  public static final String DEFAULT_ICON = "TOGGLE_HUD";
  private static final String PIXEL_INDEX = "/assets/mactouchmc/pixel_icons.txt";
  private static final String ICON_DIRECTORY = "textures/gui/icons/";

  private static List<String> pixelNames;
  private static final Map<String, Image> pixelImages = new HashMap<>();

  private IconCatalog() {}

  /** Names of the bundled pixel icons, without the {@code pixel:} prefix. */
  public static List<String> pixelNames() {
    if (pixelNames == null) {
      pixelNames = loadPixelNames();
    }

    return pixelNames;
  }

  public static List<String> builtinNames() {
    List<String> names = new ArrayList<>();

    for (Icons icon : Icons.values()) {
      names.add(icon.name());
    }

    return names;
  }

  /** Every selectable icon key: built-in names first, then {@code pixel:<name>}. */
  public static List<String> allKeys() {
    List<String> keys = new ArrayList<>(builtinNames());

    for (String name : pixelNames()) {
      keys.add(PIXEL_PREFIX + name);
    }

    return keys;
  }

  public static boolean isIcon(String key) {
    if (key == null || key.isBlank()) {
      return false;
    }

    if (key.startsWith(PIXEL_PREFIX)) {
      return pixelNames().contains(key.substring(PIXEL_PREFIX.length()));
    }

    try {
      Icons.valueOf(key);
      return true;
    } catch (IllegalArgumentException error) {
      return false;
    }
  }

  public static String normalize(String key) {
    return isIcon(key) ? key : DEFAULT_ICON;
  }

  /** Short label for the editor: the pixel icon name, or the built-in name. */
  public static String displayName(String key) {
    return key.startsWith(PIXEL_PREFIX) ? key.substring(PIXEL_PREFIX.length()) : key;
  }

  /** Touch Bar image for a button icon: 32 px content inside the 44 px button canvas. */
  public static Image image(String key) {
    String normalized = normalize(key);
    if (normalized.startsWith(PIXEL_PREFIX)) {
      String name = normalized.substring(PIXEL_PREFIX.length());
      Image cached = pixelImages.get(name);
      if (cached != null) {
        return cached;
      }

      String path = "/assets/mactouchmc/" + texturePath(normalized);
      try (InputStream stream = IconCatalog.class.getResourceAsStream(path)) {
        if (stream == null) {
          Logger.log(Level.ERROR, "Stream null for " + path);
          return Icons.valueOf(DEFAULT_ICON).getIcon();
        }

        Image image = Icons.scaleIcon(stream);
        pixelImages.put(name, image);
        return image;
      } catch (IOException error) {
        Logger.log(Level.ERROR, "Unable to load pixel icon " + name + ".", error);
        return Icons.valueOf(DEFAULT_ICON).getIcon();
      }
    }

    return Icons.valueOf(normalized).getIcon();
  }

  /** Texture identifier for drawing the icon on a Minecraft screen. */
  public static Identifier texture(String key) {
    return Identifier.of("mactouchmc", texturePath(normalize(key)));
  }

  /**
   * Pixel size of the icon texture: 24 for Pixelarticons and CUSTOM_BUTTONS, 16 for the other
   * built-ins.
   */
  public static int textureSize(String key) {
    String normalized = normalize(key);
    if (normalized.startsWith(PIXEL_PREFIX) || "CUSTOM_BUTTONS".equals(normalized)) {
      return 24;
    }

    return 16;
  }

  /**
   * Draws the whole icon at {@code size}x{@code size} screen pixels, scaling the texture without
   * cropping.
   */
  public static void draw(DrawContext context, String key, int x, int y, int size) {
    String normalized = normalize(key);
    int source = textureSize(normalized);
    context.drawTexture(
        RenderPipelines.GUI_TEXTURED,
        texture(normalized),
        x,
        y,
        0.0F,
        0.0F,
        size,
        size,
        source,
        source,
        source,
        source);
  }

  private static String texturePath(String key) {
    if (key.startsWith(PIXEL_PREFIX)) {
      return ICON_DIRECTORY + "pixel/" + key.substring(PIXEL_PREFIX.length()) + ".png";
    }

    return ICON_DIRECTORY + key.toLowerCase(Locale.ROOT) + ".png";
  }

  private static List<String> loadPixelNames() {
    InputStream stream = IconCatalog.class.getResourceAsStream(PIXEL_INDEX);
    if (stream == null) {
      Logger.log(Level.ERROR, "Missing pixel icon index " + PIXEL_INDEX);
      return Collections.emptyList();
    }

    List<String> names = new ArrayList<>();
    try (BufferedReader reader =
        new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
      String line;
      while ((line = reader.readLine()) != null) {
        String name = line.trim();
        if (!name.isEmpty()) {
          names.add(name);
        }
      }
    } catch (IOException error) {
      Logger.log(Level.ERROR, "Unable to read pixel icon index.", error);
    }

    return Collections.unmodifiableList(names);
  }
}
