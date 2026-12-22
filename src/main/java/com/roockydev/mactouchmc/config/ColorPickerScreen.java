package com.roockydev.mactouchmc.config;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Browser-style colour picker: saturation/value square, hue bar, hex field and old/new preview. */
public class ColorPickerScreen extends Screen {
  private static final int HUE_WIDTH = 18;
  private static final int GAP = 10;
  private static final int TOP = 42;
  private static final int SWATCH_WIDTH = 24;
  private static final int SWATCH_HEIGHT = 20;

  private enum DragTarget {
    NONE,
    SATURATION_VALUE,
    HUE
  }

  private final ButtonEditorScreen parent;
  private final ColorChooser chooser;
  private final String originalHex;
  private TextFieldWidget hexField;
  private boolean updatingHex;
  private DragTarget dragTarget = DragTarget.NONE;

  public ColorPickerScreen(ButtonEditorScreen parent, String initialHex) {
    super(Text.translatable("mactouchmc.editor.color_picker"));
    this.parent = parent;
    this.chooser = new ColorChooser(initialHex);
    this.originalHex = this.chooser.hex();
  }

  private int squareSize() {
    return Math.max(90, Math.min(180, this.height - 140));
  }

  private int gridLeft() {
    return (this.width - (this.squareSize() + GAP + HUE_WIDTH)) / 2;
  }

  private int hueLeft() {
    return this.gridLeft() + this.squareSize() + GAP;
  }

  private int previewTop() {
    return TOP + this.squareSize() + 12;
  }

  @Override
  protected void init() {
    int left = this.gridLeft();
    this.hexField =
        new TextFieldWidget(this.textRenderer, left + 88, this.previewTop(), 80, 20, Text.empty());
    this.hexField.setMaxLength(7);
    this.hexField.setText(this.chooser.hex());
    this.hexField.setChangedListener(
        value -> {
          if (this.updatingHex) {
            return;
          }

          String candidate = value.trim();
          if (candidate.matches("#?[0-9a-fA-F]{6}")) {
            this.chooser.setHex(candidate);
          }
        });
    this.addDrawableChild(this.hexField);
    int bottom = Math.max(this.previewTop() + 30, this.height - 28);
    this.addDrawableChild(
        ButtonWidget.builder(Text.translatable("mactouchmc.editor.done"), button -> this.apply())
            .position(this.width / 2 + 6, bottom)
            .size(80, 20)
            .build());
    this.addDrawableChild(
        ButtonWidget.builder(Text.translatable("mactouchmc.editor.cancel"), button -> this.close())
            .position(this.width / 2 - 86, bottom)
            .size(80, 20)
            .build());
  }

  private boolean insideSquare(double x, double y) {
    return x >= this.gridLeft()
        && x < this.gridLeft() + this.squareSize()
        && y >= TOP
        && y < TOP + this.squareSize();
  }

  private boolean insideHue(double x, double y) {
    return x >= this.hueLeft()
        && x < this.hueLeft() + HUE_WIDTH
        && y >= TOP
        && y < TOP + this.squareSize();
  }

  private void updateFrom(double x, double y) {
    int size = this.squareSize();
    if (this.dragTarget == DragTarget.SATURATION_VALUE) {
      this.chooser.setSaturationValueFromPosition(
          (x - this.gridLeft()) / (size - 1), (y - TOP) / (size - 1));
    } else if (this.dragTarget == DragTarget.HUE) {
      this.chooser.setHueFromPosition((y - TOP) / (size - 1));
    }

    this.syncHexField();
  }

  private void syncHexField() {
    String hex = this.chooser.hex();
    if (this.hexField != null && !hex.equalsIgnoreCase(this.hexField.getText())) {
      this.updatingHex = true;
      this.hexField.setText(hex);
      this.updatingHex = false;
    }
  }

  private void apply() {
    this.parent.pickColor(this.chooser.hex());
  }

  @Override
  public void close() {
    this.client.setScreen(this.parent);
  }

  @Override
  public boolean mouseClicked(Click click, boolean doubled) {
    if (click.button() == 0) {
      if (this.insideSquare(click.x(), click.y())) {
        this.dragTarget = DragTarget.SATURATION_VALUE;
        this.updateFrom(click.x(), click.y());
        return true;
      }

      if (this.insideHue(click.x(), click.y())) {
        this.dragTarget = DragTarget.HUE;
        this.updateFrom(click.x(), click.y());
        return true;
      }
    }

    return super.mouseClicked(click, doubled);
  }

