package com.roockydev.mactouchmc.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.Test;

class ButtonEditorModelTest {
  private static ButtonEditorModel model(String... definitions) {
    return new ButtonEditorModel(List.of(definitions), "New Button", "lucide:eye");
  }

  @Test
  void loadsDefinitionsAndSelectsTheFirst() {
    ButtonEditorModel model =
        model("A,lucide:gamepad-2,FF0000,PRESS,4", "B,lucide:home,00FF00,TOGGLE,7");
    assertEquals(2, model.size());
    assertEquals(0, model.selectedIndex());
    assertEquals("A", model.selected().name);
    model.select(1);
    assertEquals("B", model.selected().name);
    assertEquals("lucide:home", model.selected().icon);
    assertEquals(1, model.selectedIndex());
  }

  @Test
  void selectsByIndex() {
    ButtonEditorModel model =
        model("A,lucide:gamepad-2,FF0000,PRESS,0", "B,lucide:gamepad-2,FFFFFF,PRESS,1");
    model.select(1);
    assertEquals(1, model.selectedIndex());
    assertEquals("B", model.button(1).name);
    model.select(5);
    assertEquals(1, model.selectedIndex());
  }

  @Test
  void addsAButtonWithDefaults() {
    ButtonEditorModel model = model();
    assertEquals(0, model.size());
    model.addButton();
    assertEquals(1, model.size());
    assertEquals("New Button", model.selected().name);
    assertEquals("lucide:eye", model.selected().icon);
    assertEquals(-1, model.selected().keyId);
    assertEquals(0, model.suggestedKeyId());
  }

  @Test
  void updatesTheSelectedButton() {
    ButtonEditorModel model = model("Old,lucide:gamepad-2,FF0000,PRESS,4");
    model.updateSelected(
        "Play", "lucide:gamepad-2", "#00ff00", TouchBarButtonConfig.ActionType.TOGGLE, 9);
    assertEquals(List.of("Play,lucide:gamepad-2,00FF00,TOGGLE,9"), model.definitions());
  }

  @Test
  void fallsBackForBlankNameUnknownIconAndBadColor() {
    ButtonEditorModel model = model("Old,lucide:gamepad-2,FF0000,PRESS,4");
    model.updateSelected("  ", "lucide:nope", "not-a-color", null, 4);
    TouchBarButtonConfig selected = model.selected();
    assertEquals("New Button", selected.name);
    assertEquals("lucide:eye", selected.icon);
    assertEquals("FFFFFF", selected.color);
    assertEquals(TouchBarButtonConfig.ActionType.PRESS, selected.type);
  }

  @Test
  void removesTheSelectedButton() {
    ButtonEditorModel model =
        model("A,lucide:gamepad-2,FF0000,PRESS,0", "B,lucide:gamepad-2,FFFFFF,PRESS,1");
    model.select(1);
    model.removeSelected();
    assertEquals(1, model.size());
    assertEquals("A", model.selected().name);
    model.removeSelected();
    assertEquals(0, model.size());
    assertNull(model.selected());
  }

  @Test
  void suggestsTheFirstFreeKeyId() {
    ButtonEditorModel model =
        model(
            "A,lucide:gamepad-2,FF0000,PRESS,0",
            "B,lucide:gamepad-2,FFFFFF,PRESS,1",
            "C,lucide:gamepad-2,FFFFFF,PRESS,4");
    model.addButton();
    assertEquals(2, model.suggestedKeyId());
    model.select(0);
    assertEquals(0, model.suggestedKeyId());
  }

  @Test
  void normalizesDuplicateKeysOnSave() {
    ButtonEditorModel model =
        model("A,lucide:gamepad-2,FF0000,PRESS,5", "B,lucide:gamepad-2,FFFFFF,PRESS,5");
    assertEquals(
        List.of("A,lucide:gamepad-2,FF0000,PRESS,5", "B,lucide:gamepad-2,FFFFFF,PRESS,0"),
        model.normalizedDefinitions());
    model.applyNormalized();
    assertEquals(5, model.selected().keyId);
    model.select(1);
    assertEquals(0, model.selected().keyId);
  }
}
