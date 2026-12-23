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
  void listsBothIconPacksAndMinecraftItems() {
    List<String> keys = IconCatalog.allKeys();
    assertEquals(
        IconCatalog.pixelNames().size()
            + IconCatalog.mdiNames().size()
            + IconCatalog.minecraftNames().size(),
        keys.size());
    assertTrue(keys.contains("pixel:home"));
    assertTrue(keys.contains("mdi:tag"));
    assertTrue(keys.contains("mdi:instagram"));
    assertTrue(
        keys.stream()
            .allMatch(
                key ->
                    key.startsWith(IconCatalog.PIXEL_PREFIX)
                        || key.startsWith(IconCatalog.MDI_PREFIX)
                        || key.startsWith(IconCatalog.MINECRAFT_PREFIX)));
  }

  @Test
  void loadsTheMaterialDesignPackWithTagAndInstagram() {
    List<String> names = IconCatalog.mdiNames();
    assertTrue(names.size() > 5000);
    assertTrue(names.contains("tag"));
    assertTrue(names.contains("tag-outline"));
    assertTrue(names.contains("instagram"));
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
    assertTrue(IconCatalog.matches("mdi:tag", "tag"));
    assertTrue(IconCatalog.matches("mdi:tag-outline", "tag"));
    assertTrue(IconCatalog.matches("minecraft:name_tag", "tag"));
    assertFalse(IconCatalog.matches("mdi:bug", "tag"));
    assertTrue(IconCatalog.matches("mdi:bug", ""));
  }

  @Test
  void resolvesPixelAndLegacyKeys() {
    assertTrue(IconCatalog.isIcon("pixel:home"));
    assertTrue(IconCatalog.isIcon("GAME_SWAP_HANDS"));
    assertTrue(IconCatalog.isIcon("F3_PAUSE_WITHOUT_PAUSE_MENU"));
    assertFalse(IconCatalog.isIcon("pixel:nope"));
    assertFalse(IconCatalog.isIcon("NOPE"));
    assertEquals("pixel:home", IconCatalog.normalize("pixel:home"));
    assertEquals("pixel:home", IconCatalog.normalize("PIXEL:Home"));
    assertEquals("pixel:arrows-horizontal", IconCatalog.normalize("GAME_SWAP_HANDS"));
    assertEquals("pixel:eye", IconCatalog.normalize("toggle_hud"));
    assertEquals("pixel:pause", IconCatalog.normalize("F3_TOGGLE_AUTO_PAUSE"));
    assertEquals("pixel:pause", IconCatalog.normalize("F3_PAUSE_WITHOUT_PAUSE_MENU"));
    assertEquals(IconCatalog.DEFAULT_ICON, IconCatalog.normalize("nope"));
    assertEquals("home", IconCatalog.displayName("pixel:home"));
    assertTrue(IconCatalog.isIcon("mdi:tag"));
    assertEquals("mdi:tag", IconCatalog.normalize("MDI:Tag"));
    assertEquals("tag", IconCatalog.displayName("mdi:tag"));
    assertEquals(IconCatalog.DEFAULT_ICON, IconCatalog.normalize("mdi:nope"));
    assertTrue(IconCatalog.isIcon("pixel:instagram-solid"));
    assertEquals("mdi:instagram", IconCatalog.normalize("pixel:instagram-solid"));
    assertEquals("mdi:instagram", IconCatalog.normalize("PIXEL:Instagram"));
    assertEquals("mdi:instagram", IconCatalog.normalize("mdi:instagram"));
    assertFalse(IconCatalog.pixelNames().contains("instagram-solid"));
    assertFalse(IconCatalog.allKeys().contains("pixel:instagram-solid"));
  }

  @Test
  void everyLegacyAliasPointsToABundledIcon() {
    for (String target : IconCatalog.legacyAliases().values()) {
      assertTrue(IconCatalog.pixelNames().contains(target), "missing alias target: " + target);
    }
  }

  @Test
  void resolvesTexturePaths() {
    assertEquals(
        Identifier.of("mactouchmc", "textures/gui/icons/pixel/home.png"),
        IconCatalog.texture("pixel:home"));
    assertEquals(
        Identifier.of("mactouchmc", "textures/gui/icons/pixel/arrows-horizontal.png"),
        IconCatalog.texture("GAME_SWAP_HANDS"));
    assertEquals(
        Identifier.of("mactouchmc", "textures/gui/icons/mdi/tag.png"),
        IconCatalog.texture("mdi:tag"));
  }

  @Test
  void rendersMdiIconsForLightAndDarkBezels() throws Exception {
    byte[] source;
    try (var stream =
        IconCatalog.class.getResourceAsStream(
            "/assets/mactouchmc/textures/gui/icons/mdi/tag.png")) {
      assertNotNull(stream);
      source = stream.readAllBytes();
    }
    BufferedImage light =
        ImageIO.read(new ByteArrayInputStream(IconCatalog.mdiTouchBarPng(source, false)));
    assertEquals(48, light.getWidth());
    assertEquals(48, light.getHeight());
    int whitePixels = 0;
    for (int y = 0; y < light.getHeight(); y++) {
      for (int x = 0; x < light.getWidth(); x++) {
        int pixel = light.getRGB(x, y);
        if ((pixel >>> 24) > 0) {
          assertEquals(0xFFFFFF, pixel & 0xFFFFFF);
          whitePixels++;
        }
      }
    }
    assertTrue(whitePixels > 500, "tag icon should cover a visible area, got " + whitePixels);
    BufferedImage dark =
        ImageIO.read(new ByteArrayInputStream(IconCatalog.mdiTouchBarPng(source, true)));
    int darkPixels = 0;
    for (int y = 0; y < dark.getHeight(); y++) {
      for (int x = 0; x < dark.getWidth(); x++) {
        int pixel = dark.getRGB(x, y);
        if ((pixel >>> 24) > 0) {
          assertEquals(0x121216, pixel & 0xFFFFFF);
          darkPixels++;
        }
      }
    }
    assertEquals(whitePixels, darkPixels);
  }

  @Test
  void buildsThePopoverCloseImageFromTheIconSize() throws Exception {
    byte[] png = IconCatalog.popoverClosePng();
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
