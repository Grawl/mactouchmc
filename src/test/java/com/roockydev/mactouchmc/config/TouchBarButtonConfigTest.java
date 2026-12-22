package com.roockydev.mactouchmc.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TouchBarButtonConfigTest {
  @Test
  void mapsKeyIdsToF13ThroughF25() {
    // GLFW F13 is 302 and F25 is 314: keyId 0 presses F13, keyId 12 presses F25, never F12.
    assertEquals(302, TouchBarButtonConfig.virtualKeyCode(0));
    assertEquals(314, TouchBarButtonConfig.virtualKeyCode(TouchBarButtonConfig.MAX_KEY_ID));
  }
}
