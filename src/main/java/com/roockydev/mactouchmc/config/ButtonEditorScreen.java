package com.roockydev.mactouchmc.config;

import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.Lang;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/**
 * Form editor for the custom Touch Bar buttons: name, icon, colour, press/toggle and virtual key.
 */
public class ButtonEditorScreen extends Screen {
  private static final int PANEL_WIDTH = 440;
  private static final String[] PALETTE = {
    "000000", "FFFFFF", "808080", "C0C0C0", "FF0000", "FF8000", "FFFF00", "80FF00",
    "00FF00", "00FF80", "00FFFF", "0080FF", "0000FF", "8000FF", "FF00FF", "FF0080"
  };

  private final Screen parent;
  private final ButtonEditorModel model;
  private String draftName;
  private String draftIcon;
  private String draftColor;
  private TouchBarButtonConfig.ActionType draftType = TouchBarButtonConfig.ActionType.PRESS;
  private int draftKeyId;
  private int draftIndex = -1;
  private String status;

  private TextFieldWidget nameField;
  private TextFieldWidget colorField;
  private ButtonWidget selectorButton;
  private ButtonWidget iconButton;
  private ButtonWidget typeButton;
  private ButtonWidget keyButton;
  private ButtonWidget deleteButton;

  public ButtonEditorScreen(Screen parent) {
    super(Text.translatable("mactouchmc.editor.title"));
    this.parent = parent;
    this.model =
        new ButtonEditorModel(
            ModConfig.getInstance().buttonDefinitions,
            Lang.tr("mactouchmc.editor.new_button"),
            IconCatalog.DEFAULT_ICON);
  }

  @Override
  protected void init() {
    if (this.draftName == null || this.draftIndex != this.model.selectedIndex()) {
      this.syncDrafts();
    }

    int left = this.panelLeft();
    int bottom = this.bottomY();
    boolean hasSelection = this.model.selected() != null;

    this.selectorButton =
        ButtonWidget.builder(this.selectorText(), button -> this.selectNext())
            .position(left, 26)
            .size(220, 20)
            .build();
    this.selectorButton.active = this.model.size() > 0;
    this.addDrawableChild(this.selectorButton);
    this.addDrawableChild(
        ButtonWidget.builder(Text.translatable("mactouchmc.editor.add"), button -> this.addButton())
            .position(left + 226, 26)
            .size(100, 20)
            .build());
    this.deleteButton =
        ButtonWidget.builder(
                Text.translatable("mactouchmc.editor.delete"), button -> this.removeButton())
            .position(left + 332, 26)
            .size(100, 20)
            .build();
    this.deleteButton.active = hasSelection;
    this.addDrawableChild(this.deleteButton);

    if (hasSelection) {
      this.nameField =
          new TextFieldWidget(this.textRenderer, left + 110, 54, 310, 20, Text.empty());
      this.nameField.setMaxLength(48);
      this.nameField.setText(this.draftName);
      this.nameField.setChangedListener(value -> this.draftName = value);
      this.addDrawableChild(this.nameField);

      this.iconButton =
          ButtonWidget.builder(this.iconText(), button -> this.openIconPicker())
              .position(left + 110, 82)
              .size(220, 22)
              .build();
      this.addDrawableChild(this.iconButton);

      this.colorField =
          new TextFieldWidget(this.textRenderer, left + 110, 112, 80, 20, Text.empty());
      this.colorField.setMaxLength(8);
      this.colorField.setText(this.draftColor);
      this.colorField.setChangedListener(value -> this.draftColor = value);
      this.addDrawableChild(this.colorField);

      for (int index = 0; index < PALETTE.length; index++) {
        String hex = PALETTE[index];
        this.addDrawableChild(
            ButtonWidget.builder(Text.empty(), button -> this.setColor(hex))
                .position(left + 12 + index * 26, 140)
                .size(20, 20)
                .build());
      }

      this.typeButton =
          ButtonWidget.builder(
                  this.typeText(),
                  button -> {
                    this.draftType =
                        this.draftType == TouchBarButtonConfig.ActionType.PRESS
                            ? TouchBarButtonConfig.ActionType.TOGGLE
                            : TouchBarButtonConfig.ActionType.PRESS;
                    button.setMessage(this.typeText());
                  })
              .position(left + 110, 170)
              .size(120, 20)
              .build();
      this.addDrawableChild(this.typeButton);

      this.keyButton =
          ButtonWidget.builder(
                  this.keyText(),
                  button -> {
                    this.draftKeyId = (this.draftKeyId + 1) % (TouchBarButtonConfig.MAX_KEY_ID + 1);
                    button.setMessage(this.keyText());
                  })
              .position(left + 330, 170)
              .size(90, 20)
              .build();
      this.addDrawableChild(this.keyButton);
    } else {
      this.nameField = null;
      this.colorField = null;
      this.iconButton = null;
      this.typeButton = null;
      this.keyButton = null;
    }

    this.addDrawableChild(
        ButtonWidget.builder(
                Text.translatable("mactouchmc.editor.save"), button -> this.save(false))
            .position(this.width / 2 - 110, bottom)
            .size(100, 20)
            .build());
    this.addDrawableChild(
        ButtonWidget.builder(Text.translatable("mactouchmc.editor.done"), button -> this.save(true))
            .position(this.width / 2 + 10, bottom)
            .size(100, 20)
            .build());
  }

