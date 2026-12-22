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
            List.of("A,GAME_SWAP_HANDS,FF0000,PRESS,5", "B,GAME_SWAP_HANDS,FFFFFF,PRESS,7"));
    assertEquals(
        List.of("A,GAME_SWAP_HANDS,FF0000,PRESS,5", "B,GAME_SWAP_HANDS,FFFFFF,PRESS,7"),
        normalized);
  }

  @Test
  void dropsDuplicateKeyIdsAndAssignsTheFirstFreeOne() {
    List<String> normalized =
        ModConfig.normalizeDefinitions(
            List.of(
                "A,GAME_SWAP_HANDS,FF0000,PRESS,5",
                "B,GAME_SWAP_HANDS,FFFFFF,PRESS,5",
                "C,GAME_SWAP_HANDS,00FF00,PRESS,0"));
    assertEquals(
        List.of(
            "A,GAME_SWAP_HANDS,FF0000,PRESS,5",
            "B,GAME_SWAP_HANDS,FFFFFF,PRESS,1",
            "C,GAME_SWAP_HANDS,00FF00,PRESS,0"),
        normalized);
  }

  @Test
  void dropsOutOfRangeKeyIds() {
    List<String> normalized =
        ModConfig.normalizeDefinitions(
            List.of("A,GAME_SWAP_HANDS,FF0000,PRESS,13", "B,GAME_SWAP_HANDS,FFFFFF,PRESS,-5"));
    assertEquals(
        List.of("A,GAME_SWAP_HANDS,FF0000,PRESS,0", "B,GAME_SWAP_HANDS,FFFFFF,PRESS,1"),
        normalized);
  }

  @Test
  void assignsTheLowestFreeKeyIdsWhenMissing() {
    List<String> normalized =
        ModConfig.normalizeDefinitions(
            List.of("A,GAME_SWAP_HANDS,FF0000,PRESS", "B,GAME_SWAP_HANDS,FFFFFF,PRESS"));
    assertEquals(
        List.of("A,GAME_SWAP_HANDS,FF0000,PRESS,0", "B,GAME_SWAP_HANDS,FFFFFF,PRESS,1"),
        normalized);
  }

  @Test
  void normalizesAnEmptyList() {
    assertEquals(List.of(), ModConfig.normalizeDefinitions(List.of()));
  }

  @Test
  void leavesOverflowingButtonsWithoutAKeyId() {
    List<String> definitions = new ArrayList<>();
    for (int index = 0; index < 14; index++) {
      definitions.add("Button" + index + ",GAME_SWAP_HANDS,FF0000,PRESS");
    }

    List<String> normalized = ModConfig.normalizeDefinitions(definitions);
    assertEquals(14, normalized.size());
    assertEquals("Button0,GAME_SWAP_HANDS,FF0000,PRESS,0", normalized.get(0));
    assertEquals("Button12,GAME_SWAP_HANDS,FF0000,PRESS,12", normalized.get(12));
    assertEquals("Button13,GAME_SWAP_HANDS,FF0000,PRESS,-1", normalized.get(13));
  }

  @Test
  void preservesNamesWithCommas() {
    List<String> normalized =
        ModConfig.normalizeDefinitions(List.of("Hello, world,GAME_SWAP_HANDS,FF0000,PRESS,4"));
    assertEquals(List.of("Hello, world,GAME_SWAP_HANDS,FF0000,PRESS,4"), normalized);
  }
}
