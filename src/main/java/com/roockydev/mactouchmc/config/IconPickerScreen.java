package com.roockydev.mactouchmc.config;

import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.Lang;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/**
 * Scrollable icon grid over the built-in icons and the bundled Pixelarticons pack, with a name
 * filter.
 */
public class IconPickerScreen extends Screen {
  private static final int COLUMNS = 10;
  private static final int VISIBLE_ROWS = 6;
  private static final int CELL_SIZE = 28;
  private static final int CELL_STEP = 34;
  private static final int ICON_SIZE = 24;
  private static final int GRID_TOP = 60;
  private static final int GRID_HEIGHT = VISIBLE_ROWS * CELL_STEP - (CELL_STEP - CELL_SIZE);
  private static final int SCROLLBAR_WIDTH = 4;
  private static final int SCROLLBAR_GAP = 8;

  private final ButtonEditorScreen parent;
  private final String currentIcon;
  private final List<String> allKeys = IconCatalog.allKeys();
  private final List<String> filtered = new ArrayList<>();
  private String query = "";
  private int firstRow;

  public IconPickerScreen(ButtonEditorScreen parent, String currentIcon) {
    super(Text.translatable("mactouchmc.editor.icon_picker"));
    this.parent = parent;
    this.currentIcon = IconCatalog.normalize(currentIcon);
  }

  @Override
  protected void init() {
    int center = this.width / 2;
    TextFieldWidget searchField =
        new TextFieldWidget(this.textRenderer, center - 140, 24, 280, 20, Text.empty());
    searchField.setMaxLength(40);
    searchField.setText(this.query);
    searchField.setChangedListener(
        value -> {
          this.query = value;
          this.applyFilter();
        });
    this.addDrawableChild(searchField);

    this.addDrawableChild(
        ButtonWidget.builder(Text.translatable("mactouchmc.editor.cancel"), button -> this.close())
            .position(center - 40, Math.max(GRID_TOP + GRID_HEIGHT + 4, this.height - 28))
            .size(80, 20)
            .build());
    this.applyFilter();
  }

  private void applyFilter() {
    this.filtered.clear();
    String needle = this.query == null ? "" : this.query.trim().toLowerCase(Locale.ROOT);
    for (String key : this.allKeys) {
      if (needle.isEmpty()
          || key.toLowerCase(Locale.ROOT).contains(needle)
          || IconCatalog.displayName(key).toLowerCase(Locale.ROOT).contains(needle)) {
        this.filtered.add(key);
      }
    }

    this.firstRow = 0;
  }

  private int gridLeft() {
    return (this.width - (COLUMNS * CELL_STEP - (CELL_STEP - CELL_SIZE))) / 2;
  }

  private int totalRows() {
    return (this.filtered.size() + COLUMNS - 1) / COLUMNS;
  }

  private int maxFirstRow() {
    return Math.max(0, this.totalRows() - VISIBLE_ROWS);
  }

  private boolean insideGrid(double mouseX, double mouseY) {
    int gridLeft = this.gridLeft();
    return mouseX >= gridLeft
        && mouseX < gridLeft + COLUMNS * CELL_STEP
        && mouseY >= GRID_TOP
        && mouseY < GRID_TOP + GRID_HEIGHT;
  }

  @Override
  public boolean mouseScrolled(
      double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
    if (this.insideGrid(mouseX, mouseY)) {
      int delta = (int) Math.signum(verticalAmount);
      this.firstRow = Math.max(0, Math.min(this.maxFirstRow(), this.firstRow - delta));
      return true;
    }

    return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
  }

  @Override
  public boolean mouseClicked(Click click, boolean doubled) {
    if (click.button() == 0 && this.insideGrid(click.x(), click.y())) {
      int column = (int) ((click.x() - this.gridLeft()) / CELL_STEP);
      int row = this.firstRow + (int) ((click.y() - GRID_TOP) / CELL_STEP);
      int index = row * COLUMNS + column;
      if (index < this.filtered.size()) {
        this.parent.pickIcon(this.filtered.get(index));
        return true;
      }
    }

    return super.mouseClicked(click, doubled);
  }

