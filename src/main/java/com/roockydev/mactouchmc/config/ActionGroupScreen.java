package com.roockydev.mactouchmc.config;

import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.Lang;
import com.roockydev.mactouchmc.MacTouchMC;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/** One settings page for a built-in action group: rows with icon, label, description and a live On/Off switch. */
public abstract class ActionGroupScreen extends SettingsScreen {
  private static final int TOGGLE_WIDTH = 46;
  private static final int TOGGLE_HEIGHT = 18;
  private static final int WIDE_ROW_HEIGHT = 36;
  private static final int NARROW_ROW_HEIGHT = 44;
  private static final int SCROLLBAR_WIDTH = 4;
  private static final int ICON_SIZE = 24;
  private static final int ICON_X = 8;
  private static final int TEXT_X = 40;
  private static final int TEXT_TOP = 3;
  private static final int LINE_HEIGHT = 9;
  private static final int WIDE_DESCRIPTION_LINES = 2;
  private static final int NARROW_DESCRIPTION_LINES = 3;

  private final ActionButton.Group group;
  private final List<ActionButton> actions;
  private final Set<String> disabled = new HashSet<>();
  private final Map<String, ButtonWidget> toggles = new HashMap<>();
  private int firstRow;
  private boolean draggingScrollbar;
  private double scrollGrabOffset;

  protected ActionGroupScreen(Screen parent, ActionButton.Group group) {
    super(parent, group == ActionButton.Group.QUICK ? Tab.ACTIONS : Tab.DEBUG);
    this.group = group;
    this.actions = ActionButton.inGroup(group);
    List<String> stored = ModConfig.getInstance().disabledActionButtons;
    if (stored != null) {
      this.disabled.addAll(stored);
    }
  }

  private int rowHeight() {
    return this.panelWidth() >= 400 ? WIDE_ROW_HEIGHT : NARROW_ROW_HEIGHT;
  }

  private int descriptionLines() {
    return this.panelWidth() >= 400 ? WIDE_DESCRIPTION_LINES : NARROW_DESCRIPTION_LINES;
  }

  private int listTop() {
    return this.contentTop() + 4;
  }

  private int visibleRows() {
    return Math.max(1, (this.bottomY() - this.listTop()) / this.rowHeight());
  }

  private int maxFirstRow() {
    return Math.max(0, this.actions.size() - this.visibleRows());
  }

  private int toggleX() {
    return this.panelLeft() + this.panelWidth() - TOGGLE_WIDTH - 6;
  }

  private int descriptionWidth() {
    return this.toggleX() - (this.panelLeft() + TEXT_X) - 8;
  }

  private int scrollbarLeft() {
    return this.panelLeft() + this.panelWidth();
  }

  private int listHeight() {
    return this.visibleRows() * this.rowHeight();
  }

  private int rowY(int index) {
    return this.listTop() + (index - this.firstRow) * this.rowHeight();
  }

  @Override
  protected void init() {
    this.initTabs();
    this.toggles.clear();
    for (ActionButton action : this.actions) {
      ButtonWidget toggle =
          ButtonWidget.builder(this.toggleText(action), button -> this.toggle(action, button))
              .position(this.toggleX(), 0)
              .size(TOGGLE_WIDTH, TOGGLE_HEIGHT)
              .build();
      this.toggles.put(action.id(), toggle);
      this.addDrawableChild(toggle);
    }

    this.addDrawableChild(
        ButtonWidget.builder(Text.translatable("mactouchmc.editor.done"), button -> this.close())
            .position(this.panelLeft() + this.panelWidth() - 90, this.bottomY())
            .size(90, 20)
            .build());
    this.updateRows();
  }

  private void updateRows() {
    this.firstRow = Math.max(0, Math.min(this.firstRow, this.maxFirstRow()));
    int visibleRows = this.visibleRows();
    for (int index = 0; index < this.actions.size(); index++) {
      ButtonWidget toggle = this.toggles.get(this.actions.get(index).id());
      int row = index - this.firstRow;
      boolean visible = row >= 0 && row < visibleRows;
      toggle.visible = visible;
      if (visible) {
        toggle.setY(this.rowY(index) + (this.rowHeight() - TOGGLE_HEIGHT) / 2);
      }
    }
  }

  private int thumbHeight() {
    return Math.max(24, this.listHeight() * this.visibleRows() / Math.max(1, this.actions.size()));
  }

  private int thumbTop() {
    int maxFirst = this.maxFirstRow();
    if (maxFirst <= 0) {
      return this.listTop();
    }

    return this.listTop()
        + (int)
            Math.round(
                (double) (this.listHeight() - this.thumbHeight()) * this.firstRow / maxFirst);
  }

  private void scrollTo(double mouseY) {
    int maxFirst = this.maxFirstRow();
    double usable = this.listHeight() - this.thumbHeight();
    if (maxFirst <= 0 || usable <= 0.0) {
      this.firstRow = 0;
      this.updateRows();
      return;
    }

    double fraction =
        Math.max(0.0, Math.min(1.0, (mouseY - this.listTop() - this.scrollGrabOffset) / usable));
    this.firstRow = (int) Math.round(fraction * maxFirst);
    this.updateRows();
  }

