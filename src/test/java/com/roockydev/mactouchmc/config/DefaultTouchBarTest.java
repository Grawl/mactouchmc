package com.roockydev.mactouchmc.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DefaultTouchBarTest {
  @Test
  void exposesFourDistinctModes() {
    Set<String> ids = new HashSet<>();
    for (DefaultTouchBar bar : DefaultTouchBar.values()) {
      assertTrue(ids.add(bar.id()), "duplicate default bar id " + bar.id());
    }
    assertEquals(List.of("custom", "hotbar", "debug", "actions"), DefaultTouchBar.ids());
    assertEquals(DefaultTouchBar.CUSTOM, DefaultTouchBar.byId("custom"));
    assertEquals(DefaultTouchBar.ACTIONS, DefaultTouchBar.byId("actions"));
    assertNull(DefaultTouchBar.byId("nope"));
  }

  @Test
  void normalizesUnknownAndMissingModesToTheHotbar() {
    for (DefaultTouchBar bar : DefaultTouchBar.values()) {
      assertEquals(bar, DefaultTouchBar.normalize(bar.id()));
    }
    assertEquals(DefaultTouchBar.HOTBAR, DefaultTouchBar.normalize("nope"));
    assertEquals(DefaultTouchBar.HOTBAR, DefaultTouchBar.normalize(null));
  }

  @Test
  void everyModeHasALabelInBothLocales() throws Exception {
    for (String locale : List.of("en_us", "ru_ru")) {
      try (InputStream stream =
          DefaultTouchBarTest.class.getResourceAsStream(
              "/assets/mactouchmc/lang/" + locale + ".json")) {
        assertNotNull(stream, "missing locale " + locale);
        JsonObject json =
            JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
                .getAsJsonObject();
        for (DefaultTouchBar bar : DefaultTouchBar.values()) {
          assertTrue(json.has(bar.labelKey()), locale + " lacks label for " + bar.id());
          assertTrue(!json.get(bar.labelKey()).getAsString().isBlank());
        }
      }
    }
  }
}
