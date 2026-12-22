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

/** Scrollable icon grid over the Pixelarticons pack: wheel, draggable scrollbar and a name filter. */
public class IconPickerScreen extends Screen {
  private static final int CELL_SIZE = 28;
  private static final int CELL_STEP = 34;
  private static final int ICON_SIZE = 24;
  private static final int GRID_TOP = 60;
  private static final int MIN_COLUMNS = 8;
  private static final int SCROLLBAR_WIDTH = 4;
  private static final int SCROLLBAR_GAP = 8;

  private final ButtonEditorScreen parent;
  private final String currentIcon;
  private final List<String> allKeys = IconCatalog.allKeys();
  private final List<String> filtered = new ArrayList<>();
  private String query = "";
  private int firstRow;
  private boolean draggingScrollbar;
  private double scrollGrabOffset;

  public IconPickerScreen(ButtonEditorScreen parent, String currentIcon) {
    super(Text.translatable("mactouchmc.editor.icon_picker"));
    this.parent = parent;
    this.currentIcon = IconCatalog.normalize(currentIcon);
  }

  private int columns() {
    return Math.max(MIN_COLUMNS, (this.width - 48) / CELL_STEP);
  }

  private int visibleRows() {
    return Math.max(3, (this.height - GRID_TOP - 36) / CELL_STEP);
  }

  private int gridWidth() {
    return this.columns() * CELL_STEP - (CELL_STEP - CELL_SIZE);
  }

  private int gridHeight() {
    return this.visibleRows() * CELL_STEP - (CELL_STEP - CELL_SIZE);
  }

  private int gridLeft() {
    return (this.width - this.gridWidth()) / 2;
  }

  private int scrollbarLeft() {
    return this.gridLeft() + this.gridWidth() + SCROLLBAR_GAP;
  }

  private int totalRows() {
    return (this.filtered.size() + this.columns() - 1) / this.columns();
  }

  private int maxFirstRow() {
    return Math.max(0, this.totalRows() - this.visibleRows());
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
            .position(center - 40, Math.max(GRID_TOP + this.gridHeight() + 4, this.height - 28))
            .size(80, 20)
            .build());
    this.applyFilter();
  }

  private void applyFilter() {
    this.filtered.clear();
    String needle = this.query.trim().toLowerCase(Locale.ROOT);
    for (String key : this.allKeys) {
      if (needle.isEmpty() || key.toLowerCase(Locale.ROOT).contains(needle)) {
        this.filtered.add(key);
      }
    }

    this.firstRow = 0;
  }

  private boolean insideGrid(double mouseX, double mouseY) {
    int gridLeft = this.gridLeft();
    return mouseX >= gridLeft
        && mouseX < gridLeft + this.gridWidth()
        && mouseY >= GRID_TOP
        && mouseY < GRID_TOP + this.gridHeight();
  }

  private boolean insideScrollbar(double mouseX, double mouseY) {
    int scrollbarLeft = this.scrollbarLeft();
    return mouseX >= scrollbarLeft
        && mouseX < scrollbarLeft + SCROLLBAR_WIDTH
        && mouseY >= GRID_TOP
        && mouseY < GRID_TOP + this.gridHeight();
  }

  private int thumbHeight() {
    return Math.max(24, this.gridHeight() * this.visibleRows() / Math.max(1, this.totalRows()));
  }

  private int thumbTop() {
    int maxFirst = this.maxFirstRow();
    if (maxFirst <= 0) {
      return GRID_TOP;
    }

    return GRID_TOP
        + (int)
            Math.round(
                (double) (this.gridHeight() - this.thumbHeight()) * this.firstRow / maxFirst);
  }

  private void scrollTo(double mouseY) {
    int maxFirst = this.maxFirstRow();
    double usable = this.gridHeight() - this.thumbHeight();
    if (maxFirst <= 0 || usable <= 0.0) {
      this.firstRow = 0;
      return;
    }

    double fraction =
        Math.max(0.0, Math.min(1.0, (mouseY - GRID_TOP - this.scrollGrabOffset) / usable));
    this.firstRow = (int) Math.round(fraction * maxFirst);
  }

  @Override
  public boolean mouseScrolled(
      double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
    if (this.insideGrid(mouseX, mouseY) || this.insideScrollbar(mouseX, mouseY)) {
      int delta = (int) Math.signum(verticalAmount);
      this.firstRow = Math.max(0, Math.min(this.maxFirstRow(), this.firstRow - delta));
      return true;
    }

    return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
  }

  @Override
  public boolean mouseClicked(Click click, boolean doubled) {
    if (click.button() == 0 && this.insideScrollbar(click.x(), click.y())) {
      int thumbTop = this.thumbTop();
      int thumbHeight = this.thumbHeight();
      boolean onThumb = click.y() >= thumbTop && click.y() < thumbTop + thumbHeight;
      this.scrollGrabOffset = onThumb ? click.y() - thumbTop : thumbHeight / 2.0;
      this.draggingScrollbar = true;
      this.scrollTo(click.y());
      return true;
    }

    if (click.button() == 0 && this.insideGrid(click.x(), click.y())) {
      double localX = click.x() - this.gridLeft();
      double localY = click.y() - GRID_TOP;
      int column = (int) (localX / CELL_STEP);
      int row = this.firstRow + (int) (localY / CELL_STEP);
      boolean onCell = localX % CELL_STEP < CELL_SIZE && localY % CELL_STEP < CELL_SIZE;
      int index = row * this.columns() + column;
      if (onCell && column < this.columns() && index < this.filtered.size()) {
        this.parent.pickIcon(this.filtered.get(index));
      }

      return true;
    }

    return super.mouseClicked(click, doubled);
  }

  @Override
  public boolean mouseDragged(Click click, double offsetX, double offsetY) {
    if (this.draggingScrollbar) {
      this.scrollTo(click.y());
      return true;
    }

    return super.mouseDragged(click, offsetX, offsetY);
  }

  @Override
  public boolean mouseReleased(Click click) {
    if (this.draggingScrollbar) {
      this.draggingScrollbar = false;
      return true;
    }

    return super.mouseReleased(click);
  }

  @Override
  public void close() {
    this.client.setScreen(this.parent);
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    context.fill(0, 0, this.width, this.height, 0xC0101014);
    int gridLeft = this.gridLeft();
    int gridWidth = this.gridWidth();
    context.fill(
        gridLeft - 6,
        GRID_TOP - 6,
        gridLeft + gridWidth + 18,
        GRID_TOP + this.gridHeight() + 6,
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
          GRID_TOP + this.gridHeight() / 2 - 4,
          0xFFA0A0A0);
    }

    int columns = this.columns();
    int lastRow = Math.min(this.totalRows(), this.firstRow + this.visibleRows());
    for (int row = this.firstRow; row < lastRow; row++) {
      for (int column = 0; column < columns; column++) {
        int index = row * columns + column;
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
      int trackX = this.scrollbarLeft();
      int trackHeight = this.gridHeight();
      context.fill(trackX, GRID_TOP, trackX + SCROLLBAR_WIDTH, GRID_TOP + trackHeight, 0x80000000);
      int thumbHeight = Math.max(24, trackHeight * this.visibleRows() / this.totalRows());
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
