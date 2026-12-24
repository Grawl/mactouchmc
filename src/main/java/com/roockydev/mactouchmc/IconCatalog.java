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
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.Level;

/** Single source of icons: the bundled pixel packs, Minecraft items, legacy aliases and contrast helpers. */
public final class IconCatalog {
  public static final String PIXEL_PREFIX = "pixel:";
  public static final String HACKERNOON_PREFIX = "hn:";
  public static final String MINECRAFT_PREFIX = "minecraft:";
  public static final String DEFAULT_ICON = "pixel:eye";
  public static final Color DARK_FOREGROUND =
      new Color(18.0F / 255.0F, 18.0F / 255.0F, 22.0F / 255.0F);
  private static final String PIXEL_INDEX = "/assets/mactouchmc/pixel_icons.txt";
  private static final String HACKERNOON_INDEX = "/assets/mactouchmc/hn_icons.txt";
  private static final String ICON_DIRECTORY = "textures/gui/icons/pixel/";
  private static final String HACKERNOON_DIRECTORY = "textures/gui/icons/hn/";
  private static final int ICON_SOURCE_SIZE = 24;
  private static final int TOUCH_BAR_SCALE = 2;
  private static final int TOUCH_BAR_ICON_SIZE = ICON_SOURCE_SIZE * TOUCH_BAR_SCALE;
  private static final int TOUCH_BAR_DPI = 144;
  private static final float DARK_FOREGROUND_THRESHOLD = 0.55F;
  private static final String LEGACY_MDI_PREFIX = "mdi:";
  private static final java.util.regex.Pattern MINECRAFT_ID =
      java.util.regex.Pattern.compile("[a-z0-9_]+");
  private static final Map<String, String> LEGACY_ALIASES = buildLegacyAliases();

  /** Pixelarticons instagram glyphs look broken at button size; the HackerNoon logo replaces them and old keys map there. */
  private static final Map<String, String> REPLACED_PIXEL_ICONS =
      Map.of(
          "instagram",
          HACKERNOON_PREFIX + "instagram",
          "instagram-solid",
          HACKERNOON_PREFIX + "instagram");

  private static List<String> pixelNames;
  private static List<String> hackernoonNames;
  private static List<String> minecraftNames;
  private static final Map<String, String> MINECRAFT_DISPLAY_NAMES = new HashMap<>();
  private static final Map<String, Image> images = new HashMap<>();
  private static final Set<String> pendingMinecraftIcons = new HashSet<>();
  private static Image popoverClose;
  private static Image disabledPopoverClose;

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

  /** Names of the bundled Pixelarticons, without the {@code pixel:} prefix. */
  public static List<String> pixelNames() {
    if (pixelNames == null) {
      List<String> names = new ArrayList<>();
      for (String name : loadNames(PIXEL_INDEX, "pixel icon index")) {
        if (!REPLACED_PIXEL_ICONS.containsKey(name)) {
          names.add(name);
        }
      }

      pixelNames = Collections.unmodifiableList(names);
    }

    return pixelNames;
  }

  /** Names of the bundled HackerNoon Pixel Icon Library, without the {@code hn:} prefix. */
  public static List<String> hackernoonNames() {
    if (hackernoonNames == null) {
      hackernoonNames = loadNames(HACKERNOON_INDEX, "HackerNoon icon index");
    }

    return hackernoonNames;
  }

  /** Item ids of Minecraft items usable as button icons, without the {@code minecraft:} prefix. */
  public static List<String> minecraftNames() {
    if (minecraftNames == null || minecraftNames.isEmpty()) {
      minecraftNames = loadMinecraftNames();
    }

    return minecraftNames;
  }

  /** Every selectable icon key in the picker: both bundled pixel packs plus Minecraft items. */
  public static List<String> allKeys() {
    List<String> keys = new ArrayList<>();
    for (String name : pixelNames()) {
      keys.add(PIXEL_PREFIX + name);
    }

    for (String name : hackernoonNames()) {
      keys.add(HACKERNOON_PREFIX + name);
    }

    for (String name : minecraftNames()) {
      keys.add(MINECRAFT_PREFIX + name);
    }

    return keys;
  }

