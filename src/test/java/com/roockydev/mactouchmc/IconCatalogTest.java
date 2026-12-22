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
    assertFalse(names.contains("tool-case-sharp"));
  }

  @Test
  void listsBuiltinsAndPixelKeys() {
    List<String> keys = IconCatalog.allKeys();
    assertTrue(keys.contains("TOGGLE_HUD"));
    assertTrue(keys.contains("CUSTOM_BUTTONS"));
    assertTrue(keys.contains("pixel:home"));
    assertEquals(IconCatalog.builtinNames().size() + IconCatalog.pixelNames().size(), keys.size());
  }

  @Test
  void validatesAndNormalizesKeys() {
    assertTrue(IconCatalog.isIcon("pixel:home"));
    assertTrue(IconCatalog.isIcon("TOGGLE_HUD"));
    assertFalse(IconCatalog.isIcon("pixel:nope"));
    assertFalse(IconCatalog.isIcon("NOPE"));
    assertEquals("pixel:home", IconCatalog.normalize("pixel:home"));
    assertEquals(IconCatalog.DEFAULT_ICON, IconCatalog.normalize("nope"));
    assertEquals("home", IconCatalog.displayName("pixel:home"));
    assertEquals("TOGGLE_HUD", IconCatalog.displayName("TOGGLE_HUD"));
  }

  @Test
  void reportsTextureSizes() {
    assertEquals(24, IconCatalog.textureSize("pixel:home"));
    assertEquals(24, IconCatalog.textureSize("CUSTOM_BUTTONS"));
    assertEquals(16, IconCatalog.textureSize("TOGGLE_HUD"));
  }

  @Test
  void resolvesTexturePaths() {
    assertEquals(
        Identifier.of("mactouchmc", "textures/gui/icons/pixel/home.png"),
        IconCatalog.texture("pixel:home"));
    assertEquals(
        Identifier.of("mactouchmc", "textures/gui/icons/toggle_hud.png"),
        IconCatalog.texture("TOGGLE_HUD"));
  }
}
