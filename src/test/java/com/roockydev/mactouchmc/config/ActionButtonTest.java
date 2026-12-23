package com.roockydev.mactouchmc.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.roockydev.mactouchmc.IconCatalog;
import java.util.HashSet;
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
    }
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

  @Test
  void findsActionsById() {
    assertEquals(ActionButton.HUD, ActionButton.byId("hud"));
    assertEquals(
        ActionButton.PAUSE_WITHOUT_PAUSE_MENU, ActionButton.byId("pause_without_pause_menu"));
    assertNull(ActionButton.byId("nope"));
  }
}
