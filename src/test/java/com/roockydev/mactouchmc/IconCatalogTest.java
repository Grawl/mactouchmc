package com.roockydev.mactouchmc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.imageio.ImageIO;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.Test;

class IconCatalogTest {
  @Test
  void loadsTheBundledPixelPack() {
    List<String> names = IconCatalog.pixelNames();
    assertTrue(names.size() > 1000);
    assertTrue(names.contains("home"));
    assertTrue(names.contains("gamepad"));
    assertTrue(names.contains("bug"));
    assertTrue(names.contains("close"));
    assertFalse(names.contains("tool-case-sharp"));
  }

  @Test
  void listsBothPixelPacksAndMinecraftItems() {
    List<String> keys = IconCatalog.allKeys();
    assertEquals(
        IconCatalog.pixelNames().size()
            + IconCatalog.hackernoonNames().size()
            + IconCatalog.minecraftNames().size(),
        keys.size());
    assertTrue(keys.contains("pixel:home"));
    assertTrue(keys.contains("hn:tag"));
    assertTrue(keys.contains("hn:instagram"));
    assertFalse(keys.stream().anyMatch(key -> key.startsWith("mdi:")));
    assertTrue(
        keys.stream()
            .allMatch(
                key ->
                    key.startsWith(IconCatalog.PIXEL_PREFIX)
                        || key.startsWith(IconCatalog.HACKERNOON_PREFIX)
                        || key.startsWith(IconCatalog.MINECRAFT_PREFIX)));
  }

  @Test
  void loadsTheHackerNoonPackWithTagBugAndInstagram() {
    List<String> names = IconCatalog.hackernoonNames();
    assertTrue(names.size() > 500);
    assertTrue(names.contains("tag"));
    assertTrue(names.contains("tag-solid"));
    assertTrue(names.contains("bug"));
    assertTrue(names.contains("camera"));
    assertTrue(names.contains("copy"));
    assertTrue(names.contains("instagram"));
    assertTrue(names.contains("hackernoon-purcat"));
  }

  @Test
  void acceptsMinecraftItemKeysByIdShape() {
    // The item list itself comes from the running game (1,505 items in game); unit tests have no
    // registries,
    // so the catalog validates the id shape and keeps the key for image/draw fallbacks.
    assertTrue(IconCatalog.isIcon("minecraft:name_tag"));
    assertEquals("minecraft:name_tag", IconCatalog.normalize("minecraft:name_tag"));
    assertEquals("minecraft:name_tag", IconCatalog.normalize("MINECRAFT:Name_Tag"));
    assertEquals(IconCatalog.DEFAULT_ICON, IconCatalog.normalize("minecraft:not a tag!"));
    String display = IconCatalog.displayName("minecraft:name_tag");
    assertTrue(display.contains("name_tag"), display);
    assertTrue(IconCatalog.matches("minecraft:name_tag", "tag"));
    assertTrue(IconCatalog.matches("minecraft:name_tag", "name"));
    assertFalse(IconCatalog.matches("minecraft:name_tag", "xyz"));
  }

  @Test
  void findsTagAndMinecraftNameTagBySearch() {
    assertTrue(IconCatalog.matches("hn:tag", "tag"));
    assertTrue(IconCatalog.matches("hn:tag-solid", "tag"));
    assertTrue(IconCatalog.matches("minecraft:name_tag", "tag"));
    assertFalse(IconCatalog.matches("hn:bug", "tag"));
    assertTrue(IconCatalog.matches("hn:bug", ""));
  }

  @Test
  void resolvesPixelAndHackerNoonKeys() {
    assertTrue(IconCatalog.isIcon("pixel:home"));
    assertFalse(IconCatalog.isIcon("GAME_SWAP_HANDS"));
    assertFalse(IconCatalog.isIcon("F3_PAUSE_WITHOUT_PAUSE_MENU"));
    assertFalse(IconCatalog.isIcon("pixel:nope"));
    assertFalse(IconCatalog.isIcon("NOPE"));
    assertEquals("pixel:home", IconCatalog.normalize("pixel:home"));
    assertEquals("pixel:home", IconCatalog.normalize("PIXEL:Home"));
    assertEquals(IconCatalog.DEFAULT_ICON, IconCatalog.normalize("GAME_SWAP_HANDS"));
    assertEquals(IconCatalog.DEFAULT_ICON, IconCatalog.normalize("toggle_hud"));
    assertEquals(IconCatalog.DEFAULT_ICON, IconCatalog.normalize("F3_TOGGLE_AUTO_PAUSE"));
    assertEquals(IconCatalog.DEFAULT_ICON, IconCatalog.normalize("nope"));
    assertEquals("home", IconCatalog.displayName("pixel:home"));
    assertTrue(IconCatalog.isIcon("hn:tag"));
    assertEquals("hn:tag", IconCatalog.normalize("HN:Tag"));
    assertEquals("tag", IconCatalog.displayName("hn:tag"));
    assertEquals(IconCatalog.DEFAULT_ICON, IconCatalog.normalize("hn:nope"));
    assertFalse(IconCatalog.isIcon("pixel:instagram"));
    assertFalse(IconCatalog.isIcon("pixel:instagram-solid"));
    assertEquals(IconCatalog.DEFAULT_ICON, IconCatalog.normalize("pixel:instagram"));
    assertEquals(IconCatalog.DEFAULT_ICON, IconCatalog.normalize("PIXEL:Instagram"));
    assertFalse(IconCatalog.allKeys().contains("pixel:instagram"));
    assertFalse(IconCatalog.allKeys().contains("pixel:instagram-solid"));
    assertFalse(IconCatalog.isIcon("mdi:tag"));
    assertEquals(IconCatalog.DEFAULT_ICON, IconCatalog.normalize("mdi:tag"));
    assertEquals(IconCatalog.DEFAULT_ICON, IconCatalog.normalize("MDI:Tag"));
    assertEquals(IconCatalog.DEFAULT_ICON, IconCatalog.normalize("mdi:instagram"));
  }