  /** True for a bundled icon of either pack, a Minecraft item, a legacy built-in name or a legacy config alias. */
  public static boolean isIcon(String key) {
    if (key == null || key.isBlank()) {
      return false;
    }

    String candidate = key.trim();
    if (candidate.regionMatches(true, 0, PIXEL_PREFIX, 0, PIXEL_PREFIX.length())) {
      String name = candidate.substring(PIXEL_PREFIX.length()).toLowerCase(Locale.ROOT);
      return REPLACED_PIXEL_ICONS.containsKey(name) || pixelNames().contains(name);
    }

    if (candidate.regionMatches(true, 0, HACKERNOON_PREFIX, 0, HACKERNOON_PREFIX.length())) {
      return hackernoonNames()
          .contains(candidate.substring(HACKERNOON_PREFIX.length()).toLowerCase(Locale.ROOT));
    }

    if (candidate.regionMatches(true, 0, LEGACY_MDI_PREFIX, 0, LEGACY_MDI_PREFIX.length())) {
      String name = candidate.substring(LEGACY_MDI_PREFIX.length()).toLowerCase(Locale.ROOT);
      return legacyMdiIcon(name) != null;
    }

    if (candidate.regionMatches(true, 0, MINECRAFT_PREFIX, 0, MINECRAFT_PREFIX.length())) {
      return isMinecraftName(
          candidate.substring(MINECRAFT_PREFIX.length()).toLowerCase(Locale.ROOT));
    }

    return LEGACY_ALIASES.containsKey(candidate.toUpperCase(Locale.ROOT));
  }

