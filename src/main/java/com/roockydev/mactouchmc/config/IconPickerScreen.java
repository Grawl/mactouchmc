package com.roockydev.mactouchmc.config;

import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.Lang;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/**
 * Paged icon grid over the built-in icons and the bundled Pixelarticons pack, with a name filter.
 */
public class IconPickerScreen extends Screen {
  private static final int COLUMNS = 10;
  private static final int ROWS = 5;
  private static final int PAGE_SIZE = COLUMNS * ROWS;
  private static final int CELL_SIZE = 32;
  private static final int GAP = 4;
  private static final int GRID_Y = 64;

  private final ButtonEditorScreen parent;
  private final List<String> allKeys = IconCatalog.allKeys();
  private final List<String> filtered = new ArrayList<>();
  private final List<ButtonWidget> cells = new ArrayList<>();
  private String query = "";
  private int page;
  private ButtonWidget previousButton;
  private ButtonWidget nextButton;

  public IconPickerScreen(ButtonEditorScreen parent, String currentIcon) {
    super(Text.translatable("mactouchmc.editor.icon_picker"));
    this.parent = parent;
    int currentIndex = this.allKeys.indexOf(IconCatalog.normalize(currentIcon));
    this.page = currentIndex < 0 ? 0 : currentIndex / PAGE_SIZE;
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
          this.page = 0;
          this.applyFilter();
        });
    this.addDrawableChild(searchField);

    this.previousButton =
        ButtonWidget.builder(
                Text.literal("<"),
                button -> {
                  if (this.page > 0) {
                    this.page--;
                    this.updateCells();
                  }
                })
            .position(center - 196, 24)
            .size(44, 20)
            .build();
    this.addDrawableChild(this.previousButton);
    this.nextButton =
        ButtonWidget.builder(
                Text.literal(">"),
                button -> {
                  if ((this.page + 1) * PAGE_SIZE < this.filtered.size()) {
                    this.page++;
                    this.updateCells();
                  }
                })
            .position(center + 152, 24)
            .size(44, 20)
            .build();
    this.addDrawableChild(this.nextButton);

    int gridX = (this.width - (COLUMNS * (CELL_SIZE + GAP) - GAP)) / 2;
    for (int slot = 0; slot < PAGE_SIZE; slot++) {
      int cell = slot;
      ButtonWidget button =
          ButtonWidget.builder(Text.empty(), pressed -> this.pick(cell))
              .position(
                  gridX + (slot % COLUMNS) * (CELL_SIZE + GAP),
                  GRID_Y + (slot / COLUMNS) * (CELL_SIZE + GAP))
              .size(CELL_SIZE, CELL_SIZE)
              .build();
      this.cells.add(button);
      this.addDrawableChild(button);
    }

    int buttonsY = Math.max(GRID_Y + ROWS * (CELL_SIZE + GAP) + 4, this.height - 28);
    this.addDrawableChild(
        ButtonWidget.builder(Text.translatable("mactouchmc.editor.cancel"), button -> this.close())
            .position(center - 40, buttonsY)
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

    this.updateCells();
  }

  private void updateCells() {
    int pages = Math.max(1, (this.filtered.size() + PAGE_SIZE - 1) / PAGE_SIZE);
    if (this.page >= pages) {
      this.page = pages - 1;
    }

    for (int slot = 0; slot < PAGE_SIZE; slot++) {
      this.cells.get(slot).visible = this.page * PAGE_SIZE + slot < this.filtered.size();
    }

    this.previousButton.active = this.page > 0;
    this.nextButton.active = this.page + 1 < pages;
  }

  private void pick(int slot) {
    int index = this.page * PAGE_SIZE + slot;
    if (index < this.filtered.size()) {
      this.parent.pickIcon(this.filtered.get(index));
    }
  }

  @Override
  public void close() {
    this.client.setScreen(this.parent);
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    this.renderBackground(context, mouseX, mouseY, delta);
    context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 6, 0xFFFFFF);
    int pages = Math.max(1, (this.filtered.size() + PAGE_SIZE - 1) / PAGE_SIZE);
    context.drawCenteredTextWithShadow(
        this.textRenderer,
        Lang.tr("mactouchmc.editor.page", this.page + 1, pages),
        this.width / 2,
        50,
        0xA0A0A0);
    if (this.filtered.isEmpty()) {
      context.drawCenteredTextWithShadow(
          this.textRenderer, Lang.tr("mactouchmc.editor.empty"), this.width / 2, 130, 0xA0A0A0);
    }

    super.render(context, mouseX, mouseY, delta);

    for (int slot = 0; slot < PAGE_SIZE; slot++) {
      ButtonWidget cell = this.cells.get(slot);
      if (!cell.visible) {
        continue;
      }

      String key = this.filtered.get(this.page * PAGE_SIZE + slot);
      context.drawTexture(
          RenderPipelines.GUI_TEXTURED,
          IconCatalog.texture(key),
          cell.getX(),
          cell.getY(),
          0.0F,
          0.0F,
          CELL_SIZE,
          CELL_SIZE,
          32,
          32);
    }
  }
}
