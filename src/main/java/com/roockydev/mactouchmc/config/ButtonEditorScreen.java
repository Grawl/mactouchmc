package com.roockydev.mactouchmc.config;

import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.Lang;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/**
 * Form editor for the custom Touch Bar buttons: button list, name, icon, colour, press/toggle and
 * virtual key.
 */
public class ButtonEditorScreen extends Screen {
  private static final int PANEL_WIDTH = 440;
  private static final int LIST_WIDTH = 118;
  private static final int LIST_TOP = 30;
  private static final int LIST_ROW_HEIGHT = 17;
  private static final int LIST_ROW_STEP = 18;
  private static final int LABEL_X_OFFSET = 128;
  private static final int CONTROL_X_OFFSET = 192;
  private static final int CONTROL_WIDTH = 244;
  private static final int KEY_COLUMNS = 7;
  private static final int KEY_BUTTON_WIDTH = 36;
  private static final int KEY_BUTTON_HEIGHT = 18;
  private static final int KEY_ROW_TOP = 182;
  private static final int KEY_ROW_STEP = 20;
  private static final int COLOR_ROW_TOP = 92;
  private static final int PALETTE_TOP = 118;
  private static final int PALETTE_STEP = 18;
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
  private ButtonWidget iconButton;
  private ButtonWidget typeButton;
  private ButtonWidget deleteButton;
  private ButtonWidget addButton;
  private final List<ButtonWidget> listButtons = new ArrayList<>();
  private final List<ButtonWidget> keyButtons = new ArrayList<>();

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

    this.listButtons.clear();
    this.keyButtons.clear();
    int left = this.panelLeft();
    int bottom = this.bottomY();
    boolean hasSelection = this.model.selected() != null;

    for (int index = 0; index < this.model.size(); index++) {
      int buttonIndex = index;
      String label = this.textRenderer.trimToWidth(this.model.button(index).name, LIST_WIDTH - 10);
      ButtonWidget row =
          ButtonWidget.builder(Text.literal(label), button -> this.selectButton(buttonIndex))
              .position(left, LIST_TOP + index * LIST_ROW_STEP)
              .size(LIST_WIDTH, LIST_ROW_HEIGHT)
              .build();
      this.listButtons.add(row);
      this.addDrawableChild(row);
    }

    this.addButton =
        ButtonWidget.builder(Text.translatable("mactouchmc.editor.add"), button -> this.addButton())
            .position(left, bottom)
            .size(76, 20)
            .build();
    this.addButton.active = this.model.size() <= TouchBarButtonConfig.MAX_KEY_ID;
    this.addDrawableChild(this.addButton);
    this.deleteButton =
        ButtonWidget.builder(
                Text.translatable("mactouchmc.editor.delete"), button -> this.removeButton())
            .position(left + 80, bottom)
            .size(76, 20)
            .build();
    this.deleteButton.active = hasSelection;
    this.addDrawableChild(this.deleteButton);

