package com.roockydev.mactouchmc.config;

import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.Lang;
import com.roockydev.mactouchmc.MacTouchMC;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/** Form editor for custom Touch Bar buttons: button list, name, icon, colour, press/toggle and virtual key. */
public class ButtonEditorScreen extends Screen {
  private static final int PANEL_WIDTH = 440;
  private static final int LIST_WIDTH = 118;
  private static final int LIST_TOP = 30;
  private static final int LIST_ROW_HEIGHT = 17;
  private static final int LIST_ROW_STEP = 18;
  private static final int LABEL_X_OFFSET = 128;
  private static final int CONTROL_X_OFFSET = 192;
  private static final int KEY_BUTTON_HEIGHT = 18;
  private static final int PALETTE_TOP = 118;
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

  private TextFieldWidget colorField;
  private final List<ButtonWidget> listButtons = new ArrayList<>();
  private final List<ButtonWidget> keyButtons = new ArrayList<>();

  public ButtonEditorScreen(Screen parent) {
    super(Text.translatable("mactouchmc.editor.title"));
    this.parent = parent;
    this.model =
        new ButtonEditorModel(
            ModConfig.getInstance().buttonDefinitions,
            Lang.tr("mactouchmc.editor.new_button"),
            "pixel:gamepad");
  }

  private boolean compact() {
    return this.height < 280;
  }

  private int panelWidth() {
    return Math.min(PANEL_WIDTH, this.width - 16);
  }

  private int panelLeft() {
    return (this.width - this.panelWidth()) / 2;
  }

  private int controlWidth() {
    return this.panelWidth() - CONTROL_X_OFFSET - 4;
  }

  private int bottomY() {
    return Math.max(196, this.height - 28);
  }

  private int listStep() {
    return Math.min(
        LIST_ROW_STEP,
        Math.max(13, (this.bottomY() - LIST_TOP - 2) / Math.max(1, this.model.size())));
  }

  private boolean narrow() {
    return this.panelWidth() < 380;
  }

  private int paletteStep() {
    return this.panelWidth() >= 436 ? 18 : 17;
  }

  private int paletteColumns() {
    return Math.max(
        4, Math.min(PALETTE.length, (this.panelWidth() - LABEL_X_OFFSET - 6) / this.paletteStep()));
  }

  private boolean showPalette() {
    int rows = (PALETTE.length + this.paletteColumns() - 1) / this.paletteColumns();
    return rows == 1 || this.height >= 270;
  }

  private int paletteRows() {
    return this.showPalette()
        ? (PALETTE.length + this.paletteColumns() - 1) / this.paletteColumns()
        : 0;
  }

  private int keyStep() {
    return this.narrow() ? 32 : 38;
  }

  private int keyButtonWidth() {
    return this.keyStep() - 2;
  }

  private int keyColumns() {
    return Math.max(2, Math.min(7, (this.panelWidth() - LABEL_X_OFFSET - 6) / this.keyStep()));
  }

  private int yName() {
    return this.compact() ? 30 : 32;
  }

  private int yIcon() {
    return this.compact() ? 56 : 60;
  }

  private int yColor() {
    return this.compact() ? 84 : 92;
  }

  private int yPalette() {
    return this.compact() ? 106 : PALETTE_TOP;
  }

  private int yType() {
    return this.yPalette() + (this.paletteRows() > 0 ? this.paletteRows() * 18 + 6 : 6);
  }

  private int yKeyLabel() {
    return this.yType() + (this.compact() ? 20 : 28);
  }

  private int yKeyRow() {
    return this.yKeyLabel() + (this.compact() ? 10 : 12);
  }

  private int keyRowStep() {
    return this.compact() ? 18 : 20;
  }