  @Override
  public void close() {
    this.client.setScreen(this.parent);
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    context.fill(0, 0, this.width, this.height, 0xC0101014);
    int gridLeft = this.gridLeft();
    context.fill(
        gridLeft - 6,
        GRID_TOP - 6,
        gridLeft + COLUMNS * CELL_STEP + 18,
        GRID_TOP + GRID_HEIGHT + 6,
        0x90000000);
    context.drawCenteredTextWithShadow(
        this.textRenderer, this.title, this.width / 2, 4, 0xFFFFFFFF);

    super.render(context, mouseX, mouseY, delta);

    if (this.query.isEmpty()) {
      context.drawCenteredTextWithShadow(
          this.textRenderer, Lang.tr("mactouchmc.editor.search"), this.width / 2, 30, 0xFF808080);
    }

    if (this.filtered.isEmpty()) {
      context.drawCenteredTextWithShadow(
          this.textRenderer,
          Lang.tr("mactouchmc.editor.empty_icons"),
          this.width / 2,
          130,
          0xFFA0A0A0);
    }

    int lastRow = Math.min(this.totalRows(), this.firstRow + VISIBLE_ROWS);
    for (int row = this.firstRow; row < lastRow; row++) {
      for (int column = 0; column < COLUMNS; column++) {
        int index = row * COLUMNS + column;
        if (index >= this.filtered.size()) {
          break;
        }

        String key = this.filtered.get(index);
        int x = gridLeft + column * CELL_STEP;
        int y = GRID_TOP + (row - this.firstRow) * CELL_STEP;
        boolean hovered =
            mouseX >= x && mouseX < x + CELL_SIZE && mouseY >= y && mouseY < y + CELL_SIZE;
        context.fill(x, y, x + CELL_SIZE, y + CELL_SIZE, hovered ? 0xFF3C3C44 : 0xFF2C2C32);
        context.fill(x, y, x + CELL_SIZE, y + 1, 0xFF55555F);
        context.fill(x, y + CELL_SIZE - 1, x + CELL_SIZE, y + CELL_SIZE, 0xFF18181C);
        context.fill(x, y, x + 1, y + CELL_SIZE, 0xFF55555F);
        context.fill(x + CELL_SIZE - 1, y, x + CELL_SIZE, y + CELL_SIZE, 0xFF18181C);
        IconCatalog.draw(context, key, x + 2, y + 2, ICON_SIZE);
        if (key.equals(this.currentIcon)) {
          context.fill(x, y, x + CELL_SIZE, y + 2, 0xFF0A84FF);
          context.fill(x, y + CELL_SIZE - 2, x + CELL_SIZE, y + CELL_SIZE, 0xFF0A84FF);
          context.fill(x, y, x + 2, y + CELL_SIZE, 0xFF0A84FF);
          context.fill(x + CELL_SIZE - 2, y, x + CELL_SIZE, y + CELL_SIZE, 0xFF0A84FF);
        }
      }
    }

    if (this.maxFirstRow() > 0) {
      int trackX = gridLeft + COLUMNS * CELL_STEP + SCROLLBAR_GAP;
      int trackHeight = GRID_HEIGHT;
      context.fill(trackX, GRID_TOP, trackX + SCROLLBAR_WIDTH, GRID_TOP + trackHeight, 0x80000000);
      int thumbHeight = Math.max(24, trackHeight * VISIBLE_ROWS / this.totalRows());
      int thumbY =
          GRID_TOP
              + (int)
                  Math.round(
                      (double) (trackHeight - thumbHeight) * this.firstRow / this.maxFirstRow());
      context.fill(trackX, thumbY, trackX + SCROLLBAR_WIDTH, thumbY + thumbHeight, 0xFFC8C8D0);
      context.fill(trackX + 1, GRID_TOP, trackX + 2, GRID_TOP + trackHeight, 0x40000000);
    }
  }
}