    if (hasSelection) {
      this.nameField =
          new TextFieldWidget(
              this.textRenderer, left + CONTROL_X_OFFSET, 32, CONTROL_WIDTH, 20, Text.empty());
      this.nameField.setMaxLength(48);
      this.nameField.setText(this.draftName);
      this.nameField.setChangedListener(value -> this.draftName = value);
      this.addDrawableChild(this.nameField);

      this.iconButton =
          ButtonWidget.builder(this.iconText(), button -> this.openIconPicker())
              .position(left + CONTROL_X_OFFSET + 30, 62)
              .size(CONTROL_WIDTH - 30, 20)
              .build();
      this.addDrawableChild(this.iconButton);

      this.colorField =
          new TextFieldWidget(
              this.textRenderer, left + CONTROL_X_OFFSET, COLOR_ROW_TOP, 70, 20, Text.empty());
      this.colorField.setMaxLength(8);
      this.colorField.setText(this.draftColor);
      this.colorField.setChangedListener(value -> this.draftColor = value);
      this.addDrawableChild(this.colorField);

      for (int index = 0; index < PALETTE.length; index++) {
        String hex = PALETTE[index];
        this.addDrawableChild(
            ButtonWidget.builder(Text.empty(), button -> this.setColor(hex))
                .position(left + LABEL_X_OFFSET + index * PALETTE_STEP, PALETTE_TOP)
                .size(16, 16)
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
              .position(left + CONTROL_X_OFFSET, 142)
              .size(120, 20)
              .build();
      this.addDrawableChild(this.typeButton);

      for (int keyId = 0; keyId <= TouchBarButtonConfig.MAX_KEY_ID; keyId++) {
        int key = keyId;
        ButtonWidget keyButton =
            ButtonWidget.builder(Text.literal("F" + (13 + key)), button -> this.draftKeyId = key)
                .position(
                    left + LABEL_X_OFFSET + (keyId % KEY_COLUMNS) * (KEY_BUTTON_WIDTH + 2),
                    KEY_ROW_TOP + (keyId / KEY_COLUMNS) * KEY_ROW_STEP)
                .size(KEY_BUTTON_WIDTH, KEY_BUTTON_HEIGHT)
                .build();
        this.keyButtons.add(keyButton);
        this.addDrawableChild(keyButton);
      }
    } else {
      this.nameField = null;
      this.colorField = null;
      this.iconButton = null;
      this.typeButton = null;
    }

    this.addDrawableChild(
        ButtonWidget.builder(
                Text.translatable("mactouchmc.editor.save"), button -> this.save(false))
            .position(left + 266, bottom)
            .size(82, 20)
            .build());
    this.addDrawableChild(
        ButtonWidget.builder(Text.translatable("mactouchmc.editor.done"), button -> this.save(true))
            .position(left + 352, bottom)
            .size(82, 20)
            .build());
  }

  private int panelLeft() {
    return Math.max(8, (this.width - PANEL_WIDTH) / 2);
  }

  private int bottomY() {
    return Math.max(232, this.height - 28);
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

  private void selectButton(int index) {
    this.commitDrafts();
    this.model.select(index);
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

  private static int colorArgb(String hex) {
    try {
      return 0xFF000000 | Integer.parseInt(ConfigParser.normalizeColor(hex), 16);
    } catch (NumberFormatException error) {
      return 0xFFFFFFFF;
    }
  }

  private static void drawOutline(DrawContext context, int x, int y, int width, int height) {
    context.fill(x, y, x + width, y + 2, 0xFFFFFFFF);
    context.fill(x, y + height - 2, x + width, y + height, 0xFFFFFFFF);
    context.fill(x, y, x + 2, y + height, 0xFFFFFFFF);
    context.fill(x + width - 2, y, x + width, y + height, 0xFFFFFFFF);
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    context.fill(0, 0, this.width, this.height, 0xC0101014);
    int left = this.panelLeft();
    int bottom = this.bottomY();
    context.fill(
        left - 6, 16, left + PANEL_WIDTH + 6, Math.min(this.height, bottom + 24), 0x90000000);
    context.drawCenteredTextWithShadow(
        this.textRenderer, this.title, this.width / 2, 4, 0xFFFFFFFF);

    super.render(context, mouseX, mouseY, delta);

    boolean hasSelection = this.model.selected() != null;
    if (hasSelection) {
      int labelX = left + LABEL_X_OFFSET;
      int controlX = left + CONTROL_X_OFFSET;
      int gray = 0xFFA0A0A0;
      context.drawText(
          this.textRenderer, Lang.tr("mactouchmc.editor.name"), labelX, 40, gray, false);
      context.drawText(
          this.textRenderer, Lang.tr("mactouchmc.editor.icon"), labelX, 72, gray, false);
      IconCatalog.draw(context, this.draftIcon, controlX, 60, 24);
      context.drawText(
          this.textRenderer, Lang.tr("mactouchmc.editor.color"), labelX, 98, gray, false);
      int argb = colorArgb(this.draftColor);
      context.fill(controlX + 78, COLOR_ROW_TOP, controlX + 98, COLOR_ROW_TOP + 20, argb);
      drawOutline(context, controlX + 77, COLOR_ROW_TOP - 1, 22, 22);
      context.drawText(
          this.textRenderer, Lang.tr("mactouchmc.editor.type"), labelX, 148, gray, false);
      context.drawText(
          this.textRenderer, Lang.tr("mactouchmc.editor.key"), labelX, 172, gray, false);

      String selectedColor = ConfigParser.normalizeColor(this.draftColor);
      for (int index = 0; index < PALETTE.length; index++) {
        int x = labelX + index * PALETTE_STEP;
        context.fill(x + 1, PALETTE_TOP + 1, x + 15, PALETTE_TOP + 15, colorArgb(PALETTE[index]));
        if (PALETTE[index].equals(selectedColor)) {
          drawOutline(context, x, PALETTE_TOP, 16, 16);
        }
      }

      if (this.draftKeyId >= 0 && this.draftKeyId < this.keyButtons.size()) {
        ButtonWidget keyButton = this.keyButtons.get(this.draftKeyId);
        context.fill(
            keyButton.getX() + 2,
            keyButton.getY() + 2,
            keyButton.getX() + keyButton.getWidth() - 2,
            keyButton.getY() + keyButton.getHeight() - 2,
            0x800A84FF);
        drawOutline(
            context,
            keyButton.getX(),
            keyButton.getY(),
            keyButton.getWidth(),
            keyButton.getHeight());
      }
    } else {
      int lineY = 36;
      for (OrderedText line :
          this.textRenderer.wrapLines(
              Text.translatable("mactouchmc.editor.empty_list"), LIST_WIDTH - 6)) {
        context.drawText(this.textRenderer, line, left, lineY, 0xFFA0A0A0, false);
        lineY += 12;
      }
    }

    if (this.model.selectedIndex() >= 0 && this.model.selectedIndex() < this.listButtons.size()) {
      ButtonWidget row = this.listButtons.get(this.model.selectedIndex());
      drawOutline(context, row.getX(), row.getY(), row.getWidth(), row.getHeight());
      context.fill(
          row.getX() + 2,
          row.getY() + 2,
          row.getX() + row.getWidth() - 2,
          row.getY() + row.getHeight() - 2,
          0x400A84FF);
    }

    if (this.status != null) {
      context.drawCenteredTextWithShadow(
          this.textRenderer, this.status, this.width / 2, bottom - 14, 0xFF80FF80);
    }
  }
}