  private boolean insideList(double mouseX, double mouseY) {
    return mouseX >= this.panelLeft()
        && mouseX < this.panelLeft() + this.panelWidth()
        && mouseY >= this.listTop()
        && mouseY < this.listTop() + this.listHeight();
  }

  private boolean insideScrollbar(double mouseX, double mouseY) {
    int scrollbarLeft = this.scrollbarLeft();
    return mouseX >= scrollbarLeft
        && mouseX < scrollbarLeft + SCROLLBAR_WIDTH
        && mouseY >= this.listTop()
        && mouseY < this.listTop() + this.listHeight();
  }

  @Override
  public boolean mouseScrolled(
      double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
    if (this.insideList(mouseX, mouseY) || this.insideScrollbar(mouseX, mouseY)) {
      int delta = (int) Math.signum(verticalAmount);
      this.firstRow = Math.max(0, Math.min(this.maxFirstRow(), this.firstRow - delta));
      this.updateRows();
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

  private Text toggleText(ActionButton action) {
    return Text.translatable(
        this.disabled.contains(action.id()) ? "mactouchmc.actions.off" : "mactouchmc.actions.on");
  }

  private void toggle(ActionButton action, ButtonWidget button) {
    if (!this.disabled.remove(action.id())) {
      this.disabled.add(action.id());
    }

    button.setMessage(this.toggleText(action));
    ModConfig.applyDisabledActions(new ArrayList<>(this.disabled));
    MacTouchMC mod = MacTouchMC.getInstance();
    if (mod != null) {
      mod.refreshActionPreview(this.group);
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
    int visibleRows = this.visibleRows();
    for (int row = 0; row < visibleRows; row++) {
      int index = this.firstRow + row;
      if (index >= this.actions.size()) {
        break;
      }

      ActionButton action = this.actions.get(index);
      int y = this.rowY(index);
      boolean enabled = !this.disabled.contains(action.id());
      boolean hovered =
          mouseX >= left && mouseX < this.toggleX() && mouseY >= y && mouseY < y + this.rowHeight();
      if (hovered) {
        context.fill(left, y, left + this.panelWidth(), y + this.rowHeight(), 0x30FFFFFF);
      }

      IconCatalog.draw(
          context, action.icon(), left + ICON_X, y + (this.rowHeight() - ICON_SIZE) / 2, ICON_SIZE);
      if (!enabled) {
        context.fill(
            left + ICON_X,
            y + (this.rowHeight() - ICON_SIZE) / 2,
            left + ICON_X + ICON_SIZE,
            y + (this.rowHeight() - ICON_SIZE) / 2 + ICON_SIZE,
            0x99000000);
      }

      int textColor = enabled ? 0xFFFFFFFF : 0xFF808080;
      context.drawText(
          this.textRenderer,
          this.textRenderer.trimToWidth(Lang.tr(action.labelKey()), this.descriptionWidth()),
          left + TEXT_X,
          y + TEXT_TOP,
          textColor,
          false);
      int lineY = y + TEXT_TOP + LINE_HEIGHT + 1;
      int lines = 0;
      for (OrderedText line :
          this.textRenderer.wrapLines(
              Text.translatable(action.descriptionKey()), this.descriptionWidth())) {
        if (lines >= this.descriptionLines()) {
          break;
        }

        context.drawText(
            this.textRenderer,
            line,
            left + TEXT_X,
            lineY,
            enabled ? 0xFFA0A0A0 : 0xFF6A6A6A,
            false);
        lineY += LINE_HEIGHT;
        lines++;
      }

      context.fill(
          left,
          y + this.rowHeight() - 1,
          left + this.panelWidth(),
          y + this.rowHeight(),
          0x30FFFFFF);
      ButtonWidget toggle = this.toggles.get(action.id());
      if (enabled) {
        context.fill(
            toggle.getX() + 2,
            toggle.getY() + 2,
            toggle.getX() + toggle.getWidth() - 2,
            toggle.getY() + toggle.getHeight() - 2,
            0x500A84FF);
        UiDraw.outline(
            context, toggle.getX(), toggle.getY(), toggle.getWidth(), toggle.getHeight(), 1);
      }
    }

    if (this.maxFirstRow() > 0) {
      int trackX = this.scrollbarLeft();
      int trackHeight = this.listHeight();
      context.fill(
          trackX,
          this.listTop(),
          trackX + SCROLLBAR_WIDTH,
          this.listTop() + trackHeight,
          0x80000000);
      int thumbHeight = this.thumbHeight();
      int thumbY = this.thumbTop();
      context.fill(trackX, thumbY, trackX + SCROLLBAR_WIDTH, thumbY + thumbHeight, 0xFFC8C8D0);
      context.fill(
          trackX + 1, this.listTop(), trackX + 2, this.listTop() + trackHeight, 0x40000000);
    }
  }
}
