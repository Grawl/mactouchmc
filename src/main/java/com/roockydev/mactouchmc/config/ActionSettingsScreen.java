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
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/** Toggles for the built-in action buttons: shows what each button does and which ones appear on the Touch Bar. */
public class ActionSettingsScreen extends Screen {
  private static final int PANEL_WIDTH = 440;
  private static final int ROW_STEP = 19;
  private static final int TOGGLE_WIDTH = 44;
  private static final int COLUMN_GAP = 10;
  private static final int TOGGLE_HEIGHT = 16;
  private static final int ICON_SIZE = 16;
  private static final int TEXT_OFFSET = 20;

  private final Screen parent;
  private final Set<String> disabled = new HashSet<>();
  private final Map<String, ButtonWidget> toggles = new HashMap<>();
  private final List<ActionButton> quick = ActionButton.inGroup(ActionButton.Group.QUICK);
  private final List<ActionButton> debug = ActionButton.inGroup(ActionButton.Group.DEBUG);
  private final List<ActionButton> order = new ArrayList<>();

  public ActionSettingsScreen(Screen parent) {
    super(Text.translatable("mactouchmc.actions.title"));
    this.parent = parent;
    List<String> stored = ModConfig.getInstance().disabledActionButtons;
    if (stored != null) {
      this.disabled.addAll(stored);
    }

    this.order.addAll(this.quick);
    this.order.addAll(this.debug);
  }

  private int panelWidth() {
    return Math.min(PANEL_WIDTH, this.width - 16);
  }

  private int panelLeft() {
    return (this.width - this.panelWidth()) / 2;
  }

  private int bottomY() {
    return Math.max(196, this.height - 28);
  }

  private int columnWidth() {
    return (this.panelWidth() - COLUMN_GAP) / 2;
  }

  private int columnX(int column) {
    return this.panelLeft() + column * (this.columnWidth() + COLUMN_GAP);
  }

  private List<OrderedText> hintLines() {
    return this.textRenderer.wrapLines(
        Text.translatable("mactouchmc.actions.hint"), Math.max(120, this.panelWidth() - 10));
  }

  private int listTop() {
    return 15 + this.hintLines().size() * 10 + 5;
  }

  private int rowIndex(ActionButton action) {
    return action.group() == ActionButton.Group.QUICK
        ? this.quick.indexOf(action)
        : this.debug.indexOf(action);
  }

  private int columnIndex(ActionButton action) {
    return action.group() == ActionButton.Group.QUICK ? 0 : 1;
  }

  private int rowY(ActionButton action) {
    return this.listTop() + this.rowIndex(action) * ROW_STEP;
  }

  private int toggleX(ActionButton action) {
    return this.columnX(this.columnIndex(action)) + this.columnWidth() - TOGGLE_WIDTH;
  }

  private int labelWidth() {
    return this.columnWidth() - TEXT_OFFSET - TOGGLE_WIDTH - 4;
  }

  @Override
  protected void init() {
    this.toggles.clear();
    int left = this.panelLeft();
    int bottom = this.bottomY();
    for (ActionButton action : this.order) {
      ButtonWidget toggle =
          ButtonWidget.builder(this.toggleText(action), button -> this.toggle(action, button))
              .position(this.toggleX(action), this.rowY(action))
              .size(TOGGLE_WIDTH, TOGGLE_HEIGHT)
              .build();
      this.toggles.put(action.id(), toggle);
      this.addDrawableChild(toggle);
    }

    int doneWidth = 78;
    int doneX = left + this.panelWidth() - doneWidth;
    this.addDrawableChild(
        ButtonWidget.builder(
                Text.translatable("mactouchmc.actions.done"), button -> this.save(true))
            .position(doneX, bottom)
            .size(doneWidth, 20)
            .build());
    this.addDrawableChild(
        ButtonWidget.builder(
                Text.translatable("mactouchmc.actions.save"), button -> this.save(false))
            .position(doneX - 4 - doneWidth, bottom)
            .size(doneWidth, 20)
            .build());
    this.addDrawableChild(
        ButtonWidget.builder(
                Text.translatable("mactouchmc.actions.custom_buttons"), button -> this.openCustom())
            .position(left, bottom)
            .size(96, 20)
            .build());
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
  }

  private void apply() {
    ModConfig.applyDisabledActions(new ArrayList<>(this.disabled));
    MacTouchMC mod = MacTouchMC.getInstance();
    if (mod != null) {
      mod.reload();
    }
  }

  private void save(boolean close) {
    this.apply();
    if (close) {
      this.close();
    }
  }

  private void openCustom() {
    this.apply();
    this.client.setScreen(new ButtonEditorScreen(this.parent));
  }

  @Override
  public void close() {
    this.client.setScreen(this.parent);
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    context.fill(0, 0, this.width, this.height, 0xC0101014);
    int left = this.panelLeft();
    int panelWidth = this.panelWidth();
    int bottom = this.bottomY();
    context.fill(
        left - 6, 12, left + panelWidth + 6, Math.min(this.height, bottom + 24), 0x90000000);
    context.drawCenteredTextWithShadow(
        this.textRenderer, this.title, this.width / 2, 2, 0xFFFFFFFF);
    List<OrderedText> hint = this.hintLines();
    int lineY = 13;
    for (OrderedText line : hint) {
      context.drawText(this.textRenderer, line, left, lineY, 0xFFA0A0A0, false);
      lineY += 10;
    }

    super.render(context, mouseX, mouseY, delta);

    for (ActionButton action : this.order) {
      int x = this.columnX(this.columnIndex(action));
      int y = this.rowY(action);
      boolean enabled = !this.disabled.contains(action.id());
      IconCatalog.draw(context, action.icon(), x, y, ICON_SIZE);
      if (!enabled) {
        context.fill(x, y, x + ICON_SIZE, y + ICON_SIZE, 0x99000000);
      }

      String label = this.textRenderer.trimToWidth(Lang.tr(action.labelKey()), this.labelWidth());
      context.drawText(
          this.textRenderer,
          label,
          x + TEXT_OFFSET,
          y + 4,
          enabled ? 0xFFFFFFFF : 0xFF808080,
          false);
    }
  }
}
