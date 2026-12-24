package com.roockydev.mactouchmc.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.roockydev.mactouchmc.IconCatalog;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ActionButtonTest {
  @Test
  void idsAreUnique() {
    Set<String> ids = new HashSet<>();
    for (ActionButton action : ActionButton.values()) {
      assertTrue(ids.add(action.id()), "duplicate action id: " + action.id());
    }
  }

  @Test
  void everyActionUsesABundledIcon() {
    for (ActionButton action : ActionButton.values()) {
      assertTrue(IconCatalog.isIcon(action.icon()), "missing icon for " + action.id());
      assertEquals(
          action.icon(),
          IconCatalog.normalize(action.icon()),
          "non-canonical icon for " + action.id());
    }
  }

  @Test
  void pointsEachActionAtALabelAndDescriptionKey() {
    for (ActionButton action : ActionButton.values()) {
      assertEquals("mactouchmc.action." + action.id(), action.labelKey());
      assertEquals(action.labelKey() + ".description", action.descriptionKey());
    }
  }

  @Test
  void everyActionHasLabelAndDescriptionInBothLocales() throws Exception {
    for (String locale : List.of("en_us", "ru_ru")) {
      try (InputStream stream =
          ActionButtonTest.class.getResourceAsStream(
              "/assets/mactouchmc/lang/" + locale + ".json")) {
        assertNotNull(stream, "missing locale " + locale);
        JsonObject json =
            JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
                .getAsJsonObject();
        for (ActionButton action : ActionButton.values()) {
          assertTrue(json.has(action.labelKey()), locale + " lacks label for " + action.id());
          assertFalse(json.get(action.labelKey()).getAsString().isBlank());
          assertTrue(
              json.has(action.descriptionKey()), locale + " lacks description for " + action.id());
          String description = json.get(action.descriptionKey()).getAsString();
          assertFalse(description.isBlank());
          // Two lines fit at 427 px wide and three at 320 px: 80 characters is the safe bound.
          assertTrue(
              description.length() <= 80,
              locale + " description too long for " + action.id() + ": " + description.length());
          assertFalse(
              description.contains("F3+") || description.matches(".*\\(F\\d.*"),
              locale + " description repeats the shortcut for " + action.id());
        }
      }
    }
  }

  @Test
  void filtersDisabledActionsOutOfAGroup() {
    List<ActionButton> quick =
        ActionButton.enabled(ActionButton.Group.QUICK, List.of("hud", "cycle_gamemode"));
    assertEquals(6, quick.size());
    assertTrue(
        quick.stream()
            .noneMatch(
                action -> action == ActionButton.HUD || action == ActionButton.CYCLE_GAMEMODE));
    List<String> allDebug =
        ActionButton.inGroup(ActionButton.Group.DEBUG).stream().map(ActionButton::id).toList();
    assertTrue(ActionButton.enabled(ActionButton.Group.DEBUG, allDebug).isEmpty());
    assertEquals(8, ActionButton.enabled(ActionButton.Group.QUICK, null).size());
  }

  @Test
  void splitsQuickAndDebugActions() {
    assertEquals(8, ActionButton.inGroup(ActionButton.Group.QUICK).size());
    assertEquals(14, ActionButton.inGroup(ActionButton.Group.DEBUG).size());
    assertEquals(
        ActionButton.values().length,
        ActionButton.inGroup(ActionButton.Group.QUICK).size()
            + ActionButton.inGroup(ActionButton.Group.DEBUG).size());
  }
}