  @Override
  public boolean mouseDragged(Click click, double offsetX, double offsetY) {
    if (this.dragTarget != DragTarget.NONE) {
      this.updateFrom(click.x(), click.y());
      return true;
    }

    return super.mouseDragged(click, offsetX, offsetY);
  }

  @Override
  public boolean mouseReleased(Click click) {
    if (this.dragTarget != DragTarget.NONE) {
      this.dragTarget = DragTarget.NONE;
      return true;
    }

    return super.mouseReleased(click);
  }

  private static void drawOutline(DrawContext context, int x, int y, int width, int height) {
    context.fill(x, y, x + width, y + 1, 0xFFFFFFFF);
    context.fill(x, y + height - 1, x + width, y + height, 0xFFFFFFFF);
    context.fill(x, y, x + 1, y + height, 0xFFFFFFFF);
    context.fill(x + width - 1, y, x + width, y + height, 0xFFFFFFFF);
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    context.fill(0, 0, this.width, this.height, 0xC0101014);
    context.drawCenteredTextWithShadow(
        this.textRenderer, this.title, this.width / 2, 4, 0xFFFFFFFF);
    super.render(context, mouseX, mouseY, delta);

    int left = this.gridLeft();
    int size = this.squareSize();
    for (int x = 0; x < size; x++) {
      int argb =
          0xFF000000 | ColorChooser.hsvToRgb(this.chooser.hue(), (float) x / (size - 1), 1.0F);
      context.fill(left + x, TOP, left + x + 1, TOP + size, argb);
    }

    for (int y = 0; y < size; y++) {
      int alpha = Math.round(255.0F * y / (size - 1));
      context.fill(left, TOP + y, left + size, TOP + y + 1, alpha << 24);
    }

    drawOutline(context, left - 1, TOP - 1, size + 2, size + 2);
    int hueLeft = this.hueLeft();
    for (int y = 0; y < size; y++) {
      int argb = 0xFF000000 | ColorChooser.hsvToRgb((float) y / (size - 1) * 360.0F, 1.0F, 1.0F);
      context.fill(hueLeft, TOP + y, hueLeft + HUE_WIDTH, TOP + y + 1, argb);
    }

    drawOutline(context, hueLeft - 1, TOP - 1, HUE_WIDTH + 2, size + 2);

    int markerX = left + Math.round(this.chooser.saturation() * (size - 1));
    int markerY = TOP + Math.round((1.0F - this.chooser.value()) * (size - 1));
    context.fill(markerX - 5, markerY - 5, markerX + 6, markerY + 6, 0xFF000000);
    context.fill(markerX - 3, markerY - 3, markerX + 4, markerY + 4, 0xFFFFFFFF);
    context.fill(markerX - 1, markerY - 1, markerX + 2, markerY + 2, this.chooser.argb());

    int hueMarkerY = TOP + Math.round(this.chooser.hue() / 360.0F * (size - 1));
    int hueMarker = Math.max(TOP + 2, Math.min(TOP + size - 3, hueMarkerY));
    context.fill(hueLeft - 3, hueMarker - 2, hueLeft + HUE_WIDTH + 3, hueMarker + 2, 0xFFFFFFFF);
    context.fill(hueLeft, hueMarker - 1, hueLeft + HUE_WIDTH, hueMarker + 1, 0xFF000000);

    int previewTop = this.previewTop();
    int originalRgb = Integer.parseInt(this.originalHex, 16);
    int currentRgb = Integer.parseInt(this.chooser.hex(), 16);
    context.fill(
        left,
        previewTop,
        left + SWATCH_WIDTH,
        previewTop + SWATCH_HEIGHT,
        0xFF000000 | originalRgb);
    drawOutline(context, left - 1, previewTop - 1, SWATCH_WIDTH + 2, SWATCH_HEIGHT + 2);
    context.fill(
        left + 28,
        previewTop,
        left + 28 + SWATCH_WIDTH,
        previewTop + SWATCH_HEIGHT,
        0xFF000000 | currentRgb);
    drawOutline(context, left + 27, previewTop - 1, SWATCH_WIDTH + 2, SWATCH_HEIGHT + 2);
    context.drawText(this.textRenderer, "HEX", left + 62, previewTop + 6, 0xFFA0A0A0, false);
  }
}
