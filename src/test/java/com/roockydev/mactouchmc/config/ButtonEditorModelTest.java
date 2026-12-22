package com.roockydev.mactouchmc.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class ButtonEditorModelTest {
  private static ButtonEditorModel model(String... definitions) {
    return new ButtonEditorModel(List.of(definitions), "New Button", "TOGGLE_HUD");
  }

  @Test
  void loadsDefinitionsAndSelectsTheFirst() {
    ButtonEditorModel model =
        model("A,GAME_SWAP_HANDS,FF0000,PRESS,4", "B,pixel:home,00FF00,TOGGLE,7");
    assertEquals(2, model.size());
    assertEquals(0, model.selectedIndex());
    assertEquals("A", model.selected().name);
    model.selectNext();
    assertEquals("B", model.selected().name);
    assertEquals("pixel:home", model.selected().icon);
    assertEquals(1, model.selectedIndex());
  }

  @Test
  void selectsByIndex() {
    ButtonEditorModel model =
        model("A,GAME_SWAP_HANDS,FF0000,PRESS,0", "B,GAME_SWAP_HANDS,FFFFFF,PRESS,1");
    model.select(1);
    assertEquals(1, model.selectedIndex());
    assertEquals("B", model.button(1).name);
    model.select(5);
    assertEquals(1, model.selectedIndex());
  }

  @Test
  void wrapsTheSelector() {
    ButtonEditorModel model =
        model("A,GAME_SWAP_HANDS,FF0000,PRESS,0", "B,GAME_SWAP_HANDS,FFFFFF,PRESS,1");
    model.selectNext();
    model.selectNext();
    assertEquals(0, model.selectedIndex());
  }

  @Test
  void addsAButtonWithDefaults() {
    ButtonEditorModel model = model();
    assertTrue(model.isEmpty());
    model.addButton();
    assertEquals(1, model.size());
    assertEquals("New Button", model.selected().name);
    assertEquals("TOGGLE_HUD", model.selected().icon);
    assertEquals(-1, model.selected().keyId);
    assertEquals(0, model.suggestedKeyId());
  }

  @Test
  void updatesTheSelectedButton() {
    ButtonEditorModel model = model("Old,GAME_SWAP_HANDS,FF0000,PRESS,4");
    model.updateSelected(
        "Play", "pixel:gamepad", "#00ff00", TouchBarButtonConfig.ActionType.TOGGLE, 9);
    assertEquals(List.of("Play,pixel:gamepad,00FF00,TOGGLE,9"), model.definitions());
  }

  @Test
  void fallsBackForBlankNameUnknownIconAndBadColor() {
    ButtonEditorModel model = model("Old,GAME_SWAP_HANDS,FF0000,PRESS,4");
    model.updateSelected("  ", "pixel:nope", "not-a-color", null, 4);
    TouchBarButtonConfig selected = model.selected();
    assertEquals("New Button", selected.name);
    assertEquals("TOGGLE_HUD", selected.icon);
    assertEquals("FFFFFF", selected.color);
    assertEquals(TouchBarButtonConfig.ActionType.PRESS, selected.type);
  }

  @Test
  void removesTheSelectedButton() {
    ButtonEditorModel model =
        model("A,GAME_SWAP_HANDS,FF0000,PRESS,0", "B,GAME_SWAP_HANDS,FFFFFF,PRESS,1");
    model.selectNext();
    model.removeSelected();
    assertEquals(1, model.size());
    assertEquals("A", model.selected().name);
    model.removeSelected();
    assertTrue(model.isEmpty());
    assertNull(model.selected());
  }

  @Test
  void suggestsTheFirstFreeKeyId() {
    ButtonEditorModel model =
        model(
            "A,GAME_SWAP_HANDS,FF0000,PRESS,0",
            "B,GAME_SWAP_HANDS,FFFFFF,PRESS,1",
            "C,GAME_SWAP_HANDS,FFFFFF,PRESS,4");
    model.addButton();
    assertEquals(2, model.suggestedKeyId());
    model.selectNext();
    assertEquals(0, model.suggestedKeyId());
  }

  @Test
  void normalizesDuplicateKeysOnSave() {
    ButtonEditorModel model =
        model("A,GAME_SWAP_HANDS,FF0000,PRESS,5", "B,GAME_SWAP_HANDS,FFFFFF,PRESS,5");
    assertEquals(
        List.of("A,GAME_SWAP_HANDS,FF0000,PRESS,5", "B,GAME_SWAP_HANDS,FFFFFF,PRESS,0"),
        model.normalizedDefinitions());
    model.applyNormalized();
    assertEquals(5, model.selected().keyId);
    model.selectNext();
    assertEquals(0, model.selected().keyId);
  }
}
