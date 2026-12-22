package com.roockydev.mactouchmc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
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
  void listsOnlyPixelKeys() {
    List<String> keys = IconCatalog.allKeys();
    assertEquals(IconCatalog.pixelNames().size(), keys.size());
    assertTrue(keys.contains("pixel:home"));
    assertTrue(keys.stream().allMatch(key -> key.startsWith(IconCatalog.PIXEL_PREFIX)));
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
