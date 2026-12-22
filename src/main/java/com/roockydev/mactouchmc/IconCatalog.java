package com.roockydev.mactouchmc;

import com.thizzer.jtouchbar.common.Color;
import com.thizzer.jtouchbar.common.Image;
import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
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
import javax.imageio.ImageIO;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.Level;

/** Single source of icons: the bundled Pixelarticons pack, legacy config aliases and contrast helpers. */
public final class IconCatalog {
  public static final String PIXEL_PREFIX = "pixel:";
  public static final String DEFAULT_ICON = "pixel:eye";
  public static final Color DARK_FOREGROUND =
      new Color(18.0F / 255.0F, 18.0F / 255.0F, 22.0F / 255.0F);
  private static final String PIXEL_INDEX = "/assets/mactouchmc/pixel_icons.txt";
  private static final String ICON_DIRECTORY = "textures/gui/icons/pixel/";
  private static final int ICON_SOURCE_SIZE = 24;
  private static final int TOUCH_BAR_SCALE = 2;
  private static final int TOUCH_BAR_DPI = 144;
  private static final float DARK_FOREGROUND_THRESHOLD = 0.55F;
  private static final Map<String, String> LEGACY_ALIASES = buildLegacyAliases();

  private static List<String> pixelNames;
  private static final Map<String, Image> images = new HashMap<>();
  private static Image popoverClose;

  private IconCatalog() {}

  private static Map<String, String> buildLegacyAliases() {
    Map<String, String> aliases = new HashMap<>();
    aliases.put("GAME_SWAP_HANDS", "arrows-horizontal");
    aliases.put("TOGGLE_HUD", "eye");
    aliases.put("SCREENSHOT", "camera");
    aliases.put("DEBUG_SCREEN", "bug");
    aliases.put("CUSTOM_BUTTONS", "gamepad");
    aliases.put("F3_HELP", "info-box");
    aliases.put("F3_RELOAD_CHUNKS", "reload");
    aliases.put("F3_SHOW_HITBOXES", "frame");
    aliases.put("F3_COPY_LOCATION", "map-pin");
    aliases.put("F3_CLEAR_CHAT", "trash");
    aliases.put("F3_CYCLE_RENDER_DISTANCE", "expand");
    aliases.put("F3_SHOW_CHUNK_BOUNDARIES", "grid-2x2-2");
    aliases.put("F3_ADVANCED_TOOLTIPS", "info-box");
    aliases.put("F3_COPY_DATA", "copy");
    aliases.put("F3_CYCLE_GAMEMODE", "shuffle");
    aliases.put("F3_TOGGLE_AUTO_PAUSE", "pause");
    aliases.put("F3_PAUSE_WITHOUT_PAUSE_MENU", "pause");
    aliases.put("F3_RELOAD_RESOURCE_PACKS", "refresh");
    aliases.put("DISABLE_SHADERS", "power-off");
    aliases.put("CYCLE_CAMERA", "camera");
    aliases.put("STREAM_ON_OF", "video");
    aliases.put("PAUSE_STREAM", "pause");
    aliases.put("TOGGLE_FULLSCREEN", "expand");
    return Collections.unmodifiableMap(aliases);
  }

  /** Legacy config icon names mapped to their Pixelarticons targets. */
  public static Map<String, String> legacyAliases() {
    return LEGACY_ALIASES;
  }

  /** Names of the bundled pixel icons, without the {@code pixel:} prefix. */
  public static List<String> pixelNames() {
    if (pixelNames == null) {
      pixelNames = loadPixelNames();
    }

    return pixelNames;
  }

  /** Every selectable icon key in the picker: {@code pixel:<name>}. */
  public static List<String> allKeys() {
    List<String> keys = new ArrayList<>();

    for (String name : pixelNames()) {
      keys.add(PIXEL_PREFIX + name);
    }

    return keys;
  }

  /** True for a bundled pixel icon, a legacy built-in name or a legacy config alias. */
  public static boolean isIcon(String key) {
    if (key == null || key.isBlank()) {
      return false;
    }

    String candidate = key.trim();
    if (candidate.regionMatches(true, 0, PIXEL_PREFIX, 0, PIXEL_PREFIX.length())) {
      return pixelNames()
          .contains(candidate.substring(PIXEL_PREFIX.length()).toLowerCase(Locale.ROOT));
    }

    return LEGACY_ALIASES.containsKey(candidate.toUpperCase(Locale.ROOT));
  }

  /** Returns a canonical {@code pixel:<name>} key; legacy names are mapped to pack icons and unknown values fall back. */
  public static String normalize(String key) {
    if (key != null) {
      String candidate = key.trim();
      if (candidate.regionMatches(true, 0, PIXEL_PREFIX, 0, PIXEL_PREFIX.length())) {
        String name = candidate.substring(PIXEL_PREFIX.length()).toLowerCase(Locale.ROOT);
        if (pixelNames().contains(name)) {
          return PIXEL_PREFIX + name;
        }
      } else {
        String alias = LEGACY_ALIASES.get(candidate.toUpperCase(Locale.ROOT));
        if (alias != null) {
          return PIXEL_PREFIX + alias;
        }
      }
    }

    return DEFAULT_ICON;
  }

  /** Short label for the editor: the pixel icon name without the prefix. */
  public static String displayName(String key) {
    String normalized = normalize(key);
    return normalized.substring(PIXEL_PREFIX.length());
  }

