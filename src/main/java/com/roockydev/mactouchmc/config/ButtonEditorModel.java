package com.roockydev.mactouchmc.config;

import com.roockydev.mactouchmc.IconCatalog;
import java.util.ArrayList;
import java.util.List;

/** State of the button editor: the edited buttons, the selected index and the form operations. */
public class ButtonEditorModel {
  private final List<TouchBarButtonConfig> buttons = new ArrayList<>();
  private final String newButtonName;
  private final String newButtonIcon;
  private int selectedIndex;

  public ButtonEditorModel(List<String> definitions, String newButtonName, String newButtonIcon) {
    this.newButtonName = newButtonName;
    this.newButtonIcon = IconCatalog.normalize(newButtonIcon);

    for (String definition : definitions) {
      this.buttons.add(ConfigParser.parse(definition));
    }

    this.selectedIndex = this.buttons.isEmpty() ? -1 : 0;
  }

  public int size() {
    return this.buttons.size();
  }

  public boolean isEmpty() {
    return this.buttons.isEmpty();
  }

  public int selectedIndex() {
    return this.selectedIndex;
  }

  public TouchBarButtonConfig selected() {
    if (this.selectedIndex < 0 || this.selectedIndex >= this.buttons.size()) {
      return null;
    }

    return this.buttons.get(this.selectedIndex);
  }

  public TouchBarButtonConfig button(int index) {
    return this.buttons.get(index);
  }

  public void select(int index) {
    if (index >= 0 && index < this.buttons.size()) {
      this.selectedIndex = index;
    }
  }

  public void selectNext() {
    if (!this.buttons.isEmpty()) {
      this.selectedIndex = (this.selectedIndex + 1) % this.buttons.size();
    }
  }

  public void addButton() {
    TouchBarButtonConfig config = new TouchBarButtonConfig();
    config.name = this.newButtonName;
    config.icon = this.newButtonIcon;
    config.color = "FFFFFF";
    config.type = TouchBarButtonConfig.ActionType.PRESS;
    config.keyId = -1;
    this.buttons.add(config);
    this.selectedIndex = this.buttons.size() - 1;
  }

  public void removeSelected() {
    if (this.selectedIndex < 0 || this.selectedIndex >= this.buttons.size()) {
      return;
    }

    this.buttons.remove(this.selectedIndex);
    if (this.buttons.isEmpty()) {
      this.selectedIndex = -1;
    } else {
      this.selectedIndex = Math.min(this.selectedIndex, this.buttons.size() - 1);
    }
  }

  /** First key id 0-12 that no other button uses, or 12 when all are taken. */
  public int suggestedKeyId() {
    List<Integer> used = new ArrayList<>();
    for (int index = 0; index < this.buttons.size(); index++) {
      if (index == this.selectedIndex) {
        continue;
      }

      int keyId = this.buttons.get(index).keyId;
      if (keyId >= 0 && keyId <= TouchBarButtonConfig.MAX_KEY_ID) {
        used.add(keyId);
      }
    }

    for (int keyId = 0; keyId <= TouchBarButtonConfig.MAX_KEY_ID; keyId++) {
      if (!used.contains(keyId)) {
        return keyId;
      }
    }

    return TouchBarButtonConfig.MAX_KEY_ID;
  }

  /**
   * Writes the form fields into the selected button; blank names, unknown icons and bad colours
   * fall back.
   */
  public void updateSelected(
      String name, String icon, String color, TouchBarButtonConfig.ActionType type, int keyId) {
    TouchBarButtonConfig config = this.selected();
    if (config == null) {
      return;
    }

    String trimmedName = name == null ? "" : name.trim();
    config.name = trimmedName.isEmpty() ? this.newButtonName : trimmedName;
    config.icon = IconCatalog.normalize(icon);
    config.color = ConfigParser.normalizeColor(color);
    config.type = type == null ? TouchBarButtonConfig.ActionType.PRESS : type;
    config.keyId =
        keyId >= 0 && keyId <= TouchBarButtonConfig.MAX_KEY_ID ? keyId : this.suggestedKeyId();
  }

  public List<String> definitions() {
    List<String> definitions = new ArrayList<>();
    for (TouchBarButtonConfig config : this.buttons) {
      definitions.add(ConfigParser.serialize(config));
    }

    return definitions;
  }

  /** Serialises the buttons and lets the mod deduplicate key ids and assign free ones. */
  public List<String> normalizedDefinitions() {
    return ModConfig.normalizeDefinitions(this.definitions());
  }

  /**
   * Rebuilds the buttons from the normalised definitions so the form shows the assigned key ids.
   */
  public void applyNormalized() {
    List<String> normalized = this.normalizedDefinitions();
    this.buttons.clear();
    for (String definition : normalized) {
      this.buttons.add(ConfigParser.parse(definition));
    }

    if (this.buttons.isEmpty()) {
      this.selectedIndex = -1;
    } else {
      this.selectedIndex = Math.min(this.selectedIndex, this.buttons.size() - 1);
    }
  }
}