  private int panelLeft() {
    return Math.max(8, (this.width - PANEL_WIDTH) / 2);
  }

  private int bottomY() {
    return Math.max(206, this.height - 28);
  }

  private void syncDrafts() {
    TouchBarButtonConfig selected = this.model.selected();
    if (selected == null) {
      this.draftName = null;
      this.draftIcon = null;
      this.draftColor = null;
      this.draftType = TouchBarButtonConfig.ActionType.PRESS;
      this.draftKeyId = 0;
      this.draftIndex = -1;
      return;
    }

    this.draftName = selected.name;
    this.draftIcon = IconCatalog.normalize(selected.icon);
    this.draftColor = ConfigParser.normalizeColor(selected.color);
    this.draftType = selected.type;
    this.draftKeyId =
        selected.keyId >= 0 && selected.keyId <= TouchBarButtonConfig.MAX_KEY_ID
            ? selected.keyId
            : this.model.suggestedKeyId();
    this.draftIndex = this.model.selectedIndex();
  }

  private void commitDrafts() {
    if (this.model.selected() == null) {
      return;
    }

    this.model.updateSelected(
        this.draftName, this.draftIcon, this.draftColor, this.draftType, this.draftKeyId);
    this.syncDrafts();
  }

  private void selectNext() {
    this.commitDrafts();
    this.model.selectNext();
    this.syncDrafts();
    this.status = null;
    this.client.setScreen(this);
  }

  private void addButton() {
    this.commitDrafts();
    this.model.addButton();
    this.syncDrafts();
    this.status = null;
    this.client.setScreen(this);
  }

  private void removeButton() {
    this.model.removeSelected();
    this.syncDrafts();
    this.status = null;
    this.client.setScreen(this);
  }

  private void openIconPicker() {
    this.commitDrafts();
    this.syncDrafts();
    this.client.setScreen(new IconPickerScreen(this, this.draftIcon));
  }

  void pickIcon(String key) {
    this.draftIcon = IconCatalog.normalize(key);
    this.status = null;
    this.client.setScreen(this);
  }

  private void setColor(String hex) {
    this.draftColor = hex;
    if (this.colorField != null) {
      this.colorField.setText(hex);
    }
  }

  private void save(boolean close) {
    this.commitDrafts();
    ModConfig.applyDefinitions(this.model.normalizedDefinitions());
    this.model.applyNormalized();
    this.syncDrafts();
    this.status = Lang.tr("mactouchmc.editor.saved");
    if (close) {
      this.close();
    } else {
      this.client.setScreen(this);
    }
  }

  @Override
  public void close() {
    this.client.setScreen(this.parent);
  }

