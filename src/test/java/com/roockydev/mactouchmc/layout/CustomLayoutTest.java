package com.roockydev.mactouchmc.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class CustomLayoutTest {
  @Test
  void announcesTheButtonOnlyInGame() {
    assertEquals("ПКМ", CustomLayout.customButtonFeedback("ПКМ", false));
    assertNull(CustomLayout.customButtonFeedback("ПКМ", true));
  }
}