  /** Texture identifier of the 24 px source icon used by Minecraft screens. */
  public static Identifier texture(String key) {
    return Identifier.of("mactouchmc", ICON_DIRECTORY + displayName(key) + ".png");
  }

  /** Draws the whole 24 px source icon at {@code size}x{@code size} screen pixels without cropping. */
  public static void draw(DrawContext context, String key, int x, int y, int size) {
    context.drawTexture(
        RenderPipelines.GUI_TEXTURED,
        texture(key),
        x,
        y,
        0.0F,
        0.0F,
        size,
        size,
        ICON_SOURCE_SIZE,
        ICON_SOURCE_SIZE,
        ICON_SOURCE_SIZE,
        ICON_SOURCE_SIZE);
  }

  /** White Touch Bar image for a button icon, rendered as a crisp 2x image at 144 dpi. */
  public static Image image(String key) {
    return image(key, false);
  }

  /** Touch Bar image for a button icon; {@code dark} turns white pixels dark for light bezel colours. */
  public static Image image(String key, boolean dark) {
    String normalized = normalize(key);
    String cacheKey = (dark ? "dark:" : "light:") + normalized;
    Image cached = images.get(cacheKey);
    if (cached != null) {
      return cached;
    }

    String path = "/assets/mactouchmc/" + ICON_DIRECTORY + displayName(normalized) + ".png";
    try (InputStream stream = IconCatalog.class.getResourceAsStream(path)) {
      if (stream == null) {
        Logger.log(Level.ERROR, "Missing pixel icon image " + path);
        return new Image(new byte[0]);
      }

      byte[] png = toTouchBarPng(stream.readAllBytes(), dark);
      Image image = new Image(new ByteArrayInputStream(png));
      images.put(cacheKey, image);
      return image;
    } catch (IOException error) {
      Logger.log(Level.ERROR, "Unable to load pixel icon " + normalized + ".", error);
      return new Image(new byte[0]);
    }
  }

  /** Native-style circular cross for closing the custom bar, matching the popover close button. */
  public static Image popoverCloseImage() {
    if (popoverClose != null) {
      return popoverClose;
    }

    try {
      popoverClose = new Image(new ByteArrayInputStream(popoverClosePng()));
      return popoverClose;
    } catch (IOException error) {
      Logger.log(Level.ERROR, "Unable to build the popover close image.", error);
      return new Image(new byte[0]);
    }
  }

  /** PNG bytes of the circular close image: a smooth dark circle with a white cross, sized from the icon constants. */
  static byte[] popoverClosePng() throws IOException {
    int size = ICON_SOURCE_SIZE * TOUCH_BAR_SCALE;
    float circleInset = size * 0.0625F;
    float crossInset = size * 0.3542F;
    float crossEnd = size - crossInset;
    BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    graphics.setColor(new java.awt.Color(0x5A5A5E));
    graphics.fillOval(
        Math.round(circleInset),
        Math.round(circleInset),
        Math.round(size - 2.0F * circleInset),
        Math.round(size - 2.0F * circleInset));
    graphics.setColor(java.awt.Color.WHITE);
    graphics.setStroke(
        new BasicStroke(size * 0.09375F, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    graphics.drawLine(
        Math.round(crossInset), Math.round(crossInset), Math.round(crossEnd), Math.round(crossEnd));
    graphics.drawLine(
        Math.round(crossEnd), Math.round(crossInset), Math.round(crossInset), Math.round(crossEnd));
    graphics.dispose();
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    ImageIO.write(image, "png", output);
    return PngDpi.withDpi(output.toByteArray(), TOUCH_BAR_DPI);
  }

  /** True when a bright bezel colour needs dark text and dark icons. */
  public static boolean needsDarkForeground(int rgb) {
    float red = ((rgb >> 16) & 0xFF) / 255.0F;
    float green = ((rgb >> 8) & 0xFF) / 255.0F;
    float blue = (rgb & 0xFF) / 255.0F;
    float luminance = 0.2126F * red + 0.7152F * green + 0.0722F * blue;
    return luminance > DARK_FOREGROUND_THRESHOLD;
  }

  /** ARGB colour of the auto-contrast text for a bezel colour. */
  public static int contrastArgb(int rgb) {
    return needsDarkForeground(rgb) ? 0xFF121216 : 0xFFFFFFFF;
  }

  private static byte[] toTouchBarPng(byte[] source, boolean dark) throws IOException {
    BufferedImage original = ImageIO.read(new ByteArrayInputStream(source));
    if (original == null) {
      return new byte[0];
    }

    int size = original.getWidth() * TOUCH_BAR_SCALE;
    BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = scaled.createGraphics();
    graphics.setRenderingHint(
        RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    graphics.drawImage(original, 0, 0, size, size, null);
    graphics.dispose();
    if (dark) {
      for (int y = 0; y < size; y++) {
        for (int x = 0; x < size; x++) {
          int pixel = scaled.getRGB(x, y);
          int alpha = pixel >>> 24;
          if (alpha > 0) {
            scaled.setRGB(x, y, (alpha << 24) | 0x121216);
          }
        }
      }
    }

    ByteArrayOutputStream output = new ByteArrayOutputStream();
    ImageIO.write(scaled, "png", output);
    return PngDpi.withDpi(output.toByteArray(), TOUCH_BAR_DPI);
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
