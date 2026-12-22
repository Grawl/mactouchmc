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
  void alternatesCreativeAndSpectator() {
    assertEquals("spectator", ActionsLayout.nextGamemode(true));
    assertEquals("creative", ActionsLayout.nextGamemode(false));
  }

  @Test
  void flipsTheRenderDistanceIconWithShift() {
    assertEquals("pixel:expand", ActionsLayout.renderDistanceIcon(false));
    assertEquals("pixel:collapse", ActionsLayout.renderDistanceIcon(true));
  }
}
