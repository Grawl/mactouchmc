package com.roockydev.mactouchmc.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        String json = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        for (ActionButton action : ActionButton.values()) {
          assertTrue(
              json.contains("\"" + action.labelKey() + "\""),
              locale + " lacks label for " + action.id());
          assertTrue(
              json.contains("\"" + action.descriptionKey() + "\""),
              locale + " lacks description for " + action.id());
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
    assertEquals(6, ActionButton.inGroup(ActionButton.Group.DEBUG).size());
    assertEquals(
        ActionButton.values().length,
        ActionButton.inGroup(ActionButton.Group.QUICK).size()
            + ActionButton.inGroup(ActionButton.Group.DEBUG).size());
  }
}
