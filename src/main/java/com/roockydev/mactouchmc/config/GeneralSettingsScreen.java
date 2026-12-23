package com.roockydev.mactouchmc.config;

import com.roockydev.mactouchmc.Lang;
import com.roockydev.mactouchmc.MacTouchMC;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/** General settings: which Touch Bar bar is the default, plus the tab shell. */
public class GeneralSettingsScreen extends SettingsScreen {
  private static final String[] MODES = {"custom", "hotbar", "debug", "actions"};
  private static final String[] LABEL_KEYS = {
    "mactouchmc.settings.default_bar.custom",
    "mactouchmc.settings.default_bar.hotbar",
    "mactouchmc.settings.default_bar.debug",
    "mactouchmc.settings.default_bar.actions"
  };
  private static final int OPTION_HEIGHT = 22;
  private static final int OPTION_GAP = 6;
  private static final int OPTION_COLUMN_GAP = 8;

  private String selected;
  private final List<ButtonWidget> options = new ArrayList<>();

  public GeneralSettingsScreen(Screen parent) {
    super(parent, Tab.GENERAL);
    this.selected = ModConfig.normalizeDefaultTouchBar(ModConfig.getInstance().defaultTouchBar);
  }

  private List<OrderedText> hintLines() {
    return this.textRenderer.wrapLines(
        Text.translatable("mactouchmc.settings.default_bar.hint"),
        Math.max(120, this.panelWidth() - 8));
  }

  private int optionsTop() {
    return this.contentTop() + 12 + this.hintLines().size() * 10 + 8;
  }

  private int optionWidth() {
    return (this.panelWidth() - OPTION_COLUMN_GAP) / 2;
  }

  @Override
  protected void init() {
    this.initTabs();
    this.options.clear();
    int left = this.panelLeft();
    for (int index = 0; index < MODES.length; index++) {
      String mode = MODES[index];
      ButtonWidget option =
          ButtonWidget.builder(Text.translatable(LABEL_KEYS[index]), button -> this.select(mode))
              .position(
                  left + (index % 2) * (this.optionWidth() + OPTION_COLUMN_GAP),
                  this.optionsTop() + (index / 2) * (OPTION_HEIGHT + OPTION_GAP))
              .size(this.optionWidth(), OPTION_HEIGHT)
              .build();
      this.options.add(option);
      this.addDrawableChild(option);
    }

    this.addDrawableChild(
        ButtonWidget.builder(Text.translatable("mactouchmc.editor.done"), button -> this.close())
            .position(left + this.panelWidth() - 90, this.bottomY())
            .size(90, 20)
            .build());
  }

  private void select(String mode) {
    this.selected = mode;
    ModConfig.applyDefaultTouchBar(mode);
    MacTouchMC mod = MacTouchMC.getInstance();
    if (mod != null) {
      mod.refreshDefaultBar();
    }
  }

  @Override
  public void close() {
    this.client.setScreen(this.parent());
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    this.drawSettingsBackground(context);
    context.drawCenteredTextWithShadow(
        this.textRenderer, this.title, this.width / 2, 2, 0xFFFFFFFF);
    super.render(context, mouseX, mouseY, delta);
    this.highlightActiveTab(context);

    int left = this.panelLeft();
    context.drawText(
        this.textRenderer,
        Lang.tr("mactouchmc.settings.default_bar"),
        left,
        this.contentTop(),
        0xFFFFFFFF,
        false);
    int lineY = this.contentTop() + 12;
    for (OrderedText line : this.hintLines()) {
      context.drawText(this.textRenderer, line, left, lineY, 0xFFA0A0A0, false);
      lineY += 10;
    }

    for (int index = 0; index < this.options.size(); index++) {
      if (MODES[index].equals(this.selected)) {
        ButtonWidget option = this.options.get(index);
        context.fill(
            option.getX() + 2,
            option.getY() + 2,
            option.getX() + option.getWidth() - 2,
            option.getY() + option.getHeight() - 2,
            0x500A84FF);
        UiDraw.outline(
            context, option.getX(), option.getY(), option.getWidth(), option.getHeight(), 2);
      }
    }
  }
}
