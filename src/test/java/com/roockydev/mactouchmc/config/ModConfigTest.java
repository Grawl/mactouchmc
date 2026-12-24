package com.roockydev.mactouchmc.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ModConfigTest {
  @Test
  void keepsValidKeyIds() {
    List<String> normalized =
        ModConfig.normalizeDefinitions(
            List.of("A,lucide:gamepad-2,FF0000,PRESS,5", "B,lucide:gamepad-2,FFFFFF,PRESS,7"));
    assertEquals(
        List.of("A,lucide:gamepad-2,FF0000,PRESS,5", "B,lucide:gamepad-2,FFFFFF,PRESS,7"),
        normalized);
  }

  @Test
  void dropsDuplicateKeyIdsAndAssignsTheFirstFreeOne() {
    List<String> normalized =
        ModConfig.normalizeDefinitions(
            List.of(
                "A,lucide:gamepad-2,FF0000,PRESS,5",
                "B,lucide:gamepad-2,FFFFFF,PRESS,5",
                "C,lucide:gamepad-2,00FF00,PRESS,0"));
    assertEquals(
        List.of(
            "A,lucide:gamepad-2,FF0000,PRESS,5",
            "B,lucide:gamepad-2,FFFFFF,PRESS,1",
            "C,lucide:gamepad-2,00FF00,PRESS,0"),
        normalized);
  }

  @Test
  void dropsOutOfRangeKeyIds() {
    List<String> normalized =
        ModConfig.normalizeDefinitions(
            List.of("A,lucide:gamepad-2,FF0000,PRESS,13", "B,lucide:gamepad-2,FFFFFF,PRESS,-5"));
    assertEquals(
        List.of("A,lucide:gamepad-2,FF0000,PRESS,0", "B,lucide:gamepad-2,FFFFFF,PRESS,1"),
        normalized);
  }

  @Test
  void assignsTheLowestFreeKeyIdsWhenMissing() {
    List<String> normalized =
        ModConfig.normalizeDefinitions(
            List.of("A,lucide:gamepad-2,FF0000,PRESS", "B,lucide:gamepad-2,FFFFFF,PRESS"));
    assertEquals(
        List.of("A,lucide:gamepad-2,FF0000,PRESS,0", "B,lucide:gamepad-2,FFFFFF,PRESS,1"),
        normalized);
  }

  @Test
  void normalizesAnEmptyList() {
    assertEquals(List.of(), ModConfig.normalizeDefinitions(List.of()));
  }

  @Test
  void normalizesTheDefaultTouchBar() {
    assertEquals("custom", ModConfig.normalizeDefaultTouchBar("custom"));
    assertEquals("hotbar", ModConfig.normalizeDefaultTouchBar("hotbar"));
    assertEquals("actions", ModConfig.normalizeDefaultTouchBar("actions"));
    assertEquals("debug", ModConfig.normalizeDefaultTouchBar("debug"));
    assertEquals("hotbar", ModConfig.normalizeDefaultTouchBar("nope"));
    assertEquals("hotbar", ModConfig.normalizeDefaultTouchBar(null));
  }

  @Test
  void normalizesDisabledActionsToKnownIdsInCatalogOrder() {
    assertEquals(
        List.of("hud", "copy_data", "pause_without_pause_menu"),
        ModConfig.normalizeDisabledActions(
            List.of("pause_without_pause_menu", "nope", "copy_data", "hud", "copy_data")));
    assertEquals(List.of(), ModConfig.normalizeDisabledActions(null));
    assertEquals(List.of(), ModConfig.normalizeDisabledActions(List.of("unknown")));
  }

  @Test
  void dropsButtonsBeyondThirteen() {
    List<String> definitions = new ArrayList<>();
    for (int index = 0; index < 14; index++) {
      definitions.add("Button" + index + ",lucide:gamepad-2,FF0000,PRESS");
    }

    List<String> normalized = ModConfig.normalizeDefinitions(definitions);
    assertEquals(13, normalized.size());
    assertEquals("Button0,lucide:gamepad-2,FF0000,PRESS,0", normalized.get(0));
    assertEquals("Button12,lucide:gamepad-2,FF0000,PRESS,12", normalized.get(12));
  }

  @Test
  void preservesNamesWithCommas() {
    List<String> normalized =
        ModConfig.normalizeDefinitions(List.of("Hello, world,lucide:gamepad-2,FF0000,PRESS,4"));
    assertEquals(List.of("Hello, world,lucide:gamepad-2,FF0000,PRESS,4"), normalized);
  }
}
