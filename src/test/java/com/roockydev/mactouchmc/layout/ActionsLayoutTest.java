package com.roockydev.mactouchmc.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ActionsLayoutTest {
  @Test
  void increasesRenderDistanceOnATap() {
    assertEquals(6, ActionsLayout.nextRenderDistance(5, false));
    assertEquals(3, ActionsLayout.nextRenderDistance(2, false));
    assertEquals(2, ActionsLayout.nextRenderDistance(32, false));
  }

  @Test
  void decreasesRenderDistanceWithShift() {
    assertEquals(4, ActionsLayout.nextRenderDistance(5, true));
    assertEquals(32, ActionsLayout.nextRenderDistance(2, true));
    assertEquals(31, ActionsLayout.nextRenderDistance(32, true));
  }

  @Test
  void cyclesAllFourGamemodesOnATap() {
    assertEquals("creative", ActionsLayout.gamemodeTarget("survival", false, null));
    assertEquals("adventure", ActionsLayout.gamemodeTarget("creative", false, null));
    assertEquals("spectator", ActionsLayout.gamemodeTarget("adventure", false, null));
    assertEquals("survival", ActionsLayout.gamemodeTarget("spectator", false, null));
    assertEquals("creative", ActionsLayout.gamemodeTarget("unknown", false, null));
  }

  @Test
  void returnsToThePreviousGamemodeWithShift() {
    assertEquals("survival", ActionsLayout.gamemodeTarget("creative", true, "survival"));
    assertEquals("creative", ActionsLayout.gamemodeTarget("spectator", true, "creative"));
    assertEquals("adventure", ActionsLayout.gamemodeTarget("creative", true, null));
    assertEquals("adventure", ActionsLayout.gamemodeTarget("creative", true, "creative"));
    assertEquals("hn:heart", ActionsLayout.gamemodeIcon("survival"));
    assertEquals("hn:crown", ActionsLayout.gamemodeIcon("creative"));
    assertEquals("hn:globe", ActionsLayout.gamemodeIcon("adventure"));
    assertEquals("hn:eye", ActionsLayout.gamemodeIcon("spectator"));
    assertEquals("hn:shuffle", ActionsLayout.gamemodeIcon("unknown"));
    assertEquals("hn:heart", ActionsLayout.gamemodeIcon("creative", true, "survival"));
    assertEquals("hn:crown", ActionsLayout.gamemodeIcon("creative", true, "creative"));
    assertEquals("hn:crown", ActionsLayout.gamemodeIcon("creative", false, "survival"));
  }

  @Test
  void copiesCoordinatesInTheVanillaF3CFormat() {
    assertEquals(
        "/execute in minecraft:overworld run tp @s 1.50 64.00 -2.25 90.00 -15.00",
        ActionsLayout.copyLocationCommand("minecraft:overworld", 1.5, 64.0, -2.25, 90.0, -15.0));
    assertEquals(
        "/execute in minecraft:the_nether run tp @s 0.00 128.00 0.00 180.00 45.00",
        ActionsLayout.copyLocationCommand("minecraft:the_nether", 0.0, 128.0, 0.0, 180.0, 45.0));
  }

  @Test
  void flipsTheRenderDistanceIconWithShift() {
    assertEquals("hn:expand", ActionsLayout.renderDistanceIcon(false));
    assertEquals("hn:collapse", ActionsLayout.renderDistanceIcon(true));
  }
}