  /** Returns a canonical key; legacy names map to bundled icons and unknown values fall back to the default icon. */
  public static String normalize(String key) {
    if (key != null) {
      String candidate = key.trim();
      if (candidate.regionMatches(true, 0, PIXEL_PREFIX, 0, PIXEL_PREFIX.length())) {
        String name = candidate.substring(PIXEL_PREFIX.length()).toLowerCase(Locale.ROOT);
        String replacement = REPLACED_PIXEL_ICONS.get(name);
        if (replacement != null) {
          return replacement;
        }

        if (pixelNames().contains(name)) {
          return PIXEL_PREFIX + name;
        }
      } else if (candidate.regionMatches(
          true, 0, HACKERNOON_PREFIX, 0, HACKERNOON_PREFIX.length())) {
        String name = candidate.substring(HACKERNOON_PREFIX.length()).toLowerCase(Locale.ROOT);
        if (hackernoonNames().contains(name)) {
          return HACKERNOON_PREFIX + name;
        }
      } else if (candidate.regionMatches(
          true, 0, LEGACY_MDI_PREFIX, 0, LEGACY_MDI_PREFIX.length())) {
        String replacement =
            legacyMdiIcon(candidate.substring(LEGACY_MDI_PREFIX.length()).toLowerCase(Locale.ROOT));
        if (replacement != null) {
          return replacement;
        }
      } else if (candidate.regionMatches(true, 0, MINECRAFT_PREFIX, 0, MINECRAFT_PREFIX.length())) {
        String name = candidate.substring(MINECRAFT_PREFIX.length()).toLowerCase(Locale.ROOT);
        if (isMinecraftName(name)) {
          return MINECRAFT_PREFIX + name;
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

  /** Replaces an old {@code mdi:} key with a bundled pixel icon of the same name when one exists. */
  private static String legacyMdiIcon(String name) {
    if (hackernoonNames().contains(name)) {
      return HACKERNOON_PREFIX + name;
    }

    if (pixelNames().contains(name)) {
      return PIXEL_PREFIX + name;
    }

    return null;
  }

  /** Valid item id: checked against the item registry when it is available, and by id shape before that. */
  private static boolean isMinecraftName(String name) {
    if (!MINECRAFT_ID.matcher(name).matches()) {
      return false;
    }

    List<String> names = minecraftNames();
    return names.isEmpty() || names.contains(name);
  }

  /** Short label for the editor: the icon name without its prefix; Minecraft items show their localized name. */
  public static String displayName(String key) {
    String normalized = normalize(key);
    if (normalized.startsWith(MINECRAFT_PREFIX)) {
      String name = normalized.substring(MINECRAFT_PREFIX.length());
      return MINECRAFT_DISPLAY_NAMES.computeIfAbsent(
          name,
          ignored -> {
            ItemStack stack = minecraftStack(name);
            return stack == null || stack.isEmpty()
                ? name
                : stack.getName().getString() + " (" + name + ")";
          });
    }

    int separator = normalized.indexOf(':');
    return separator < 0 ? normalized : normalized.substring(separator + 1);
  }

  /** Text searched by the icon picker: the key, the icon name and the localized Minecraft item name. */
  public static String searchText(String key) {
    String text = key + " " + displayName(key);
    return text.toLowerCase(Locale.ROOT);
  }

  /** True when the picker query matches the canonical key or a Minecraft item's localized name. */
  public static boolean matches(String key, String needle) {
    if (needle.isEmpty()) {
      return true;
    }

    String lowerKey = key.toLowerCase(Locale.ROOT);
    if (lowerKey.contains(needle)) {
      return true;
    }

    return key.startsWith(MINECRAFT_PREFIX)
        && displayName(key).toLowerCase(Locale.ROOT).contains(needle);
  }

  /** Texture identifier of the source icon used by Minecraft screens; Minecraft items are drawn as stacks. */
  public static Identifier texture(String key) {
    String normalized = normalize(key);
    if (normalized.startsWith(MINECRAFT_PREFIX)) {
      normalized = DEFAULT_ICON;
    }

    if (normalized.startsWith(HACKERNOON_PREFIX)) {
      return Identifier.of(
          "mactouchmc",
          HACKERNOON_DIRECTORY + normalized.substring(HACKERNOON_PREFIX.length()) + ".png");
    }

    return Identifier.of("mactouchmc", ICON_DIRECTORY + displayName(normalized) + ".png");
  }

  /** Draws the source icon at {@code size}x{@code size} screen pixels; Minecraft items are scaled items. */
  public static void draw(DrawContext context, String key, int x, int y, int size) {
    String normalized = normalize(key);
    if (normalized.startsWith(MINECRAFT_PREFIX)) {
      ItemStack stack = minecraftStack(normalized.substring(MINECRAFT_PREFIX.length()));
      if (stack != null && !stack.isEmpty()) {
        try {
          float scale = size / 16.0F;
          context.getMatrices().pushMatrix();
          try {
            context.getMatrices().translate(x, y);
            context.getMatrices().scale(scale, scale);
            context.drawItem(stack, 0, 0);
          } finally {
            context.getMatrices().popMatrix();
          }

          return;
        } catch (RuntimeException | LinkageError error) {
          Logger.log(Level.WARN, "Unable to draw Minecraft icon " + normalized, error);
        }
      }

      normalized = DEFAULT_ICON;
    }

    context.drawTexture(
        RenderPipelines.GUI_TEXTURED,
        texture(normalized),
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
    if (normalized.startsWith(MINECRAFT_PREFIX)) {
      Image itemImage = minecraftImage(normalized);
      if (itemImage != null) {
        return itemImage;
      }

      pendingMinecraftIcons.add(normalized);
      return image(DEFAULT_ICON, dark);
    }

    String cacheKey = (dark ? "dark:" : "light:") + normalized;
    Image cached = images.get(cacheKey);
    if (cached != null) {
      return cached;
    }

    try (InputStream stream = IconCatalog.class.getResourceAsStream(iconPath(normalized))) {
      if (stream == null) {
        Logger.log(Level.ERROR, "Missing icon image for " + normalized);
        return new Image(new byte[0]);
      }

      byte[] source = stream.readAllBytes();
      byte[] png = toTouchBarPng(source, dark);
      Image image = new Image(new ByteArrayInputStream(png));
      images.put(cacheKey, image);
      return image;
    } catch (IOException | RuntimeException error) {
      Logger.log(Level.ERROR, "Unable to load icon " + normalized + ".", error);
      return new Image(new byte[0]);
    }
  }

  /** Drops cached images so a resource reload picks up new textures and item models. */
  public static void clearCaches() {
    images.clear();
    pendingMinecraftIcons.clear();
    MINECRAFT_DISPLAY_NAMES.clear();
    popoverClose = null;
    disabledPopoverClose = null;
  }

  /** Retries Minecraft item icons that could not be rendered yet; true when at least one became available. */
  public static boolean retryPendingMinecraftIcons() {
    if (pendingMinecraftIcons.isEmpty()) {
      return false;
    }

    boolean rendered = false;
    for (String key : new ArrayList<>(pendingMinecraftIcons)) {
      if (minecraftImage(key) != null) {
        rendered = true;
      }
    }

    return rendered;
  }

  private static String iconPath(String normalized) {
    if (normalized.startsWith(HACKERNOON_PREFIX)) {
      return "/assets/mactouchmc/"
          + HACKERNOON_DIRECTORY
          + normalized.substring(HACKERNOON_PREFIX.length())
          + ".png";
    }

    return "/assets/mactouchmc/"
        + ICON_DIRECTORY
        + normalized.substring(PIXEL_PREFIX.length())
        + ".png";
  }

  /** Renders a Minecraft item as a Touch Bar image, or returns null when item rendering is not available yet. */
  private static Image minecraftImage(String normalized) {
    String cacheKey = "item:" + normalized;
    Image cached = images.get(cacheKey);
    if (cached != null) {
      return cached;
    }

    ItemStack stack = minecraftStack(normalized.substring(MINECRAFT_PREFIX.length()));
    if (stack == null || stack.isEmpty()) {
      return null;
    }

    try {
      BufferedImage rendered = HotbarIconRenderer.render(stack, TOUCH_BAR_ICON_SIZE);
      if (rendered == null) {
        return null;
      }

      ByteArrayOutputStream output = new ByteArrayOutputStream();
      ImageIO.write(rendered, "png", output);
      Image image =
          new Image(new ByteArrayInputStream(PngDpi.withDpi(output.toByteArray(), TOUCH_BAR_DPI)));
      images.put(cacheKey, image);
      pendingMinecraftIcons.remove(normalized);
      return image;
    } catch (IOException | RuntimeException | LinkageError error) {
      Logger.log(Level.WARN, "Unable to render Minecraft icon " + normalized, error);
      return null;
    }
  }

  /** Item stack for a Minecraft icon id, or null while registries or item rendering are unavailable. */
  private static ItemStack minecraftStack(String name) {
    try {
      Identifier id = Identifier.of("minecraft", name);
      if (!Registries.ITEM.containsId(id)) {
        return null;
      }

      return new ItemStack(Registries.ITEM.get(id));
    } catch (RuntimeException | LinkageError error) {
      return null;
    }
  }

  /** Native-style circular cross for closing a bar, matching the popover close button. */
  public static Image popoverCloseImage() {
    return popoverCloseImage(false);
  }

  /** Circular cross image; the disabled variant is pale grey for previews where tapping the cross does nothing. */
  public static Image popoverCloseImage(boolean disabled) {
    Image cached = disabled ? disabledPopoverClose : popoverClose;
    if (cached != null) {
      return cached;
    }

    try {
      Image image = new Image(new ByteArrayInputStream(popoverClosePng(disabled)));
      if (disabled) {
        disabledPopoverClose = image;
      } else {
        popoverClose = image;
      }

      return image;
    } catch (IOException error) {
      Logger.log(Level.ERROR, "Unable to build the popover close image.", error);
      return new Image(new byte[0]);
    }
  }

  /** PNG bytes of the circular close image: a dark circle with a white cross, or a pale grey disabled variant. */
  static byte[] popoverClosePng(boolean disabled) throws IOException {
    int size = ICON_SOURCE_SIZE * TOUCH_BAR_SCALE;
    float circleInset = size * 0.0625F;
    float crossInset = size * 0.3542F;
    float crossEnd = size - crossInset;
    BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    graphics.setColor(
        disabled
            ? new java.awt.Color(0x8E, 0x8E, 0x93, 0x66)
            : new java.awt.Color(0x5A, 0x5A, 0x5E));
    graphics.fillOval(
        Math.round(circleInset),
        Math.round(circleInset),
        Math.round(size - 2.0F * circleInset),
        Math.round(size - 2.0F * circleInset));
    graphics.setColor(disabled ? new java.awt.Color(0xC7, 0xC7, 0xCC, 0x99) : java.awt.Color.WHITE);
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

  private static List<String> loadNames(String index, String label) {
    InputStream stream = IconCatalog.class.getResourceAsStream(index);
    if (stream == null) {
      Logger.log(Level.ERROR, "Missing " + label + " " + index);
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
      Logger.log(Level.ERROR, "Unable to read " + label + ".", error);
    }

    return Collections.unmodifiableList(names);
  }

  private static List<String> loadMinecraftNames() {
    List<String> names = new ArrayList<>();
    try {
      for (Item item : Registries.ITEM) {
        Identifier id = Registries.ITEM.getId(item);
        if ("minecraft".equals(id.getNamespace())) {
          names.add(id.getPath());
        }
      }

      names.sort(String::compareTo);
    } catch (RuntimeException | LinkageError error) {
      Logger.log(Level.DEBUG, "Minecraft items are not available yet: " + error.getMessage());
    }

    return Collections.unmodifiableList(names);
  }
}