  private Text selectorText() {
    TouchBarButtonConfig selected = this.model.selected();
    if (selected == null) {
      return Text.translatable("mactouchmc.editor.no_buttons");
    }

    String key =
        selected.keyId >= 0 && selected.keyId <= TouchBarButtonConfig.MAX_KEY_ID
            ? "F" + (13 + selected.keyId)
            : "-";
    return Text.translatable(
        "mactouchmc.editor.selector",
        this.model.selectedIndex() + 1,
        this.model.size(),
        selected.name,
        key);
  }

  private Text iconText() {
    return Text.translatable(
        "mactouchmc.editor.icon_button", IconCatalog.displayName(this.draftIcon));
  }

  private Text typeText() {
    return Text.translatable(
        "mactouchmc.editor.type_button",
        Text.translatable(
            this.draftType == TouchBarButtonConfig.ActionType.PRESS
                ? "mactouchmc.editor.press"
                : "mactouchmc.editor.toggle"));
  }

  private Text keyText() {
    return Text.translatable("mactouchmc.editor.key_button", "F" + (13 + this.draftKeyId));
  }

  private static int colorArgb(String hex) {
    try {
      return 0xFF000000 | Integer.parseInt(ConfigParser.normalizeColor(hex), 16);
    } catch (NumberFormatException error) {
      return 0xFFFFFFFF;
    }
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    this.renderBackground(context, mouseX, mouseY, delta);
    int left = this.panelLeft();
    int bottom = this.bottomY();
    int panelBottom = Math.min(this.height, bottom + 26);
    context.fill(left - 8, 18, left + PANEL_WIDTH + 8, panelBottom, 0x90000000);
    context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 6, 0xFFFFFF);

    boolean hasSelection = this.model.selected() != null;
    if (hasSelection) {
      context.drawText(
          this.textRenderer, Lang.tr("mactouchmc.editor.name"), left + 8, 60, 0xA0A0A0, false);
      context.drawText(
          this.textRenderer, Lang.tr("mactouchmc.editor.icon"), left + 8, 90, 0xA0A0A0, false);
      context.drawTexture(
          RenderPipelines.GUI_TEXTURED,
          IconCatalog.texture(this.draftIcon),
          left + 74,
          82,
          0.0F,
          0.0F,
          24,
          24,
          32,
          32);
      context.drawText(
          this.textRenderer, Lang.tr("mactouchmc.editor.color"), left + 8, 118, 0xA0A0A0, false);
      int argb = colorArgb(this.draftColor);
      context.fill(left + 198, 112, left + 218, 132, argb);
      context.fill(left + 197, 111, left + 219, 112, 0xFFFFFFFF);
      context.fill(left + 197, 132, left + 219, 133, 0xFFFFFFFF);
      context.fill(left + 197, 111, left + 198, 133, 0xFFFFFFFF);
      context.fill(left + 218, 111, left + 219, 133, 0xFFFFFFFF);
      context.drawText(
          this.textRenderer, Lang.tr("mactouchmc.editor.type"), left + 8, 176, 0xA0A0A0, false);
      context.drawText(
          this.textRenderer, Lang.tr("mactouchmc.editor.key"), left + 250, 176, 0xA0A0A0, false);
    } else {
      context.drawCenteredTextWithShadow(
          this.textRenderer, Lang.tr("mactouchmc.editor.empty"), this.width / 2, 110, 0xA0A0A0);
    }

    super.render(context, mouseX, mouseY, delta);

    if (hasSelection) {
      String selectedColor = ConfigParser.normalizeColor(this.draftColor);
      for (int index = 0; index < PALETTE.length; index++) {
        int x = left + 12 + index * 26;
        int y = 140;
        context.fill(x + 1, y + 1, x + 19, y + 19, colorArgb(PALETTE[index]));
        if (PALETTE[index].equals(selectedColor)) {
          context.fill(x, y, x + 20, y + 1, 0xFFFFFFFF);
          context.fill(x, y + 19, x + 20, y + 20, 0xFFFFFFFF);
          context.fill(x, y, x + 1, y + 20, 0xFFFFFFFF);
          context.fill(x + 19, y, x + 20, y + 20, 0xFFFFFFFF);
        }
      }
    }

    if (this.status != null) {
      context.drawCenteredTextWithShadow(
          this.textRenderer, this.status, this.width / 2, bottom - 16, 0x80FF80);
    }
  }
}