  @Override
  protected void init() {
    if (this.draftName == null || this.draftIndex != this.model.selectedIndex()) {
      this.syncDrafts();
    }

    this.listButtons.clear();
    this.keyButtons.clear();
    int left = this.panelLeft();
    int panelWidth = this.panelWidth();
    int bottom = this.bottomY();
    boolean hasSelection = this.model.selected() != null;

    int listStep = this.listStep();
    for (int index = 0; index < this.model.size(); index++) {
      int buttonIndex = index;
      String label = this.textRenderer.trimToWidth(this.model.button(index).name, LIST_WIDTH - 10);
      ButtonWidget row =
          ButtonWidget.builder(Text.literal(label), button -> this.selectButton(buttonIndex))
              .position(left, LIST_TOP + index * listStep)
              .size(LIST_WIDTH, listStep - 1)
              .build();
      this.listButtons.add(row);
      this.addDrawableChild(row);
    }

    int actionWidth = panelWidth >= 400 ? 70 : 60;
    int saveWidth = panelWidth >= 400 ? 80 : 70;
    ButtonWidget addButton =
        ButtonWidget.builder(Text.translatable("mactouchmc.editor.add"), button -> this.addButton())
            .position(left, bottom)
            .size(actionWidth, 20)
            .build();
    addButton.active = this.model.size() <= TouchBarButtonConfig.MAX_KEY_ID;
    this.addDrawableChild(addButton);
    ButtonWidget deleteButton =
        ButtonWidget.builder(
                Text.translatable("mactouchmc.editor.delete"), button -> this.removeButton())
            .position(left + actionWidth + 4, bottom)
            .size(actionWidth, 20)
            .build();
    deleteButton.active = hasSelection;
    this.addDrawableChild(deleteButton);
    this.addDrawableChild(
        ButtonWidget.builder(
                Text.translatable("mactouchmc.editor.actions"), button -> this.openActionSettings())
            .position(left + panelWidth - 92, 14)
            .size(88, 16)
            .build());
    int doneX = left + panelWidth - saveWidth;
    this.addDrawableChild(
        ButtonWidget.builder(
                Text.translatable("mactouchmc.editor.save"), button -> this.save(false))
            .position(doneX - 4 - saveWidth, bottom)
            .size(saveWidth, 20)
            .build());
    this.addDrawableChild(
        ButtonWidget.builder(Text.translatable("mactouchmc.editor.done"), button -> this.save(true))
            .position(doneX, bottom)
            .size(saveWidth, 20)
            .build());

    if (hasSelection) {
      int controlX = left + CONTROL_X_OFFSET;
      int controlWidth = this.controlWidth();
      TextFieldWidget nameField =
          new TextFieldWidget(
              this.textRenderer, controlX, this.yName(), controlWidth, 20, Text.empty());
      nameField.setMaxLength(48);
      nameField.setText(this.draftName);
      nameField.setChangedListener(value -> this.draftName = value);
      this.addDrawableChild(nameField);

      ButtonWidget iconButton =
          ButtonWidget.builder(this.iconText(), button -> this.openIconPicker())
              .position(controlX + 30, this.yIcon() + 2)
              .size(controlWidth - 30, 20)
              .build();
      this.addDrawableChild(iconButton);

      this.colorField =
          new TextFieldWidget(this.textRenderer, controlX, this.yColor(), 70, 20, Text.empty());
      this.colorField.setMaxLength(8);
      this.colorField.setText(this.draftColor);
      this.colorField.setChangedListener(value -> this.draftColor = value);
      this.addDrawableChild(this.colorField);
      this.addDrawableChild(
          ButtonWidget.builder(Text.empty(), button -> this.openColorPicker())
              .position(controlX + 78, this.yColor())
              .size(20, 20)
              .build());

      if (this.showPalette()) {
        int paletteColumns = this.paletteColumns();
        for (int index = 0; index < PALETTE.length; index++) {
          String hex = PALETTE[index];
          this.addDrawableChild(
              ButtonWidget.builder(Text.empty(), button -> this.setColor(hex))
                  .position(
                      left + LABEL_X_OFFSET + (index % paletteColumns) * this.paletteStep(),
                      this.yPalette() + (index / paletteColumns) * 18)
                  .size(16, 16)
                  .build());
        }
      }

      ButtonWidget typeButton =
          ButtonWidget.builder(
                  this.typeText(),
                  button -> {
                    this.draftType =
                        this.draftType == TouchBarButtonConfig.ActionType.PRESS
                            ? TouchBarButtonConfig.ActionType.TOGGLE
                            : TouchBarButtonConfig.ActionType.PRESS;
                    button.setMessage(this.typeText());
                  })
              .position(controlX, this.yType())
              .size(140, 20)
              .build();
      this.addDrawableChild(typeButton);

      int keyColumns = this.keyColumns();
      for (int keyId = 0; keyId <= TouchBarButtonConfig.MAX_KEY_ID; keyId++) {
        int key = keyId;
        ButtonWidget keyButton =
            ButtonWidget.builder(Text.literal("F" + (13 + key)), button -> this.draftKeyId = key)
                .position(
                    left + LABEL_X_OFFSET + (keyId % keyColumns) * this.keyStep(),
                    this.yKeyRow() + (keyId / keyColumns) * this.keyRowStep())
                .size(this.keyButtonWidth(), KEY_BUTTON_HEIGHT)
                .build();
        this.keyButtons.add(keyButton);
        this.addDrawableChild(keyButton);
      }
    } else {
      this.colorField = null;
    }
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

  private void openColorPicker() {
    this.commitDrafts();
    this.syncDrafts();
    this.client.setScreen(new ColorPickerScreen(this, this.draftColor));
  }

  void pickIcon(String key) {
    this.draftIcon = IconCatalog.normalize(key);
    this.status = null;
    this.client.setScreen(this);
  }

  void pickColor(String hex) {
    this.draftColor = ConfigParser.normalizeColor(hex);
    if (this.colorField != null) {
      this.colorField.setText(this.draftColor);
    }

    this.status = null;
    this.client.setScreen(this);
  }

  private void setColor(String hex) {
    this.draftColor = hex;
    if (this.colorField != null) {
      this.colorField.setText(hex);
    }
  }

  private void openActionSettings() {
    this.save(false);
    this.client.setScreen(new ActionSettingsScreen(this.parent));
  }

  private void save(boolean close) {
    this.commitDrafts();
    ModConfig.applyDefinitions(this.model.normalizedDefinitions());
    this.model.applyNormalized();
    this.syncDrafts();
    MacTouchMC mod = MacTouchMC.getInstance();
    if (mod != null) {
      mod.refreshCustomBar();
    }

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
    return Text.literal(IconCatalog.displayName(this.draftIcon));
  }

  private Text typeText() {
    return Text.translatable(
        this.draftType == TouchBarButtonConfig.ActionType.PRESS
            ? "mactouchmc.editor.press"
            : "mactouchmc.editor.toggle");
  }

  private void drawColorSwatch(DrawContext context, int x, int y, String hex) {
    context.fill(x, y, x + 20, y + 20, ConfigParser.colorArgb(hex));
    UiDraw.outline(context, x - 1, y - 1, 22, 22, 2);
    context.drawText(this.textRenderer, "Aa", x + 4, y + 6, ConfigParser.contrastArgb(hex), false);
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    context.fill(0, 0, this.width, this.height, 0xC0101014);
    int left = this.panelLeft();
    int panelWidth = this.panelWidth();
    int bottom = this.bottomY();
    context.fill(
        left - 6, 16, left + panelWidth + 6, Math.min(this.height, bottom + 24), 0x90000000);
    context.drawCenteredTextWithShadow(
        this.textRenderer, this.title, this.width / 2, 2, 0xFFFFFFFF);
    super.render(context, mouseX, mouseY, delta);

    boolean hasSelection = this.model.selected() != null;
    if (hasSelection) {
      int labelX = left + LABEL_X_OFFSET;
      int controlX = left + CONTROL_X_OFFSET;
      int gray = 0xFFA0A0A0;
      context.drawText(
          this.textRenderer,
          Lang.tr("mactouchmc.editor.name"),
          labelX,
          this.yName() + 8,
          gray,
          false);
      context.drawText(
          this.textRenderer,
          Lang.tr("mactouchmc.editor.icon"),
          labelX,
          this.yIcon() + 12,
          gray,
          false);
      IconCatalog.draw(context, this.draftIcon, controlX, this.yIcon(), 24);
      context.drawText(
          this.textRenderer,
          Lang.tr("mactouchmc.editor.color"),
          labelX,
          this.yColor() + 6,
          gray,
          false);
      drawColorSwatch(context, controlX + 78, this.yColor(), this.draftColor);
      context.drawText(
          this.textRenderer,
          Lang.tr("mactouchmc.editor.type"),
          labelX,
          this.yType() + 6,
          gray,
          false);
      context.drawText(
          this.textRenderer,
          Lang.tr("mactouchmc.editor.key"),
          labelX,
          this.yKeyLabel(),
          gray,
          false);

      if (this.showPalette()) {
        String selectedColor = ConfigParser.normalizeColor(this.draftColor);
        int paletteColumns = this.paletteColumns();
        for (int index = 0; index < PALETTE.length; index++) {
          int x = labelX + (index % paletteColumns) * this.paletteStep();
          int y = this.yPalette() + (index / paletteColumns) * 18;
          context.fill(x + 1, y + 1, x + 15, y + 15, ConfigParser.colorArgb(PALETTE[index]));
          if (PALETTE[index].equals(selectedColor)) {
            UiDraw.outline(context, x, y, 16, 16, 1);
          }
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
        UiDraw.outline(
            context,
            keyButton.getX(),
            keyButton.getY(),
            keyButton.getWidth(),
            keyButton.getHeight(),
            2);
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
      UiDraw.outline(context, row.getX(), row.getY(), row.getWidth(), row.getHeight(), 2);
      context.fill(
          row.getX() + 2,
          row.getY() + 2,
          row.getX() + row.getWidth() - 2,
          row.getY() + row.getHeight() - 2,
          0x400A84FF);
    }

    if (this.status != null) {
      context.drawCenteredTextWithShadow(
          this.textRenderer, this.status, this.width / 2, 13, 0xFF80FF80);
    }
  }
}