  @Test
  void resolvesTexturePaths() {
    assertEquals(
        Identifier.of("mactouchmc", "textures/gui/icons/pixel/home.png"),
        IconCatalog.texture("pixel:home"));
    assertEquals(
        Identifier.of("mactouchmc", "textures/gui/icons/pixel/eye.png"),
        IconCatalog.texture("GAME_SWAP_HANDS"));
    assertEquals(
        Identifier.of("mactouchmc", "textures/gui/icons/hn/tag.png"),
        IconCatalog.texture("hn:tag"));
  }

  @Test
  void everyBundledIconNameResolvesToABundledTexture() throws Exception {
    for (String name : IconCatalog.pixelNames()) {
      assertTextureExists(IconCatalog.PIXEL_PREFIX + name);
    }
    for (String name : IconCatalog.hackernoonNames()) {
      assertTextureExists(IconCatalog.HACKERNOON_PREFIX + name);
    }
  }

  private static void assertTextureExists(String key) throws Exception {
    String name = key.substring(key.indexOf(':') + 1);
    assertTrue(name.matches("[a-z0-9/._-]+"), "invalid icon name " + key);
    Identifier texture = IconCatalog.texture(key);
    try (var stream =
        IconCatalog.class.getResourceAsStream("/assets/mactouchmc/" + texture.getPath())) {
      assertNotNull(stream, "missing texture for " + key);
      BufferedImage image = ImageIO.read(stream);
      assertNotNull(image, "unreadable texture for " + key);
      assertEquals(24, image.getWidth(), "width for " + key);
      assertEquals(24, image.getHeight(), "height for " + key);
      if (key.startsWith(IconCatalog.HACKERNOON_PREFIX)) {
        for (int y = 0; y < image.getHeight(); y++) {
          for (int x = 0; x < image.getWidth(); x++) {
            int alpha = image.getRGB(x, y) >>> 24;
            assertTrue(alpha == 0 || alpha == 255, "soft pixel in " + key);
          }
        }
      }
    }
  }

  @Test
  void rendersHackerNoonIconsForLightAndDarkBezels() throws Exception {
    for (boolean dark : new boolean[] {false, true}) {
      BufferedImage image =
          ImageIO.read(new ByteArrayInputStream(IconCatalog.image("hn:tag", dark).getData()));
      assertNotNull(image);
      assertEquals(48, image.getWidth());
      assertEquals(48, image.getHeight());
      int expected = dark ? 0x121216 : 0xFFFFFF;
      int visiblePixels = 0;
      for (int y = 0; y < image.getHeight(); y++) {
        for (int x = 0; x < image.getWidth(); x++) {
          int pixel = image.getRGB(x, y);
          if ((pixel >>> 24) > 0) {
            assertEquals(expected, pixel & 0xFFFFFF);
            visiblePixels++;
          }
        }
      }
      assertTrue(visiblePixels > 100, "tag icon should cover a visible area, got " + visiblePixels);
    }
  }

  @Test
  void buildsThePopoverCloseImageFromTheIconSize() throws Exception {
    byte[] png = IconCatalog.popoverClosePng(false);
    String raw = new String(png, StandardCharsets.ISO_8859_1);
    assertTrue(raw.contains("pHYs"));
    BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
    assertEquals(48, image.getWidth());
    assertEquals(48, image.getHeight());
    int darkCircle = image.getRGB(9, 24);
    assertEquals(0xFF, darkCircle >>> 24);
    assertEquals(0x5A5A5E, darkCircle & 0xFFFFFF);
    int whiteCross = image.getRGB(24, 24);
    assertEquals(0xFF, whiteCross >>> 24);
    assertEquals(0xFFFFFF, whiteCross & 0xFFFFFF);
    int transparentCorner = image.getRGB(0, 0);
    assertEquals(0, transparentCorner >>> 24);
  }

  @Test
  void buildsAPaleDisabledCrossForPreviewBars() throws Exception {
    BufferedImage image = ImageIO.read(new ByteArrayInputStream(IconCatalog.popoverClosePng(true)));
    assertEquals(48, image.getWidth());
    assertEquals(48, image.getHeight());
    int circle = image.getRGB(9, 24);
    int cross = image.getRGB(24, 24);
    assertTrue((circle >>> 24) < 0xFF, "disabled circle should be translucent");
    assertTrue((cross >>> 24) < 0xFF, "disabled cross should be translucent");
    assertTrue((cross & 0xFFFFFF) != 0xFFFFFF, "disabled cross should be grey rather than white");
    assertEquals(0, image.getRGB(0, 0) >>> 24);
  }

  @Test
  void picksDarkForegroundForLightBezels() {
    assertTrue(IconCatalog.needsDarkForeground(0xFFFFFF));
    assertTrue(IconCatalog.needsDarkForeground(0xFFFF00));
    assertFalse(IconCatalog.needsDarkForeground(0x000000));
    assertFalse(IconCatalog.needsDarkForeground(0xFF0000));
    assertFalse(IconCatalog.needsDarkForeground(0x0000FF));
    assertEquals(0xFF121216, IconCatalog.contrastArgb(0xFFFFFF));
    assertEquals(0xFFFFFFFF, IconCatalog.contrastArgb(0x000000));
  }
}
